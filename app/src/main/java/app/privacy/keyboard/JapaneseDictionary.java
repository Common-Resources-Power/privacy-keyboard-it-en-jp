package app.privacy.keyboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hand-written, local Japanese conversion dictionary.
 *
 * Honest scope: this is a small handcrafted dictionary of a few hundred
 * common words, particles, verbs and adjectives, written for this project
 * (no third-party data, hence no third-party licence or attribution). It is
 * not a complete Japanese IME dictionary: unknown words fall back to
 * hiragana and katakana candidates, which are always offered.
 *
 * No learning, no history, no storage of typed text.
 */
final class JapaneseDictionary {

    private static final Map<String, String[]> ENTRIES = new HashMap<>();

    static {
        // reading (hiragana) -> candidates, most common first
        add("かんじ", "漢字", "感じ", "幹事");
        add("にほんご", "日本語");
        add("にほん", "日本");
        add("がっこう", "学校");
        add("せんせい", "先生");
        add("わたし", "私");
        add("きょう", "今日");
        add("あした", "明日");
        add("あす", "明日");
        add("ありがとう", "有難う");
        add("たべる", "食べる");
        add("いく", "行く");
        add("おおきい", "大きい");
        add("でんき", "電気");

        // particles and function words
        add("は", "葉", "歯");
        add("が", "画");
        add("を", "尾");
        add("に", "二", "荷");
        add("へ", "部");
        add("の", "野");
        add("も", "藻");
        add("と", "戸", "都");
        add("で", "出");
        add("から", "空", "殻");
        add("まで", "迄");
        add("より", "寄り");
        add("か", "課", "蚊");
        add("ね", "根", "音");
        add("よ", "夜", "世");
        add("です", "出水");
        add("ます", "増す");
        add("だ", "駄");
        add("ある", "有る", "在る");
        add("いる", "居る", "要る", "射る");
        add("する", "為る", "擦る", "刷る");
        add("なる", "成る", "鳴る");
        add("できる", "出来る");
        add("ない", "無い");
        add("いい", "良い");
        add("よい", "良い", "宵");

        // people, pronouns, family
        add("あなた", "貴方");
        add("かれ", "彼");
        add("かのじょ", "彼女");
        add("ともだち", "友達");
        add("かぞく", "家族");
        add("ちち", "父");
        add("はは", "母");
        add("あに", "兄");
        add("あね", "姉");
        add("おとうと", "弟");
        add("いもうと", "妹");
        add("こども", "子供");
        add("おとこ", "男");
        add("おんな", "女");
        add("ひと", "人");
        add("みんな", "皆");
        add("がくせい", "学生");
        add("かいしゃいん", "会社員");
        add("いしゃ", "医者");

        // time
        add("きのう", "昨日");
        add("あさ", "朝", "麻");
        add("ひる", "昼");
        add("よる", "夜");
        add("ばん", "晩", "番");
        add("いま", "今");
        add("じかん", "時間");
        add("しゅう", "週", "州");
        add("つき", "月", "付き");
        add("とし", "年", "都市");
        add("ひ", "日", "火");
        add("げつようび", "月曜日");
        add("かようび", "火曜日");
        add("すいようび", "水曜日");
        add("もくようび", "木曜日");
        add("きんようび", "金曜日");
        add("どようび", "土曜日");
        add("にちようび", "日曜日");
        add("まいあさ", "毎朝");
        add("まいばん", "毎晩");
        add("まいにち", "毎日");
        add("とき", "時", "朱鷺");
        add("まえ", "前");
        add("あと", "後", "跡");
        add("はやい", "早い", "速い");
        add("おそい", "遅い");

        // places and things
        add("いえ", "家");
        add("うち", "家", "内");
        add("へや", "部屋");
        add("まち", "町", "街");
        add("くに", "国");
        add("みせ", "店");
        add("えき", "駅");
        add("くうこう", "空港");
        add("びょういん", "病院");
        add("ぎんこう", "銀行");
        add("としょかん", "図書館");
        add("こうえん", "公園", "講演");
        add("うみ", "海");
        add("やま", "山");
        add("かわ", "川", "皮");
        add("もり", "森");
        add("そら", "空");
        add("ほん", "本");
        add("でんしゃ", "電車");
        add("くるま", "車");
        add("じてんしゃ", "自転車");
        add("でんわ", "電話");
        add("てがみ", "手紙");
        add("かぎ", "鍵");
        add("かばん", "鞄");
        add("とけい", "時計");
        add("めがね", "眼鏡");
        add("かさ", "傘");
        add("いす", "椅子");
        add("つくえ", "机");
        add("まど", "窓");
        add("どあ", "扉");
        add("おかね", "お金");
        add("かね", "金", "鐘");
        add("もの", "物", "者");
        add("こと", "事", "琴");
        add("ことば", "言葉");
        add("なまえ", "名前");
        add("でんきや", "電気屋");
        add("しゃしん", "写真");
        add("えいが", "映画");
        add("おんがく", "音楽");
        add("うた", "歌");
        add("しごと", "仕事");
        add("べんきょう", "勉強");
        add("しゅくだい", "宿題");
        add("しけん", "試験");
        add("もんだい", "問題");
        add("こたえ", "答え");
        add("しつもん", "質問");
        add("いみ", "意味");
        add("れんしゅう", "練習");
        add("かいもの", "買い物");
        add("りょこう", "旅行");
        add("てんき", "天気");
        add("あめ", "雨", "飴");
        add("ゆき", "雪");
        add("かぜ", "風", "風邪");
        add("くも", "雲", "蜘蛛");
        add("たいよう", "太陽");
        add("ほし", "星");
        add("はな", "花", "鼻");
        add("き", "木", "気");
        add("いぬ", "犬");
        add("ねこ", "猫");
        add("とり", "鳥", "鶏");
        add("さかな", "魚");
        add("うま", "馬");

        // food and drink
        add("たべもの", "食べ物");
        add("のみもの", "飲み物");
        add("みず", "水");
        add("おちゃ", "お茶");
        add("ちゃ", "茶");
        add("こーひー", "珈琲");
        add("ごはん", "ご飯");
        add("ぱん", "麺麭");
        add("にく", "肉");
        add("やさい", "野菜");
        add("くだもの", "果物");
        add("りんご", "林檎");
        add("みかん", "蜜柑");
        add("たまご", "卵");
        add("ぎゅうにゅう", "牛乳");
        add("さけ", "酒", "鮭");
        add("びーる", "麦酒");
        add("あさごはん", "朝ご飯");
        add("ひるごはん", "昼ご飯");
        add("ばんごはん", "晩ご飯");

        // body
        add("あたま", "頭");
        add("かお", "顔");
        add("め", "目");
        add("みみ", "耳");
        add("くち", "口");
        add("て", "手");
        add("あし", "足", "脚");
        add("からだ", "体");
        add("こころ", "心");

        // numbers
        add("いち", "一", "位置");
        add("に", "二");
        add("さん", "三", "山");
        add("よん", "四");
        add("し", "四", "市", "死");
        add("ご", "五", "語");
        add("ろく", "六");
        add("なな", "七");
        add("しち", "七");
        add("はち", "八");
        add("きゅう", "九", "旧");
        add("く", "九", "区");
        add("じゅう", "十", "住");
        add("ひゃく", "百");
        add("せん", "千", "線");
        add("まん", "万");
        add("ひとつ", "一つ");
        add("ふたつ", "二つ");
        add("みっつ", "三つ");
        add("よっつ", "四つ");
        add("いつつ", "五つ");

        // verbs (dictionary form and frequent forms)
        add("くる", "来る");
        add("かえる", "帰る", "変える", "換える");
        add("みる", "見る");
        add("きく", "聞く", "効く", "菊");
        add("はなす", "話す", "放す");
        add("よむ", "読む");
        add("かく", "書く", "描く", "欠く");
        add("のむ", "飲む");
        add("かう", "買う", "飼う");
        add("うる", "売る");
        add("つくる", "作る", "造る");
        add("あう", "会う", "合う");
        add("しる", "知る");
        add("おもう", "思う");
        add("わかる", "分かる");
        add("わすれる", "忘れる");
        add("おぼえる", "覚える");
        add("おしえる", "教える");
        add("ならう", "習う");
        add("はたらく", "働く");
        add("あそぶ", "遊ぶ");
        add("およぐ", "泳ぐ");
        add("はしる", "走る");
        add("あるく", "歩く");
        add("とまる", "止まる", "泊まる");
        add("おきる", "起きる");
        add("ねる", "寝る", "練る");
        add("すわる", "座る");
        add("たつ", "立つ", "建つ");
        add("でる", "出る");
        add("はいる", "入る");
        add("あける", "開ける");
        add("しめる", "閉める", "締める");
        add("つける", "付ける", "点ける");
        add("けす", "消す");
        add("もつ", "持つ");
        add("おく", "置く", "奥");
        add("とる", "取る", "撮る");
        add("わたす", "渡す");
        add("もらう", "貰う");
        add("あげる", "上げる");
        add("くれる", "呉れる");
        add("つかう", "使う");
        add("さがす", "探す");
        add("みつける", "見つける");
        add("はじめる", "始める");
        add("おわる", "終わる");
        add("つづける", "続ける");
        add("やめる", "止める", "辞める");
        add("いそぐ", "急ぐ");
        add("まつ", "待つ", "松");
        add("たのむ", "頼む");
        add("こまる", "困る");
        add("つかれる", "疲れる");
        add("わらう", "笑う");
        add("なく", "泣く", "鳴く", "無く");
        add("うたう", "歌う");
        add("おどる", "踊る");
        add("りょうり", "料理");
        add("そうじ", "掃除");
        add("せんたく", "洗濯");
        add("うんてん", "運転");
        add("でんわする", "電話する");

        // adjectives
        add("ちいさい", "小さい");
        add("あたらしい", "新しい");
        add("ふるい", "古い");
        add("たかい", "高い");
        add("やすい", "安い", "易い");
        add("むずかしい", "難しい");
        add("やさしい", "易しい", "優しい");
        add("おいしい", "美味しい");
        add("たのしい", "楽しい");
        add("うれしい", "嬉しい");
        add("かなしい", "悲しい");
        add("さむい", "寒い");
        add("あつい", "暑い", "熱い", "厚い");
        add("つめたい", "冷たい");
        add("あたたかい", "暖かい", "温かい");
        add("すずしい", "涼しい");
        add("あかるい", "明るい");
        add("くらい", "暗い");
        add("ちかい", "近い");
        add("とおい", "遠い");
        add("おもい", "重い", "思い");
        add("かるい", "軽い");
        add("ながい", "長い");
        add("みじかい", "短い");
        add("ひろい", "広い");
        add("せまい", "狭い");
        add("つよい", "強い");
        add("よわい", "弱い");
        add("あぶない", "危ない");
        add("いそがしい", "忙しい");
        add("ひま", "暇");
        add("げんき", "元気");
        add("ゆうめい", "有名");
        add("べんり", "便利");
        add("ふべん", "不便");
        add("たいせつ", "大切");
        add("だいじょうぶ", "大丈夫");
        add("すき", "好き");
        add("きらい", "嫌い");
        add("じょうず", "上手");
        add("へた", "下手");
        add("きれい", "綺麗");
        add("しずか", "静か");
        add("にぎやか", "賑やか");
        add("あんぜん", "安全");
        add("かんたん", "簡単");
        add("ふくざつ", "複雑");

        // greetings and common expressions
        add("こんにちは", "今日は");
        add("こんばんは", "今晩は");
        add("おはよう", "お早う");
        add("さようなら", "左様なら");
        add("すみません", "済みません");
        add("ごめんなさい", "御免なさい");
        add("おねがい", "お願い");
        add("おつかれさま", "お疲れ様");
        add("いただきます", "頂きます");
        add("ごちそうさま", "ご馳走様");
        add("いってきます", "行ってきます");
        add("ただいま", "只今");
        add("おかえり", "お帰り");
        add("がんばる", "頑張る");
        add("だいすき", "大好き");
        add("ほんとう", "本当");
        add("たぶん", "多分");
        add("きっと", "屹度");
        add("ぜんぶ", "全部");
        add("みんな", "皆");
        add("ここ", "此処");
        add("そこ", "其処");
        add("あそこ", "彼処");
        add("どこ", "何処");
        add("これ", "此れ");
        add("それ", "其れ");
        add("あれ", "彼れ");
        add("どれ", "何れ");
        add("だれ", "誰");
        add("なに", "何");
        add("なん", "何");
        add("いつ", "何時");
        add("どう", "如何");
        add("なぜ", "何故");
        add("いくら", "幾ら");
        add("いくつ", "幾つ");
    }

    private static void add(String reading, String... candidates) {
        ENTRIES.put(reading, candidates);
    }

    private JapaneseDictionary() {
    }

    static int entryCount() {
        return ENTRIES.size();
    }

    /**
     * Candidates for a hiragana composition: dictionary forms first, then
     * the hiragana itself and its katakana form, always present as fallback.
     * If the whole composition is unknown, the longest known prefix is
     * converted and the remainder kept in hiragana (e.g. わたしは -> 私は).
     */
    static List<String> candidates(String hiragana) {
        List<String> out = new ArrayList<>();
        String[] exact = ENTRIES.get(hiragana);
        if (exact != null) {
            for (String candidate : exact) {
                addUnique(out, candidate);
            }
        } else {
            for (int len = hiragana.length() - 1; len >= 2; len--) {
                String[] prefix = ENTRIES.get(hiragana.substring(0, len));
                if (prefix != null) {
                    String rest = hiragana.substring(len);
                    for (String candidate : prefix) {
                        addUnique(out, candidate + rest);
                    }
                    break;
                }
            }
        }
        addUnique(out, hiragana);
        addUnique(out, toKatakana(hiragana));
        return out;
    }

    private static void addUnique(List<String> list, String value) {
        if (!list.contains(value)) {
            list.add(value);
        }
    }

    static String toKatakana(String hiragana) {
        StringBuilder out = new StringBuilder(hiragana.length());
        for (int i = 0; i < hiragana.length(); i++) {
            char c = hiragana.charAt(i);
            if (c >= 'ぁ' && c <= 'ゖ') {
                out.append((char) (c + 0x60));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
