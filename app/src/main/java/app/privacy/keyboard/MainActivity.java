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
 * Language choice is read from shared preferences. The two test fields exist only so the user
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
        title.setText("CR&P Keyboard");
        title.setTextSize(26);
        root.addView(title, matchWrap());

        Strings.Lang lang = resolveLanguage();

        TextView version = new TextView(this);
        version.setText(String.format(Strings.get(lang, "current_version"),
                AppVersion.current(this)));
        version.setTextSize(18);
        root.addView(version, matchWrap());

        TextView body = new TextView(this);
        body.setTextSize(16);
        body.setText(Strings.get(lang, "main_body"));
        root.addView(body, matchWrap());

        Button enable = new Button(this);
        enable.setText(Strings.get(lang, "main_enable"));
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(enable, matchWrap());

        Button choose = new Button(this);
        choose.setText(Strings.get(lang, "main_choose"));
        choose.setOnClickListener(v -> {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showInputMethodPicker();
            }
        });
        root.addView(choose, matchWrap());

        EditText test = new EditText(this);
        test.setHint(Strings.get(lang, "main_test_hint"));
        test.setSingleLine(false);
        root.addView(test, matchWrap());

        EditText password = new EditText(this);
        password.setHint(Strings.get(lang, "main_password_hint"));
        password.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(password, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private Strings.Lang resolveLanguage() {
        String saved = getSharedPreferences(
                "keyboard_prefs", MODE_PRIVATE)
                .getString("language", null);
        long first = 0;
        long last = 0;
        try {
            android.content.pm.PackageInfo info =
                    getPackageManager().getPackageInfo(
                            getPackageName(), 0);
            first = info.firstInstallTime;
            last = info.lastUpdateTime;
        } catch (Exception ignored) {
        }
        String decided = LanguagePreference.decide(saved, first, last);
        if (saved == null) {
            getSharedPreferences("keyboard_prefs", MODE_PRIVATE)
                    .edit().putString("language", decided).apply();
        }
        if ("ITALIAN".equals(decided)) return Strings.Lang.IT;
        if (decided.startsWith("JAPANESE")) return Strings.Lang.JP;
        if ("INDONESIAN".equals(decided)) return Strings.Lang.ID;
        return Strings.Lang.EN;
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
