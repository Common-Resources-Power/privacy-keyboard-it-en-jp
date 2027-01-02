package app.privacy.keyboard;

/**
 * Pure placement math for the selection popup, in coordinates
 * relative to the note view (the popup anchor). Screen/raw
 * coordinates are never used: PopupWindow offsets are relative to
 * the anchor view, so adding screen positions double-counts the
 * IME window offset and drops the popup over the keys.
 */
final class PopupPlacement {

    private PopupPlacement() {
    }

    /**
     * Horizontal offset from the anchor's left edge: popup centered
     * on the touch point, clamped inside the anchor width.
     */
    static int xOffset(int touchX, int popupWidth, int anchorWidth) {
        int x = touchX - popupWidth / 2;
        int max = Math.max(0, anchorWidth - popupWidth);
        return Math.max(0, Math.min(x, max));
    }

    /**
     * Vertical offset for showAsDropDown (relative to the anchor's
     * bottom edge): popup immediately above the touch point when
     * there is room inside the note view, otherwise immediately
     * below it. Never over the keyboard keys below the panel.
     */
    static int yOffset(int touchY, int popupHeight, int anchorHeight,
                       int gap) {
        if (touchY >= popupHeight + gap) {
            // Above the selection.
            return touchY - popupHeight - gap - anchorHeight;
        }
        // Below the selection, still inside/near the note view.
        return touchY + gap - anchorHeight;
    }

    /** Resulting popup top relative to the anchor's top edge. */
    static int topRelativeToAnchor(int touchY, int popupHeight,
                                   int anchorHeight, int gap) {
        return anchorHeight
                + yOffset(touchY, popupHeight, anchorHeight, gap);
    }
}
