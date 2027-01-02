package app.privacy.keyboard;

/**
 * Pure in-memory note editing state: text, cursor and selection.
 * Volatile only; nothing is stored until the user taps Save explicitly.
 * While a note is open, every key is routed here and never to the host
 * field.
 */
final class NoteEditor {

    private final StringBuilder text = new StringBuilder();
    private int cursor;
    private int selectionAnchor = -1;
    private boolean dirty;

    void open(String initial) {
        text.setLength(0);
        if (initial != null) {
            text.append(initial);
        }
        cursor = text.length();
        selectionAnchor = -1;
        dirty = false;
    }

    String text() {
        return text.toString();
    }

    int cursor() {
        return cursor;
    }

    boolean dirty() {
        return dirty;
    }

    boolean hasSelection() {
        return selectionAnchor >= 0 && selectionAnchor != cursor;
    }

    String selectedText() {
        if (!hasSelection()) {
            return "";
        }
        return text.substring(selectionStart(), selectionEnd());
    }

    int selectionStart() {
        return Math.min(selectionAnchor, cursor);
    }

    int selectionEnd() {
        return Math.max(selectionAnchor, cursor);
    }

    void insert(String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        if (hasSelection()) {
            int start = selectionStart();
            text.delete(start, selectionEnd());
            cursor = start;
            selectionAnchor = -1;
        }
        text.insert(cursor, value);
        cursor += value.length();
        dirty = true;
    }

    void backspace() {
        if (hasSelection()) {
            insertReplacement("");
            return;
        }
        if (cursor > 0) {
            text.deleteCharAt(cursor - 1);
            cursor--;
            dirty = true;
        }
    }

    void deleteForward() {
        if (hasSelection()) {
            insertReplacement("");
            return;
        }
        if (cursor < text.length()) {
            text.deleteCharAt(cursor);
            dirty = true;
        }
    }

    void deleteWord() {
        if (hasSelection()) {
            insertReplacement("");
            return;
        }
        int start = cursor;
        while (start > 0 && Character.isWhitespace(text.charAt(start - 1))) {
            start--;
        }
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
            start--;
        }
        if (start < cursor) {
            text.delete(start, cursor);
            cursor = start;
            dirty = true;
        }
    }

    private void insertReplacement(String value) {
        int start = selectionStart();
        text.delete(start, selectionEnd());
        cursor = start;
        selectionAnchor = -1;
        if (!value.isEmpty()) {
            text.insert(cursor, value);
            cursor += value.length();
        }
        dirty = true;
    }

    void moveLeft() {
        if (hasSelection()) {
            cursor = selectionStart();
            selectionAnchor = -1;
        } else if (cursor > 0) {
            cursor--;
        }
    }

    void moveRight() {
        if (hasSelection()) {
            cursor = selectionEnd();
            selectionAnchor = -1;
        } else if (cursor < text.length()) {
            cursor++;
        }
    }

    void moveHome() {
        selectionAnchor = -1;
        int start = cursor;
        while (start > 0 && text.charAt(start - 1) != '\n') {
            start--;
        }
        cursor = start;
    }

    void moveEnd() {
        selectionAnchor = -1;
        int end = cursor;
        while (end < text.length() && text.charAt(end) != '\n') {
            end++;
        }
        cursor = end;
    }

    void selectAll() {
        selectionAnchor = 0;
        cursor = text.length();
    }

    /** Extend selection one character left/right from the cursor. */
    void extendSelectionLeft() {
        if (selectionAnchor < 0) {
            selectionAnchor = cursor;
        }
        if (cursor > 0) {
            cursor--;
        }
    }

    void extendSelectionRight() {
        if (selectionAnchor < 0) {
            selectionAnchor = cursor;
        }
        if (cursor < text.length()) {
            cursor++;
        }
    }

    /** Replace the character before the cursor (kana voicing). */
    boolean replaceBeforeCursor(char replacement) {
        if (cursor == 0 || hasSelection()) {
            return false;
        }
        text.setCharAt(cursor - 1, replacement);
        dirty = true;
        return true;
    }

    char charBeforeCursor() {
        return cursor > 0 ? text.charAt(cursor - 1) : '\0';
    }

    void markSaved() {
        dirty = false;
    }

    void markDirty() {
        dirty = true;
    }

    /** Tap: place cursor, cancel any selection. */
    void setCursor(int offset) {
        cursor = clamp(offset);
        selectionAnchor = -1;
    }

    void clearSelection() {
        selectionAnchor = -1;
    }

    void setSelection(int anchor, int end) {
        selectionAnchor = clamp(anchor);
        cursor = clamp(end);
    }

    /** Long-press: select the word (or single character) at offset. */
    void selectWordAt(int offset) {
        int at = clamp(offset);
        if (text.length() == 0) {
            selectionAnchor = -1;
            cursor = 0;
            return;
        }
        if (at >= text.length()) {
            at = text.length() - 1;
        }
        if (Character.isWhitespace(text.charAt(at))) {
            selectionAnchor = at;
            cursor = at + 1;
            return;
        }
        int start = at;
        while (start > 0 && !Character.isWhitespace(text.charAt(start - 1))) {
            start--;
        }
        int end = at;
        while (end < text.length()
                && !Character.isWhitespace(text.charAt(end))) {
            end++;
        }
        selectionAnchor = start;
        cursor = end;
    }

    private int clamp(int offset) {
        return Math.max(0, Math.min(offset, text.length()));
    }

    /** Display text with cursor marker and selection brackets. */
    String display(String composition) {
        StringBuilder out = new StringBuilder();
        String body = text.toString();
        if (hasSelection()) {
            out.append(body);
        } else {
            out.append(body, 0, cursor);
            if (composition != null && !composition.isEmpty()) {
                out.append(composition);
            }
            out.append('▏');
            out.append(body.substring(cursor));
        }
        return out.toString();
    }
}
