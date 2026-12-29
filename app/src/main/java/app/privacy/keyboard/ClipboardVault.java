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

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Encrypted-at-rest clipboard vault.
 *
 * The whole vault (item texts and timestamps together) is serialized,
 * encrypted with AES-256-GCM under a non-exportable Android Keystore key
 * (see KeystoreKeys) with a fresh random 96-bit IV on every write, and
 * stored as a single opaque file in the app's private internal storage.
 * No plaintext, preview or timestamp is ever written to disk, logs or
 * error messages. A corrupted file or invalid GCM tag makes the items
 * unrecoverable by design; loading then returns an empty vault instead
 * of crashing or exposing anything.
 */
final class ClipboardVault {

    static final int MAX_ITEMS = 50;
    static final int MAX_CHARS_PER_ITEM = 4000;
    static final String FILE_NAME = "clipboard-vault.bin";

    enum SaveResult {
        SAVED, DUPLICATE_IGNORED, EMPTY, TOO_LONG, FULL, ERROR
    }

    /** Non-sensitive error category shown to the user; never content. */
    enum ErrorCategory {
        NONE, CIPHER, STORAGE, VAULT_CORRUPT
    }

    static final class Item {
        final long savedAtMs;
        final String text;

        Item(long savedAtMs, String text) {
            this.savedAtMs = savedAtMs;
            this.text = text;
        }
    }

    /**
     * AES-GCM; blob = IV || ciphertext.
     *
     * Encryption deliberately does NOT pass a caller-provided IV: the
     * Android Keystore key is created with randomized encryption
     * required, which rejects caller-provided IVs on encrypt (the 1.4
     * on-device save failure). The cipher/Keystore generates a fresh
     * random IV, retrieved with cipher.getIV() and stored in the blob.
     * Decryption uses the stored IV. This also keeps the existing 1.4
     * key alias and blob format fully compatible.
     */
    static final class AesGcm {
        private static final int IV_BYTES = 12;
        private static final int TAG_BITS = 128;
        private final SecretKey key;

        AesGcm(SecretKey key) {
            this.key = key;
        }

        byte[] encrypt(byte[] plaintext) throws Exception {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            if (iv == null || iv.length != IV_BYTES) {
                throw new IllegalStateException("unexpected IV");
            }
            byte[] ciphertext = cipher.doFinal(plaintext);
            byte[] blob = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, blob, 0, iv.length);
            System.arraycopy(ciphertext, 0, blob, iv.length,
                    ciphertext.length);
            return blob;
        }

        byte[] decrypt(byte[] blob) throws Exception {
            if (blob == null || blob.length <= IV_BYTES) {
                throw new IllegalArgumentException("vault too short");
            }
            byte[] iv = new byte[IV_BYTES];
            System.arraycopy(blob, 0, iv, 0, IV_BYTES);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key,
                    new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(blob, IV_BYTES, blob.length - IV_BYTES);
        }
    }

    private final File file;
    private final AesGcm crypto;
    private final List<Item> items = new ArrayList<>();
    private boolean corrupted;
    private ErrorCategory lastError = ErrorCategory.NONE;

    ClipboardVault(File file, SecretKey key) {
        this.file = file;
        this.crypto = new AesGcm(key);
        load();
    }

    List<Item> items() {
        return new ArrayList<>(items);
    }

    boolean wasCorrupted() {
        return corrupted;
    }

    ErrorCategory lastError() {
        return lastError;
    }

    SaveResult save(String text) {
        if (text == null || text.trim().isEmpty()) {
            return SaveResult.EMPTY;
        }
        if (text.length() > MAX_CHARS_PER_ITEM) {
            return SaveResult.TOO_LONG;
        }
        if (!items.isEmpty() && items.get(0).text.equals(text)) {
            return SaveResult.DUPLICATE_IGNORED;
        }
        if (items.size() >= MAX_ITEMS) {
            return SaveResult.FULL;
        }
        items.add(0, new Item(System.currentTimeMillis(), text));
        if (!persist()) {
            items.remove(0);
            return SaveResult.ERROR;
        }
        return SaveResult.SAVED;
    }

    boolean delete(int index) {
        if (index < 0 || index >= items.size()) {
            return false;
        }
        Item removed = items.remove(index);
        if (!persist()) {
            items.add(index, removed);
            return false;
        }
        return true;
    }

    boolean clearAll() {
        List<Item> backup = new ArrayList<>(items);
        items.clear();
        if (!persist()) {
            items.addAll(backup);
            return false;
        }
        return true;
    }

    private void load() {
        items.clear();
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
            if (count < 0 || count > MAX_ITEMS) {
                throw new IllegalStateException("bad count");
            }
            for (int i = 0; i < count; i++) {
                long savedAt = in.readLong();
                int len = in.readInt();
                if (len < 0 || len > MAX_CHARS_PER_ITEM * 4) {
                    throw new IllegalStateException("bad length");
                }
                byte[] bytes = new byte[len];
                in.readFully(bytes);
                items.add(new Item(savedAt,
                        new String(bytes, StandardCharsets.UTF_8)));
            }
        } catch (Exception e) {
            // Corrupted file, invalid tag or invalidated key: items are
            // unrecoverable; expose nothing and never crash the keyboard.
            items.clear();
            corrupted = true;
            lastError = ErrorCategory.VAULT_CORRUPT;
        }
    }

    private boolean persist() {
        byte[] blob;
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buffer);
            out.writeInt(items.size());
            for (Item item : items) {
                byte[] bytes = item.text.getBytes(StandardCharsets.UTF_8);
                out.writeLong(item.savedAtMs);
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
