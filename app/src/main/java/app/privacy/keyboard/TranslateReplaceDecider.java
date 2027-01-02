package app.privacy.keyboard;

/** Pure decision logic for replacing the original source text. */
public final class TranslateReplaceDecider {
    public static final int INSERT_ONLY = 0;
    public static final int DELETE_ORIGINAL_THEN_INSERT = 1;
    public static final int COMMIT_REPLACES_SELECTION = 2;

    private TranslateReplaceDecider() { }

    /**
     * mode: 0 note selection, 1 whole note, 2 host selection,
     * 3 session text, 4 external paste.
     */
    public static int decide(int mode, int originalLength,
                             boolean selectionStillActive) {
        if (mode == 4 || originalLength <= 0) return INSERT_ONLY;
        if ((mode == 0 || mode == 2) && selectionStillActive) {
            return COMMIT_REPLACES_SELECTION;
        }
        return DELETE_ORIGINAL_THEN_INSERT;
    }

    /** Characters to delete before cursor: always the ORIGINAL length,
     *  never the possibly edited preview length. */
    public static int deleteLength(int mode, int originalLength) {
        return decide(mode, originalLength, false)
                == DELETE_ORIGINAL_THEN_INSERT ? originalLength : 0;
    }
}
