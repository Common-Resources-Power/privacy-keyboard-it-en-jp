package app.privacy.keyboard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Automatic proper-name masking before ONLINE translation only.
 * Heuristic, local, no manual selection: capitalized words that are
 * not sentence-initial (or repeat a name detected elsewhere), with
 * common false positives excluded. Stable placeholders [[NOME_n]].
 */
public final class NameMasker {
    public static final class Masked {
        public final String text;
        public final Map<String, String> placeholderToName;
        Masked(String text, Map<String, String> map) {
            this.text = text;
            this.placeholderToName = map;
        }
    }

    public static final class Restored {
        public final String text;
        public final boolean reliable;
        public final List<String> missingNames;
        Restored(String text, boolean reliable, List<String> missing) {
            this.text = text;
            this.reliable = reliable;
            this.missingNames = missing;
        }
    }

    private static final Set<String> FALSE_POSITIVES = new HashSet<>();

    private static final java.util.Set<String> SENTENCE_STARTERS =
            new HashSet<>(java.util.Arrays.asList(
                    "Poi", "Oggi", "Domani", "Ieri", "This", "That",
                    "The", "Il", "La", "Le", "Gli", "Un", "Una",
                    "Che", "Come", "Quando", "Dove", "What", "When",
                    "Where", "How", "Why", "There", "Here"));
    static {
        String[] words = {
            "I", "Io", "Lunedì", "Martedì", "Mercoledì", "Giovedì",
            "Venerdì", "Sabato", "Domenica", "Monday", "Tuesday",
            "Wednesday", "Thursday", "Friday", "Saturday", "Sunday",
            "Gennaio", "Febbraio", "Marzo", "Aprile", "Maggio",
            "Giugno", "Luglio", "Agosto", "Settembre", "Ottobre",
            "Novembre", "Dicembre", "January", "February", "March",
            "April", "June", "July", "August", "September", "October",
            "November", "December", "Natale", "Pasqua", "Christmas",
            "Easter", "Internet", "Online", "Offline"
        };
        for (String w : words) FALSE_POSITIVES.add(w);
    }

    // Common first names, so a name at sentence start (capitalized
    // like any word) is still detected automatically.
    private static final Set<String> FIRST_NAMES = new HashSet<>();
    static {
        String[] names = {
            "Mario", "Luigi", "Lucia", "Giulia", "Marco", "Luca",
            "Matteo", "Francesco", "Alessandro", "Lorenzo", "Andrea",
            "Davide", "Simone", "Federico", "Edoardo", "Riccardo",
            "Giovanni", "Antonio", "Giuseppe", "Roberto", "Stefano",
            "Paolo", "Fabio", "Massimo", "Claudio", "Enrico",
            "Alberto", "Carlo", "Luigi", "Pietro", "Angelo",
            "Sofia", "Aurora", "Ginevra", "Alice", "Emma", "Giorgia",
            "Greta", "Beatrice", "Anna", "Maria", "Chiara", "Sara",
            "Francesca", "Martina", "Valentina", "Federica",
            "Alessia", "Elisa", "Silvia", "Laura", "Elena",
            "Cristina", "Paola", "Monica", "Barbara", "Daniela",
            "John", "James", "Robert", "Michael", "William", "David",
            "Richard", "Joseph", "Thomas", "Charles", "Mary",
            "Patricia", "Jennifer", "Linda", "Elizabeth", "Susan",
            "Jessica", "Sarah", "Karen", "Nancy", "Lisa", "Betty",
            "Margaret", "Sandra", "Ashley", "Kimberly", "Emily"
        };
        for (String n : names) FIRST_NAMES.add(n);
    }

    private static final Pattern WORD = Pattern.compile(
            "[\\p{Lu}][\\p{Ll}'’\\-]+(?:\\s+[\\p{Lu}][\\p{Ll}'’\\-]+)*");

    private NameMasker() { }

    private static boolean sentenceInitial(String text, int start) {
        int i = start - 1;
        while (i >= 0 && Character.isWhitespace(text.charAt(i))) i--;
        return i < 0 || ".!?…\n:;".indexOf(text.charAt(i)) >= 0;
    }

    private static final Pattern TOKEN = Pattern.compile(
            "[\\p{L}]+(?:['’\\-][\\p{L}]+)*");

    private static boolean capitalized(String word) {
        return !word.isEmpty()
                && Character.isUpperCase(word.charAt(0))
                && !word.equals(word.toUpperCase(
                        java.util.Locale.ROOT));
    }

    public static Masked mask(String text) {
        // Collect tokens with positions.
        java.util.List<String> words = new ArrayList<>();
        java.util.List<int[]> spans = new ArrayList<>();
        Matcher tm = TOKEN.matcher(text);
        while (tm.find()) {
            words.add(tm.group());
            spans.add(new int[]{tm.start(), tm.end()});
        }
        // Names known from dictionary or mid-sentence capitalization.
        Set<String> knownNormalized = new HashSet<>();
        for (int i = 0; i < words.size(); i++) {
            String w = words.get(i);
            if (FALSE_POSITIVES.contains(w)
                    || GrammarContext.isPronoun(w)
                    || GrammarContext.isTitle(w)
                    || SENTENCE_STARTERS.contains(w)
                    || (GrammarContext.isCommonNoun(w)
                        && !NameDictionary.isKnownName(w)
                        && !(i > 0 && capitalized(w)
                            && (GrammarContext.isTitle(
                                    words.get(i - 1))
                                || GrammarContext.isPreposition(
                                        words.get(i - 1))
                                || GrammarContext.isVerbBeforeName(
                                        words.get(i - 1)))))) {
                continue;
            }
            String prev = i > 0 ? words.get(i - 1) : null;
            String next = i + 1 < words.size()
                    ? words.get(i + 1) : null;
            boolean context = GrammarContext.hasNameContext(
                    prev, w, next, capitalized(w),
                    sentenceInitial(text, spans.get(i)[0]));
            if (!context && prev != null
                    && (prev.equalsIgnoreCase("and")
                        || prev.equalsIgnoreCase("e"))
                    && i >= 2 && knownNormalized.contains(
                            NameDictionary.normalize(
                                    words.get(i - 2)))) {
                context = true;
            }
            if (context && (NameDictionary.isKnownName(w)
                    || GrammarContext.isTitle(prev)
                    || (capitalized(w)
                        && (GrammarContext.isPreposition(prev)
                            || GrammarContext.isVerbBeforeName(prev)))
                    || (capitalized(w)
                        && sentenceInitial(text,
                                spans.get(i)[0])))) {
                knownNormalized.add(NameDictionary.normalize(w));
                continue;
            }
            if (NameDictionary.isKnownName(w)
                    && (!NameDictionary.isAmbiguous(w)
                        || capitalized(w))) {
                knownNormalized.add(NameDictionary.normalize(w));
            } else if (capitalized(w)
                    && !sentenceInitial(text, spans.get(i)[0])) {
                knownNormalized.add(NameDictionary.normalize(w));
            }
        }
        Map<String, String> map = new LinkedHashMap<>();
        Map<String, String> nameToPlaceholder = new LinkedHashMap<>();
        StringBuilder out = new StringBuilder();
        int last = 0;
        int i = 0;
        while (i < words.size()) {
            String w = words.get(i);
            int start = spans.get(i)[0];
            int end = spans.get(i)[1];
            String prevWord = i > 0 ? words.get(i - 1) : null;
            String nextWord = i + 1 < words.size()
                    ? words.get(i + 1) : null;
            boolean context = GrammarContext.hasNameContext(
                    prevWord, w, nextWord, capitalized(w),
                    sentenceInitial(text, start));
            if (!context && prevWord != null
                    && (prevWord.equalsIgnoreCase("and")
                        || prevWord.equalsIgnoreCase("e"))) {
                context = true;
            }
            boolean dictName = knownNormalized.contains(
                    NameDictionary.normalize(w))
                    && !FALSE_POSITIVES.contains(w)
                    && !GrammarContext.isPronoun(w)
                    && !GrammarContext.isTitle(w)
                    && !SENTENCE_STARTERS.contains(w)
                    && (!NameDictionary.isAmbiguous(w)
                        || capitalized(w) || context);
            boolean heuristic = capitalized(w)
                    && !FALSE_POSITIVES.contains(w)
                    && !GrammarContext.isTitle(w)
                    && !SENTENCE_STARTERS.contains(w)
                    && !GrammarContext.isPronoun(w)
                    && !(GrammarContext.isCommonNoun(w)
                        && !NameDictionary.isKnownName(w)
                        && !(GrammarContext.isTitle(prevWord)
                            || GrammarContext.isPreposition(prevWord)
                            || GrammarContext.isVerbBeforeName(
                                    prevWord)))
                    && !sentenceInitial(text, start);
            if (!dictName && !heuristic) { i++; continue; }
            // Group following capitalized name tokens (Mario Rossi)
            // separated by a single space.
            StringBuilder name = new StringBuilder(w);
            int j = i;
            while (j + 1 < words.size()
                    && spans.get(j + 1)[0] == spans.get(j)[1] + 1
                    && text.charAt(spans.get(j)[1]) == ' '
                    && capitalized(words.get(j + 1))
                    && !FALSE_POSITIVES.contains(words.get(j + 1))
                    && (heuristic
                        || NameDictionary.isKnownName(
                                words.get(j + 1))
                        || knownNormalized.contains(
                                NameDictionary.normalize(
                                        words.get(j + 1))))) {
                j++;
                name.append(' ').append(words.get(j));
                end = spans.get(j)[1];
            }
            String candidate = name.toString();
            String placeholder = nameToPlaceholder.get(candidate);
            if (placeholder == null) {
                placeholder = "[[NOME_" + (map.size() + 1) + "]]";
                nameToPlaceholder.put(candidate, placeholder);
                map.put(placeholder, candidate);
            }
            out.append(text, last, start).append(placeholder);
            last = end;
            i = j + 1;
        }
        out.append(text, last, text.length());
        return new Masked(out.toString(), map);
    }

    /** Restore names even if placeholders were moved or altered
     *  ([[ NOME 1 ]], [NOME_1], NOME_1, [[NAME_1]]...). */
    public static Restored restore(String translated,
                                   Map<String, String> map) {
        String result = translated;
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            String digits = e.getKey().replaceAll("\\D+", "");
            Pattern variant = Pattern.compile(
                    "\\[\\[\\s*(?:NOME|NAME)\\s*[_\\- ]?\\s*"
                    + digits + "\\s*\\]\\]"
                    + "|\\[\\s*(?:NOME|NAME)\\s*[_\\- ]?\\s*"
                    + digits + "\\s*\\]"
                    + "|\\b(?:NOME|NAME)\\s*[_\\-]\\s*" + digits + "\\b",
                    Pattern.CASE_INSENSITIVE);
            Matcher vm = variant.matcher(result);
            if (vm.find()) {
                result = vm.replaceAll(
                        Matcher.quoteReplacement(e.getValue()));
            } else {
                missing.add(e.getValue());
            }
        }
        boolean reliable = missing.isEmpty();
        if (!reliable) {
            // Honest fallback: never lose text or names.
            result = result + " [" + String.join(", ", missing) + "]";
        }
        return new Restored(result, reliable, missing);
    }
}
