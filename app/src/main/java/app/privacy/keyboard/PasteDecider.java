package app.privacy.keyboard;

/**
 * Pure decision for pasting system-clipboard text into a note.
 * Never truncates silently: if the result would exceed the note limit
 * the whole paste is rejected with a clear message.
 */
final class PasteDecider {

    enum Result {
        OK, EMPTY, TOO_LONG
    }

    private PasteDecider() {
    }

    /**
     * @param clipText     text read from the system clipboard, or null
     *                     when the clip is empty or non-textual
     * @param currentChars characters already in the note
     * @param selectedChars characters the paste would replace
     * @param maxChars     note character limit
     */
    static Result decide(String clipText, int currentChars,
            int selectedChars, int maxChars) {
        if (clipText == null || clipText.isEmpty()) {
            return Result.EMPTY;
        }
        int resulting = currentChars - selectedChars + clipText.length();
        if (resulting > maxChars) {
            return Result.TOO_LONG;
        }
        return Result.OK;
    }
}
