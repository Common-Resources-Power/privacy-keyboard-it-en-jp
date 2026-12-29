package app.privacy.keyboard;

/**
 * Pure gesture state machine for one key press. Kept free of Android types so
 * the no-double-commit rules can be unit-tested off-device.
 *
 * Rules:
 * - a key without long-press alternatives commits immediately on ACTION_DOWN;
 * - a key with alternatives commits nothing on ACTION_DOWN; a quick release
 *   commits the base character, holding past the threshold opens the popup,
 *   and releasing then commits exactly the highlighted alternative, or
 *   nothing if the finger slid into the cancel zone;
 * - once anything has committed, later events in the same gesture commit
 *   nothing more.
 */
final class KeyGestureTracker {

    enum Outcome {
        NONE,
        COMMIT_NOW,
        COMMIT_BASE,
        SHOW_POPUP,
        COMMIT_SELECTED,
        CANCEL
    }

    private final boolean hasAlternatives;
    private boolean committed;
    private boolean popupShown;
    private boolean finished;

    KeyGestureTracker(boolean hasAlternatives) {
        this.hasAlternatives = hasAlternatives;
    }

    Outcome onDown() {
        if (finished || committed) {
            return Outcome.NONE;
        }
        if (!hasAlternatives) {
            committed = true;
            return Outcome.COMMIT_NOW;
        }
        return Outcome.NONE;
    }

    Outcome onLongPressTimeout() {
        if (finished || committed || !hasAlternatives || popupShown) {
            return Outcome.NONE;
        }
        popupShown = true;
        return Outcome.SHOW_POPUP;
    }

    Outcome onUp(boolean selectionValid) {
        if (finished) {
            return Outcome.NONE;
        }
        finished = true;
        if (committed) {
            return Outcome.NONE;
        }
        if (popupShown) {
            if (selectionValid) {
                committed = true;
                return Outcome.COMMIT_SELECTED;
            }
            return Outcome.CANCEL;
        }
        committed = true;
        return Outcome.COMMIT_BASE;
    }

    Outcome onCancel() {
        if (finished) {
            return Outcome.NONE;
        }
        finished = true;
        return committed ? Outcome.NONE : Outcome.CANCEL;
    }

    boolean isPopupShown() {
        return popupShown;
    }

    boolean hasCommitted() {
        return committed;
    }
}
