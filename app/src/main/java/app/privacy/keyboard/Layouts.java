package app.privacy.keyboard;

/** Symbol and numeric-pad layouts, shared by the IME and unit tests. */
final class Layouts {

    static final String[] SYMBOLS_PAGE_1 = {
            "1234567890",
            "@#€$£%&-+()",
            "*\"':;!?/\\=",
    };

    static final String[] SYMBOLS_PAGE_2 = {
            "_~`^|<>[]{}",
            "«»“”‘’•…—–°",
            "§¥©®™÷×±²³½",
    };

    static final String[] SYMBOLS_JAPANESE = {
            "1234567890",
            "、。・「」『』？！",
            "〜¥ー…―・",
    };

    static final String[] NUMERIC_PAD = {
            "123+",
            "456-",
            "789*",
            ",0.=",
    };

    static final String[] PHONE_PAD = {
            "123+",
            "456-",
            "789*",
            "*0#⌫",
    };

    static final String[] DATETIME_PAD = {
            "123/",
            "456:",
            "789-",
            ",0.⌫",
    };

    private Layouts() {
    }
}
