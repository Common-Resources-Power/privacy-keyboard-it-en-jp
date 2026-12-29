package app.privacy.keyboard;

/**
 * Volatile, in-memory preview of what was typed through this keyboard in
 * the current input session. Never stored, logged or sent anywhere, and
 * cleared when the input session ends. In sensitive fields nothing typed
 * is recorded at all: the display is a fixed generic indicator that does
 * not even reveal the length.
 */
final class SessionPreview {

    static final int MAX_KEPT_CHARS = 2000;
    static final int MAX_DISPLAY_CHARS = 64;
    static final String PROTECTED_LABEL = "🔒 Campo protetto";

    private final StringBuilder sessionText = new StringBuilder();
    private boolean sensitive;

    void reset(boolean sensitiveField) {
        sessionText.setLength(0);
        sensitive = sensitiveField;
    }

    void clear() {
        sessionText.setLength(0);
        sensitive = false;
    }

    boolean isSensitive() {
        return sensitive;
    }

    void appendCommitted(String text) {
        if (sensitive || text == null || text.isEmpty()) {
            return;
        }
        sessionText.append(text);
        if (sessionText.length() > MAX_KEPT_CHARS) {
            sessionText.delete(0, sessionText.length() - MAX_KEPT_CHARS);
        }
    }

    /** Removes the last code point of the session text, if any. */
    void backspace() {
        if (sensitive || sessionText.length() == 0) {
            return;
        }
        int last = sessionText.length() - 1;
        if (last > 0 && Character.isLowSurrogate(sessionText.charAt(last))
                && Character.isHighSurrogate(sessionText.charAt(last - 1))) {
            sessionText.delete(last - 1, sessionText.length());
        } else {
            sessionText.deleteCharAt(last);
        }
    }

    /** Replaces the last code point (kana voicing), if any. */
    void replaceLast(String replacement) {
        if (sensitive || sessionText.length() == 0 || replacement == null) {
            return;
        }
        backspace();
        sessionText.append(replacement);
    }

    /**
     * Text to show: session text plus the current composition (already
     * resolved to the selected candidate by the caller), with the most
     * recent part always visible and the start truncated with an ellipsis
     * when long. Newlines render as a return symbol.
     */
    String display(String composition) {
        if (sensitive) {
            return PROTECTED_LABEL;
        }
        StringBuilder out = new StringBuilder(sessionText);
        if (composition != null && !composition.isEmpty()) {
            out.append(composition);
        }
        if (out.length() == 0) {
            return "";
        }
        String text = out.toString().replace("\n", " ⏎ ");
        if (text.length() > MAX_DISPLAY_CHARS) {
            text = "…" + text.substring(text.length() - MAX_DISPLAY_CHARS);
        }
        return text + "▏";
    }

    /** Session text for explicit save; empty in sensitive fields. */
    String sessionTextCopy() {
        return sensitive ? "" : sessionText.toString();
    }

    int sessionLength() {
        return sessionText.length();
    }
}
