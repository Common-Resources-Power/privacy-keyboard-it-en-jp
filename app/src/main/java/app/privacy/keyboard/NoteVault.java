package app.privacy.keyboard;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.crypto.SecretKey;

/**
 * Encrypted-at-rest notes vault, separate opaque file from the clipboard
 * vault, same AES-256-GCM design: whole vault (titles, texts and
 * timestamps together) serialized and encrypted with a fresh
 * cipher-generated IV on every write (never caller-provided, see
 * ClipboardVault.AesGcm), atomic write, no plaintext on disk, logs or
 * error messages. It reuses the same non-exportable Android Keystore key
 * as the clipboard so upgrades keep both vaults readable with one key to
 * manage; separation is by file, not by key.
 */
final class NoteVault {

    static final int MAX_NOTES = 50;
    static final int MAX_CHARS_PER_NOTE = 20000;
    static final String FILE_NAME = "notes-vault.bin";

    enum SaveResult {
        SAVED, EMPTY, TOO_LONG, FULL, ERROR
    }

    enum ErrorCategory {
        NONE, CIPHER, STORAGE, VAULT_CORRUPT
    }

    static final class Note {
        final long updatedAtMs;
        final String text;

        Note(long updatedAtMs, String text) {
            this.updatedAtMs = updatedAtMs;
            this.text = text;
        }

        /** Title derived from the first non-empty line. */
        String title() {
            for (String line : text.split("\n")) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    return trimmed.length() > 60
                            ? trimmed.substring(0, 60) + "…" : trimmed;
                }
            }
            return "";
        }
    }

    private final File file;
    private final ClipboardVault.AesGcm crypto;
    private final List<Note> notes = new ArrayList<>();
    private boolean corrupted;
    private ErrorCategory lastError = ErrorCategory.NONE;

    NoteVault(File file, SecretKey key) {
        this.file = file;
        this.crypto = new ClipboardVault.AesGcm(key);
        load();
    }

    List<Note> notes() {
        return new ArrayList<>(notes);
    }

    boolean wasCorrupted() {
        return corrupted;
    }

    ErrorCategory lastError() {
        return lastError;
    }

    /** index < 0 creates a new note at the top; otherwise updates it. */
    SaveResult save(int index, String text) {
        if (text == null || text.trim().isEmpty()) {
            return SaveResult.EMPTY;
        }
        if (text.length() > MAX_CHARS_PER_NOTE) {
            return SaveResult.TOO_LONG;
        }
        if (index < 0 && notes.size() >= MAX_NOTES) {
            return SaveResult.FULL;
        }
        Note note = new Note(System.currentTimeMillis(), text);
        Note previous = null;
        if (index >= 0 && index < notes.size()) {
            previous = notes.remove(index);
            notes.add(0, note);
        } else {
            index = -1;
            notes.add(0, note);
        }
        if (!persist()) {
            notes.remove(0);
            if (previous != null) {
                notes.add(index, previous);
            }
            return SaveResult.ERROR;
        }
        return SaveResult.SAVED;
    }

    boolean delete(int index) {
        if (index < 0 || index >= notes.size()) {
            return false;
        }
        Note removed = notes.remove(index);
        if (!persist()) {
            notes.add(index, removed);
            return false;
        }
        return true;
    }

    private void load() {
        notes.clear();
        corrupted = false;
        if (!file.exists()) {
            return;
        }
        try {
            byte[] blob = readAll(file);
            if (blob.length == 0) {
                return;
            }
            byte[] plain = crypto.decrypt(blob);
            DataInputStream in = new DataInputStream(
                    new ByteArrayInputStream(plain));
            int count = in.readInt();
            if (count < 0 || count > MAX_NOTES) {
                throw new IllegalStateException("bad count");
            }
            for (int i = 0; i < count; i++) {
                long updatedAt = in.readLong();
                int len = in.readInt();
                if (len < 0 || len > MAX_CHARS_PER_NOTE * 4) {
                    throw new IllegalStateException("bad length");
                }
                byte[] bytes = new byte[len];
                in.readFully(bytes);
                notes.add(new Note(updatedAt,
                        new String(bytes, StandardCharsets.UTF_8)));
            }
        } catch (Exception e) {
            notes.clear();
            corrupted = true;
            lastError = ErrorCategory.VAULT_CORRUPT;
        }
    }

    private boolean persist() {
        byte[] blob;
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buffer);
            out.writeInt(notes.size());
            for (Note note : notes) {
                byte[] bytes = note.text.getBytes(StandardCharsets.UTF_8);
                out.writeLong(note.updatedAtMs);
                out.writeInt(bytes.length);
                out.write(bytes);
            }
            out.flush();
            blob = crypto.encrypt(buffer.toByteArray());
        } catch (Exception e) {
            lastError = ErrorCategory.CIPHER;
            return false;
        }
        try {
            File tmp = new File(file.getParentFile(), FILE_NAME + ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(blob);
                fos.flush();
            }
            if (!tmp.renameTo(file)) {
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(blob);
                }
                tmp.delete();
            }
            corrupted = false;
            lastError = ErrorCategory.NONE;
            return true;
        } catch (Exception e) {
            lastError = ErrorCategory.STORAGE;
            return false;
        }
    }

    private static byte[] readAll(File f) throws Exception {
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[8192];
            int n;
            while ((n = fis.read(chunk)) > 0) {
                out.write(chunk, 0, n);
            }
            return out.toByteArray();
        }
    }
}
