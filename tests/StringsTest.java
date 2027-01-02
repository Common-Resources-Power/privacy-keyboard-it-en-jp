import java.lang.reflect.*;
public class StringsTest {
  public static void main(String[] a) throws Exception {
    Class<?> c = Class.forName("app.privacy.keyboard.Strings");
    Method keys = c.getDeclaredMethod("keys"); keys.setAccessible(true);
    Method complete = c.getDeclaredMethod("isComplete"); complete.setAccessible(true);
    java.util.Set<?> ks = (java.util.Set<?>) keys.invoke(null);
    if (!Boolean.TRUE.equals(complete.invoke(null))) throw new AssertionError("incomplete");
    System.out.println("strings completeness OK: " + ks.size() + " keys x IT/EN/JP/ID non-empty");
  }
}
