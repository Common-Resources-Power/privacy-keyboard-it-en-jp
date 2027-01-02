import app.privacy.keyboard.NameMasker;
public class Main {
    static void eq(Object a, Object b) {
        if (!a.equals(b)) throw new AssertionError(a + " != " + b);
    }
    public static void main(String[] args) {
        // multiple + repeated names, stable placeholders
        NameMasker.Masked m = NameMasker.mask(
            "Mario Rossi incontra Lucia Bianchi e Mario Rossi ride.");
        eq(m.text, "[[NOME_1]] incontra [[NOME_2]] e [[NOME_1]] ride.");
        // sentence-start name repeated later mid-sentence
        m = NameMasker.mask("Mario va a Roma. Poi saluta Mario.");
        // Roma mid-sentence masked; Mario known from second use
        eq(m.text, "[[NOME_1]] va a [[NOME_2]]. Poi saluta [[NOME_1]].");
        // false positives: sentence start common word, weekday, I
        m = NameMasker.mask("Oggi è Lunedì e I go home. Domani piove.");
        eq(m.text, "Oggi è Lunedì e I go home. Domani piove.");
        // restore moved placeholders
        m = NameMasker.mask("Mario incontra Lucia.");
        NameMasker.Restored r = NameMasker.restore(
            "[[NOME_2]] meets [[NOME_1]].", m.placeholderToName);
        eq(r.text, "Lucia meets Mario."); eq(String.valueOf(r.reliable), "true");
        // altered placeholders
        r = NameMasker.restore("[ NAME-1 ] meets NOME_2.",
                m.placeholderToName);
        eq(r.text, "Mario meets Lucia."); eq(String.valueOf(r.reliable), "true");
        // missing placeholder: honest fallback, names not lost
        r = NameMasker.restore("He meets someone.", m.placeholderToName);
        eq(String.valueOf(r.reliable), "false");
        if (!r.text.contains("Mario") || !r.text.contains("Lucia"))
            throw new AssertionError(r.text);
        m = NameMasker.mask("José incontra Zoë e hiroshi e Fatima.");
        eq(m.text, "[[NOME_1]] incontra [[NOME_2]] e [[NOME_3]] e [[NOME_4]].");
        m = NameMasker.mask("kwame e chidi parlano con sipho.");
        eq(m.text, "[[NOME_1]] e [[NOME_2]] parlano con [[NOME_3]].");
        m = NameMasker.mask("la grace e la hope restano, Grace arriva.");
        eq(m.text, "la grace e la hope restano, [[NOME_1]] arriva.");
        m = NameMasker.mask("Lunedì a Gennaio piove. Oggi sole.");
        eq(m.text, "Lunedì a Gennaio piove. Oggi sole.");
        System.out.println("name masker tests OK");
    }
}
