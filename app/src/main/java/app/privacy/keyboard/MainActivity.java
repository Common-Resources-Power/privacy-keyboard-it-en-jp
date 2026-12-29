package app.privacy.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Setup and local test screen.
 *
 * This activity stores nothing. The two test fields exist only so the user
 * can try the keyboard, including in a password field, without leaving the app.
 */
public final class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Privacy Keyboard");
        title.setTextSize(26);
        root.addView(title, matchWrap());

        TextView body = new TextView(this);
        body.setTextSize(16);
        body.setText(
                "Tastiera privacy-first: nessun permesso, nessuna rete, nessun account, "
                        + "nessuna analitica, nessun suggerimento e nessun apprendimento. "
                        + "Il testo digitato non viene salvato.\n\n"
                        + "Lingue: italiano, inglese e giapponese. Il giapponese offre "
                        + "romaji con conversione locale in hiragana (senza conversione "
                        + "in kanji) e una pagina kana diretta; con Maiusc la pagina kana "
                        + "scrive in katakana.\n\n"
                        + "Privacy-first keyboard: no permissions, no network, no account, "
                        + "no analytics, no suggestions and no learning. Typed text is "
                        + "never stored.\n\n"
                        + "1. Abilita la tastiera nelle impostazioni / Enable the keyboard.\n"
                        + "2. Selezionala come tastiera corrente / Select it as current keyboard.\n"
                        + "3. Provala nei campi qui sotto / Try it below.");
        root.addView(body, matchWrap());

        Button enable = new Button(this);
        enable.setText("1 · Abilita / Enable");
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enable, matchWrap());

        Button choose = new Button(this);
        choose.setText("2 · Seleziona / Select keyboard");
        choose.setOnClickListener(v -> {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showInputMethodPicker();
            }
        });
        root.addView(choose, matchWrap());

        EditText test = new EditText(this);
        test.setHint("Campo di prova / Test field");
        test.setSingleLine(false);
        root.addView(test, matchWrap());

        EditText password = new EditText(this);
        password.setHint("Campo password di prova / Password test field");
        password.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(password, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private LinearLayout.LayoutParams matchWrap() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        return lp;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
