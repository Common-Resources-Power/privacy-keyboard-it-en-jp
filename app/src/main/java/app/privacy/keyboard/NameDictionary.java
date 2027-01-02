package app.privacy.keyboard;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Offline first-name dictionary for automatic proper-name masking.
 *
 * Provenance: curated in-project list of common given names from
 * many countries/languages, compiled from general knowledge for
 * this project. No third-party dataset was copied; individual
 * given names are facts, and this compilation is released with
 * the app source under the same terms as the rest of the code.
 * No network, no extra permissions, a few KB.
 */
public final class NameDictionary {
    private static final String[] NAMES = {
            "Mario", "Luigi", "Lucia", "Giulia", "Marco", "Luca", "Matteo", "Francesco",
            "Alessandro", "Lorenzo", "Andrea", "Davide", "Simone", "Federico", "Edoardo", "Riccardo",
            "Giovanni", "Antonio", "Giuseppe", "Roberto", "Stefano", "Paolo", "Fabio", "Massimo",
            "Claudio", "Enrico", "Alberto", "Carlo", "Pietro", "Angelo", "Sofia", "Aurora",
            "Ginevra", "Alice", "Emma", "Giorgia", "Greta", "Beatrice", "Anna", "Maria",
            "Chiara", "Sara", "Francesca", "Martina", "Valentina", "Federica", "Alessia", "Elisa",
            "Silvia", "Laura", "Elena", "Cristina", "Paola", "Monica", "Barbara", "Daniela",
            "John", "James", "Robert", "Michael", "William", "David", "Richard", "Joseph",
            "Thomas", "Charles", "Mary", "Patricia", "Jennifer", "Linda", "Elizabeth", "Susan",
            "Jessica", "Sarah", "Karen", "Nancy", "Lisa", "Betty", "Margaret", "Sandra",
            "Ashley", "Kimberly", "Emily", "Donald", "Ronald", "Kenneth", "Paul", "Mark",
            "Steven", "Andrew", "Joshua", "Kevin", "Brian", "George", "Edward", "Timothy",
            "Jason", "Jeffrey", "Ryan", "Jacob", "Gary", "Nicholas", "Eric", "Jonathan",
            "Stephen", "Larry", "Justin", "Scott", "Frank", "Brandon", "Benjamin", "Samuel",
            "Gregory", "Alexander", "Patrick", "Jack", "Dennis", "Jerry", "Tyler", "Aaron",
            "Jose", "Nathan", "Adam", "Henry", "Douglas", "Zachary", "Kyle", "Noah",
            "Ethan", "Jeremy", "Harold", "Keith", "Christian", "Roger", "Terry", "Austin",
            "Sean", "Gerald", "Carl", "Jordan", "Bryan", "Billy", "Bruce", "Gabriel",
            "Logan", "Alan", "Juan", "Wayne", "Ralph", "Roy", "Eugene", "Randy",
            "Vincent", "Russell", "Elijah", "Louis", "Bobby", "Philip", "Johnny", "Bradley",
            "Pierre", "Jean", "Jacques", "Michel", "Alain", "Philippe", "Nicolas", "Christophe",
            "Frederic", "Laurent", "Olivier", "Francois", "Stephane", "Sebastien", "Julien", "Guillaume",
            "Antoine", "Marie", "Sophie", "Isabelle", "Catherine", "Nathalie", "Francoise", "Sylvie",
            "Valerie", "Christine", "Monique", "Anne", "Julie", "Sandrine", "Veronique", "Hans",
            "Peter", "Klaus", "Dieter", "Wolfgang", "Jurgen", "Andreas", "Stefan", "Markus",
            "Oliver", "Martin", "Matthias", "Bernd", "Uwe", "Jens", "Ralf", "Sabine",
            "Petra", "Monika", "Claudia", "Birgit", "Susanne", "Nicole", "Stefanie", "Anja",
            "Katrin", "Julia", "Melanie", "Tanja", "Manuel", "Francisco", "Javier", "Miguel",
            "Carlos", "Jesus", "Alejandro", "Fernando", "Sergio", "Jorge", "Luis", "Diego",
            "Raul", "Ivan", "Ruben", "Oscar", "Pablo", "Angel", "Rafael", "Enrique",
            "Carmen", "Ana", "Isabel", "Dolores", "Pilar", "Teresa", "Rosa", "Mercedes",
            "Marta", "Beatriz", "Raquel", "Nuria", "Joao", "Paulo", "Pedro", "Rui",
            "Ricardo", "Bruno", "Tiago", "Andre", "Filipe", "Joana", "Ines", "Mariana",
            "Catarina", "Rita", "Leonor", "Matilde", "Jan", "Piet", "Johan", "Willem",
            "Cornelis", "Hendrik", "Gerrit", "Dirk", "Jacobus", "Johannes", "Johanna", "Wilhelmina",
            "Elisabeth", "Cornelia", "Adriana", "Hendrika", "Petronella", "Lars", "Erik", "Anders",
            "Mikael", "Per", "Karl", "Nils", "Olof", "Bengt", "Goran", "Eva",
            "Karin", "Kristina", "Lena", "Ingrid", "Birgitta", "Margareta", "Matti", "Juhani",
            "Antti", "Mika", "Jari", "Petri", "Timo", "Kari", "Markku", "Ilkka",
            "Hannu", "Heikki", "Helena", "Sari", "Minna", "Riitta", "Pirjo", "Leena",
            "Tuula", "Dmitri", "Sergei", "Andrei", "Alexei", "Mikhail", "Vladimir", "Nikolai",
            "Pavel", "Yuri", "Boris", "Oleg", "Igor", "Viktor", "Anatoli", "Grigori",
            "Vasili", "Evgeni", "Konstantin", "Olga", "Natalia", "Tatiana", "Irina", "Svetlana",
            "Marina", "Ekaterina", "Yulia", "Anastasia", "Daria", "Polina", "Viktoria", "Oleksandr",
            "Volodymyr", "Mykola", "Vasyl", "Serhiy", "Andriy", "Yuriy", "Petro", "Pavlo",
            "Olena", "Tetiana", "Iryna", "Svitlana", "Olha", "Hanna", "Kateryna", "Yuliia",
            "Piotr", "Krzysztof", "Andrzej", "Stanislaw", "Tomasz", "Pawel", "Michal", "Marcin",
            "Jakub", "Lukasz", "Mateusz", "Rafal", "Katarzyna", "Malgorzata", "Agnieszka", "Ewa",
            "Krystyna", "Elzbieta", "Zofia", "Jadwiga", "Josef", "Petr", "Tomas", "Jaroslav",
            "Miroslav", "Zdenek", "Frantisek", "Vaclav", "Karel", "Milan", "Jana", "Hana",
            "Lenka", "Katerina", "Lucie", "Veronika", "Istvan", "Laszlo", "Jozsef", "Janos",
            "Zoltan", "Gabor", "Ferenc", "Sandor", "Attila", "Tibor", "Erzsebet", "Ilona",
            "Katalin", "Agnes", "Judit", "Zsuzsanna", "Erika", "Ion", "Gheorghe", "Vasile",
            "Nicolae", "Constantin", "Mihai", "Alexandru", "Cristian", "Florin", "Ioana", "Andreea",
            "Mihaela", "Gabriela", "Alina", "Georgi", "Dimitar", "Nikolay", "Petar", "Hristo",
            "Vasil", "Todor", "Stoyan", "Ivanka", "Penka", "Radka", "Yordanka", "Veselina",
            "Desislava", "Marko", "Josip", "Stjepan", "Tomislav", "Zoran", "Damir", "Ante",
            "Nikola", "Ivana", "Marija", "Katarina", "Nikolina", "Dragan", "Aleksandar", "Dejan",
            "Sasa", "Nenad", "Jelena", "Milica", "Dragana", "Gordana", "Vesna", "Ljiljana",
            "Mehmet", "Mustafa", "Ahmet", "Ali", "Huseyin", "Hasan", "Ibrahim", "Ismail",
            "Osman", "Yusuf", "Murat", "Omer", "Ramazan", "Fatma", "Ayse", "Emine",
            "Hatice", "Zeynep", "Elif", "Merve", "Buse", "Esra", "Kubra", "Mohamed",
            "Ahmed", "Omar", "Hassan", "Khalid", "Abdullah", "Mahmoud", "Samir", "Tariq",
            "Karim", "Nabil", "Rami", "Fadi", "Walid", "Hisham", "Fatima", "Maryam",
            "Aisha", "Khadija", "Noor", "Layla", "Huda", "Rana", "Dina", "Salma",
            "Yasmin", "Rajesh", "Amit", "Rahul", "Sanjay", "Vijay", "Anil", "Sunil",
            "Raj", "Kumar", "Rakesh", "Suresh", "Ramesh", "Manoj", "Ashok", "Deepak",
            "Priya", "Anjali", "Sunita", "Kavita", "Pooja", "Neha", "Ritu", "Shweta",
            "Divya", "Meera", "Arjun", "Rohan", "Kabir", "Aditya", "Vikram", "Nikhil",
            "Varun", "Karan", "Sahil", "Ananya", "Diya", "Aadhya", "Myra", "Ira",
            "Advika", "Kavya", "Anika", "Navya", "Wei", "Fang", "Lei", "Na",
            "Min", "Jing", "Tao", "Chao", "Yang", "Yan", "Jie", "Xiu",
            "Ying", "Hua", "Ping", "Gang", "Qiang", "Jun", "Feng", "Bo",
            "Kai", "Hiroshi", "Takeshi", "Kazuo", "Takashi", "Kenji", "Satoshi", "Yuki",
            "Akira", "Masashi", "Koji", "Shinji", "Yoko", "Keiko", "Yumi", "Akiko",
            "Kazuko", "Michiko", "Sachiko", "Tomoko", "Minjun", "Jihoon", "Seojun", "Doyun",
            "Joonho", "Hyunwoo", "Jiwoo", "Seoyeon", "Haeun", "Yuna", "Jia", "Seoa",
            "Nguyen", "Van", "Minh", "Anh", "Duc", "Hung", "Tuan", "Linh",
            "Phuong", "Thao", "Huong", "Trang", "Mai", "Lan", "Chi", "Yen",
            "Somchai", "Somsak", "Anan", "Chai", "Prasert", "Niran", "Kanya", "Malee",
            "Suda", "Rattana", "Wilai", "Pimchanok", "Budi", "Agus", "Joko", "Slamet",
            "Bambang", "Dedi", "Eko", "Rudi", "Hadi", "Andi", "Siti", "Sri",
            "Dewi", "Rina", "Fitri", "Nur", "Ayu", "Putri", "Guadalupe", "Juana",
            "Margarita", "Francisca", "Veronica", "Alejandra", "Santiago", "Mateo", "Sebastian", "Daniel",
            "Isabella", "Camila", "Valeria", "Ximena", "Fernanda", "Lucas", "Felipe", "Gustavo",
            "Thiago", "Guilherme", "Enzo", "Arthur", "Bernardo", "Heitor", "Sophia", "Manuela",
            "Heloisa", "Kwame", "Kofi", "Ama", "Akosua", "Yaw", "Efua", "Kojo",
            "Abena", "Kwabena", "Adjoa", "Chidi", "Emeka", "Ngozi", "Adaeze", "Obinna",
            "Chiamaka", "Ifeanyi", "Nnamdi", "Folake", "Adebayo", "Olufemi", "Titilayo", "Babatunde",
            "Yetunde", "Sipho", "Thabo", "Lerato", "Naledi", "Kagiso", "Tshepo", "Bongani",
            "Zanele", "Nomvula", "Ayanda", "Jabari", "Amina", "Fatou", "Moussa", "Aminata",
            "Mamadou", "Mariama", "Cheikh", "Aissatou", "Liam", "Mia", "Evelyn", "Harper",
            "Gianna", "Abigail", "Luna", "Ella", "Avery", "Mila", "Aria", "Scarlett",
            "Grace", "Chloe", "Victoria", "Riley", "Lily", "Aubrey", "Zoey", "Penelope",
            "Hannah", "Nora", "Harry", "Leo", "Freddie", "Archie", "Theo", "Charlie",
            "Isla", "Olivia", "Ava", "Freya", "Ivy", "Evie", "Willow", "Charlotte",
            "Amelia"
    };

    /** Names that are also common words: require capitalization
     *  (sufficient context) before masking. */
    private static final String[] AMBIGUOUS = {
            "Grace", "Hope", "Faith", "Bill", "Mark", "Will",
            "Frank", "Rich", "Art", "Chase", "Grant", "Hunter",
            "April", "May", "June", "August", "Angel", "Rosa",
            "Violet", "Ivy", "Lily", "Daisy", "Hazel", "Ruby",
            "Pearl", "Opal", "Jade", "Amber", "Crystal", "Joy",
            "Patience", "Charity", "Prudence", "Honor", "Glory",
            "Victor", "Salvador", "Mercedes", "Dolores", "Pilar",
            "Reyes", "Santos", "Luna", "Sol", "Mar", "Paz",
            "Per", "Lei", "Rosa", "Blanca", "Clara", "Alba", "Aurora"
    };

    private static final Set<String> NORMALIZED = new HashSet<>();
    private static final Set<String> AMBIGUOUS_NORMALIZED =
            new HashSet<>();

    static {
        for (String n : NAMES) NORMALIZED.add(normalize(n));
        for (String n : AMBIGUOUS) {
            AMBIGUOUS_NORMALIZED.add(normalize(n));
        }
    }

    private NameDictionary() { }

    /** Lowercase and strip accents: José -> jose, Zoë -> zoe. */
    public static String normalize(String word) {
        String decomposed = Normalizer.normalize(
                word, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace("'", "").replace("’", "")
                .replace("-", "");
    }

    public static boolean isKnownName(String word) {
        return NORMALIZED.contains(normalize(word))
                || AMBIGUOUS_NORMALIZED.contains(normalize(word));
    }

    public static boolean isAmbiguous(String word) {
        return AMBIGUOUS_NORMALIZED.contains(normalize(word));
    }

    public static int size() {
        return NORMALIZED.size();
    }
}
