package app.privacy.keyboard;

/**
 * Pure choice of keyboard layout from EditorInfo.inputType, free of
 * Android types for JVM unit tests. Constant values mirror
 * android.text.InputType.
 */
final class FieldLayoutDecider {

    static final int TYPE_MASK_CLASS = 0x0000000f;
    static final int TYPE_MASK_VARIATION = 0x00000ff0;
    static final int TYPE_CLASS_TEXT = 1;
    static final int TYPE_CLASS_NUMBER = 2;
    static final int TYPE_CLASS_PHONE = 3;
    static final int TYPE_CLASS_DATETIME = 4;
    static final int TYPE_TEXT_VARIATION_URI = 0x10;
    static final int TYPE_TEXT_VARIATION_EMAIL_ADDRESS = 0x20;
    static final int TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS = 0xd0;

    enum Layout {
        NORMAL, NUMERIC, PHONE, DATETIME, EMAIL, URL
    }

    private FieldLayoutDecider() {
    }

    static Layout decide(int inputType) {
        int klass = inputType & TYPE_MASK_CLASS;
        int variation = inputType & TYPE_MASK_VARIATION;
        switch (klass) {
            case TYPE_CLASS_NUMBER:
                return Layout.NUMERIC;
            case TYPE_CLASS_PHONE:
                return Layout.PHONE;
            case TYPE_CLASS_DATETIME:
                return Layout.DATETIME;
            case TYPE_CLASS_TEXT:
                if (variation == TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                        || variation == TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS) {
                    return Layout.EMAIL;
                }
                if (variation == TYPE_TEXT_VARIATION_URI) {
                    return Layout.URL;
                }
                return Layout.NORMAL;
            default:
                return Layout.NORMAL;
        }
    }

    static boolean isNumericPad(Layout layout) {
        return layout == Layout.NUMERIC || layout == Layout.PHONE
                || layout == Layout.DATETIME;
    }
}
