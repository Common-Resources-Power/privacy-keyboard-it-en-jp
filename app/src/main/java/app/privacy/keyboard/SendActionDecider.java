package app.privacy.keyboard;

/**
 * Pure decision logic for the dedicated Send button, kept free of Android
 * types so it can be unit-tested on the JVM. Constant values mirror
 * android.view.inputmethod.EditorInfo.
 */
final class SendActionDecider {

    static final int IME_MASK_ACTION = 0x000000ff;
    static final int IME_ACTION_UNSPECIFIED = 0;
    static final int IME_ACTION_NONE = 1;
    static final int IME_ACTION_GO = 2;
    static final int IME_ACTION_SEARCH = 3;
    static final int IME_ACTION_SEND = 4;
    static final int IME_ACTION_NEXT = 5;
    static final int IME_ACTION_DONE = 6;
    static final int IME_FLAG_NO_ENTER_ACTION = 0x40000000;

    enum Route {
        EDITOR_ACTION, KEY_EVENT_FALLBACK
    }

    static final class Decision {
        final Route route;
        final int editorAction;

        Decision(Route route, int editorAction) {
            this.route = route;
            this.editorAction = editorAction;
        }
    }

    private SendActionDecider() {
    }

    /**
     * A valid declared editor action (Send/Search/Go/Done/Next) is used
     * unless the field sets IME_FLAG_NO_ENTER_ACTION; in that case, and
     * when no useful action is declared, Send falls back to a
     * KEYCODE_ENTER key event instead of degrading to a plain newline.
     */
    static Decision decide(int imeOptions) {
        int action = imeOptions & IME_MASK_ACTION;
        boolean noEnterAction =
                (imeOptions & IME_FLAG_NO_ENTER_ACTION) != 0;
        boolean usefulAction = action == IME_ACTION_SEND
                || action == IME_ACTION_SEARCH
                || action == IME_ACTION_GO
                || action == IME_ACTION_DONE
                || action == IME_ACTION_NEXT;
        if (usefulAction && !noEnterAction) {
            return new Decision(Route.EDITOR_ACTION, action);
        }
        return new Decision(Route.KEY_EVENT_FALLBACK, action);
    }
}
