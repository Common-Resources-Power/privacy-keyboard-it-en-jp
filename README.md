# CR&P Keyboard

Privacy-first Android keyboard (`InputMethodService`), currently in **beta** and distributed as a **debug-signed APK**, not a store release.

**Current beta:** [v1.29 prerelease](https://github.com/Common-Resources-Power/crp-keyboard/releases/tag/v1.29) — current version is shown on the main screen and in the language selector, confirmed on a physical device. v1.28 translation replacement was also confirmed on a physical device; not every editor or language has been device-tested.

## English

- Selectable keyboard/UI languages: **English (default on first install), Italiano, Japanese romaji, Japanese kana, and Bahasa Indonesia**. A saved language choice is preserved on upgrade.
- Encrypted clipboard and notepad; system clipboard is read or written only after an explicit tap.
- Translation preview before replacement. Offline translation is the default when available on the device.
- Online translation uses **MyMemory** only after explicit consent on every use. Detected proper names are masked locally before sending and restored afterwards; masking is heuristic and can miss or over-mask names.
- **Only declared permission: `INTERNET`**, used solely for confirmed online translation. No tracking, analytics, account, or advertising.
- Package: `app.privacy.keyboard`, version 1.29 (versionCode 30), minSdk 26, targetSdk 35.
- License: PolyForm Noncommercial 1.0.0; retain `LICENSE` and `NOTICE` and visibly credit Common Resources & Power. Commercial use requires separate written permission.

## Italiano

Tastiera Android privacy-first, attualmente in **beta** e distribuita come **APK firmato debug**, non come release store. Lingue selezionabili: **English (default alla prima installazione), Italiano, giapponese romaji, giapponese kana e Bahasa Indonesia**; la scelta salvata viene mantenuta negli aggiornamenti. Traduzione offline predefinita quando disponibile; traduzione online MyMemory solo con consenso esplicito a ogni uso e mascheramento euristico dei nomi prima dell'invio. **Unico permesso: `INTERNET`**, solo per la traduzione online confermata. Licenza PolyForm Noncommercial 1.0.0, con `LICENSE`/`NOTICE` e credito visibile a Common Resources & Power.

---

## Privacy

- **Unico permesso dichiarato nel manifest: `INTERNET`**, usato solo
  per la traduzione online che l'utente conferma esplicitamente a ogni
  uso. La traduzione è offline (sul dispositivo) per impostazione
  predefinita. Nessun `ACCESS_NETWORK_STATE` e nessun altro permesso.
- Nessun tracking, analytics, account o pubblicità; nessun invio di
  dati al di fuori della traduzione online confermata sopra.
- Nessuna dipendenza remota a runtime, nessun SDK di terze parti, codice non
  offuscato. A runtime usa solo il framework Android.
- Nessun suggerimento, correzione automatica, apprendimento o dizionario
  personale: non c'è nulla da disattivare perché non c'è nulla che registri.
- Il testo digitato non viene salvato su disco, preferenze o log.
- Campi password (testo, visibile, web e numerici): solo commit diretto,
  mai testo in composizione, nessuna lettura del contenuto.
- Nessun accesso a contatti, SMS, microfono, posizione o file.
- La clipboard di sistema viene letta **solo con tap esplicito**
  dell'utente (importa nella clipboard cifrata, Incolla appunti /
  Nuova nota da appunti, Incolla testo esterno in traduzione):
  nessuna lettura automatica, nessun monitoraggio, nessun listener,
  nessuna lettura periodica. Anche la scrittura negli appunti di
  sistema avviene solo su tocco esplicito (Copia/Taglia).

## Lingue e funzioni

- **Italiano / English**: QWERTY; pressione prolungata (280 ms) su una
  lettera apre un popup con le varianti accentate: scorrimento per
  evidenziare, rilascio per inserire, scorrimento lontano per annullare.
- **日本語**: due pagine commutabili dal tasto `かな` / `romaji`.
  - *Romaji*: conversione locale in hiragana con **barra dei candidati**
    kanji (es. `kanji` → 漢字, `nihongo` → 日本語, `gakkou` → 学校).
    Spazio cicla i candidati, Invio conferma, tocco su un candidato lo
    inserisce, backspace modifica prima la composizione, punteggiatura
    conferma e inserisce. Fallback hiragana e katakana sempre presenti.
    Dizionario artigianale locale di circa 350 voci scritto per questo
    progetto (nessun dato di terze parti, nessuna licenza di terze parti):
    copertura pratica di parole comuni, particelle, verbi e aggettivi
    frequenti, **non** un IME giapponese completo; le parole sconosciute
    ricadono su hiragana/katakana. Nessun apprendimento o cronologia.
  - *Kana diretto*: griglia gojūon hiragana, tasti ゛ e ゜ per dakuten e
    handakuten, Maiusc scrive in katakana.
- Cambio lingua con il tasto 🌐 nella riga inferiore: apre un selettore
  diretto Italiano / English / 日本語 romaji / 日本語 かな / Bahasa Indonesia.
- Maiusc monouso, doppio tocco per blocco maiuscole.
- Pagina simboli `?123` con numeri, punteggiatura comune e lettere accentate.
- Backspace con ripetizione tenendo premuto, spazio, invio che rispetta
  l'azione IME del campo (Invia, Cerca, Avanti…) o inserisce un a-capo.

## Identità del pacchetto

- applicationId: `app.privacy.keyboard`
- versionCode: 30, versionName: 1.29
- minSdk: 26, targetSdk: 35, compileSdk: 35
- Permessi: **solo `INTERNET`** (traduzione online confermata; offline predefinita)

## Build

### Con Gradle / Android Studio

Serve JDK 17 e Android SDK con platform 35 e build-tools 35.0.0.
Il progetto usa Android Gradle Plugin 8.7.3 e **nessuna dipendenza applicativa**.

```sh
gradle :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

In alternativa aprire la cartella in Android Studio e usare Run / Build APK.

### Senza Gradle (metodo usato per l'APK consegnato)

`build-manual.sh` compila con aapt2, ECJ (Eclipse Compiler for Java 3.38.0,
da Maven Central), d8, zipalign e apksigner dei build-tools Android 35.0.0,
contro `android.jar` della platform android-35. Con un JDK completo si può
sostituire ECJ con `javac -source 17 -target 17`.

```sh
export JAVA_HOME=/path/to/jdk-or-jre-17+
export BUILD_TOOLS=/path/to/android-sdk/build-tools/35.0.0
export ANDROID_JAR=/path/to/android-sdk/platforms/android-35/android.jar
export ECJ_JAR=/path/to/ecj-3.38.0.jar
./build-manual.sh
# APK: build/crp-keyboard-debug.apk
```

L'APK consegnato è **debug**, firmato con una chiave debug generata localmente
(alias `androiddebugkey`) ed è installabile direttamente
(`adb install crp-keyboard-debug.apk` o apertura del file sul dispositivo,
con le consuete conferme di sistema per l'installazione fuori da uno store).
Non è una release firmata per la distribuzione.

## Struttura

- `app/src/main/java/app/privacy/keyboard/PrivacyKeyboardService.java` — IME
- `app/src/main/java/app/privacy/keyboard/RomajiConverter.java` — romaji → hiragana
- `app/src/main/java/app/privacy/keyboard/KeyGestureTracker.java` — macchina a stati touch anti-doppio-commit
- `app/src/main/java/app/privacy/keyboard/MainActivity.java` — setup, versione corrente e campi di prova
- `app/src/main/java/app/privacy/keyboard/AppVersion.java` — lettura `versionName` dal pacchetto installato
- `app/src/main/res/xml/method.xml` — dichiarazione IME e sottotipi IT/EN/JA (il sottotipo ID non è ancora dichiarato in method.xml, anche se Bahasa Indonesia è selezionabile nell’app)

## Changelog

### 1.29 (versionCode 30)
- Current installed version is now clearly visible under the title on the main/setup screen and in the language selector heading. The value is read from the installed package (`versionName`), not hard-coded in the UI, and its label is localized in Italian, English, Japanese and Bahasa Indonesia.
- No keyboard, translation, masking, vault, permission, applicationId or data-format change. English remains the first-install default and a saved language choice is preserved.

### 1.28 (versionCode 29)
- Fixed translation deleted after replacement: safe verified
  operation order. All deletions and any DEL fallback complete
  in their own batch BEFORE insertion; commitText is always
  the last operation, no fallback/DEL after insertion.
  Partial deletion handled by measured residue length.
  Repeated identical phrases: occurrence ending at the cursor
  preferred. Source fully removed, translation present once.
- Regression tests: 12 + 7 cases (partial deletion, repeated
  phrases, lost selection/moved cursor, edited preview,
  external paste, commit-last order check); golden corpus
  28/28, language matrix 45/45, zero regressions. Translation replacement confirmed on a physical device; other editors/languages still require device testing.

### 1.27 (versionCode 28)
- Fixed incomplete source replacement after "Replace text":
  exact original span located via extracted text and selected
  before commit (moved cursor / lost selection), selection
  verified equal to the original, deleteSurroundingText
  result verified with DEL-per-code-point fallback for
  editors that ignore it, edited preview still removes the
  tracked original, external paste insert-only, result
  consumed before insertion (single insertion, no residue,
  no duplication). Note selection/whole note likewise.
- Regression tests extended to 12 replacement cases; golden
  corpus 28/28 and language matrix 45/45, zero regressions.
  Real-editor behavior still to confirm on device.

### 1.26 (versionCode 27)
- Verified all selectable languages: Italian, English,
  Japanese romaji, Japanese kana, Bahasa Indonesia. Per
  language: layout/characters/accents (long-press)/shift/
  symbols, selection, persisted choice, English default on
  first install, complete UI (124 keys IT/EN/JP/ID, no
  hardcoded/mixed fallback), translate source tags
  it/en/ja/ja/id and targets it/en/ja/es/fr/de/id, preview/
  replacement/insertion, name masking (IT/EN grammar;
  declared limit: Japanese/Indonesian names rely on the
  world list and capitalization where applicable), notepad
  and encrypted clipboard (language-independent).
- Language test matrix: tests/language_matrix.py, 45 cases,
  5 languages, all passed. Golden corpus 28/28, zero
  regressions vs 1.25 baseline. Real-device rendering per
  language still to confirm.

### 1.25 (versionCode 26)
- Surnames equal to common nouns: strong context
  (title/preposition/verb, name+surname) now wins over the
  common-noun stoplist (signor Casa, Mr House, Mario Casa),
  while bare common nouns stay unmasked.
- Golden corpus extended to 28 cases. Measured baseline:
  1.24 = 25/28 on the extended corpus (24/24 on previous
  cases), 1.25 = 28/28; zero regressions.
- Localization audit: 124 UI string keys in Italian, English,
  Japanese and Bahasa Indonesia (Strings.java), selectable
  UI language, no hardcoded UI text in keyboard service or
  MainActivity, no mixed fallback; MainActivity follows the
  chosen/default language; language names in their own language.
  Audit script: tests/localization_audit.py.
- English default on first installation, persisted
  immediately so it survives updates; existing language
  choice persisted (SharedPreferences) and preserved across
  updates; upgrades without a saved choice keep the previous
  Italian default (LanguagePreference.java).

### 1.24 (versionCode 25)
- Fix 1.23 regression: sentence-start capitalized common nouns
  before a verb (Cane, Dog, Casa, Sole, Cat, Gatto...) are no
  longer masked. IT/EN common-noun stoplist in
  GrammarContext.java restricts both the grammatical
  sentence-start rule and the capitalization heuristic, while
  plausible unknown names at sentence start are still detected.
- Golden corpus extended to 24 cases (6 new common-noun
  cases). Baseline comparison on the full corpus, measured
  by running each preserved implementation: 1.22 = 15/24,
  1.23 = 19/24, 1.24 = 24/24; zero regressions, no
  previous case worsened, no documented exceptions needed.

### 1.23 (versionCode 24)
- Local/offline grammatical analysis (Italian and English,
  GrammarContext.java): titles, prepositions, articles,
  pronouns, verbs before/after a name, conjunctions and
  name+surname sequences, integrated with the world name list
  and capitalization heuristic for ambiguous, lowercase and
  sentence-start names. Masking preview, placeholders,
  restoration and fallback unchanged.
- Golden corpus versioned: tests/golden-corpus-v1.tsv
  (18 cases: all 1.21-1.22 masking cases plus new grammatical
  cases; 1.20 replacement cases remain in
  tests/translate_replace_tests.py). Baseline comparison:
  1.22 baseline 12/18 on the full corpus, 8/8 on pre-1.23
  cases; 1.23 result 18/18, zero regressions, no documented
  exceptions needed. Runner: tests/GoldenCorpusTest.java.

### 1.22 (versionCode 23)
- Proper-name masking improved with an offline dictionary of
  769 common given names from many countries/languages
  (NameDictionary.java, ~11 KB source, no network, no extra
  permissions). Provenance/licence: curated in-project list
  compiled from general knowledge for this project; no
  third-party dataset was copied, individual given names are
  facts, and the compilation is released with the app source
  under the same terms as the rest of the code.
- Accent/case normalization (José=JOSE, Zoë=zoe); sentence-start
  and lowercase dictionary names detected; existing heuristic
  remains as fallback for names not in the list.
- False positives controlled: weekdays, months, common words
  excluded; ambiguous names (Grace, Hope, Bill, April...)
  masked only when capitalized (sufficient context).
- Masking preview, placeholders, restoration and fallback
  unchanged. Regression tests extended: international names,
  accents, sentence start, lowercase, false positives,
  repeated/multiple, altered/moved placeholders.

### 1.21 (versionCode 22)
- Automatic proper-name masking before ONLINE translation only:
  local heuristic detection (no manual selection), stable
  placeholders [[NOME_1]], masking preview shown at consent,
  names restored after translation even if placeholders were
  moved/altered; honest fallback appends names without losing
  text when reliable restoration is impossible. Offline
  translation and per-use online consent unchanged. Heuristic
  limits: uncommon names or sentence-start-only names may be
  missed; false positives excluded for weekdays/months/common
  words. Regression tests: tests/NameMaskerTest.java.

### 1.20 (versionCode 21)
- Fixed translation replacement bug: the original source text
  (selection or typed session text) is now replaced exactly, not
  appended after it. Original length is tracked even if the
  editable preview is modified; verified delete with DEL-key
  fallback for editors ignoring deleteSurroundingText. External
  pasted text still inserts without deleting unselected
  pre-existing text. Regression tests in
  tests/translate_replace_tests.py. Protected fields unchanged.

### 1.19 (versionCode 20)
- Translation source box is editable; explicit "Paste external
  text" button reads the system clipboard only on tap (no automatic
  reading). After pasting, the user can edit, translate and
  insert/replace with the existing preview flow. Protected/password
  fields unchanged: no paste, translation or text exposure.
  Per-use online consent and offline default unchanged. README
  corrected: system clipboard is read only on explicit user tap,
  with no automatic reading/monitoring.

### 1.18 (versionCode 19)
- Text corrections only, no new features: MainActivity IT/EN/JP
  no longer falsely claims no permissions/no network; it correctly
  declares the single INTERNET permission used only for confirmed
  online translation, with offline translation by default.
  Improved EN/JP calques and Italian terminology. README current
  permission statements corrected the same way (historical changelog
  entries refer to past versions).

### 1.17 (versionCode 18)
- Bahasa Indonesia added as translation target language with a
  clear label in the selector; offline and online support when
  the respective engine/provider allows it, honest fallback
  otherwise. Preview-before-replace and explicit per-use online
  consent unchanged. Same applicationId, signing and data.

### 1.16 (versionCode 17)
- Translate button (🌍): translates current text or selected
  portion (note selection, note, host selection, or session text),
  target language selector (it/en/ja/es/fr/de; Bahasa Indonesia id added in 1.17), always a preview
  before replacing, never automatic replacement.
- Offline by default via Android on-device translation
  (TranslationManager, API 31+) when available on the device;
  honest fallback message when unavailable, no fake translation.
- Online only with explicit consent at every use, after a clear
  warning that the text is sent to the external provider MyMemory
  (mymemory.translated.net); no API key/secret/credential in the
  package. Honest fallback if the provider is unavailable.
- Minimal indispensable permission declared explicitly: INTERNET
  only, solely for confirmed online translation. No other
  permissions, no tracking/account/analytics.
- Same applicationId, signing key and compatible data.

### 1.15 (versionCode 16)
- Brand themed icon: adaptive icon violet/teal with stylized
  keyboard and large CR&P lightning bolt, monochrome themed icon,
  round icon. Same applicationId, signing key, data and functions.
  Zero permissions, no network.

### 1.14 (versionCode 15)
- Renamed to CR&P Keyboard: launcher label, IME label and settings
  title updated; internal texts coherent with the new name.
- Same applicationId (app.privacy.keyboard), same signing key and
  compatible local data (vault files and Keystore alias unchanged),
  installs over 1.13. Zero permissions, no network.

### 1.13 (versionCode 14)

- **Popup ancorato davvero alla selezione**: corretto il sistema di
  coordinate (in 1.12 `showAtLocation` con coordinate raw schermo
  raddoppiava l'offset della finestra IME e il popup finiva sopra i
  tasti). Ora `showAsDropDown` ancorato alla vista nota con offset
  relativi calcolati da `PopupPlacement`: popup immediatamente sopra
  la porzione selezionata, o sotto se non c'è spazio, clampato ai
  bordi sinistro/destro.
- **Editor compatto**: intestazione su una riga, area nota ridotta,
  azioni da 48dp visibili senza scroll e senza area vuota. Con
  selezione: riga **Inserisci selezione / Salva come clip** (ripristinato
  e visibile) e riga **Salva / Inserisci nota / Scarta-Chiudi**. Senza
  selezione: **Incolla appunti / Salva** e **Inserisci nota /
  Scarta-Chiudi**. Nessun duplicato Copia/Incolla/Taglia fuori popup.
- Localizzazione IT/EN/JP, selezione, vault/clipboard, campi
  protetti e zero permessi invariati.

### 1.12 (versionCode 13)

- **Localizzazione integrale IT/EN/JP**: tutta l'interfaccia segue la
  lingua selezionata (romaji/kana = giapponese), una sola lingua alla
  volta senza etichette miste. Inventario completo in `Strings.java`:
  striscia superiore, Invia, editing, clipboard, elenco/editor note,
  pulsanti, intestazioni, stati vuoti, conferme, indicatore modifiche,
  messaggi, campo protetto, etichette screen reader e selettore
  lingua. Cambio lingua aggiorna subito i pannelli aperti senza
  perdere nota, selezione o modifiche. Schermata di setup localizzata
  secondo la lingua di sistema.
- **Popup selezione**: con porzione selezionata, al rilascio appare
  una piccola finestra flottante ancorata vicino al punto toccato,
  dentro schermo e sopra la selezione quando possibile, con sole
  opzioni **Copia / Incolla / Taglia** localizzate. Copia e Taglia
  scrivono negli appunti solo su tocco esplicito; Incolla sostituisce
  la selezione con limiti/errori localizzati e nessun troncamento.
  Popup chiuso da tocco fuori o azione completata. Rimossi duplicati:
  niente Copia/Annulla nella barra contestuale (restano Inserisci
  selezione e Salva come clip, non equivalenti al popup) e niente
  pulsante Incolla appunti quando la selezione è attiva (senza
  selezione resta il pulsante essenziale).
- Campi protetti: note/selezione/popup/copia/incolla/taglia
  disabilitati. Compatibilità vault 1.8–1.11 e clipboard, zero
  permessi, nessuna regressione.

### 1.11 (versionCode 12)

- **Selezione porzione nota**: nell'editor, long-press (350 ms) sul
  testo seleziona la parola/porzione, trascinamento estende/riduce la
  selezione con evidenziazione visiva, inversione direzione inclusa;
  tocco semplice posiziona il cursore e annulla la selezione; lo
  scorrimento del testo lungo resta possibile (il long-press si annulla
  se il dito si muove prima).
- Editor pulito senza selezione: sole quattro azioni Salva, Incolla
  appunti, Inserisci nota, Scarta/Chiudi. Solo con selezione attiva
  compare la barra contestuale: **Inserisci selezione** (solo porzione
  nel campo ospite, nessun invio automatico), **Copia** (appunti di
  sistema solo su tocco esplicito), **Salva come clip** (solo porzione
  nella clipboard cifrata), **Annulla selezione**.
- Digitazione/backspace/incolla con selezione sostituiscono la
  porzione selezionata; Salva aggiorna la stessa nota senza duplicato;
  indicatore modifiche non salvate corretto. Multilinea/link/a-capo,
  selezione parziale, inizio/fine nota e romaji in composizione
  gestiti (la composizione si conferma prima della selezione).
- Campi protetti: note/selezione/incolla disabilitati. Compatibilità
  vault 1.8–1.10 e clipboard, zero permessi, nessuna regressione.

### 1.10 (versionCode 11)

- **Editor nota essenziale**: con nota aperta restano solo quattro
  azioni — **Salva**, **Incolla appunti**, **Inserisci nota**,
  **Scarta/Chiudi** (con conferma se modifiche non salvate). Rimossi
  dalla schermata editor Inserisci selezione, Salva come clip e
  controlli selezione.
- Con nota aperta, editing/clipboard/Invia (e 📝) nella striscia
  superiore sono disabilitati visivamente e non attivi; barra editing
  e menu clipboard non si aprono sopra l'editor. Stato «Blocco note /
  Notepad» leggibile senza troncamento, indicatore modifiche non
  salvate visibile.
- Fuori editor invariati: elenco con ✎ Modifica, Nuova nota, Nuova
  nota da appunti, elimina con conferma, clipboard cifrata e nota da
  clip dai rispettivi pannelli, inserimento nota intera senza invio
  automatico, incolla solo esplicito, campi protetti esclusi,
  compatibilità vault 1.8/1.9 e clipboard. Zero permessi, nessuna
  regressione.

### 1.9 (versionCode 10)

- **Modifica nota salvata**: ogni nota nell'elenco ha azione esplicita
  «✎ Modifica»; riapre l'editor con testo completo e Salva aggiorna la
  stessa nota senza duplicarla, con data/ora aggiornate. Compatibilità
  vault note 1.8 e clipboard esistente.
- **Incolla appunti di sistema**: «Incolla appunti» nell'editor nota e
  «Nuova nota da appunti» nell'elenco. Lettura clipboard di sistema
  solo su tocco esplicito, mai automatica o monitoraggio. Inserimento
  al cursore o sostituzione selezione preservando esattamente
  messaggi, link e a-capo; salvataggio resta esplicito e cifrato.
  Appunti vuoti/non testuali o oltre il limite di 20.000 caratteri:
  messaggio chiaro e incolla rifiutato, nessun troncamento silenzioso.
  Limite Android/IME dichiarato: la lettura degli appunti da tastiera
  è consentita solo mentre la tastiera è attiva/in primo piano e può
  variare per versione Android e app ospite.
- Mantenuti incolla da clip cifrate, nota ↔ clip, inserimento
  nota/selezione senza invio automatico; campi protetti con note e
  incolla disabilitati. Zero permessi, nessuna regressione.

### 1.8 (versionCode 9)

- **Blocco note cifrato** 📝 nella striscia superiore: elenco con titolo
  dalla prima riga e data/ora, Nuova nota, nota da testo corrente di
  sessione o da clip esistente (solo su tocco esplicito), elimina
  singola con conferma.
- **Editor interno isolato**: mentre una nota è aperta i tasti scrivono
  solo nella nota, mai nel campo ospite; stato «Blocco note / Notepad»
  con indicatore modifiche non salvate, Salva esplicito, Scarta con
  conferma. IT/EN, simboli, spazio, a-capo, backspace, long-press,
  giapponese romaji/kana con candidati, frecce/inizio/fine/Delete/
  cancella parola/selezione dai controlli espliciti.
- **Azioni esplicite**: Inserisci nota intera o selezione nel campo
  ospite senza invio automatico (anteprima sessione azzerata), Salva
  come clip nella clipboard cifrata. ➤ Invia disattivato con nota
  aperta. Nessun salvataggio o invio automatico.
- **Sicurezza identica alla clipboard**: vault note separato e opaco
  `notes-vault.bin` in storage privato, titoli/testi/timestamp cifrati
  insieme, AES-256-GCM, IV generato dal cipher/Keystore mai dal
  chiamante, tag di integrità, scrittura atomica, `allowBackup=false`
  ed esclusione backup/trasferimento. **Stessa chiave Keystore della
  clipboard** (alias invariato) per compatibilità aggiornamento:
  separazione per file, non per chiave; clipboard esistente resta
  utilizzabile. Limiti: 50 note, 20.000 caratteri per nota; errori
  `KEYSTORE`/`CIPHER`/`STORAGE`/`VAULT_CORRUPT` non sensibili.
- Campi password/protetti/`IME_FLAG_NO_PERSONALIZED_LEARNING`: 📝
  disabilitato, note non apribili/inseribili. Zero permessi, niente
  rete/tracking/account/log/storage plaintext, nessuna dipendenza
  runtime. Logo, anteprima, clipboard, ➤ Invia, simboli/editing/
  numerico e lingue invariati.

### 1.7 (versionCode 8)

- **Simboli pagina 1/2**: pagina 1 numeri, `@#€$£%&-+()`, `*"':;!?/\=`;
  pagina 2 (`=\<`) `_~\`^|<>[]{}`, `«»“”‘’•…—–°`, `§¥©®™÷×±²³½`.
  Long-press: `,`→`<`, `.`→`>`/`…`/`•`, `-`→`—`/`–`/`_`, virgolette
  tipografiche, valute correlate, `0`→`°`. Rimossa la riga vocali
  accentate duplicata (long-press vocali resta).
- **Campi speciali automatici** da `EditorInfo.inputType`: tastierino
  numerico per numero/PIN, telefono (`+*#`), data/ora (`/: -`), con segni
  `+-*/=.,`; email/URL con `@ . / : - _` evidenti. Password/protetti:
  anteprima, clipboard ed editing di sistema disabilitati.
- **Editing essenziale**: pulsante ✎ apre barra compatta con frecce
  cursore, inizio/fine, Tab, Delete in avanti, cancella parola,
  Seleziona tutto/Copia/Taglia/Incolla di sistema solo su tocco
  esplicito, ⌄ Nascondi tastiera. Dopo editing esterno/selezione/incolla
  l'anteprima di sessione è azzerata per non mostrare testo non
  allineato. Nessuna lettura automatica di testo preesistente o clipboard
  (cancella parola calcola solo la lunghezza, senza salvare/mostrare).
  Swipe su spazio non implementato per non ritardare lo spazio immediato:
  frecce in barra editing.
- **Giapponese**: `、。` diretti nella riga inferiore, pagina simboli JP
  con `・「」『』？！〜¥ー…`; romaji/kana/dakuten/katakana/candidati
  invariati, dizionario locale limitato a 347 voci dichiarato.
- **Accessibilità**: etichette screen reader su tasti speciali e azioni
  editing, stato premuto immediato. Impostazioni rimandate dichiarate
  (nessuno storage di preferenze in questa versione); nascondi tastiera
  incluso. **Senza emoji, zero permessi**, niente vibrazione/suono/
  dettatura/GIF/traduzione/suggerimenti appresi.
- Logo, anteprima, clipboard cifrata con correzione IV, long-press, 🌐,
  ➤ Invia e stessa chiave debug invariati.

### 1.6 (versionCode 7)

- **Pulsante dedicato ➤ Invia / ➤ Send / ➤ 送信**: grande, teal, sempre
  visibile all'estremità destra della striscia di anteprima accanto a 📋,
  in layout IT/EN/romaji/kana/simboli, content description «Invia testo /
  Send text», distinto dal tasto ⏎ che resta per a-capo/conferma
  composizione. Comportamento: conferma prima l'eventuale composizione
  romaji (candidato selezionato o hiragana) nello stesso gesto; esegue
  l'azione IME dichiarata (Send/Search/Go/Done/Next) con
  `performEditorAction` quando utile; altrimenti fallback
  `KEYCODE_ENTER` down/up via `sendKeyEvent`, anche con
  `IME_FLAG_NO_ENTER_ACTION`; solo se anche il fallback fallisce inserisce
  a-capo. Anteprima di sessione azzerata solo dopo invio riuscito; se
  inserisce solo a-capo l'anteprima resta con ⏎ visibile. Protezione
  anti doppio invio per singolo tocco (commit su `ACTION_DOWN`, guardia
  350 ms). Campi protetti: invio secondo azione del campo, anteprima e
  clipboard restano protette. Limite reale: alcune app possono ignorare
  sia azione IME sia `KEYCODE_ENTER` e richiedere il loro pulsante
  interno; nessun invio universale promesso.
- Privacy, logo, anteprima, clipboard cifrata con correzione IV,
  long-press, selettore 🌐, giapponese e stessa chiave debug invariati.

### 1.5 (versionCode 6)

- **Correzione salvataggio clipboard su dispositivo.** Causa: la chiave
  Keystore è creata con cifratura randomizzata obbligatoria
  (`setRandomizedEncryptionRequired(true)`), che rifiuta un IV fornito dal
  chiamante in cifratura; la 1.4 passava un IV generato con `SecureRandom`
  tramite `GCMParameterSpec`, quindi il salvataggio falliva su Android pur
  passando i test JVM con chiave software. Correzione: in cifratura il
  cipher è inizializzato senza IV, l'IV casuale è generato da
  Keystore/cipher e recuperato con `cipher.getIV()` per il blob
  `IV || ciphertext`; in decifratura si usa l'IV salvato. Stesso alias
  chiave della 1.4 e stesso formato blob: chiave esistente compatibile.
  Un eventuale vault illeggibile dai tentativi falliti è segnalato come
  `VAULT_CORRUPT` senza crash; gli elementi precedenti sono irrecuperabili
  e il prossimo salvataggio crea un vault nuovo.
- **Diagnostica senza contenuti**: errori con categoria non sensibile
  (`KEYSTORE`, `CIPHER`, `STORAGE`, `VAULT_CORRUPT`); messaggi distinti per
  testo vuoto, duplicato, limite, vault non disponibile, cifratura e
  scrittura. Testi chiariti: «Salva testo corrente», successo «Salvato nella
  clipboard cifrata.», suggerimento romaji «romaji → hiragana/kanji ·
  spazio: candidato · invio: conferma» senza promettere conversione oltre
  il dizionario locale dichiarato.
- Vincoli e funzioni invariati; stessa chiave debug.

### 1.4 (versionCode 5)

- **Clipboard cifrata**: pulsante 📋 all'estremità destra della striscia di
  anteprima; menu sopra la tastiera con «Salva anteprima corrente»,
  «Importa da clipboard di sistema» (solo al tocco esplicito: nessun
  monitoraggio, listener o lettura periodica), elenco con anteprima breve,
  tocco per inserire nel campo, eliminazione singola e cancellazione totale
  con conferma a doppio tocco. Salvataggio solo esplicito, mai automatico;
  mai scrittura nella clipboard di sistema. Limiti: massimo 50 elementi,
  4.000 caratteri per elemento; superato il limite il salvataggio è rifiutato
  con messaggio; duplicato identico all'ultimo elemento ignorato.
- **Cifratura a riposo**: intero vault (testi e timestamp insieme) cifrato
  AES-256-GCM, chiave non esportabile in Android Keystore, IV casuale da
  96 bit a ogni scrittura, tag verificato in lettura, unico file opaco
  `clipboard-vault.bin` in storage interno privato. Nessun plaintext in
  file, log, preferenze, nomi file o errori. `allowBackup=false` più regole
  di esclusione da backup cloud e trasferimento device. File corrotto, tag
  non valido o chiave invalidata: elementi irrecuperabili, nessun crash,
  nessun plaintext mostrato. Disinstallazione, cancellazione dati o cambio
  firma possono rendere chiave e vault irrecuperabili.
- **Modello di minaccia onesto**: la cifratura a riposo protegge il file
  estratto e dalle altre app; non protegge un dispositivo sbloccato con menu
  aperto, root o analisi forense avanzata.
- **Campi protetti**: password/PIN/`IME_FLAG_NO_PERSONALIZED_LEARNING`:
  pulsante 📋 disabilitato, menu non apribile, contenuti non mostrati,
  nessun salvataggio o incolla; anteprima resta «🔒 Campo protetto».
- Logo, commit immediato, popup long-press, selettore 🌐, giapponese,
  anteprima sessione, privacy e stessa chiave debug invariati.

### 1.3 (versionCode 4)

- **Anteprima in tempo reale**: striscia sempre visibile sopra i tasti
  (due righe compatte: anteprima, poi barra candidati in romaji) che mostra
  solo il testo digitato tramite questa tastiera nella sessione corrente più
  la composizione/candidato selezionato; coda sempre visibile, inizio
  troncato con ellissi. Aggiornata a ogni tasto, backspace, long-press,
  cambio lingua e selezione candidato. Azzerata a cambio campo, chiusura
  tastiera e fine sessione. Solo memoria volatile: nessuno storage, log,
  cronologia, clipboard o esportazione. Non legge il contenuto preesistente
  del campo; spostamenti del cursore, selezioni o modifiche esterne possono
  rendere l'anteprima non allineata al campo (limite dichiarato).
- **Campi protetti**: password, PIN e campi con
  `IME_FLAG_NO_PERSONALIZED_LEARNING` mostrano solo «🔒 Campo protetto»,
  senza caratteri né lunghezza; in questi campi nessuna composizione o
  candidato, commit diretto.
- Logo, commit immediato, popup long-press, selettore 🌐, candidati kanji,
  privacy e stessa chiave debug invariati.

### 1.2 (versionCode 3)

- Background con logo Common Resources & Power (fulmine e rete circolare
  viola/teal su viola scuro), risorsa ottimizzata 1024×1024 JPEG circa 50 KB
  in `drawable-nodpi`, decodificata una volta e in cache, center-crop senza
  deformazione in portrait e landscape. Tasti scuri semitrasparenti con
  testo bianco, stato premuto teal opaco, popup e selettore lingua leggibili.
- Giapponese: conversione locale in kanji con barra dei candidati sopra la
  tastiera, spazio per ciclare, invio/tocco per confermare, fallback
  hiragana e katakana sempre presenti. Dizionario artigianale locale di
  circa 350 voci, nessun dato di terze parti. Campi password: nessuna
  composizione/candidati, commit diretto.
- Privacy e miglioramenti 1.1 invariati; stessa chiave debug.

### 1.1 (versionCode 2)

- Latenza: feedback visivo immediato e commit su `ACTION_DOWN` per i tasti
  senza alternative; niente più ciclo click-su-rilascio. Backspace cancella
  subito alla pressione, poi ripete. La tastiera non viene ricostruita a ogni
  tasto o cambio Maiusc: le etichette si aggiornano in place.
- Long-press con popup di scelta: tenendo premuta una lettera per 280 ms si
  apre sopra il tasto un popup con lettera base e varianti (es.
  a → à á â ä ã å æ ā); scorrimento per evidenziare, rilascio per inserire,
  scorrimento lontano per annullare senza inserire nulla. Un solo carattere
  per gesto, garantito da una macchina a stati testata (`KeyGestureTracker`).
  Con Maiusc le varianti sono maiuscole. Stesso principio per varianti kana
  piccole/voiced. Rimossa la riga separata delle vocali accentate.
- Cambio lingua evidente: tasto 🌐 con lingua corrente apre un selettore
  diretto (Italiano, English, 日本語 romaji, 日本語 かな) con stato
  selezionato e pulsante di chiusura; la barra spaziatrice indica la lingua.
- Privacy invariata: nessun permesso, nessuna dipendenza runtime.
- Firmato con la stessa chiave debug della 1.0: si installa sopra.

### 1.0 (versionCode 1)

- Prima versione: IME IT/EN/JP, nessun permesso, long-press con prima
  forma accentata diretta, cambio lingua a ciclo.

## License

PolyForm Noncommercial License 1.0.0. Retain `LICENSE` and `NOTICE` and visibly credit Common Resources & Power as producer. Commercial use requires separate written permission.
