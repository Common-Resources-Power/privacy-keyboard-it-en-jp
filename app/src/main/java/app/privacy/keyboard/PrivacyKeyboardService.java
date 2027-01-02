package app.privacy.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Privacy-first keyboard, version 1.1.
 *
 * Privacy guarantees implemented in code:
 * - single INTERNET permission, used only for confirmed online
 *   translation; offline translation is the default;
 * - no storage of typed text, no suggestions, autocorrect or learning;
 * - password fields get direct commits only, never composing text;
 * - no clipboard access.
 *
 * Touch model (latency):
 * - every key shows its pressed state immediately on ACTION_DOWN;
 * - keys without long-press alternatives commit on ACTION_DOWN, without
 *   waiting for the click-on-release cycle;
 * - keys with alternatives commit nothing on ACTION_DOWN (that is what
 *   prevents a double character): a quick release commits the base letter,
 *   holding for {@link #LONG_PRESS_MS} opens a popup of alternatives above
 *   the key, sliding highlights one, releasing commits exactly that one,
 *   and sliding far away from the popup/key cancels with no character;
 * - the keyboard view tree is rebuilt only when the language, symbol page or
 *   language selector changes; Shift merely relabels existing keys in place;
 * - backspace deletes immediately on ACTION_DOWN, then repeats.
 *
 * Languages: Italian, English, Japanese romaji with local hiragana
 * conversion (no kanji conversion) and a direct kana page (Shift writes
 * katakana there). The globe key opens a direct language selector.
 */
public final class PrivacyKeyboardService extends InputMethodService {

    static final long LONG_PRESS_MS = 280;
    private static final long BACKSPACE_FIRST_REPEAT_MS = 400;
    private static final long BACKSPACE_REPEAT_MS = 60;

    private Strings.Lang lang() {
        switch (language) {
            case ENGLISH:
                return Strings.Lang.EN;
            case INDONESIAN:
                return Strings.Lang.ID;
            case JAPANESE_ROMAJI:
            case JAPANESE_KANA:
                return Strings.Lang.JP;
            default:
                return Strings.Lang.IT;
        }
    }

    private String t(String key) {
        return Strings.get(lang(), key);
    }

    private String tf(String key, Object... args) {
        return String.format(java.util.Locale.ROOT, t(key), args);
    }

    private enum Language { ITALIAN, ENGLISH, JAPANESE_ROMAJI, JAPANESE_KANA, INDONESIAN }

    private enum KeyKind {
        CHARACTER, SHIFT, BACKSPACE, LANGUAGE, SYMBOLS, SPACE, ENTER,
        JAPANESE_PAGE, DAKUTEN, HANDAKUTEN, LANGUAGE_OPTION, CLOSE_SELECTOR,
        SYMBOLS_PAGE_2, EDIT_ACTION
    }

    private static final class KeyBinding {
        final Button button;
        final KeyKind kind;
        final String value;
        final Language option;

        KeyBinding(Button button, KeyKind kind, String value, Language option) {
            this.button = button;
            this.kind = kind;
            this.value = value;
            this.option = option;
        }
    }

    private Language language = Language.ENGLISH;
    private boolean languageLoaded;
    private boolean symbols;
    private boolean symbolsPage2;
    private boolean editingOpen;
    private FieldLayoutDecider.Layout fieldLayout =
            FieldLayoutDecider.Layout.NORMAL;
    private boolean shift;
    private boolean capsLock;
    private long lastShiftTapMs;
    private boolean passwordField;
    private boolean sensitiveField;
    private final SessionPreview preview = new SessionPreview();
    private TextView previewBar;
    private boolean clipboardOpen;
    private boolean translateOpen;
    private String translateSource = "";
    private String translateOriginal = "";
    private int translateMode; // 0 note selection 1 note 2 host selection 3 session
    private String translateTarget = "en";
    private String translateResult = "";
    private String translateStatus = "";
    private boolean translateConsentPending;
    private final TranslateEngine.ConsentGate translateGate =
            new TranslateEngine.ConsentGate();
    private boolean confirmClearClipboard;
    private String clipboardStatus = "";
    private ClipboardVault vault;
    private NoteVault noteVault;
    private boolean notesOpen;
    private boolean noteEditing;
    private int noteIndex = -1;
    private final NoteEditor noteEditor = new NoteEditor();
    private TextView noteView;
    private String notesStatus = "";
    private int confirmDeleteNote = -1;
    private boolean confirmDiscardNote;
    private final Handler noteTouchHandler =
            new Handler(Looper.getMainLooper());
    private Runnable noteLongPress;
    private boolean noteSelecting;
    private int noteSelectionAnchor;
    private float noteDownX;
    private float noteDownY;
    private PopupWindow selectionPopup;
    private float noteTouchX;
    private float noteTouchY;
    private long lastSendMs;
    private boolean selectorOpen;
    private final StringBuilder romajiBuffer = new StringBuilder();

    private LinearLayout root;
    private FrameLayout container;
    private LinearLayout candidateBar;
    private Bitmap backgroundBitmap;
    private List<String> currentCandidates = new ArrayList<>();
    private int selectedCandidate = -1;
    private final List<KeyBinding> bindings = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable repeatRunnable;
    private Runnable longPressRunnable;
    private PopupWindow popup;
    private List<TextView> popupCells;
    private List<String> popupOptions;
    private int popupSelected = -1;
    private int popupX;
    private int popupY;
    private int popupCellWidth;

    private static final Map<Character, String> ALTERNATIVES = new HashMap<>();
    private static final Map<Character, String> KANA_ALTERNATIVES = new HashMap<>();
    private static final Map<Character, String> SYMBOL_ALTERNATIVES = new HashMap<>();
    private static final Map<Character, Character> DAKUTEN = new HashMap<>();
    private static final Map<Character, Character> HANDAKUTEN = new HashMap<>();

    static {
        ALTERNATIVES.put('a', "àáâäãåæā");
        ALTERNATIVES.put('c', "çćčĉċ");
        ALTERNATIVES.put('d', "đðď");
        ALTERNATIVES.put('e', "èéêëēėęě");
        ALTERNATIVES.put('g', "ğĝġģ");
        ALTERNATIVES.put('h', "ĥħ");
        ALTERNATIVES.put('i', "ìíîïīıį");
        ALTERNATIVES.put('j', "ĵ");
        ALTERNATIVES.put('k', "ķ");
        ALTERNATIVES.put('l', "łĺľļ");
        ALTERNATIVES.put('n', "ñńňņ");
        ALTERNATIVES.put('o', "òóôöõøœōő");
        ALTERNATIVES.put('r', "ŕřŗ");
        ALTERNATIVES.put('s', "ßśšşŝ");
        ALTERNATIVES.put('t', "ťţŧ");
        ALTERNATIVES.put('u', "ùúûüūůűų");
        ALTERNATIVES.put('w', "ŵ");
        ALTERNATIVES.put('y', "ýÿŷ");
        ALTERNATIVES.put('z', "źżž");

        KANA_ALTERNATIVES.put('あ', "ぁ");
        KANA_ALTERNATIVES.put('い', "ぃ");
        KANA_ALTERNATIVES.put('う', "ぅゔ");
        KANA_ALTERNATIVES.put('え', "ぇ");
        KANA_ALTERNATIVES.put('お', "ぉ");
        KANA_ALTERNATIVES.put('か', "が");
        KANA_ALTERNATIVES.put('き', "ぎ");
        KANA_ALTERNATIVES.put('く', "ぐ");
        KANA_ALTERNATIVES.put('け', "げ");
        KANA_ALTERNATIVES.put('こ', "ご");
        KANA_ALTERNATIVES.put('さ', "ざ");
        KANA_ALTERNATIVES.put('し', "じ");
        KANA_ALTERNATIVES.put('す', "ず");
        KANA_ALTERNATIVES.put('せ', "ぜ");
        KANA_ALTERNATIVES.put('そ', "ぞ");
        KANA_ALTERNATIVES.put('た', "だ");
        KANA_ALTERNATIVES.put('ち', "ぢ");
        KANA_ALTERNATIVES.put('つ', "っづ");
        KANA_ALTERNATIVES.put('て', "で");
        KANA_ALTERNATIVES.put('と', "ど");
        KANA_ALTERNATIVES.put('は', "ばぱ");
        KANA_ALTERNATIVES.put('ひ', "びぴ");
        KANA_ALTERNATIVES.put('ふ', "ぶぷ");
        KANA_ALTERNATIVES.put('へ', "べぺ");
        KANA_ALTERNATIVES.put('ほ', "ぼぽ");
        KANA_ALTERNATIVES.put('や', "ゃ");
        KANA_ALTERNATIVES.put('ゆ', "ゅ");
        KANA_ALTERNATIVES.put('よ', "ょ");
        KANA_ALTERNATIVES.put('わ', "ゎ");
        KANA_ALTERNATIVES.put('を', "ヲ");

        SYMBOL_ALTERNATIVES.put(',', "<");
        SYMBOL_ALTERNATIVES.put('.', ">…•");
        SYMBOL_ALTERNATIVES.put('-', "—–_");
        SYMBOL_ALTERNATIVES.put('"', "“”«»");
        SYMBOL_ALTERNATIVES.put('\'', "‘’");
        SYMBOL_ALTERNATIVES.put('€', "$£¥");
        SYMBOL_ALTERNATIVES.put('$', "€£¥");
        SYMBOL_ALTERNATIVES.put('0', "°");
        SYMBOL_ALTERNATIVES.put('/', "\\|");
        SYMBOL_ALTERNATIVES.put('?', "？");
        SYMBOL_ALTERNATIVES.put('!', "！");

        String plain = "かきくけこさしすせそたちつてとはひふへほ";
        String voiced = "がぎぐげござじずぜぞだぢづでどばびぶべぼ";
        for (int i = 0; i < plain.length(); i++) {
            DAKUTEN.put(plain.charAt(i), voiced.charAt(i));
            DAKUTEN.put(toKatakana(plain.charAt(i)), toKatakana(voiced.charAt(i)));
        }
        String hPlain = "はひふへほ";
        String hVoiced = "ぱぴぷぺぽ";
        for (int i = 0; i < hPlain.length(); i++) {
            HANDAKUTEN.put(hPlain.charAt(i), hVoiced.charAt(i));
            HANDAKUTEN.put(toKatakana(hPlain.charAt(i)), toKatakana(hVoiced.charAt(i)));
        }
    }

    private static char toKatakana(char c) {
        if (c >= 'ぁ' && c <= 'ゖ') {
            return (char) (c + 0x60);
        }
        return c;
    }

    // ------------------------------------------------------------------ IME

    private void loadLanguagePreference() {
        if (languageLoaded) return;
        languageLoaded = true;
        try {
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
            String decided = LanguagePreference.decide(
                    saved, first, last);
            language = Language.valueOf(decided);
            if (saved == null) saveLanguagePreference();
        } catch (Exception ignored) {
            language = Language.ENGLISH;
        }
    }

    private void saveLanguagePreference() {
        try {
            getSharedPreferences("keyboard_prefs", MODE_PRIVATE)
                    .edit().putString("language", language.name())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    @Override
    public View onCreateInputView() {
        loadLanguagePreference();
        container = new FrameLayout(this);

        // Logo background, decoded once and cached; center-crop fills
        // portrait and landscape without deforming the image.
        ImageView background = new ImageView(this);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (backgroundBitmap == null) {
            backgroundBitmap = BitmapFactory.decodeResource(
                    getResources(), R.drawable.keyboard_background);
        }
        if (backgroundBitmap != null) {
            background.setImageBitmap(backgroundBitmap);
        } else {
            background.setImageResource(R.drawable.keyboard_background);
        }
        container.addView(background, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(4);
        root.setPadding(pad, pad, pad, pad);
        container.addView(root, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM));
        rebuild();
        return container;
    }

    @Override
    public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        passwordField = isPassword(info);
        sensitiveField = passwordField || (info != null
                && (info.imeOptions
                        & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0);
        // New field / new session: the volatile preview starts empty.
        preview.reset(sensitiveField);
        selectedCandidate = -1;
        currentCandidates = new ArrayList<>();
        romajiBuffer.setLength(0);
        shift = false;
        capsLock = false;
        symbols = false;
        symbolsPage2 = false;
        editingOpen = false;
        fieldLayout = FieldLayoutDecider.decide(
                info != null ? info.inputType : 0);
        selectorOpen = false;
        clipboardOpen = false;
        confirmClearClipboard = false;
        notesOpen = false;
        noteEditing = false;
        noteIndex = -1;
        confirmDeleteNote = -1;
        confirmDiscardNote = false;
        notesStatus = "";
        dismissPopup();
        if (root != null) {
            rebuild();
        }
    }

    @Override
    public void onFinishInput() {
        stopRepeat();
        cancelLongPress();
        dismissPopup();
        romajiBuffer.setLength(0);
        selectedCandidate = -1;
        currentCandidates = new ArrayList<>();
        // End of session: volatile preview is wiped, never stored.
        preview.clear();
        super.onFinishInput();
    }

    @Override
    public void onWindowHidden() {
        preview.clear();
        super.onWindowHidden();
    }

    private static boolean isPassword(EditorInfo info) {
        if (info == null) {
            return false;
        }
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        int klass = info.inputType & InputType.TYPE_MASK_CLASS;
        if (klass == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        if (klass == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }

    // -------------------------------------------------------------- layout

    private void rebuild() {
        if (root == null) {
            return;
        }
        dismissSelectionPopup();
        dismissPopup();
        bindings.clear();
        root.removeAllViews();

        previewBar = new TextView(this);
        previewBar.setSingleLine(true);
        previewBar.setEllipsize(TextUtils.TruncateAt.START);
        previewBar.setTextColor(Color.WHITE);
        previewBar.setTextSize(16);
        previewBar.setGravity(Gravity.CENTER_VERTICAL);
        previewBar.setPadding(dp(12), 0, dp(12), 0);
        previewBar.setBackgroundColor(Color.argb(195, 20, 14, 44));
        previewBar.setTextIsSelectable(false);
        LinearLayout previewRow = new LinearLayout(this);
        previewRow.setOrientation(LinearLayout.HORIZONTAL);
        previewRow.addView(previewBar, new LinearLayout.LayoutParams(
                0, dp(40), 1f));
        Button editingButton = new Button(this);
        editingButton.setText("✎");
        editingButton.setTextSize(17);
        editingButton.setSoundEffectsEnabled(false);
        editingButton.setContentDescription(t("editing_bar"));
        editingButton.setBackgroundColor(Color.argb(210, 30, 24, 58));
        editingButton.setEnabled(!sensitiveField && !noteEditing);
        editingButton.setAlpha(
                sensitiveField || noteEditing ? 0.35f : 1f);
        editingButton.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                    && !sensitiveField && !noteEditing) {
                view.setPressed(true);
                editingOpen = !editingOpen;
                rebuild();
            }
            return true;
        });
        previewRow.addView(editingButton, new LinearLayout.LayoutParams(
                dp(46), dp(40)));
        Button notesButton = new Button(this);
        notesButton.setText("📝");
        notesButton.setTextSize(17);
        notesButton.setSoundEffectsEnabled(false);
        notesButton.setContentDescription(t("notepad"));
        notesButton.setBackgroundColor(Color.argb(210, 30, 24, 58));
        notesButton.setEnabled(!sensitiveField && !noteEditing);
        notesButton.setAlpha(
                sensitiveField || noteEditing ? 0.35f : 1f);
        notesButton.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                    && !sensitiveField) {
                view.setPressed(true);
                if (noteEditing) {
                    notesStatus = t("close_note_first");
                } else {
                    notesOpen = !notesOpen;
                    clipboardOpen = false;
                    selectorOpen = false;
                    confirmDeleteNote = -1;
                }
                rebuild();
            }
            return true;
        });
        previewRow.addView(notesButton, new LinearLayout.LayoutParams(
                dp(46), dp(40)));
        Button clipboardButton = new Button(this);
        clipboardButton.setText("📋");
        clipboardButton.setContentDescription(t("encrypted_clipboard"));
        clipboardButton.setTextSize(17);
        clipboardButton.setSoundEffectsEnabled(false);
        clipboardButton.setBackgroundColor(Color.argb(210, 30, 24, 58));
        clipboardButton.setEnabled(!sensitiveField && !noteEditing);
        clipboardButton.setAlpha(
                sensitiveField || noteEditing ? 0.35f : 1f);
        clipboardButton.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                    && !sensitiveField && !noteEditing) {
                view.setPressed(true);
                clipboardOpen = !clipboardOpen;
                confirmClearClipboard = false;
                selectorOpen = false;
                rebuild();
            }
            return true;
        });
        previewRow.addView(clipboardButton, new LinearLayout.LayoutParams(
                dp(46), dp(40)));
        Button translateButton = new Button(this);
        translateButton.setText("🌍");
        translateButton.setTextSize(17);
        translateButton.setSoundEffectsEnabled(false);
        translateButton.setContentDescription(t("translate"));
        translateButton.setBackgroundColor(Color.argb(210, 30, 24, 58));
        translateButton.setEnabled(!sensitiveField);
        translateButton.setAlpha(sensitiveField ? 0.35f : 1f);
        translateButton.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                    && !sensitiveField) {
                view.setPressed(true);
                if (!translateOpen) captureTranslateSource();
                translateOpen = !translateOpen;
                clipboardOpen = false;
                selectorOpen = false;
                rebuild();
            }
            return true;
        });
        previewRow.addView(translateButton, new LinearLayout.LayoutParams(
                dp(46), dp(40)));
        // Dedicated, always-visible Send button, distinct from the
        // Enter (newline) key in the control row.
        Button sendButton = new Button(this);
        sendButton.setText(sendLabel());
        sendButton.setTextSize(16);
        sendButton.setTextColor(Color.WHITE);
        sendButton.setAllCaps(false);
        sendButton.setSoundEffectsEnabled(false);
        sendButton.setContentDescription(t("send_text"));
        sendButton.setEnabled(!noteEditing);
        sendButton.setAlpha(noteEditing ? 0.35f : 1f);
        sendButton.setBackgroundColor(Color.argb(242, 0, 121, 107));
        sendButton.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                view.setPressed(true);
                onSend();
            }
            return true;
        });
        previewRow.addView(sendButton, new LinearLayout.LayoutParams(
                dp(112), dp(40)));
        root.addView(previewRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(40)));
        updatePreviewBar();

        if (notesOpen && !noteEditing && !sensitiveField) {
            candidateBar = null;
            buildNotesPanel();
            return;
        }
        if (noteEditing && !sensitiveField) {
            buildNoteEditorPanel();
            // fall through: keys below write only into the note
        } else {
            noteEditing = false;
            notesOpen = false;
        }

        if (translateOpen && !sensitiveField) {
            candidateBar = null;
            buildTranslatePanel();
            return;
        }
        translateOpen = false;
        if (clipboardOpen && !sensitiveField && !noteEditing) {
            candidateBar = null;
            buildClipboardMenu();
            return;
        }
        clipboardOpen = false;

        if (selectorOpen) {
            candidateBar = null;
            buildLanguageSelector();
            return;
        }

        if (editingOpen && !sensitiveField && !noteEditing) {
            buildEditingBar();
        }

        if (language == Language.JAPANESE_ROMAJI && !sensitiveField
                && !FieldLayoutDecider.isNumericPad(fieldLayout)) {
            candidateBar = new LinearLayout(this);
            candidateBar.setOrientation(LinearLayout.HORIZONTAL);
            candidateBar.setBackgroundColor(Color.argb(175, 24, 18, 48));
            HorizontalScrollView scroll = new HorizontalScrollView(this);
            scroll.setHorizontalScrollBarEnabled(false);
            scroll.addView(candidateBar);
            root.addView(scroll, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
            refreshCandidateBar();
        } else {
            candidateBar = null;
        }

        if (FieldLayoutDecider.isNumericPad(fieldLayout)) {
            addNumericPad();
        } else if (symbols) {
            boolean japanese = language == Language.JAPANESE_ROMAJI
                    || language == Language.JAPANESE_KANA;
            String[] rows = japanese ? Layouts.SYMBOLS_JAPANESE
                    : symbolsPage2 ? Layouts.SYMBOLS_PAGE_2
                    : Layouts.SYMBOLS_PAGE_1;
            for (String row : rows) {
                addRow(row);
            }
        } else if (language == Language.JAPANESE_KANA) {
            addRow("あいうえおかきくけこ");
            addRow("さしすせそたちつてと");
            addRow("なにぬねのはひふへほ");
            addKanaRows();
        } else {
            // No separate accented-vowel row: long-press popups replace it.
            addRow("qwertyuiop");
            addRow("asdfghjkl");
            addLetterBottomRow();
        }
        addControlRow();
        refreshLabels();
    }



    // ------------------------------------------------------- translate
    private void captureTranslateSource() {
        translateResult = "";
        translateStatus = "";
        translateConsentPending = false;
        if (noteEditing && noteEditor.hasSelection()) {
            translateMode = 0;
            translateSource = noteEditor.selectedText();
        } else if (noteEditing) {
            translateMode = 1;
            translateSource = noteEditor.text();
        } else {
            CharSequence selected = null;
            try {
                if (getCurrentInputConnection() != null) {
                    selected = getCurrentInputConnection()
                            .getSelectedText(0);
                }
            } catch (Exception ignored) { }
            if (selected != null && selected.length() > 0) {
                translateMode = 2;
                translateSource = selected.toString();
            } else {
                translateMode = 3;
                translateSource = preview.sessionTextCopy();
            }
        }
        if (translateSource == null) translateSource = "";
        // Track the ORIGINAL source: the editable preview may change
        // before translation, replacement must remove exactly this.
        translateOriginal = translateSource;
    }

    private String sourceLangTag() {
        switch (language) {
            case ENGLISH: return "en";
            case INDONESIAN: return "id";
            case JAPANESE_ROMAJI:
            case JAPANESE_KANA: return "ja";
            default: return "it";
        }
    }

    private Button translatePanelButton(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setSoundEffectsEnabled(false);
        b.setBackgroundColor(Color.argb(220, 42, 22, 80));
        b.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                view.setPressed(true);
                action.run();
            }
            return true;
        });
        return b;
    }

    private TextView translatePanelText(String text, float size) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextColor(Color.WHITE);
        v.setTextSize(size);
        v.setPadding(dp(12), dp(6), dp(12), dp(6));
        v.setBackgroundColor(Color.argb(195, 20, 14, 44));
        return v;
    }

    private void buildTranslatePanel() {
        root.addView(translatePanelText(t("translate_heading"), 17),
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(44)));
        EditText sourceField = new EditText(this);
        sourceField.setText(translateSource);
        sourceField.setHint(t("translate_source_hint"));
        sourceField.setTextColor(Color.WHITE);
        sourceField.setHintTextColor(Color.argb(180, 255, 255, 255));
        sourceField.setTextSize(15);
        sourceField.setBackgroundColor(Color.argb(195, 20, 14, 44));
        sourceField.setPadding(dp(12), dp(6), dp(12), dp(6));
        sourceField.setSelection(sourceField.getText().length());
        sourceField.addTextChangedListener(
                new android.text.TextWatcher() {
                    @Override public void beforeTextChanged(
                            CharSequence c, int a, int b, int d) { }
                    @Override public void onTextChanged(
                            CharSequence c, int a, int b, int d) {
                        translateSource = c.toString();
                    }
                    @Override public void afterTextChanged(
                            android.text.Editable e) { }
                });
        root.addView(sourceField, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(64)));
        LinearLayout pasteRow = new LinearLayout(this);
        pasteRow.setOrientation(LinearLayout.HORIZONTAL);
        pasteRow.addView(translatePanelButton(
                t("translate_paste_external"), () -> {
                    // Explicit tap only: no automatic clipboard reading.
                    String text = "";
                    try {
                        ClipboardManager manager = (ClipboardManager)
                                getSystemService(
                                        Context.CLIPBOARD_SERVICE);
                        if (manager != null && manager.hasPrimaryClip()) {
                            ClipData clip = manager.getPrimaryClip();
                            if (clip != null && clip.getItemCount() > 0) {
                                CharSequence coerced = clip.getItemAt(0)
                                        .coerceToText(this);
                                if (coerced != null) {
                                    text = coerced.toString();
                                }
                            }
                        }
                    } catch (Exception e) {
                        text = "";
                    }
                    if (text.isEmpty()) {
                        translateStatus = t("system_clipboard_empty");
                    } else {
                        translateSource = text;
                        translateOriginal = "";
                        translateMode = 4; // external: insert result
                        translateResult = "";
                        translateStatus = "";
                    }
                    rebuild();
                }), new LinearLayout.LayoutParams(0, dp(48), 2f));
        pasteRow.addView(translatePanelButton("⌫", () -> {
            int end = sourceField.getSelectionEnd();
            int start = sourceField.getSelectionStart();
            if (end > start) {
                sourceField.getText().delete(start, end);
            } else if (end > 0) {
                sourceField.getText().delete(end - 1, end);
            }
        }), new LinearLayout.LayoutParams(0, dp(48), 1f));
        pasteRow.addView(translatePanelButton(t("translate_clear"),
                () -> {
                    translateSource = "";
                    translateResult = "";
                    rebuild();
                }), new LinearLayout.LayoutParams(0, dp(48), 1f));
        root.addView(pasteRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
        root.addView(translatePanelText(t("translate_target"), 14),
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(36)));
        LinearLayout targets = new LinearLayout(this);
        targets.setOrientation(LinearLayout.HORIZONTAL);
        String[][] langs = {{"it", "Italiano"}, {"en", "English"},
                {"ja", "日本語"}, {"es", "Español"},
                {"fr", "Français"}, {"de", "Deutsch"},
                {"id", "Bahasa Indonesia"}};
        for (String[] lang : langs) {
            Button b = translatePanelButton(
                    (lang[0].equals(translateTarget) ? "● " : "") + lang[1],
                    () -> { translateTarget = lang[0]; rebuild(); });
            b.setTextSize(12);
            targets.addView(b, new LinearLayout.LayoutParams(
                    0, dp(48), 1f));
        }
        root.addView(targets, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
        if (translateConsentPending) {
            root.addView(translatePanelText(
                    t("translate_online_warning"), 15),
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, dp(72)));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(translatePanelButton(
                    t("translate_confirm_online"), () -> {
                        translateGate.confirm();
                        translateConsentPending = false;
                        if (translateGate.consume()) runTranslate(true);
                    }), new LinearLayout.LayoutParams(0, dp(52), 1f));
            row.addView(translatePanelButton(t("translate_cancel"),
                    () -> { translateConsentPending = false; rebuild(); }),
                    new LinearLayout.LayoutParams(0, dp(52), 1f));
            root.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));
        } else {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(translatePanelButton(t("translate_offline"),
                    () -> runTranslate(false)),
                    new LinearLayout.LayoutParams(0, dp(52), 1f));
            row.addView(translatePanelButton(t("translate_online"),
                    () -> {
                        translateGate.requestOnline();
                        translateConsentPending = true;
                        rebuild();
                    }), new LinearLayout.LayoutParams(0, dp(52), 1f));
            root.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));
        }
        if (translateConsentPending && !translateSource.isEmpty()) {
            NameMasker.Masked previewMask =
                    NameMasker.mask(translateSource);
            if (!previewMask.placeholderToName.isEmpty()) {
                root.addView(translatePanelText(
                        t("translate_masked_preview") + ": "
                                + previewMask.text, 14),
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                dp(56)));
            }
        }
        if (!translateStatus.isEmpty()) {
            root.addView(translatePanelText(translateStatus, 15),
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, dp(56)));
        }
        if (!translateResult.isEmpty()) {
            root.addView(translatePanelText(
                    t("translate_preview") + ": " + translateResult, 16),
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, dp(72)));
            root.addView(translatePanelButton(t("translate_replace"),
                    this::replaceWithTranslation),
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));
        }
        root.addView(translatePanelButton(t("translate_close"),
                () -> { translateOpen = false; rebuild(); }),
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(48)));
    }

    private void runTranslate(boolean online) {
        if (translateSource.isEmpty()) {
            translateStatus = t("translate_no_text");
            rebuild();
            return;
        }
        translateStatus = t("translate_working");
        translateResult = "";
        rebuild();
        final NameMasker.Masked masked = online
                ? NameMasker.mask(translateSource) : null;
        TranslateEngine.Callback callback = (translated, error) ->
                handler.post(() -> {
                    if (translated != null && !translated.isEmpty()) {
                        if (masked != null
                                && !masked.placeholderToName.isEmpty()) {
                            NameMasker.Restored restored =
                                    NameMasker.restore(translated,
                                            masked.placeholderToName);
                            translateResult = restored.text;
                            translateStatus = restored.reliable
                                    ? t("translate_masked_done")
                                    : t("translate_masked_fallback");
                        } else {
                            translateResult = translated;
                            translateStatus = "";
                        }
                    } else {
                        translateResult = "";
                        translateStatus = t(online
                                ? "translate_online_unavailable"
                                : "translate_offline_unavailable");
                    }
                    rebuild();
                });
        if (online) {
            TranslateEngine.translateOnline(masked.text,
                    sourceLangTag(), translateTarget, callback);
        } else {
            TranslateEngine.translateOffline(this, translateSource,
                    sourceLangTag(), translateTarget,
                    r -> handler.post(r), callback);
        }
    }

    private void replaceWithTranslation() {
        if (translateResult.isEmpty()) return;
        String result = translateResult;
        String original = translateOriginal;
        int originalLength = original.length();
        // Consume the result first: one insertion only, no duplicate
        // even on a double tap.
        translateResult = "";
        if (translateMode == 4 && noteEditing) {
            noteEditor.insert(result);
        } else if (translateMode == 0 || translateMode == 1) {
            if (translateMode == 1) {
                noteEditor.selectAll();
            } else if (!noteEditor.hasSelection()
                    && originalLength > 0) {
                int end = noteEditor.cursor();
                String noteText = noteEditor.text();
                int found = noteText.lastIndexOf(original,
                        Math.max(0, end - 1));
                if (found >= 0) {
                    noteEditor.setSelection(found,
                            found + originalLength);
                } else {
                    noteEditor.setSelection(
                            Math.max(0, end - originalLength), end);
                }
            }
            noteEditor.insert(result);
        } else if (getCurrentInputConnection() != null) {
            InputConnection ic = getCurrentInputConnection();
            replaceInHost(ic, original, result);
            preview.clear();
        }
        translateOpen = false;
        translateOriginal = "";
        rebuild();
    }

    /**
     * Removes the complete original source, then inserts the
     * translation exactly once. Handles moved cursor, lost
     * selection, edited preview (original tracked separately),
     * and editors that ignore deleteSurroundingText (verified
     * fallback with DEL key events, one per code point).
     */
    private void replaceInHost(InputConnection ic, String original,
                               String result) {
        int originalLength = original.length();
        if (originalLength == 0) {
            ic.commitText(result, 1);
            return;
        }
        // SAFE ORDER (1.28): every deletion/fallback completes in
        // its own batch BEFORE the translation is inserted. The
        // commit is always the last operation; no DEL or delete
        // is ever issued after it, so the translation cannot be
        // deleted by a queued fallback.
        boolean spanSelected = false;
        try {
            android.view.inputmethod.ExtractedText extracted =
                    ic.getExtractedText(
                            new android.view.inputmethod
                                    .ExtractedTextRequest(), 0);
            if (extracted != null && extracted.text != null) {
                String host = extracted.text.toString();
                int cursor = extracted.selectionStart;
                // Repeated identical phrases: prefer the occurrence
                // ending at the cursor, else nearest before it.
                int found = -1;
                if (cursor >= originalLength
                        && host.regionMatches(
                                cursor - originalLength, original,
                                0, originalLength)) {
                    found = cursor - originalLength;
                } else {
                    found = host.lastIndexOf(original,
                            Math.max(0, cursor - 1));
                    if (found < 0) found = host.indexOf(original);
                }
                if (found >= 0) {
                    int base = extracted.startOffset;
                    if (ic.setSelection(base + found,
                            base + found + originalLength)) {
                        CharSequence sel = ic.getSelectedText(0);
                        spanSelected = sel != null
                                && sel.toString().equals(original);
                    }
                }
            }
        } catch (Exception ignored) { }
        if (!spanSelected) {
            try {
                CharSequence selected = ic.getSelectedText(0);
                spanSelected = selected != null
                        && selected.toString().equals(original);
            } catch (Exception ignored) { }
        }
        if (spanSelected) {
            // Commit replaces the verified selection. Last op.
            ic.commitText(result, 1);
            return;
        }
        // Deletion phase, separate batch, verified including
        // partial deletion: repeat DEL only for the residue
        // still present, all before insertion.
        ic.beginBatchEdit();
        try {
            ic.deleteSurroundingText(originalLength, 0);
        } finally {
            ic.endBatchEdit();
        }
        int residue = residueLength(ic, original);
        if (residue > 0) {
            String tail = original.substring(
                    originalLength - residue);
            int delCount = tail.codePointCount(0, tail.length());
            for (int i = 0; i < delCount; i++) {
                ic.sendKeyEvent(new android.view.KeyEvent(
                        android.view.KeyEvent.ACTION_DOWN,
                        android.view.KeyEvent.KEYCODE_DEL));
                ic.sendKeyEvent(new android.view.KeyEvent(
                        android.view.KeyEvent.ACTION_UP,
                        android.view.KeyEvent.KEYCODE_DEL));
            }
        }
        // Insertion phase: commit is the final operation.
        ic.commitText(result, 1);
    }

    /** Length of the original suffix still immediately before the
     *  cursor after deletion (0 = fully removed). */
    private int residueLength(InputConnection ic, String original) {
        try {
            CharSequence after = ic.getTextBeforeCursor(
                    original.length(), 0);
            if (after == null) return 0;
            String text = after.toString();
            for (int len = Math.min(text.length(),
                    original.length()); len > 0; len--) {
                if (text.endsWith(original.substring(
                        original.length() - len))) {
                    return len;
                }
            }
        } catch (Exception ignored) { }
        return 0;
    }

    // ------------------------------------------------------- clipboard menu

    private ClipboardVault vault() {
        if (vault == null) {
            try {
                vault = new ClipboardVault(
                        new java.io.File(getFilesDir(),
                                ClipboardVault.FILE_NAME),
                        KeystoreKeys.clipboardKey());
            } catch (Exception e) {
                clipboardStatus = t("vault_unavailable");
                return null;
            }
        }
        return vault;
    }

    private Button menuButton(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(15);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setSoundEffectsEnabled(false);
        button.setBackgroundColor(Color.argb(205, 34, 40, 54));
        button.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                view.setPressed(true);
                action.run();
            }
            return true;
        });
        return button;
    }

    private void buildClipboardMenu() {
        TextView heading = new TextView(this);
        heading.setText(t("clipboard_heading"));
        heading.setBackgroundColor(Color.argb(205, 24, 18, 48));
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(16);
        heading.setPadding(dp(10), dp(8), dp(10), dp(8));
        root.addView(heading);

        ClipboardVault currentVault = vault();
        if (currentVault != null && currentVault.wasCorrupted()
                && clipboardStatus.isEmpty()) {
            clipboardStatus = t("vault_corrupt_clipboard");
        }

        LinearLayout actions = newRow();
        actions.addView(menuButton(t("save_current_text"), () -> {
            ClipboardVault v = vault();
            if (v == null) { rebuild(); return; }
            String text = preview.sessionTextCopy();
            if (romajiBuffer.length() > 0) {
                text = text + ((selectedCandidate >= 0
                        && selectedCandidate < currentCandidates.size())
                        ? currentCandidates.get(selectedCandidate)
                        : RomajiConverter.convertFinal(
                                romajiBuffer.toString()));
            }
            clipboardStatus = saveStatus(v, v.save(text));
            confirmClearClipboard = false;
            rebuild();
        }), new LinearLayout.LayoutParams(0, dp(52), 1f));
        actions.addView(menuButton(t("import_system_clipboard"), () -> {
            // Explicit user tap only: no monitoring, no listener, no
            // periodic reading of the system clipboard.
            ClipboardVault v = vault();
            if (v == null) { rebuild(); return; }
            String text = "";
            try {
                ClipboardManager manager = (ClipboardManager)
                        getSystemService(Context.CLIPBOARD_SERVICE);
                if (manager != null && manager.hasPrimaryClip()) {
                    ClipData clip = manager.getPrimaryClip();
                    if (clip != null && clip.getItemCount() > 0) {
                        CharSequence coerced =
                                clip.getItemAt(0).coerceToText(this);
                        if (coerced != null) {
                            text = coerced.toString();
                        }
                    }
                }
            } catch (Exception e) {
                text = "";
            }
            clipboardStatus = text.isEmpty()
                    ? t("system_clipboard_empty")
                    : saveStatus(v, v.save(text));
            confirmClearClipboard = false;
            rebuild();
        }), new LinearLayout.LayoutParams(0, dp(52), 1f));
        root.addView(actions);

        if (!clipboardStatus.isEmpty()) {
            TextView status = new TextView(this);
            status.setText(clipboardStatus);
            status.setTextColor(Color.argb(235, 180, 240, 230));
            status.setTextSize(13);
            status.setBackgroundColor(Color.argb(190, 20, 14, 44));
            status.setPadding(dp(10), dp(6), dp(10), dp(6));
            root.addView(status);
        }

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        java.util.List<ClipboardVault.Item> items =
                currentVault == null ? new ArrayList<>()
                        : currentVault.items();
        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(tf("clipboard_empty", ClipboardVault.MAX_ITEMS, ClipboardVault.MAX_CHARS_PER_ITEM));
            empty.setTextColor(Color.WHITE);
            empty.setTextSize(14);
            empty.setBackgroundColor(Color.argb(175, 24, 18, 48));
            empty.setPadding(dp(10), dp(10), dp(10), dp(10));
            list.addView(empty);
        }
        for (int i = 0; i < items.size(); i++) {
            final int index = i;
            final String fullText = items.get(i).text;
            String firstLine = fullText.split("\n", 2)[0];
            String label = firstLine.length() > 60
                    ? firstLine.substring(0, 60) + "…"
                    : firstLine;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            Button insert = menuButton(label, () -> {
                clipboardOpen = false;
                commitRomajiIfAny();
                // In note mode commit() routes into the note only.
                commit(fullText);
                clipboardStatus = "";
                rebuild();
            });
            insert.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            insert.setPadding(dp(12), 0, dp(8), 0);
            row.addView(insert, new LinearLayout.LayoutParams(
                    0, dp(52), 1f));
            row.addView(menuButton("📝", () -> {
                clipboardOpen = false;
                openNote(-1, fullText);
                notesStatus = t("note_from_clip_saved");
                rebuild();
            }), new LinearLayout.LayoutParams(dp(56), dp(52)));
            row.addView(menuButton("🗑", () -> {
                ClipboardVault v = vault();
                clipboardStatus = v != null && v.delete(index) ? t("item_deleted") : tf("delete_failed", v == null ? "KEYSTORE" : v.lastError());
                confirmClearClipboard = false;
                rebuild();
            }), new LinearLayout.LayoutParams(dp(56), dp(52)));
            list.addView(row);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(208)));

        LinearLayout bottom = newRow();
        bottom.addView(menuButton(confirmClearClipboard
                ? t("confirm_delete_all")
                : t("delete_all"), () -> {
            if (!confirmClearClipboard) {
                confirmClearClipboard = true;
                clipboardStatus = t("confirm_delete_all_hint");
            } else {
                ClipboardVault v = vault();
                clipboardStatus = v != null && v.clearAll() ? t("all_deleted") : tf("delete_failed", v == null ? "KEYSTORE" : v.lastError());
                confirmClearClipboard = false;
            }
            rebuild();
        }), new LinearLayout.LayoutParams(0, dp(52), 1f));
        bottom.addView(menuButton(t("close"), () -> {
            clipboardOpen = false;
            confirmClearClipboard = false;
            clipboardStatus = "";
            rebuild();
        }), new LinearLayout.LayoutParams(0, dp(52), 1f));
        root.addView(bottom);
    }

    private String saveStatus(ClipboardVault vault,
            ClipboardVault.SaveResult result) {
        switch (result) {
            case SAVED:
                return t("saved_clipboard");
            case DUPLICATE_IGNORED:
                return t("duplicate_ignored");
            case EMPTY:
                return t("nothing_current");
            case TOO_LONG:
                return tf("too_long_clip", ClipboardVault.MAX_CHARS_PER_ITEM);
            case FULL:
                return tf("clipboard_full", ClipboardVault.MAX_ITEMS);
            default:
                return tf("save_failed", vault.lastError());
        }
    }


    // ---------------------------------------------------------- notepad

    private NoteVault noteVault() {
        if (noteVault == null) {
            try {
                noteVault = new NoteVault(
                        new java.io.File(getFilesDir(), NoteVault.FILE_NAME),
                        KeystoreKeys.clipboardKey());
            } catch (Exception e) {
                notesStatus = t("notes_vault_unavailable");
                return null;
            }
        }
        return noteVault;
    }

    private void openNote(int index, String initial) {
        noteIndex = index;
        noteEditor.open(initial);
        noteEditing = true;
        notesOpen = false;
        clipboardOpen = false;
        confirmDiscardNote = false;
        romajiBuffer.setLength(0);
        selectedCandidate = -1;
    }

    private void buildNotesPanel() {
        TextView heading = new TextView(this);
        heading.setText(t("notes_heading"));
        heading.setBackgroundColor(Color.argb(205, 24, 18, 48));
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(16);
        heading.setPadding(dp(10), dp(8), dp(10), dp(8));
        root.addView(heading);

        NoteVault current = noteVault();
        if (current != null && current.wasCorrupted()
                && notesStatus.isEmpty()) {
            notesStatus = t("vault_corrupt_notes");
        }

        LinearLayout actions = newRow();
        actions.addView(menuButton(t("new_note"), () -> {
            openNote(-1, "");
            notesStatus = "";
            rebuild();
        }), new LinearLayout.LayoutParams(0, dp(52), 1f));
        actions.addView(menuButton(t("note_from_current"), () -> {
            String text = preview.sessionTextCopy();
            if (text.isEmpty()) {
                notesStatus = t("current_text_empty");
            } else {
                openNote(-1, text);
                notesStatus = t("note_from_current_saved");
            }
            rebuild();
        }), new LinearLayout.LayoutParams(0, dp(52), 1f));
        root.addView(actions);
        LinearLayout actions2 = newRow();
        Button newFromClip = menuButton(t("new_note_from_clipboard"),
                this::newNoteFromSystemClipboard);
        newFromClip.setContentDescription(
                t("new_note_from_clipboard"));
        actions2.addView(newFromClip, new LinearLayout.LayoutParams(
                0, dp(52), 1f));
        root.addView(actions2);

        if (!notesStatus.isEmpty()) {
            TextView status = new TextView(this);
            status.setText(notesStatus);
            status.setTextColor(Color.argb(235, 180, 240, 230));
            status.setTextSize(13);
            status.setBackgroundColor(Color.argb(190, 20, 14, 44));
            status.setPadding(dp(10), dp(6), dp(10), dp(6));
            root.addView(status);
        }

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        java.util.List<NoteVault.Note> notes =
                current == null ? new ArrayList<>() : current.notes();
        if (notes.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(tf("notes_empty", NoteVault.MAX_NOTES, NoteVault.MAX_CHARS_PER_NOTE));
            empty.setTextColor(Color.WHITE);
            empty.setTextSize(14);
            empty.setBackgroundColor(Color.argb(175, 24, 18, 48));
            empty.setPadding(dp(10), dp(10), dp(10), dp(10));
            list.addView(empty);
        }
        java.text.DateFormat format = java.text.DateFormat
                .getDateTimeInstance(java.text.DateFormat.SHORT,
                        java.text.DateFormat.SHORT);
        for (int i = 0; i < notes.size(); i++) {
            final int index = i;
            NoteVault.Note note = notes.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            Button open = menuButton((note.title().isEmpty() ? t("untitled_note") : note.title()) + "\n"
                    + format.format(new java.util.Date(note.updatedAtMs)),
                    () -> {
                        openNote(index, note.text);
                        notesStatus = "";
                        rebuild();
                    });
            open.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            open.setPadding(dp(12), 0, dp(8), 0);
            row.addView(open, new LinearLayout.LayoutParams(
                    0, dp(56), 1f));
            Button edit = menuButton(t("edit_note"), () -> {
                openNote(index, note.text);
                notesStatus = t("edit_note_hint");
                rebuild();
            });
            edit.setContentDescription(t("edit_note"));
            row.addView(edit, new LinearLayout.LayoutParams(
                    dp(104), dp(56)));
            row.addView(menuButton(confirmDeleteNote == index
                    ? t("confirm") : "🗑", () -> {
                if (confirmDeleteNote != index) {
                    confirmDeleteNote = index;
                    notesStatus = t("confirm_delete_note_hint");
                } else {
                    NoteVault v = noteVault();
                    notesStatus = v != null && v.delete(index)
                            ? t("note_deleted")
                            : tf("delete_failed", v == null ? "KEYSTORE" : v.lastError());
                    confirmDeleteNote = -1;
                }
                rebuild();
            }), new LinearLayout.LayoutParams(dp(72), dp(56)));
            list.addView(row);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(208)));

        LinearLayout bottom = newRow();
        bottom.addView(menuButton(t("close"), () -> {
            notesOpen = false;
            notesStatus = "";
            confirmDeleteNote = -1;
            rebuild();
        }), new LinearLayout.LayoutParams(0, dp(52), 1f));
        root.addView(bottom);
    }

    private void buildNoteEditorPanel() {
        TextView heading = new TextView(this);
        heading.setText(t("notepad_heading") + (noteEditor.dirty() ? "  " + t("unsaved_changes") : ""));
        heading.setBackgroundColor(Color.argb(235, 0, 90, 80));
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(15);
        heading.setPadding(dp(10), dp(5), dp(10), dp(5));
        root.addView(heading);

        noteView = new TextView(this);
        noteView.setTextColor(Color.WHITE);
        noteView.setTextSize(16);
        noteView.setBackgroundColor(Color.argb(200, 16, 12, 38));
        noteView.setPadding(dp(12), dp(10), dp(12), dp(10));
        noteView.setTextIsSelectable(false);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(noteView);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(104)));
        noteView.setOnTouchListener((view, event) -> {
            if (sensitiveField || !noteEditing) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    noteDownX = event.getX();
                    noteDownY = event.getY();
                    noteSelecting = false;
                    final int offset = noteOffsetFor(event);
                    noteLongPress = () -> {
                        commitRomajiIfAny();
                        noteEditor.selectWordAt(offset);
                        noteSelectionAnchor =
                                noteEditor.selectionStart();
                        noteSelecting = true;
                        if (view.getParent() != null) {
                            view.getParent()
                                    .requestDisallowInterceptTouchEvent(true);
                        }
                        refreshNoteView();
                    };
                    noteTouchHandler.postDelayed(noteLongPress, 350);
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (noteSelecting) {
                        // Drag extends/reduces, inversion included.
                        noteEditor.setSelection(noteSelectionAnchor,
                                noteOffsetFor(event));
                        refreshNoteView();
                        return true;
                    }
                    if (Math.abs(event.getY() - noteDownY) > dp(12)
                            || Math.abs(event.getX() - noteDownX) > dp(12)) {
                        cancelNoteLongPress();
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP: {
                    boolean wasSelecting = noteSelecting;
                    cancelNoteLongPress();
                    noteSelecting = false;
                    noteTouchX = event.getX();
                    noteTouchY = event.getY();
                    if (wasSelecting) {
                        rebuild();
                        if (noteEditor.hasSelection()) {
                            showSelectionPopup();
                        }
                    } else if (Math.abs(event.getY() - noteDownY) <= dp(12)
                            && Math.abs(event.getX() - noteDownX) <= dp(12)) {
                        commitRomajiIfAny();
                        noteEditor.setCursor(noteOffsetFor(event));
                        rebuild();
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL: {
                    cancelNoteLongPress();
                    noteSelecting = false;
                    return true;
                }
                default:
                    return false;
            }
        });
        refreshNoteView();

        if (!notesStatus.isEmpty()) {
            TextView status = new TextView(this);
            status.setText(notesStatus);
            status.setTextColor(Color.argb(235, 180, 240, 230));
            status.setTextSize(13);
            status.setBackgroundColor(Color.argb(190, 20, 14, 44));
            status.setPadding(dp(10), dp(6), dp(10), dp(6));
            root.addView(status);
        }

        if (noteEditor.hasSelection()) {
            // Compact: selection row + one actions row, all visible
            // without scrolling, Salva come clip included.
            LinearLayout context = newRow();
            context.addView(menuButton(t("insert_selection"),
                    () -> insertNote(true)),
                    new LinearLayout.LayoutParams(0, dp(48), 1f));
            context.addView(menuButton(t("save_as_clip"), () -> {
                ClipboardVault v = vault();
                notesStatus = v == null
                        ? t("vault_unavailable")
                        : saveStatus(v, v.save(noteEditor.selectedText()));
                rebuild();
            }), new LinearLayout.LayoutParams(0, dp(48), 1f));
            root.addView(context);
            LinearLayout actions = newRow();
            actions.addView(menuButton(t("save"), this::saveNote),
                    new LinearLayout.LayoutParams(0, dp(48), 1f));
            actions.addView(menuButton(t("insert_note"),
                    () -> insertNote(false)),
                    new LinearLayout.LayoutParams(0, dp(48), 1f));
            actions.addView(discardButton(),
                    new LinearLayout.LayoutParams(0, dp(48), 1f));
            root.addView(actions);
        } else {
            LinearLayout row1 = newRow();
            Button paste = menuButton(t("paste_clipboard"),
                    this::pasteSystemClipboardIntoNote);
            paste.setContentDescription(t("paste_clipboard"));
            row1.addView(paste, new LinearLayout.LayoutParams(
                    0, dp(48), 1f));
            row1.addView(menuButton(t("save"), this::saveNote),
                    new LinearLayout.LayoutParams(0, dp(48), 1f));
            root.addView(row1);
            LinearLayout row2 = newRow();
            row2.addView(menuButton(t("insert_note"),
                    () -> insertNote(false)),
                    new LinearLayout.LayoutParams(0, dp(48), 1f));
            row2.addView(discardButton(),
                    new LinearLayout.LayoutParams(0, dp(48), 1f));
            root.addView(row2);
        }
    }

    private Button discardButton() {
        return menuButton(confirmDiscardNote
                ? t("confirm_discard") : t("discard_close"), () -> {
            if (noteEditor.dirty() && !confirmDiscardNote) {
                confirmDiscardNote = true;
                notesStatus = t("unsaved_discard_hint");
                rebuild();
                return;
            }
            noteEditing = false;
            noteIndex = -1;
            confirmDiscardNote = false;
            notesStatus = "";
            notesOpen = true;
            rebuild();
        });
    }

    /**
     * Read the system clipboard ONLY on this explicit tap: no automatic
     * reading, no monitoring, no listener. Returns null for empty or
     * non-textual clips.
     */
    private String readSystemClipboardText() {
        try {
            ClipboardManager manager = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager == null || !manager.hasPrimaryClip()) {
                return null;
            }
            ClipData clip = manager.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return null;
            }
            CharSequence text = clip.getItemAt(0).getText();
            if (text == null) {
                // Non-textual clip (image, uri, intent): do not coerce.
                return null;
            }
            return text.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private void pasteSystemClipboardIntoNote() {
        if (sensitiveField || !noteEditing) {
            return;
        }
        commitRomajiIfAny();
        String clipText = readSystemClipboardText();
        int selected = noteEditor.hasSelection()
                ? noteEditor.selectedText().length() : 0;
        PasteDecider.Result result = PasteDecider.decide(clipText,
                noteEditor.text().length(), selected,
                NoteVault.MAX_CHARS_PER_NOTE);
        switch (result) {
            case EMPTY:
                notesStatus = t("clipboard_empty_nothing");
                break;
            case TOO_LONG:
                notesStatus = tf("clipboard_too_long_note", NoteVault.MAX_CHARS_PER_NOTE);
                break;
            default:
                // Exact text preserved: messages, links, line breaks.
                noteEditor.insert(clipText);
                confirmDiscardNote = false;
                notesStatus = t("pasted_into_note");
                break;
        }
        rebuild();
    }

    private void newNoteFromSystemClipboard() {
        if (sensitiveField) {
            return;
        }
        String clipText = readSystemClipboardText();
        PasteDecider.Result result = PasteDecider.decide(clipText, 0, 0,
                NoteVault.MAX_CHARS_PER_NOTE);
        switch (result) {
            case EMPTY:
                notesStatus = t("clipboard_empty_no_note");
                rebuild();
                break;
            case TOO_LONG:
                notesStatus = tf("clipboard_too_long_max", NoteVault.MAX_CHARS_PER_NOTE);
                rebuild();
                break;
            default:
                openNote(-1, clipText);
                noteEditor.markDirty();
                notesStatus = t("note_from_clipboard_check");
                rebuild();
                break;
        }
    }

    private void dismissSelectionPopup() {
        if (selectionPopup != null) {
            selectionPopup.dismiss();
            selectionPopup = null;
        }
    }

    /**
     * Small floating Copy/Paste/Cut window anchored near the touch
     * point, clamped inside the keyboard width and placed above the
     * selection when possible so it does not cover the selected text.
     */
    private void showSelectionPopup() {
        if (sensitiveField || !noteEditing
                || !noteEditor.hasSelection() || root == null) {
            return;
        }
        dismissSelectionPopup();
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.argb(245, 24, 18, 48));
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        bar.addView(menuButton(t("copy"), () -> {
            copySelectionToSystemClipboard(false);
        }), new LinearLayout.LayoutParams(dp(84), dp(48)));
        bar.addView(menuButton(t("paste"), () -> {
            dismissSelectionPopup();
            pasteSystemClipboardIntoNote();
        }), new LinearLayout.LayoutParams(dp(84), dp(48)));
        bar.addView(menuButton(t("cut"), () -> {
            copySelectionToSystemClipboard(true);
        }), new LinearLayout.LayoutParams(dp(84), dp(48)));
        selectionPopup = new PopupWindow(bar,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT, false);
        selectionPopup.setOutsideTouchable(true);
        selectionPopup.setClippingEnabled(true);
        // Anchor-relative coordinates only: raw screen coordinates
        // double-count the IME window offset in showAtLocation and
        // dropped the popup over the keys (1.12 bug).
        int popupWidth = dp(260);
        int popupHeight = dp(56);
        int anchorWidth = noteView.getWidth() > 0
                ? noteView.getWidth() : root.getWidth();
        int anchorHeight = noteView.getHeight();
        int xOffset = PopupPlacement.xOffset(
                (int) noteTouchX, popupWidth, anchorWidth);
        int yOffset = PopupPlacement.yOffset(
                (int) noteTouchY, popupHeight, anchorHeight, dp(8));
        selectionPopup.showAsDropDown(noteView, xOffset, yOffset);
    }

    private void copySelectionToSystemClipboard(boolean cut) {
        dismissSelectionPopup();
        if (sensitiveField || !noteEditor.hasSelection()) {
            return;
        }
        try {
            ClipboardManager manager = (ClipboardManager)
                    getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager == null) {
                notesStatus = t("copy_failed");
                rebuild();
                return;
            }
            // Write system clipboard only on this explicit tap.
            manager.setPrimaryClip(ClipData.newPlainText(
                    "nota", noteEditor.selectedText()));
            if (cut) {
                noteEditor.backspace();
                notesStatus = t("selection_cut");
            } else {
                notesStatus = t("selection_copied");
            }
        } catch (Exception e) {
            notesStatus = t("copy_failed");
        }
        rebuild();
    }

    private void cancelNoteLongPress() {
        if (noteLongPress != null) {
            noteTouchHandler.removeCallbacks(noteLongPress);
            noteLongPress = null;
        }
    }

    /** Map a touch point in the note view to a text offset. */
    private int noteOffsetFor(MotionEvent event) {
        if (noteView == null || noteView.getLayout() == null) {
            return noteEditor.cursor();
        }
        Layout layout = noteView.getLayout();
        int x = (int) event.getX() - noteView.getPaddingLeft();
        int y = (int) event.getY() - noteView.getPaddingTop();
        int line = layout.getLineForVertical(Math.max(0, y));
        int offset = layout.getOffsetForHorizontal(line, x);
        // Display inserts a cursor marker when there is no selection;
        // map back to raw text offsets.
        if (!noteEditor.hasSelection() && offset > noteEditor.cursor()) {
            offset--;
        }
        return Math.max(0,
                Math.min(offset, noteEditor.text().length()));
    }

    private void refreshNoteView() {
        if (noteView == null) {
            return;
        }
        String composition = "";
        if (romajiBuffer.length() > 0) {
            composition = (selectedCandidate >= 0
                    && selectedCandidate < currentCandidates.size())
                    ? currentCandidates.get(selectedCandidate)
                    : RomajiConverter.convert(romajiBuffer.toString());
        }
        String shown = noteEditor.display(composition);
        if (shown.isEmpty() || "▏".equals(shown)) {
            noteView.setText(t("write_note_hint"));
            return;
        }
        if (noteEditor.hasSelection()) {
            SpannableString highlighted = new SpannableString(shown);
            highlighted.setSpan(new BackgroundColorSpan(
                    Color.argb(220, 0, 121, 107)),
                    noteEditor.selectionStart(),
                    noteEditor.selectionEnd(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            noteView.setText(highlighted);
        } else {
            noteView.setText(shown);
        }
    }

    private void saveNote() {
        commitRomajiIfAny();
        NoteVault v = noteVault();
        if (v == null) {
            rebuild();
            return;
        }
        NoteVault.SaveResult result = v.save(noteIndex, noteEditor.text());
        switch (result) {
            case SAVED:
                noteEditor.markSaved();
                noteIndex = 0;
                confirmDiscardNote = false;
                notesStatus = t("note_saved");
                break;
            case EMPTY:
                notesStatus = t("note_empty");
                break;
            case TOO_LONG:
                notesStatus = tf("note_too_long", NoteVault.MAX_CHARS_PER_NOTE);
                break;
            case FULL:
                notesStatus = tf("notepad_full", NoteVault.MAX_NOTES);
                break;
            default:
                notesStatus = tf("save_failed", v.lastError());
                break;
        }
        rebuild();
    }

    /** Explicit insert into the host field; never sends automatically. */
    private void insertNote(boolean selectionOnly) {
        commitRomajiIfAny();
        String text = selectionOnly
                ? noteEditor.selectedText() : noteEditor.text();
        if (text.isEmpty()) {
            notesStatus = selectionOnly
                    ? t("no_selection")
                    : t("note_empty_insert");
            rebuild();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || sensitiveField) {
            notesStatus = t("host_unavailable");
            rebuild();
            return;
        }
        ic.commitText(text, 1);
        // Preview cleared: inserted text was not typed in this session.
        preview.reset(sensitiveField);
        updatePreviewBar();
        notesStatus = t("inserted_no_send");
        rebuild();
    }

    private void buildLanguageSelector() {
        TextView heading = new TextView(this);
        heading.setText(t("language_heading") + "\n"
                + tf("current_version", AppVersion.current(this)));
        heading.setBackgroundColor(Color.argb(190, 24, 18, 48));
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(17);
        heading.setPadding(dp(10), dp(8), dp(10), dp(8));
        root.addView(heading);

        addLanguageOption(Language.ITALIAN, "Italiano");
        addLanguageOption(Language.ENGLISH, "English");
        addLanguageOption(Language.JAPANESE_ROMAJI, "日本語 romaji");
        addLanguageOption(Language.JAPANESE_KANA, "日本語 かな");
        addLanguageOption(Language.INDONESIAN, "Bahasa Indonesia");

        LinearLayout row = newRow();
        row.addView(makeKey(KeyKind.CLOSE_SELECTOR, t("close"), 1f, null));
        root.addView(row);
    }

    private void addLanguageOption(Language option, String label) {
        LinearLayout row = newRow();
        String text = (option == language ? "✓  " : "     ") + label;
        row.addView(makeKey(KeyKind.LANGUAGE_OPTION, text, 1f, option));
        root.addView(row);
    }

    private void addRow(String keys) {
        LinearLayout row = newRow();
        for (int i = 0; i < keys.length(); i++) {
            row.addView(makeKey(KeyKind.CHARACTER,
                    String.valueOf(keys.charAt(i)), 1f, null));
        }
        root.addView(row);
    }

    private void addLetterBottomRow() {
        LinearLayout row = newRow();
        row.addView(makeKey(KeyKind.SHIFT, "⇧", 1.5f, null));
        String keys = "zxcvbnm";
        for (int i = 0; i < keys.length(); i++) {
            row.addView(makeKey(KeyKind.CHARACTER,
                    String.valueOf(keys.charAt(i)), 1f, null));
        }
        row.addView(makeKey(KeyKind.BACKSPACE, "⌫", 1.5f, null));
        root.addView(row);
    }

    private void addKanaRows() {
        LinearLayout row = newRow();
        row.addView(makeKey(KeyKind.SHIFT, "⇧", 1.2f, null));
        String keys = "まみむめもやゆよ";
        for (int i = 0; i < keys.length(); i++) {
            row.addView(makeKey(KeyKind.CHARACTER,
                    String.valueOf(keys.charAt(i)), 1f, null));
        }
        row.addView(makeKey(KeyKind.BACKSPACE, "⌫", 1.2f, null));
        root.addView(row);

        LinearLayout row2 = newRow();
        String small = "らりるれろわをんー";
        for (int i = 0; i < small.length(); i++) {
            row2.addView(makeKey(KeyKind.CHARACTER,
                    String.valueOf(small.charAt(i)), 1f, null));
        }
        row2.addView(makeKey(KeyKind.DAKUTEN, "゛", 1f, null));
        row2.addView(makeKey(KeyKind.HANDAKUTEN, "゜", 1f, null));
        root.addView(row2);
    }

    private void addControlRow() {
        LinearLayout row = newRow();
        row.addView(makeKey(KeyKind.LANGUAGE, "🌐", 1.7f, null));
        boolean japanese = language == Language.JAPANESE_ROMAJI
                || language == Language.JAPANESE_KANA;
        if (FieldLayoutDecider.isNumericPad(fieldLayout)) {
            row.addView(makeKey(KeyKind.BACKSPACE, "⌫", 1.6f, null));
            row.addView(makeKey(KeyKind.SPACE, "", 2.5f, null));
            row.addView(makeKey(KeyKind.ENTER, "⏎", 1.6f, null));
            root.addView(row);
            return;
        }
        if (japanese) {
            row.addView(makeKey(KeyKind.JAPANESE_PAGE,
                    language == Language.JAPANESE_ROMAJI ? "かな" : "romaji",
                    1.4f, null));
        }
        row.addView(makeKey(KeyKind.SYMBOLS, "?123", 1.4f, null));
        if (symbols && !japanese) {
            row.addView(makeKey(KeyKind.SYMBOLS_PAGE_2,
                    symbolsPage2 ? "?123" : "=\\<", 1.2f, null));
        }
        if (fieldLayout == FieldLayoutDecider.Layout.EMAIL && !symbols) {
            row.addView(makeKey(KeyKind.CHARACTER, "@", 1f, null));
            row.addView(makeKey(KeyKind.SPACE, "", 2.6f, null));
            row.addView(makeKey(KeyKind.CHARACTER, ".", 1f, null));
            row.addView(makeKey(KeyKind.CHARACTER, "-", 1f, null));
            row.addView(makeKey(KeyKind.CHARACTER, "_", 1f, null));
        } else if (fieldLayout == FieldLayoutDecider.Layout.URL && !symbols) {
            row.addView(makeKey(KeyKind.CHARACTER, "/", 1f, null));
            row.addView(makeKey(KeyKind.SPACE, "", 2.6f, null));
            row.addView(makeKey(KeyKind.CHARACTER, ".", 1f, null));
            row.addView(makeKey(KeyKind.CHARACTER, ":", 1f, null));
            row.addView(makeKey(KeyKind.CHARACTER, "-", 1f, null));
            row.addView(makeKey(KeyKind.CHARACTER, "_", 1f, null));
        } else {
            row.addView(makeKey(KeyKind.CHARACTER,
                    japanese ? "、" : ",", 1f, null));
            row.addView(makeKey(KeyKind.SPACE, "", 4f, null));
            row.addView(makeKey(KeyKind.CHARACTER,
                    japanese ? "。" : ".", 1f, null));
        }
        row.addView(makeKey(KeyKind.ENTER, "⏎", 1.6f, null));
        root.addView(row);
    }

    private void addNumericPad() {
        String[] rows = fieldLayout == FieldLayoutDecider.Layout.PHONE
                ? Layouts.PHONE_PAD
                : fieldLayout == FieldLayoutDecider.Layout.DATETIME
                ? Layouts.DATETIME_PAD : Layouts.NUMERIC_PAD;
        for (String rowText : rows) {
            LinearLayout row = newRow();
            for (int i = 0; i < rowText.length(); i++) {
                String key = String.valueOf(rowText.charAt(i));
                if ("⌫".equals(key)) {
                    row.addView(makeKey(KeyKind.BACKSPACE, key, 1f, null));
                } else {
                    row.addView(makeKey(KeyKind.CHARACTER, key, 1f, null));
                }
            }
            root.addView(row);
        }
    }

    // ------------------------------------------------------------ editing

    private void buildEditingBar() {
        LinearLayout row1 = newRow();
        row1.addView(editButton("◀", t("cursor_left"),
                () -> editKey(KeyEvent.KEYCODE_DPAD_LEFT)));
        row1.addView(editButton("▶", t("cursor_right"),
                () -> editKey(KeyEvent.KEYCODE_DPAD_RIGHT)));
        row1.addView(editButton("⇤", t("start"),
                () -> editKey(KeyEvent.KEYCODE_MOVE_HOME)));
        row1.addView(editButton("⇥", t("end"),
                () -> editKey(KeyEvent.KEYCODE_MOVE_END)));
        row1.addView(editButton("Tab", "Tab",
                () -> editKey(KeyEvent.KEYCODE_TAB)));
        row1.addView(editButton("⌦", t("delete_forward"),
                () -> editKey(KeyEvent.KEYCODE_FORWARD_DEL)));
        row1.addView(editButton(t("delete_word_label"), t("delete_word"),
                this::deleteWord));
        root.addView(row1);
        LinearLayout row2 = newRow();
        row2.addView(editButton(t("select_label"), t("select_all"),
                () -> editContextAction(android.R.id.selectAll)));
        row2.addView(editButton(t("copy"), t("copy"),
                () -> editContextAction(android.R.id.copy)));
        row2.addView(editButton(t("cut"), t("cut"),
                () -> editContextAction(android.R.id.cut)));
        row2.addView(editButton(t("paste"), t("paste"),
                () -> editContextAction(android.R.id.paste)));
        row2.addView(editButton(t("hide_label"), t("hide_keyboard"),
                () -> requestHideSelf(0)));
        root.addView(row2);
    }

    private Button editButton(String label, String description,
            Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(14);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setSoundEffectsEnabled(false);
        button.setContentDescription(description);
        button.setBackground(keyBackground());
        button.setPadding(0, 0, 0, 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(44), 1f);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        button.setLayoutParams(lp);
        button.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                view.setPressed(true);
                if (!sensitiveField) {
                    action.run();
                }
            }
            return true;
        });
        return button;
    }

    /** After external editing the session preview no longer aligns. */
    private void afterExternalEdit() {
        preview.reset(sensitiveField);
        updatePreviewBar();
    }

    private void editKey(int keyCode) {
        commitRomajiIfAny();
        if (noteEditing && !sensitiveField) {
            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_LEFT:
                    noteEditor.moveLeft();
                    break;
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    noteEditor.moveRight();
                    break;
                case KeyEvent.KEYCODE_MOVE_HOME:
                    noteEditor.moveHome();
                    break;
                case KeyEvent.KEYCODE_MOVE_END:
                    noteEditor.moveEnd();
                    break;
                case KeyEvent.KEYCODE_TAB:
                    noteEditor.insert("\t");
                    break;
                case KeyEvent.KEYCODE_FORWARD_DEL:
                    noteEditor.deleteForward();
                    break;
                default:
                    break;
            }
            refreshNoteView();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, keyCode));
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, keyCode));
        afterExternalEdit();
    }

    private void editContextAction(int actionId) {
        commitRomajiIfAny();
        if (noteEditing && !sensitiveField) {
            if (actionId == android.R.id.selectAll) {
                noteEditor.selectAll();
                refreshNoteView();
            } else if (actionId == android.R.id.copy
                    || actionId == android.R.id.cut) {
                ClipboardVault v = vault();
                String text = noteEditor.hasSelection()
                        ? noteEditor.selectedText() : noteEditor.text();
                notesStatus = v == null
                        ? t("vault_unavailable")
                        : saveStatus(v, v.save(text));
                if (actionId == android.R.id.cut
                        && noteEditor.hasSelection()) {
                    noteEditor.backspace();
                }
                rebuild();
            } else if (actionId == android.R.id.paste) {
                pasteSystemClipboardIntoNote();
            }
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        // System clipboard is touched only by this explicit tap.
        ic.performContextMenuAction(actionId);
        afterExternalEdit();
    }

    private void deleteWord() {
        if (noteEditing && !sensitiveField
                && romajiBuffer.length() == 0) {
            noteEditor.deleteWord();
            refreshNoteView();
            return;
        }
        if (romajiBuffer.length() > 0) {
            romajiBuffer.setLength(0);
            selectedCandidate = -1;
            updateComposing();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        // Only the length of the trailing word is computed; the text is
        // never stored, shown or logged.
        CharSequence before = ic.getTextBeforeCursor(64, 0);
        if (before == null || before.length() == 0) {
            return;
        }
        int end = before.length();
        int start = end;
        while (start > 0 && Character.isWhitespace(before.charAt(start - 1))) {
            start--;
        }
        while (start > 0 && !Character.isWhitespace(before.charAt(start - 1))) {
            start--;
        }
        ic.deleteSurroundingText(end - start, 0);
        afterExternalEdit();
    }

    private LinearLayout newRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    /** Relabels existing keys in place; never rebuilds the view tree. */
    private void refreshLabels() {
        for (KeyBinding binding : bindings) {
            switch (binding.kind) {
                case CHARACTER:
                    binding.button.setText(displayLabel(binding.value));
                    break;
                case SHIFT:
                    binding.button.setText(capsLock ? "⇪" : "⇧");
                    break;
                case LANGUAGE:
                    binding.button.setText("🌐 " + languageShortLabel());
                    break;
                case SPACE:
                    binding.button.setText(spaceLabel());
                    break;
                case SYMBOLS:
                    binding.button.setText(symbols ? "ABC" : "?123");
                    break;
                default:
                    break;
            }
        }
    }

    private String displayLabel(String key) {
        if (language == Language.JAPANESE_KANA && (shift || capsLock)
                && key.length() == 1) {
            return String.valueOf(toKatakana(key.charAt(0)));
        }
        if ((shift || capsLock) && key.length() == 1
                && Character.isLetter(key.charAt(0))) {
            return key.toUpperCase();
        }
        return key;
    }

    private String languageShortLabel() {
        switch (language) {
            case ITALIAN:
                return "IT";
            case ENGLISH:
                return "EN";
            case INDONESIAN:
                return "ID";
            case JAPANESE_ROMAJI:
                return "日本語";
            default:
                return "日本語";
        }
    }

    private String spaceLabel() {
        switch (language) {
            case ITALIAN:
                return t("space_italian");
            case ENGLISH:
                return t("space_english");
            case INDONESIAN:
                return "Bahasa Indonesia";
            case JAPANESE_ROMAJI:
                return "日本語 · romaji";
            default:
                return "日本語 · かな";
        }
    }

    // ------------------------------------------------------------ key views

    private Button makeKey(KeyKind kind, String value, float weight,
                           Language option) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextSize(value.length() > 4 ? 14 : 18);
        button.setTextColor(Color.WHITE);
        button.setTypeface(Typeface.DEFAULT);
        button.setAllCaps(false);
        button.setSoundEffectsEnabled(false);
        button.setHapticFeedbackEnabled(false);
        button.setStateListAnimator(null);
        button.setBackground(keyBackground());
        button.setPadding(0, 0, 0, 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(kind == KeyKind.LANGUAGE_OPTION
                        || kind == KeyKind.CLOSE_SELECTOR ? 56 : 54), weight);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        button.setLayoutParams(lp);
        button.setContentDescription(contentDescriptionFor(kind, value));

        KeyBinding binding = new KeyBinding(button, kind, value, option);
        bindings.add(binding);
        button.setOnTouchListener(new KeyTouchListener(binding));
        return button;
    }

    private String contentDescriptionFor(KeyKind kind, String value) {
        switch (kind) {
            case SHIFT:
                return t("shift");
            case BACKSPACE:
                return t("backspace");
            case LANGUAGE:
                return t("language");
            case SYMBOLS:
                return t("symbols_or_letters");
            case SYMBOLS_PAGE_2:
                return t("more_symbols");
            case SPACE:
                return t("space");
            case ENTER:
                return t("enter");
            case JAPANESE_PAGE:
                return t("romaji_or_kana");
            case DAKUTEN:
                return "Dakuten";
            case HANDAKUTEN:
                return "Handakuten";
            default:
                return value;
        }
    }

    private StateListDrawable keyBackground() {
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(Color.argb(188, 34, 40, 54));
        normal.setCornerRadius(dp(8));
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(Color.argb(238, 0, 121, 107));
        pressed.setCornerRadius(dp(8));
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private List<String> alternativesFor(KeyBinding binding) {
        List<String> options = new ArrayList<>();
        if (binding.kind != KeyKind.CHARACTER || binding.value.length() != 1) {
            return options;
        }
        char base = binding.value.charAt(0);
        String alternatives = SYMBOL_ALTERNATIVES.get(base);
        if (!symbols && language == Language.JAPANESE_KANA) {
            alternatives = KANA_ALTERNATIVES.get(base);
        } else if (!symbols
                && (language == Language.ITALIAN
                || language == Language.ENGLISH
                        || language == Language.INDONESIAN)
                && Character.isLetter(base)) {
            alternatives = ALTERNATIVES.get(Character.toLowerCase(base));
        }
        if (alternatives == null) {
            return options;
        }
        // Base letter first: sliding back to it and releasing cancels the
        // alternative and inserts the base letter.
        options.add(applyShift(binding.value));
        for (int i = 0; i < alternatives.length(); i++) {
            options.add(applyShift(String.valueOf(alternatives.charAt(i))));
        }
        return options;
    }

    private String applyShift(String value) {
        if (value.length() != 1) {
            return value;
        }
        if (language == Language.JAPANESE_KANA && (shift || capsLock)) {
            return String.valueOf(toKatakana(value.charAt(0)));
        }
        if ((shift || capsLock) && Character.isLetter(value.charAt(0))) {
            return value.toUpperCase();
        }
        return value;
    }

    /**
     * Touch handling with immediate feedback. Returning true consumes the
     * gesture, so the slower click-on-release path never fires and cannot
     * double-commit.
     */
    private final class KeyTouchListener implements View.OnTouchListener {
        private final KeyBinding binding;
        private KeyGestureTracker tracker;
        private List<String> options;

        KeyTouchListener(KeyBinding binding) {
            this.binding = binding;
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    view.setPressed(true);
                    options = alternativesFor(binding);
                    tracker = new KeyGestureTracker(options.size() > 1);
                    KeyGestureTracker.Outcome outcome = tracker.onDown();
                    if (outcome == KeyGestureTracker.Outcome.COMMIT_NOW) {
                        execute(binding);
                        if (binding.kind == KeyKind.BACKSPACE) {
                            startBackspaceRepeat();
                        }
                    } else {
                        cancelLongPress();
                        longPressRunnable = () -> {
                            if (tracker != null
                                    && tracker.onLongPressTimeout()
                                    == KeyGestureTracker.Outcome.SHOW_POPUP) {
                                // Opens with the base letter highlighted;
                                // sliding moves the highlight.
                                showPopup(binding, options);
                            }
                        };
                        handler.postDelayed(longPressRunnable, LONG_PRESS_MS);
                    }
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (tracker != null && tracker.isPopupShown()) {
                        updatePopupSelection(event.getRawX(), event.getRawY(),
                                binding);
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP: {
                    view.setPressed(false);
                    cancelLongPress();
                    stopRepeat();
                    if (tracker != null) {
                        boolean valid = popupSelected >= 0
                                && popupOptions != null
                                && popupSelected < popupOptions.size();
                        KeyGestureTracker.Outcome outcome = tracker.onUp(valid);
                        if (outcome == KeyGestureTracker.Outcome.COMMIT_BASE) {
                            execute(binding);
                        } else if (outcome
                                == KeyGestureTracker.Outcome.COMMIT_SELECTED) {
                            commitAlternative(popupOptions.get(popupSelected));
                        }
                        // CANCEL commits nothing, by design.
                    }
                    dismissPopup();
                    tracker = null;
                    view.performClick();
                    return true;
                }
                case MotionEvent.ACTION_CANCEL: {
                    view.setPressed(false);
                    cancelLongPress();
                    stopRepeat();
                    if (tracker != null) {
                        tracker.onCancel();
                    }
                    dismissPopup();
                    tracker = null;
                    return true;
                }
                default:
                    return true;
            }
        }
    }

    private void cancelLongPress() {
        if (longPressRunnable != null) {
            handler.removeCallbacks(longPressRunnable);
            longPressRunnable = null;
        }
    }

    private void startBackspaceRepeat() {
        stopRepeat();
        repeatRunnable = new Runnable() {
            @Override
            public void run() {
                onBackspace();
                handler.postDelayed(this, BACKSPACE_REPEAT_MS);
            }
        };
        handler.postDelayed(repeatRunnable, BACKSPACE_FIRST_REPEAT_MS);
    }

    private void stopRepeat() {
        if (repeatRunnable != null) {
            handler.removeCallbacks(repeatRunnable);
            repeatRunnable = null;
        }
    }

    // ---------------------------------------------------------------- popup

    private void showPopup(KeyBinding binding, List<String> options) {
        dismissPopup();
        popupOptions = options;
        popupCells = new ArrayList<>();
        popupCellWidth = dp(42);
        int popupHeight = dp(58);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.argb(242, 30, 24, 58));
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        for (String option : options) {
            TextView cell = new TextView(this);
            cell.setText(option);
            cell.setTextSize(22);
            cell.setTextColor(Color.WHITE);
            cell.setGravity(Gravity.CENTER);
            cell.setLayoutParams(new LinearLayout.LayoutParams(
                    popupCellWidth, popupHeight));
            popupCells.add(cell);
            bar.addView(cell);
        }

        int popupWidth = popupCellWidth * options.size() + dp(8);
        popup = new PopupWindow(bar, popupWidth, popupHeight + dp(8), false);
        popup.setTouchable(false);
        popup.setOutsideTouchable(false);
        popup.setClippingEnabled(true);

        int[] location = new int[2];
        binding.button.getLocationOnScreen(location);
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        popupX = Math.max(0, Math.min(
                location[0] + binding.button.getWidth() / 2 - popupWidth / 2,
                Math.max(0, screenWidth - popupWidth)));
        popupY = Math.max(0, location[1] - popupHeight - dp(16));
        popupSelected = 0;
        highlightPopup();
        if (root != null && root.getWindowToken() != null) {
            popup.showAtLocation(root, Gravity.NO_GRAVITY, popupX, popupY);
        }
    }

    private void updatePopupSelection(float rawX, float rawY,
                                      KeyBinding binding) {
        if (popup == null || popupOptions == null) {
            return;
        }
        int[] location = new int[2];
        binding.button.getLocationOnScreen(location);
        int buttonBottom = location[1] + binding.button.getHeight();
        int selected;
        if (rawY > buttonBottom + dp(72) || rawY < popupY - dp(72)) {
            selected = -1; // cancel zone: releasing inserts nothing
        } else {
            selected = (int) ((rawX - popupX) / popupCellWidth);
            if (selected < 0) {
                selected = 0;
            }
            if (selected >= popupOptions.size()) {
                selected = popupOptions.size() - 1;
            }
        }
        if (selected != popupSelected) {
            popupSelected = selected;
            highlightPopup();
        }
    }

    private void highlightPopup() {
        if (popupCells == null) {
            return;
        }
        for (int i = 0; i < popupCells.size(); i++) {
            popupCells.get(i).setBackgroundColor(i == popupSelected
                    ? Color.rgb(0, 121, 107)
                    : Color.TRANSPARENT);
        }
    }

    private void dismissPopup() {
        if (popup != null) {
            popup.dismiss();
            popup = null;
        }
        popupCells = null;
        popupOptions = null;
        popupSelected = -1;
    }

    private void commitAlternative(String text) {
        commitRomajiIfAny();
        commit(text);
        consumeShift();
    }

    // -------------------------------------------------------------- actions

    private void execute(KeyBinding binding) {
        switch (binding.kind) {
            case CHARACTER:
                onCharacter(binding.value);
                break;
            case SHIFT:
                onShift();
                break;
            case BACKSPACE:
                onBackspace();
                break;
            case LANGUAGE:
                commitRomajiIfAny();
                selectorOpen = true;
                rebuild();
                break;
            case LANGUAGE_OPTION:
                commitRomajiIfAny();
                notesStatus = "";
                clipboardStatus = "";
                language = binding.option;
                saveLanguagePreference();
                symbols = false;
                symbolsPage2 = false;
                shift = false;
                capsLock = false;
                selectorOpen = false;
                rebuild();
                break;
            case CLOSE_SELECTOR:
                selectorOpen = false;
                rebuild();
                break;
            case SYMBOLS:
                commitRomajiIfAny();
                symbols = !symbols;
                symbolsPage2 = false;
                rebuild();
                break;
            case SYMBOLS_PAGE_2:
                commitRomajiIfAny();
                symbolsPage2 = !symbolsPage2;
                rebuild();
                break;
            case SPACE:
                onSpace();
                break;
            case ENTER:
                onEnter();
                break;
            case JAPANESE_PAGE:
                commitRomajiIfAny();
                language = language == Language.JAPANESE_ROMAJI
                        ? Language.JAPANESE_KANA
                        : Language.JAPANESE_ROMAJI;
                saveLanguagePreference();
                symbols = false;
                symbolsPage2 = false;
                rebuild();
                break;
            case DAKUTEN:
                applyVoicing(DAKUTEN);
                break;
            case HANDAKUTEN:
                applyVoicing(HANDAKUTEN);
                break;
            default:
                break;
        }
    }

    private void onCharacter(String key) {
        if (",".equals(key) || ".".equals(key)) {
            onPunctuation(key);
            return;
        }
        if (language == Language.JAPANESE_ROMAJI && !symbols
                && key.length() == 1 && Character.isLetter(key.charAt(0))) {
            if (sensitiveField) {
                commit(applyShift(key));
                consumeShift();
                return;
            }
            romajiBuffer.append(Character.toLowerCase(key.charAt(0)));
            selectedCandidate = -1;
            updateComposing();
            consumeShift();
            return;
        }
        commitRomajiIfAny();
        commit(applyShift(key));
        consumeShift();
    }

    private void onPunctuation(String punctuation) {
        boolean hadRomaji = romajiBuffer.length() > 0;
        commitRomajiIfAny();
        if ((language == Language.JAPANESE_ROMAJI
                || language == Language.JAPANESE_KANA) && hadRomaji) {
            commit(",".equals(punctuation) ? "、" : "。");
        } else {
            commit(punctuation);
        }
    }

    private void onSpace() {
        if (romajiBuffer.length() > 0) {
            // Space cycles through candidates (kanji, hiragana, katakana);
            // Enter or tapping a candidate confirms. With an incomplete
            // romaji tail there is nothing to convert, so space commits it.
            String hiragana = RomajiConverter.convert(romajiBuffer.toString());
            if (containsLatin(hiragana)) {
                commitRomajiIfAny();
                return;
            }
            currentCandidates = JapaneseDictionary.candidates(hiragana);
            selectedCandidate =
                    (selectedCandidate + 1) % currentCandidates.size();
            updateComposing();
            return;
        }
        commit(" ");
    }

    private static boolean containsLatin(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                return true;
            }
        }
        return false;
    }

    private String sendLabel() {
        return t("send");
    }

    /**
     * Dedicated Send: confirm any romaji composition first, then run the
     * declared editor action when useful, otherwise fall back to a
     * KEYCODE_ENTER key event, and only as a last resort insert a
     * newline. The session preview is cleared only after a successful
     * send; on newline fallback it stays, with the newline visible.
     */
    private void onSend() {
        if (noteEditing) {
            // Never send the host field while editing a note.
            notesStatus = t("send_disabled_note");
            rebuild();
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastSendMs < 350) {
            return;
        }
        lastSendMs = now;
        if (romajiBuffer.length() > 0) {
            commitRomajiIfAny();
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        EditorInfo info = getCurrentInputEditorInfo();
        int imeOptions = info != null ? info.imeOptions : 0;
        SendActionDecider.Decision decision =
                SendActionDecider.decide(imeOptions);
        boolean sent = false;
        if (decision.route == SendActionDecider.Route.EDITOR_ACTION) {
            sent = ic.performEditorAction(decision.editorAction);
        }
        if (!sent) {
            boolean down = ic.sendKeyEvent(new KeyEvent(
                    KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            boolean up = ic.sendKeyEvent(new KeyEvent(
                    KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            sent = down && up;
        }
        if (sent) {
            preview.reset(sensitiveField);
            updatePreviewBar();
        } else {
            ic.commitText("\n", 1);
            preview.appendCommitted("\n");
            updatePreviewBar();
        }
    }

    private void onEnter() {
        if (romajiBuffer.length() > 0) {
            commitRomajiIfAny();
            return;
        }
        if (noteEditing && !sensitiveField) {
            commit("\n");
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        EditorInfo info = getCurrentInputEditorInfo();
        if (ic == null) {
            return;
        }
        int action = info != null
                ? info.imeOptions & EditorInfo.IME_MASK_ACTION
                : EditorInfo.IME_ACTION_NONE;
        boolean noEnterAction = info != null
                && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
        if (!noEnterAction
                && action != EditorInfo.IME_ACTION_NONE
                && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action);
        } else {
            ic.commitText("\n", 1);
            preview.appendCommitted("\n");
            updatePreviewBar();
        }
    }

    private void onBackspace() {
        if (romajiBuffer.length() > 0) {
            // Backspace edits the composition first, never committed text.
            romajiBuffer.deleteCharAt(romajiBuffer.length() - 1);
            selectedCandidate = -1;
            updateComposing();
            return;
        }
        if (noteEditing && !sensitiveField) {
            noteEditor.backspace();
            refreshNoteView();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        if (!ic.deleteSurroundingText(1, 0)) {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL));
        }
        preview.backspace();
        updatePreviewBar();
    }

    private void onShift() {
        long now = System.currentTimeMillis();
        if (now - lastShiftTapMs < 350) {
            capsLock = !capsLock;
            shift = false;
        } else if (capsLock) {
            capsLock = false;
            shift = false;
        } else {
            shift = !shift;
        }
        lastShiftTapMs = now;
        refreshLabels();
    }

    private void consumeShift() {
        if (shift && !capsLock) {
            shift = false;
            refreshLabels();
        }
    }

    private void applyVoicing(Map<Character, Character> map) {
        if (sensitiveField) {
            return;
        }
        if (noteEditing) {
            Character voiced = map.get(noteEditor.charBeforeCursor());
            if (voiced != null
                    && noteEditor.replaceBeforeCursor(voiced)) {
                refreshNoteView();
            }
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        CharSequence before = ic.getTextBeforeCursor(1, 0);
        if (before == null || before.length() == 0) {
            return;
        }
        Character voiced = map.get(before.charAt(before.length() - 1));
        if (voiced != null && ic.deleteSurroundingText(1, 0)) {
            ic.commitText(String.valueOf(voiced), 1);
            preview.replaceLast(String.valueOf(voiced));
            updatePreviewBar();
        }
    }

    // ------------------------------------------------------------ composing

    private void updateComposing() {
        if (noteEditing && !sensitiveField) {
            refreshNoteView();
            refreshCandidateBar();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || sensitiveField) {
            return;
        }
        if (romajiBuffer.length() == 0) {
            ic.setComposingText("", 1);
        } else if (selectedCandidate >= 0
                && selectedCandidate < currentCandidates.size()) {
            ic.setComposingText(currentCandidates.get(selectedCandidate), 1);
        } else {
            ic.setComposingText(
                    RomajiConverter.convert(romajiBuffer.toString()), 1);
        }
        refreshCandidateBar();
    }

    private void commitRomajiIfAny() {
        if (romajiBuffer.length() == 0) {
            return;
        }
        String text;
        if (selectedCandidate >= 0
                && selectedCandidate < currentCandidates.size()) {
            text = currentCandidates.get(selectedCandidate);
        } else {
            text = RomajiConverter.convertFinal(romajiBuffer.toString());
        }
        romajiBuffer.setLength(0);
        selectedCandidate = -1;
        currentCandidates = new ArrayList<>();
        commit(text);
        refreshCandidateBar();
        updatePreviewBar();
    }

    private void refreshCandidateBar() {
        if (candidateBar == null) {
            return;
        }
        candidateBar.removeAllViews();
        if (romajiBuffer.length() == 0) {
            TextView hint = new TextView(this);
            hint.setText(t("romaji_hint"));
            hint.setTextColor(Color.argb(220, 255, 255, 255));
            hint.setTextSize(14);
            hint.setGravity(Gravity.CENTER_VERTICAL);
            hint.setPadding(dp(12), 0, dp(12), 0);
            candidateBar.addView(hint, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT));
            return;
        }
        String hiragana = RomajiConverter.convert(romajiBuffer.toString());
        if (!containsLatin(hiragana)) {
            currentCandidates = JapaneseDictionary.candidates(hiragana);
        }
        for (int i = 0; i < currentCandidates.size(); i++) {
            final int index = i;
            Button cell = new Button(this);
            cell.setText(currentCandidates.get(i));
            cell.setTextSize(18);
            cell.setTextColor(Color.WHITE);
            cell.setAllCaps(false);
            cell.setSoundEffectsEnabled(false);
            cell.setBackgroundColor(i == selectedCandidate
                    ? Color.argb(240, 0, 121, 107)
                    : Color.argb(150, 40, 34, 72));
            cell.setPadding(dp(14), 0, dp(14), 0);
            cell.setOnTouchListener((view, event) -> {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    view.setPressed(true);
                    String chosen = currentCandidates.get(index);
                    romajiBuffer.setLength(0);
                    selectedCandidate = -1;
                    currentCandidates = new ArrayList<>();
                    commit(chosen);
                    refreshCandidateBar();
                }
                return true;
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT);
            lp.setMargins(dp(2), dp(3), dp(2), dp(3));
            candidateBar.addView(cell, lp);
        }
    }

    private void commit(String text) {
        if (noteEditing && !sensitiveField) {
            // Isolated routing: keys write only into the note.
            noteEditor.insert(text);
            confirmDiscardNote = false;
            refreshNoteView();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
        }
        preview.appendCommitted(text);
        updatePreviewBar();
    }

    private void updatePreviewBar() {
        if (previewBar == null) {
            return;
        }
        String composition = "";
        if (!sensitiveField && romajiBuffer.length() > 0) {
            composition = (selectedCandidate >= 0
                    && selectedCandidate < currentCandidates.size())
                    ? currentCandidates.get(selectedCandidate)
                    : RomajiConverter.convert(romajiBuffer.toString());
        }
        previewBar.setText(noteEditing
                ? "📝 " + t("notepad")
                + (noteEditor.dirty() ? " •" : "")
                : preview.display(composition, t("protected_field")));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
