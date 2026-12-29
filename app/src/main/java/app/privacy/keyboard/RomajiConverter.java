package app.privacy.keyboard;

import java.util.HashMap;
import java.util.Map;

/**
 * Local romaji to hiragana conversion.
 *
 * Scope, deliberately limited and declared to the user: hiragana only.
 * There is no kanji conversion, no dictionary and no learning. An incomplete
 * trailing syllable stays in romaji in the composing text until it can be
 * converted or is committed as-is.
 */
final class RomajiConverter {

    private static final Map<String, String> MAP = new HashMap<>();

    static {
        String[][] rows = {
                {"a", "あ"}, {"i", "い"}, {"u", "う"}, {"e", "え"}, {"o", "お"},
                {"ka", "か"}, {"ki", "き"}, {"ku", "く"}, {"ke", "け"}, {"ko", "こ"},
                {"ga", "が"}, {"gi", "ぎ"}, {"gu", "ぐ"}, {"ge", "げ"}, {"go", "ご"},
                {"sa", "さ"}, {"shi", "し"}, {"si", "し"}, {"su", "す"}, {"se", "せ"}, {"so", "そ"},
                {"za", "ざ"}, {"ji", "じ"}, {"zi", "じ"}, {"zu", "ず"}, {"ze", "ぜ"}, {"zo", "ぞ"},
                {"ta", "た"}, {"chi", "ち"}, {"ti", "ち"}, {"tsu", "つ"}, {"tu", "つ"},
                {"te", "て"}, {"to", "と"},
                {"da", "だ"}, {"di", "ぢ"}, {"du", "づ"}, {"de", "で"}, {"do", "ど"},
                {"na", "な"}, {"ni", "に"}, {"nu", "ぬ"}, {"ne", "ね"}, {"no", "の"},
                {"ha", "は"}, {"hi", "ひ"}, {"fu", "ふ"}, {"hu", "ふ"}, {"he", "へ"}, {"ho", "ほ"},
                {"ba", "ば"}, {"bi", "び"}, {"bu", "ぶ"}, {"be", "べ"}, {"bo", "ぼ"},
                {"pa", "ぱ"}, {"pi", "ぴ"}, {"pu", "ぷ"}, {"pe", "ぺ"}, {"po", "ぽ"},
                {"ma", "ま"}, {"mi", "み"}, {"mu", "む"}, {"me", "め"}, {"mo", "も"},
                {"ya", "や"}, {"yu", "ゆ"}, {"yo", "よ"},
                {"ra", "ら"}, {"ri", "り"}, {"ru", "る"}, {"re", "れ"}, {"ro", "ろ"},
                {"wa", "わ"}, {"wi", "ゐ"}, {"we", "ゑ"}, {"wo", "を"},
                {"kya", "きゃ"}, {"kyu", "きゅ"}, {"kyo", "きょ"},
                {"gya", "ぎゃ"}, {"gyu", "ぎゅ"}, {"gyo", "ぎょ"},
                {"sha", "しゃ"}, {"shu", "しゅ"}, {"sho", "しょ"},
                {"sya", "しゃ"}, {"syu", "しゅ"}, {"syo", "しょ"},
                {"ja", "じゃ"}, {"ju", "じゅ"}, {"jo", "じょ"},
                {"jya", "じゃ"}, {"jyu", "じゅ"}, {"jyo", "じょ"},
                {"cha", "ちゃ"}, {"chu", "ちゅ"}, {"cho", "ちょ"},
                {"tya", "ちゃ"}, {"tyu", "ちゅ"}, {"tyo", "ちょ"},
                {"nya", "にゃ"}, {"nyu", "にゅ"}, {"nyo", "にょ"},
                {"hya", "ひゃ"}, {"hyu", "ひゅ"}, {"hyo", "ひょ"},
                {"bya", "びゃ"}, {"byu", "びゅ"}, {"byo", "びょ"},
                {"pya", "ぴゃ"}, {"pyu", "ぴゅ"}, {"pyo", "ぴょ"},
                {"mya", "みゃ"}, {"myu", "みゅ"}, {"myo", "みょ"},
                {"rya", "りゃ"}, {"ryu", "りゅ"}, {"ryo", "りょ"},
                {"fa", "ふぁ"}, {"fi", "ふぃ"}, {"fe", "ふぇ"}, {"fo", "ふぉ"},
                {"xa", "ぁ"}, {"xi", "ぃ"}, {"xu", "ぅ"}, {"xe", "ぇ"}, {"xo", "ぉ"},
                {"xtsu", "っ"}, {"xtu", "っ"},
                {"xya", "ゃ"}, {"xyu", "ゅ"}, {"xyo", "ょ"}, {"xwa", "ゎ"},
                {"-", "ー"},
        };
        for (String[] row : rows) {
            MAP.put(row[0], row[1]);
        }
    }

    private RomajiConverter() {
    }

    /** Converts as much of {@code romaji} as possible; keeps an incomplete tail. */
    static String convert(String romaji) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < romaji.length()) {
            char c = romaji.charAt(i);

            // Doubled consonant -> small tsu, e.g. "gakkou" -> "がっこう".
            if (i + 1 < romaji.length()
                    && romaji.charAt(i + 1) == c
                    && "bcdfghjklmpqrstvwxz".indexOf(c) >= 0
                    && c != 'n') {
                out.append('っ');
                i++;
                continue;
            }

            // "tch" -> っち, e.g. "matcha" -> "まっちゃ".
            if (c == 't' && romaji.startsWith("tch", i)) {
                out.append('っ');
                i++;
                continue;
            }

            // Syllabic n: "nn" or n before a consonant / at a committed end is
            // handled by the caller for the final position; here "nn" -> ん.
            if (c == 'n' && i + 1 < romaji.length() && romaji.charAt(i + 1) == 'n') {
                // "nna" is んな: consume only the first n, the second starts
                // the next syllable. "nn" at the end is still being typed.
                if (i + 2 < romaji.length()) {
                    out.append('ん');
                    i += 1;
                    continue;
                }
            }
            if (c == 'n' && i + 1 < romaji.length()
                    && "bcdfghjklmpqrstvwxz".indexOf(romaji.charAt(i + 1)) >= 0
                    && romaji.charAt(i + 1) != 'y') {
                out.append('ん');
                i++;
                continue;
            }

            String matched = null;
            int matchedLen = 0;
            for (int len = Math.min(4, romaji.length() - i); len >= 1; len--) {
                String candidate = romaji.substring(i, i + len);
                String kana = MAP.get(candidate);
                if (kana != null) {
                    matched = kana;
                    matchedLen = len;
                    break;
                }
            }
            if (matched != null) {
                out.append(matched);
                i += matchedLen;
            } else {
                // Incomplete or unknown tail: keep it visible as romaji.
                out.append(romaji.substring(i));
                break;
            }
        }
        return out.toString();
    }

    /** Final conversion used when committing: a trailing lone n becomes ん. */
    static String convertFinal(String romaji) {
        String converted = convert(romaji);
        if (converted.endsWith("nn")) {
            converted = converted.substring(0, converted.length() - 2) + "ん";
        } else if (converted.endsWith("n")) {
            converted = converted.substring(0, converted.length() - 1) + "ん";
        }
        return converted;
    }
}
