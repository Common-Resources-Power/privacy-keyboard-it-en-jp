package app.privacy.keyboard;

import java.util.HashSet;
import java.util.Set;

/**
 * Local/offline grammatical context (Italian and English) used
 * with the name dictionary and capitalization heuristic:
 * titles, prepositions, articles, pronouns and common verbs
 * that signal a person name nearby.
 */
public final class GrammarContext {
    private static final Set<String> TITLES = set(
            "signor", "signora", "signorina", "dottor", "dottore",
            "dottoressa", "professor", "professore", "professoressa",
            "ingegner", "avvocato", "mr", "mrs", "miss", "ms", "dr",
            "prof", "sir", "madam", "don", "suor", "padre", "frate");
    private static final Set<String> PREPOSITIONS = set(
            "a", "di", "con", "per", "da", "su", "tra", "fra",
            "to", "with", "for", "from", "by", "about", "dear",
            "caro", "cara", "ciao", "hello", "hi", "hey");
    private static final Set<String> VERBS_BEFORE_NAME = set(
            "chiama", "chiamare", "incontra", "incontrare", "saluta",
            "vede", "conosce", "scrive", "telefona", "cerca",
            "meets", "meet", "called", "call", "calls", "saw", "see",
            "knows", "know", "wrote", "write", "ask", "asked",
            "tell", "told", "thank", "thanks");
    private static final Set<String> VERBS_AFTER_NAME = set(
            "va", "incontra", "dice", "arriva", "ride", "parla",
            "scrive", "chiama", "saluta", "corre", "mangia",
            "goes", "meets", "says", "arrives", "laughs", "speaks",
            "writes", "calls", "runs", "eats", "is", "was", "has",
            "splende", "canta", "dorme", "shines", "sings",
            "sleeps");
    private static final Set<String> ARTICLES = set(
            "il", "lo", "la", "i", "gli", "le", "un", "una", "uno",
            "the", "a", "an", "questo", "questa", "quello", "quella");
    private static final Set<String> PRONOUNS = set(
            "lei", "lui", "io", "tu", "noi", "voi", "loro", "egli",
            "ella", "she", "he", "they", "we", "you", "i", "it");

    /** Common nouns (IT/EN) that must not be masked merely for
     *  being capitalized at sentence start before a verb. */
    private static final Set<String> COMMON_NOUNS = set(
            "cane", "gatto", "casa", "sole", "luna", "uccello",
            "albero", "fiore", "mare", "montagna", "fiume", "lago",
            "cielo", "terra", "acqua", "fuoco", "vento", "pioggia",
            "neve", "giorno", "notte", "mattina", "sera", "tempo",
            "anno", "mese", "settimana", "ora", "minuto", "uomo",
            "donna", "bambino", "bambina", "ragazzo", "ragazza",
            "amico", "amica", "famiglia", "madre", "padre", "figlio",
            "figlia", "fratello", "sorella", "libro", "scuola",
            "lavoro", "citta", "strada", "macchina", "treno",
            "aereo", "nave", "cibo", "pane", "vino", "caffe",
            "musica", "film", "storia", "parola", "nome", "cosa",
            "parte", "modo", "vita", "mondo", "paese", "popolo",
            "dog", "cat", "house", "sun", "moon", "bird", "tree",
            "flower", "sea", "mountain", "river", "lake", "sky",
            "earth", "water", "fire", "wind", "rain", "snow",
            "day", "night", "morning", "evening", "time", "year",
            "month", "week", "hour", "minute", "man", "woman",
            "child", "boy", "girl", "friend", "family", "mother",
            "father", "son", "daughter", "brother", "sister",
            "book", "school", "work", "city", "street", "car",
            "train", "plane", "ship", "food", "bread", "wine",
            "coffee", "music", "movie", "story", "word", "name",
            "thing", "part", "way", "life", "world", "country",
            "people", "table", "chair", "door", "window", "room",
            "tavolo", "sedia", "porta", "finestra", "stanza",
            "giardino", "parco", "ponte", "chiesa", "negozio",
            "garden", "park", "bridge", "church", "shop", "store");

    private GrammarContext() { }

    private static Set<String> set(String... words) {
        Set<String> s = new HashSet<>();
        for (String w : words) s.add(NameDictionary.normalize(w));
        return s;
    }

    private static boolean in(Set<String> s, String word) {
        return word != null
                && s.contains(NameDictionary.normalize(word));
    }

    public static boolean isTitle(String w) { return in(TITLES, w); }
    public static boolean isPreposition(String w) {
        return in(PREPOSITIONS, w);
    }
    public static boolean isVerbBeforeName(String w) {
        return in(VERBS_BEFORE_NAME, w);
    }
    public static boolean isVerbAfterName(String w) {
        return in(VERBS_AFTER_NAME, w);
    }
    public static boolean isArticle(String w) { return in(ARTICLES, w); }
    public static boolean isCommonNoun(String w) {
        return in(COMMON_NOUNS, w);
    }
    public static boolean isPronoun(String w) {
        return in(PRONOUNS, w);
    }

    /**
     * Sufficient grammatical context for a candidate name:
     * previous title/preposition/verb, or article + capitalized,
     * or capitalized at sentence start followed by a verb.
     */
    public static boolean hasNameContext(String prev, String word,
            String next, boolean capitalized,
            boolean sentenceInitial) {
        if (isTitle(prev)) return true;
        if (isPreposition(prev) || isVerbBeforeName(prev)) {
            return true;
        }
        if (isArticle(prev) && capitalized) return true;
        return sentenceInitial && capitalized
                && isVerbAfterName(next);
    }
}
