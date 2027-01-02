import app.privacy.keyboard.NameMasker;
import java.nio.file.*;
public class GoldenCorpusTest {
    public static void main(String[] args) throws Exception {
        int total=0, passed=0;
        for (String line : Files.readAllLines(Path.of(args[0]))) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] p = line.split("\t", -1);
            total++;
            String got = NameMasker.mask(p[1]).text;
            if (got.equals(p[2])) passed++;
            else System.out.println("FAIL ["+p[0]+"] "+p[1]+" => "+got+" expected "+p[2]);
        }
        System.out.println("golden corpus: "+passed+"/"+total+" passed");
        if (passed != total) System.exit(1);
    }
}
