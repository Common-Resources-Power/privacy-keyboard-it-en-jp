# Privacy Keyboard

Keyboard Android privacy-first (`InputMethodService`), installabile e
selezionabile nelle impostazioni di sistema.

## Licenza / License

Privacy Keyboard è utilizzabile, modificabile e redistribuibile solo per
scopi **non commerciali** ai sensi della
[PolyForm Noncommercial License 1.0.0](LICENSE). Ogni copia, redistribuzione,
versione modificata o lavoro derivato deve conservare `LICENSE` e `NOTICE` e
menzionare visibilmente **Common Resources & Power** come produttore. L'uso
commerciale richiede un'autorizzazione scritta separata di Common Resources &
Power.

Privacy Keyboard may be used, modified, and redistributed only for
**noncommercial** purposes under the
[PolyForm Noncommercial License 1.0.0](LICENSE). Every copy, redistribution,
modified version, or derivative work must retain `LICENSE` and `NOTICE` and
visibly credit **Common Resources & Power** as the producer. Commercial use
requires separate written permission from Common Resources & Power.

## Privacy

- **Nessun permesso dichiarato nel manifest.** In particolare niente
  `INTERNET` e niente `ACCESS_NETWORK_STATE`: l'app non può accedere alla rete.
- Nessun tracking, analytics, account, pubblicità o invio dati.
- Nessuna dipendenza remota a runtime, nessun SDK di terze parti, codice non
  offuscato. A runtime usa solo il framework Android.
- Nessun suggerimento, correzione automatica, apprendimento o dizionario
  personale: non c'è nulla da disattivare perché non c'è nulla che registri.
- Il testo digitato non viene salvato su disco, preferenze o log.
- Campi password (testo, visibile, web e numerici): solo commit diretto,
  mai testo in composizione, nessuna lettura del contenuto.
- Nessun accesso a contatti, SMS, microfono, posizione, file o clipboard.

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
  diretto Italiano / English / 日本語 romaji / 日本語 かな.
- Maiusc monouso, doppio tocco per blocco maiuscole.
- Pagina simboli `?123` con numeri, punteggiatura comune e lettere accentate.
- Backspace con ripetizione tenendo premuto, spazio, invio che rispetta
  l'azione IME del campo (Invia, Cerca, Avanti…) o inserisce un a-capo.

## Identità del pacchetto

- applicationId: `app.privacy.keyboard`
- versionCode: 8, versionName: 1.7
- minSdk: 26, targetSdk: 35, compileSdk: 35
- Permessi: **nessuno**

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
# APK: build/privacy-keyboard-debug.apk
```

L'APK consegnato è **debug**, firmato con una chiave debug generata localmente
(alias `androiddebugkey`) ed è installabile direttamente
(`adb install privacy-keyboard-debug.apk` o apertura del file sul dispositivo,
con le consuete conferme di sistema per l'installazione fuori da uno store).
Non è una release firmata per la distribuzione.

## Struttura

- `app/src/main/java/app/privacy/keyboard/PrivacyKeyboardService.java` — IME
- `app/src/main/java/app/privacy/keyboard/RomajiConverter.java` — romaji → hiragana
- `app/src/main/java/app/privacy/keyboard/KeyGestureTracker.java` — macchina a stati touch anti-doppio-commit
- `app/src/main/java/app/privacy/keyboard/MainActivity.java` — setup e campi di prova
- `app/src/main/res/xml/method.xml` — dichiarazione IME e sottotipi IT/EN/JA

## Changelog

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
