package app.privacy.keyboard;

import android.content.Context;
import android.os.Build;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import org.json.JSONObject;

/**
 * Translation: offline-first via Android on-device translation
 * (TranslationManager, API 31+, reflection-guarded so older devices
 * get an honest fallback). Online only through explicit per-use
 * consent in the UI; provider is MyMemory (no API key in package).
 */
final class TranslateEngine {

    static final String ONLINE_PROVIDER = "MyMemory (mymemory.translated.net)";

    interface Callback { void onResult(String translated, String error); }

    /** Consent gate: online is never the default and each use needs
     *  a fresh explicit confirmation. */
    static final class ConsentGate {
        private boolean confirmed;
        void requestOnline() { confirmed = false; }
        void confirm() { confirmed = true; }
        boolean consume() { boolean c = confirmed; confirmed = false; return c; }
    }

    static boolean offlineAvailable() {
        return Build.VERSION.SDK_INT >= 31;
    }

    static void translateOffline(Context context, String text,
                                 String sourceLang, String targetLang,
                                 Executor executor, Callback callback) {
        if (!offlineAvailable()) {
            callback.onResult(null, "offline_unavailable");
            return;
        }
        try {
            Object manager = context.getSystemService("translation");
            if (manager == null) {
                callback.onResult(null, "offline_unavailable");
                return;
            }
            Class<?> specClass = Class.forName(
                    "android.view.translation.TranslationSpec");
            Object source = specClass.getConstructor(Locale.class, int.class)
                    .newInstance(Locale.forLanguageTag(sourceLang), 1);
            Object target = specClass.getConstructor(Locale.class, int.class)
                    .newInstance(Locale.forLanguageTag(targetLang), 1);
            Method create = manager.getClass().getMethod(
                    "createOnDeviceTranslator", specClass, specClass,
                    Executor.class, Consumer.class);
            create.invoke(manager, source, target, executor,
                    (Consumer<Object>) translator -> {
                        if (translator == null) {
                            callback.onResult(null, "offline_unavailable");
                            return;
                        }
                        translateWith(translator, text, executor, callback);
                    });
        } catch (Exception e) {
            callback.onResult(null, "offline_unavailable");
        }
    }

    private static void translateWith(Object translator, String text,
                                      Executor executor, Callback callback) {
        try {
            Class<?> requestClass = Class.forName(
                    "android.view.translation.TranslationRequest");
            Class<?> builderClass = Class.forName(
                    "android.view.translation.TranslationRequest$Builder");
            Object builder = builderClass.getConstructor().newInstance();
            Class<?> valueClass = Class.forName(
                    "android.view.translation.TranslationRequestValue");
            Object value = valueClass.getMethod("forText", CharSequence.class)
                    .invoke(null, text);
            builderClass.getMethod("addValue", String.class, valueClass)
                    .invoke(builder, "text", value);
            Object request = builderClass.getMethod("build").invoke(builder);
            Method translate = translator.getClass().getMethod(
                    "translate", requestClass, Executor.class, Consumer.class);
            translate.invoke(translator, request, executor,
                    (Consumer<Object>) response -> {
                        try {
                            Object values = response.getClass()
                                    .getMethod("getTranslationResponseValues")
                                    .invoke(response);
                            java.util.Map<?, ?> map = (java.util.Map<?, ?>) values;
                            Object first = map.values().iterator().next();
                            Object translated = first.getClass()
                                    .getMethod("getText").invoke(first);
                            if (translated == null
                                    || translated.toString().isEmpty()) {
                                callback.onResult(null, "offline_unavailable");
                            } else {
                                callback.onResult(translated.toString(), null);
                            }
                        } catch (Exception e) {
                            callback.onResult(null, "offline_unavailable");
                        }
                    });
        } catch (Exception e) {
            callback.onResult(null, "offline_unavailable");
        }
    }

    /** Online via MyMemory, no API key. Caller must have explicit
     *  per-use consent; this method itself never decides. */
    static void translateOnline(String text, String sourceLang,
                                String targetLang, Callback callback) {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String q = URLEncoder.encode(text, "UTF-8");
                String pair = URLEncoder.encode(
                        sourceLang + "|" + targetLang, "UTF-8");
                URL url = new URL("https://api.mymemory.translated.net"
                        + "/get?q=" + q + "&langpair=" + pair);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(),
                                StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        body.append(line);
                    }
                }
                JSONObject json = new JSONObject(body.toString());
                String translated = json.getJSONObject("responseData")
                        .getString("translatedText");
                if (translated == null || translated.isEmpty()) {
                    callback.onResult(null, "online_unavailable");
                } else {
                    callback.onResult(translated, null);
                }
            } catch (Exception e) {
                callback.onResult(null, "online_unavailable");
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }
}
