package app.privacy.keyboard;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Complete UI string inventory in Italian, English, Japanese and Indonesian.
 * Exactly one language is shown at a time, following the selected
 * keyboard language (Japanese romaji/kana modes use Japanese).
 * Proper names, the logo and layout characters are not strings here.
 */
final class Strings {

    enum Lang {
        IT, EN, JP, ID
    }

    private static final Map<String, String[]> TABLE = new LinkedHashMap<>();

    private static void put(String key, String it, String en, String jp,
            String id) {
        TABLE.put(key, new String[]{it, en, jp, id});
    }

    static {
        put("main_body",
                "Tastiera pensata per la privacy: nessun account, nessuno strumento di analisi, nessun suggerimento predittivo e nessun apprendimento da ciò che digiti. Il testo digitato viene salvato solo se lo salvi esplicitamente nella clipboard cifrata o nelle note.\n\nUnico permesso: INTERNET, usato solo per la traduzione online che confermi tu. La traduzione è offline (sul dispositivo) per impostazione predefinita.\n\nLingue: italiano, inglese e giapponese, con input in romaji, proposte di conversione in kanji sul dispositivo e pagina kana a input diretto.\n\n1. Attiva la tastiera nelle impostazioni.\n2. Selezionala come tastiera in uso.\n3. Provala nei campi qui sotto.",
                "A keyboard designed for privacy: no account, no analytics, no predictive suggestions, and it does not learn from what you type. Typed text is stored only when you explicitly save it to the encrypted clipboard or notes.\n\nOnly one permission: INTERNET, used solely for online translation that you confirm. Translation is offline (on-device) by default.\n\nLanguages: Italian, English, Japanese and Indonesian, with romaji input, on-device kanji conversion suggestions and a direct kana page.\n\n1. Enable the keyboard in Settings.\n2. Select it as your keyboard.\n3. Try it in the fields below.",
                "プライバシーを重視したキーボードです。アカウントや利用状況の解析はなく、予測変換や入力内容からの学習も行いません。入力したテキストが保存されるのは、暗号化クリップボードやメモに明示的に保存した場合だけです。\n\n権限は INTERNET のみで、確認したオンライン翻訳にだけ使用します。翻訳は既定でオフライン（端末内）です。\n\n言語：イタリア語、英語、日本語。日本語はローマ字入力からひらがな・漢字への端末内変換と、かなの直接入力ページを備えています。\n\n1. 設定でキーボードを有効にしてください。\n2. 使用するキーボードとして選択してください。\n3. 下の入力欄でお試しください。",
                "Keyboard yang dirancang untuk privasi: tanpa akun, tanpa analitik, tanpa saran prediktif, dan tidak belajar dari yang Anda ketik. Teks yang diketik hanya disimpan saat Anda menyimpannya secara eksplisit ke clipboard terenkripsi atau catatan.\n\nHanya satu izin: INTERNET, digunakan semata-mata untuk terjemahan online yang Anda konfirmasi. Terjemahan bersifat offline (di perangkat) secara default.\n\nBahasa: Italia, Inggris, Jepang, dan Indonesia, dengan input romaji, saran konversi kanji di perangkat, dan halaman kana langsung.\n\n1. Aktifkan keyboard di Pengaturan.\n2. Pilih sebagai keyboard Anda.\n3. Coba di kolom di bawah.");
        put("current_version", "Versione corrente: %s", "Current version: %s", "現在のバージョン：%s",
                "Versi saat ini: %s");
        put("main_enable", "1 · Attiva", "1 · Enable", "1 · 有効にする",
                "1 · Aktifkan");
        put("main_choose", "2 · Seleziona tastiera", "2 · Select keyboard", "2 · キーボードを選択",
                "2 · Pilih keyboard");
        put("main_test_hint", "Campo di prova", "Test field", "テスト入力欄",
                "Kolom uji");
        put("main_password_hint", "Campo password di prova", "Password test field", "パスワードのテスト欄",
                "Kolom uji kata sandi");
        put("editing_bar", "Barra editing", "Editing bar", "編集バー",
                "Bilah pengeditan");
        put("notepad", "Blocco note", "Notepad", "メモ帳",
                "Buku catatan");
        put("encrypted_clipboard", "Clipboard cifrata",
                "Encrypted clipboard", "暗号化クリップボード",
                "Clipboard terenkripsi");
        put("translate_paste_external", "Incolla testo esterno",
                "Paste external text", "外部テキストを貼り付け",
                "Tempel teks eksternal");
        put("translate_source_hint", "Testo da tradurre (modificabile)",
                "Text to translate (editable)",
                "翻訳するテキスト（編集可能）",
                "Teks yang akan diterjemahkan (dapat diedit)");
        put("translate_clear", "Cancella testo", "Clear text",
                "テキストを消去",
                "Hapus teks");
        put("translate_masked_preview",
                "Oscuramenti per invio online",
                "Masking for online sending",
                "オンライン送信時のマスキング",
                "Penyamaran untuk pengiriman online");
        put("translate_masked_done",
                "Nomi oscurati prima dell'invio online e reinseriti.",
                "Names masked before online sending and restored.",
                "名前はオンライン送信前にマスクされ復元されました。",
                "Nama disamarkan sebelum pengiriman online dan dipulihkan.");
        put("translate_masked_fallback",
                "Alcuni nomi non reinseribili con certezza: aggiunti in fondo, testo non perso.",
                "Some names could not be restored reliably: appended, no text lost.",
                "一部の名前を確実に復元できませんでした。末尾に追加し、テキストは失われていません。",
                "Beberapa nama tidak dapat dipulihkan dengan pasti: ditambahkan di akhir, teks tidak hilang.");
        put("translate", "Traduci", "Translate", "翻訳",
                "Terjemahkan");
        put("translate_heading", "🌍  Traduci", "🌍  Translate", "🌍  翻訳",
                "🌍  Terjemahkan");
        put("translate_target", "Lingua di destinazione",
                "Target language", "翻訳先の言語",
                "Bahasa tujuan");
        put("translate_offline", "Traduci offline (predefinita)",
                "Translate offline (default)", "オフライン翻訳（既定）",
                "Terjemahkan offline (default)");
        put("translate_online", "Traduci online…",
                "Translate online…", "オンライン翻訳…",
                "Terjemahkan online…");
        put("translate_online_warning",
                "Online: il testo verrà inviato al servizio esterno "
                        + "MyMemory (mymemory.translated.net). "
                        + "Confermi solo per questo uso?",
                "Online: the text will be sent to the external "
                        + "MyMemory service (mymemory.translated.net). "
                        + "Confirm for this use only?",
                "オンライン：テキストは外部サービス MyMemory "
                        + "(mymemory.translated.net) に送信されます。"
                        + "今回のみ確認しますか？",
                "Online: teks akan dikirim ke layanan eksternal MyMemory (mymemory.translated.net). Konfirmasi hanya untuk penggunaan ini?");
        put("translate_confirm_online", "Invia e traduci",
                "Send and translate", "送信して翻訳",
                "Kirim dan terjemahkan");
        put("translate_cancel", "Annulla", "Cancel", "キャンセル",
                "Batal");
        put("translate_preview", "Anteprima traduzione",
                "Translation preview", "翻訳プレビュー",
                "Pratinjau terjemahan");
        put("translate_replace", "Sostituisci testo",
                "Replace text", "テキストを置換",
                "Ganti teks");
        put("translate_close", "Chiudi", "Close", "閉じる",
                "Tutup");
        put("translate_no_text", "Nessun testo da tradurre.",
                "No text to translate.", "翻訳するテキストがありません。",
                "Tidak ada teks untuk diterjemahkan.");
        put("translate_offline_unavailable",
                "Traduzione offline non disponibile su questo "
                        + "dispositivo. Nessuna traduzione effettuata.",
                "Offline translation is not available on this "
                        + "device. No translation was made.",
                "この端末ではオフライン翻訳を利用できません。"
                        + "翻訳は行われていません。",
                "Terjemahan offline tidak tersedia di perangkat ini. Tidak ada terjemahan yang dibuat.");
        put("translate_online_unavailable",
                "Provider online non disponibile. Nessuna "
                        + "traduzione effettuata.",
                "Online provider unavailable. No translation "
                        + "was made.",
                "オンライン提供元を利用できません。"
                        + "翻訳は行われていません。",
                "Penyedia online tidak tersedia. Tidak ada terjemahan yang dibuat.");
        put("translate_working", "Traduzione in corso…",
                "Translating…", "翻訳中…",
                "Menerjemahkan…");
        put("send_text", "Invia testo", "Send text", "テキストを送信",
                "Kirim teks");
        put("send", "➤ Invia", "➤ Send", "➤ 送信",
                "➤ Kirim");
        put("close_note_first", "Chiudi o scarta la nota aperta prima.",
                "Close or discard the open note first.",
                "開いているメモを閉じるか破棄してください。",
                "Tutup atau buang catatan yang terbuka terlebih dahulu.");
        put("vault_unavailable", "Vault non disponibile (KEYSTORE).",
                "Vault unavailable (KEYSTORE).",
                "保管庫を利用できません（KEYSTORE）。",
                "Brankas tidak tersedia (KEYSTORE).");
        put("clipboard_heading", "📋  Clipboard cifrata (AES-256-GCM)",
                "📋  Encrypted clipboard (AES-256-GCM)",
                "📋  暗号化クリップボード（AES-256-GCM）",
                "📋  Clipboard terenkripsi (AES-256-GCM)");
        put("vault_corrupt_clipboard",
                "Vault illeggibile (VAULT_CORRUPT): elementi precedenti "
                        + "irrecuperabili; il prossimo salvataggio crea "
                        + "un vault nuovo.",
                "Unreadable vault (VAULT_CORRUPT): previous items are "
                        + "unrecoverable; the next save creates a new vault.",
                "保管庫を読み取れません（VAULT_CORRUPT）。以前の項目は"
                        + "復旧できず、次回の保存で新しい保管庫が作成されます。",
                "Brankas tidak terbaca (VAULT_CORRUPT): item sebelumnya tidak dapat dipulihkan; penyimpanan berikutnya membuat brankas baru.");
        put("save_current_text", "Salva testo corrente",
                "Save current text", "現在のテキストを保存",
                "Simpan teks saat ini");
        put("import_system_clipboard", "Importa da clipboard di sistema",
                "Import from system clipboard",
                "システムのクリップボードから取り込む",
                "Impor dari clipboard sistem");
        put("system_clipboard_empty",
                "Clipboard di sistema vuota o non leggibile.",
                "System clipboard is empty or unreadable.",
                "システムのクリップボードが空か読み取れません。",
                "Clipboard sistem kosong atau tidak terbaca.");
        put("clipboard_empty",
                "Nessun elemento salvato. Massimo %d elementi, %d "
                        + "caratteri ciascuno.",
                "No saved items. Up to %d items, %d characters each.",
                "保存された項目はありません。最大%d件、各%d文字まで。",
                "Tidak ada item tersimpan. Hingga %d item, %d karakter masing-masing.");
        put("note_from_clip_saved",
                "Nota creata da clip: salva esplicitamente.",
                "Note created from clip: save explicitly.",
                "クリップからメモを作成しました。明示的に保存してください。",
                "Catatan dibuat dari klip: simpan secara eksplisit.");
        put("item_deleted", "Elemento eliminato.", "Item deleted.",
                "項目を削除しました。",
                "Item dihapus.");
        put("delete_failed", "Eliminazione non riuscita (%s).",
                "Delete failed (%s).", "削除に失敗しました（%s）。",
                "Penghapusan gagal (%s).");
        put("confirm_delete_all", "Conferma: cancella tutti gli elementi",
                "Confirm: delete all items", "確認：すべての項目を削除",
                "Konfirmasi: hapus semua item");
        put("delete_all", "Cancella tutto", "Delete all", "すべて削除",
                "Hapus semua");
        put("confirm_delete_all_hint",
                "Tocca di nuovo per confermare la cancellazione di tutti "
                        + "gli elementi.",
                "Tap again to confirm deleting all items.",
                "もう一度タップするとすべての項目が削除されます。",
                "Ketuk lagi untuk mengonfirmasi penghapusan semua item.");
        put("all_deleted", "Tutti gli elementi cancellati.",
                "All items deleted.", "すべての項目を削除しました。",
                "Semua item dihapus.");
        put("close", "✕ Chiudi", "✕ Close", "✕ 閉じる",
                "✕ Tutup");
        put("saved_clipboard", "Salvato nella clipboard cifrata.",
                "Saved to the encrypted clipboard.",
                "暗号化クリップボードに保存しました。",
                "Disimpan ke clipboard terenkripsi.");
        put("duplicate_ignored",
                "Identico all'ultimo elemento: non duplicato.",
                "Identical to the last item: not duplicated.",
                "最後の項目と同じため、重複保存しませんでした。",
                "Identik dengan item terakhir: tidak diduplikasi.");
        put("nothing_current", "Niente da salvare: testo corrente vuoto.",
                "Nothing to save: current text is empty.",
                "保存するものがありません。現在のテキストが空です。",
                "Tidak ada yang disimpan: teks saat ini kosong.");
        put("too_long_clip", "Troppo lungo: massimo %d caratteri.",
                "Too long: up to %d characters.",
                "長すぎます。最大%d文字までです。",
                "Terlalu panjang: hingga %d karakter.");
        put("clipboard_full",
                "Clipboard piena: massimo %d elementi, elimina qualcosa "
                        + "prima.",
                "Clipboard full: up to %d items, delete something first.",
                "クリップボードが満杯です。最大%d件のため、先に削除してください。",
                "Clipboard penuh: hingga %d item, hapus sesuatu terlebih dahulu.");
        put("save_failed", "Salvataggio non riuscito (%s).",
                "Save failed (%s).", "保存に失敗しました（%s）。",
                "Penyimpanan gagal (%s).");
        put("notes_vault_unavailable",
                "Vault note non disponibile (KEYSTORE).",
                "Notes vault unavailable (KEYSTORE).",
                "メモの保管庫を利用できません（KEYSTORE）。",
                "Brankas catatan tidak tersedia (KEYSTORE).");
        put("notes_heading", "📝  Blocco note (AES-256-GCM)",
                "📝  Notepad (AES-256-GCM)", "📝  メモ帳（AES-256-GCM）",
                "📝  Buku catatan (AES-256-GCM)");
        put("vault_corrupt_notes",
                "Vault note illeggibile (VAULT_CORRUPT): note precedenti "
                        + "irrecuperabili; il prossimo salvataggio crea "
                        + "un vault nuovo.",
                "Unreadable notes vault (VAULT_CORRUPT): previous notes "
                        + "are unrecoverable; the next save creates a new "
                        + "vault.",
                "メモの保管庫を読み取れません（VAULT_CORRUPT）。以前のメモは"
                        + "復旧できず、次回の保存で新しい保管庫が作成されます。",
                "Brankas catatan tidak terbaca (VAULT_CORRUPT): catatan sebelumnya tidak dapat dipulihkan; penyimpanan berikutnya membuat brankas baru.");
        put("new_note", "＋ Nuova nota", "＋ New note", "＋ 新しいメモ",
                "＋ Catatan baru");
        put("note_from_current", "Nota da testo corrente",
                "Note from current text", "現在のテキストからメモ",
                "Catatan dari teks saat ini");
        put("current_text_empty", "Testo corrente di sessione vuoto.",
                "Current session text is empty.",
                "現在のセッションのテキストが空です。",
                "Teks sesi saat ini kosong.");
        put("note_from_current_saved",
                "Nota da testo corrente: salva esplicitamente.",
                "Note from current text: save explicitly.",
                "現在のテキストからメモを作成しました。明示的に保存してください。",
                "Catatan dari teks saat ini: simpan secara eksplisit.");
        put("new_note_from_clipboard", "Nuova nota da appunti",
                "New note from clipboard",
                "クリップボードから新しいメモ",
                "Catatan baru dari clipboard");
        put("notes_empty",
                "Nessuna nota salvata. Massimo %d note, %d caratteri "
                        + "ciascuna. Salvataggio solo esplicito.",
                "No saved notes. Up to %d notes, %d characters each. "
                        + "Explicit save only.",
                "保存されたメモはありません。最大%d件、各%d文字まで。"
                        + "保存は明示的な操作のみです。",
                "Tidak ada catatan tersimpan. Hingga %d catatan, %d karakter masing-masing. Hanya penyimpanan eksplisit.");
        put("edit_note", "✎ Modifica", "✎ Edit", "✎ 編集",
                "✎ Edit");
        put("edit_note_hint",
                "Modifica nota: Salva aggiorna la stessa nota, senza "
                        + "duplicarla.",
                "Editing note: Save updates the same note, without "
                        + "duplicating it.",
                "メモを編集中です。保存すると同じメモが更新され、重複しません。",
                "Mengedit catatan: Simpan memperbarui catatan yang sama, tanpa menduplikasinya.");
        put("confirm", "Conferma?", "Confirm?", "確認しますか？",
                "Konfirmasi?");
        put("confirm_delete_note_hint",
                "Tocca di nuovo per eliminare la nota.",
                "Tap again to delete the note.",
                "もう一度タップするとメモが削除されます。",
                "Ketuk lagi untuk menghapus catatan.");
        put("note_deleted", "Nota eliminata.", "Note deleted.",
                "メモを削除しました。",
                "Catatan dihapus.");
        put("notepad_heading", "📝  Blocco note", "📝  Notepad",
                "📝  メモ帳",
                "📝  Buku catatan");
        put("unsaved_changes", "● Modifiche non salvate",
                "● Unsaved changes", "● 未保存の変更",
                "● Perubahan belum disimpan");
        put("insert_selection", "Inserisci selezione",
                "Insert selection", "選択範囲を挿入",
                "Sisipkan pilihan");
        put("copy", "Copia", "Copy", "コピー",
                "Salin");
        put("cut", "Taglia", "Cut", "切り取り",
                "Potong");
        put("paste", "Incolla", "Paste", "貼り付け",
                "Tempel");
        put("selection_copied", "Selezione copiata negli appunti.",
                "Selection copied to the clipboard.",
                "選択範囲をクリップボードにコピーしました。",
                "Pilihan disalin ke clipboard.");
        put("selection_cut", "Selezione tagliata negli appunti.",
                "Selection cut to the clipboard.",
                "選択範囲をクリップボードに切り取りました。",
                "Pilihan dipotong ke clipboard.");
        put("copy_failed", "Copia non riuscita.", "Copy failed.",
                "コピーに失敗しました。",
                "Penyalinan gagal.");
        put("save_as_clip", "Salva come clip", "Save as clip",
                "クリップとして保存",
                "Simpan sebagai klip");
        put("save", "💾 Salva", "💾 Save", "💾 保存",
                "💾 Simpan");
        put("paste_clipboard", "Incolla appunti", "Paste clipboard",
                "クリップボードを貼り付け",
                "Tempel clipboard");
        put("insert_note", "Inserisci nota", "Insert note", "メモを挿入",
                "Sisipkan catatan");
        put("confirm_discard", "Conferma scarto", "Confirm discard",
                "破棄を確認",
                "Konfirmasi buang");
        put("discard_close", "Scarta/Chiudi", "Discard/Close",
                "破棄／閉じる",
                "Buang/Tutup");
        put("unsaved_discard_hint",
                "Modifiche non salvate: tocca di nuovo per scartarle.",
                "Unsaved changes: tap again to discard them.",
                "未保存の変更があります。もう一度タップすると破棄されます。",
                "Perubahan belum disimpan: ketuk lagi untuk membuangnya.");
        put("clipboard_empty_nothing",
                "Appunti vuoti o non testuali: niente da incollare.",
                "Clipboard empty or non-textual: nothing to paste.",
                "クリップボードが空かテキストではないため、貼り付けできません。",
                "Clipboard kosong atau bukan teks: tidak ada yang ditempel.");
        put("clipboard_too_long_note",
                "Appunti troppo lunghi: la nota supererebbe %d "
                        + "caratteri. Incolla rifiutato, nessun "
                        + "troncamento.",
                "Clipboard too long: the note would exceed %d "
                        + "characters. Paste rejected, no truncation.",
                "クリップボードが長すぎます。メモが%d文字を超えるため、"
                        + "貼り付けを拒否しました。切り捨ては行いません。",
                "Clipboard terlalu panjang: catatan akan melebihi %d karakter. Tempel ditolak, tanpa pemotongan.");
        put("pasted_into_note",
                "Appunti incollati nella nota: salvataggio esplicito e "
                        + "cifrato con Salva.",
                "Clipboard pasted into the note: save explicitly and "
                        + "encrypted with Save.",
                "クリップボードをメモに貼り付けました。保存で明示的に"
                        + "暗号化して保存してください。",
                "Clipboard ditempel ke catatan: simpan secara eksplisit dan terenkripsi dengan Simpan.");
        put("clipboard_empty_no_note",
                "Appunti vuoti o non testuali: nessuna nota creata.",
                "Clipboard empty or non-textual: no note created.",
                "クリップボードが空かテキストではないため、メモを作成しませんでした。",
                "Clipboard kosong atau bukan teks: tidak ada catatan yang dibuat.");
        put("clipboard_too_long_max",
                "Appunti troppo lunghi: massimo %d caratteri per nota. "
                        + "Nessun troncamento.",
                "Clipboard too long: up to %d characters per note. "
                        + "No truncation.",
                "クリップボードが長すぎます。メモは最大%d文字までです。"
                        + "切り捨ては行いません。",
                "Clipboard terlalu panjang: hingga %d karakter per catatan. Tanpa pemotongan.");
        put("note_from_clipboard_check",
                "Nota da appunti: controlla e salva esplicitamente.",
                "Note from clipboard: check and save explicitly.",
                "クリップボードからのメモです。確認して明示的に保存してください。",
                "Catatan dari clipboard: periksa dan simpan secara eksplisit.");
        put("write_note_hint", "▏ Scrivi la nota…", "▏ Write the note…",
                "▏ メモを入力…",
                "▏ Tulis catatan…");
        put("note_saved", "Nota salvata nel vault cifrato.",
                "Note saved to the encrypted vault.",
                "メモを暗号化保管庫に保存しました。",
                "Catatan disimpan ke brankas terenkripsi.");
        put("note_empty", "Nota vuota: niente da salvare.",
                "Empty note: nothing to save.",
                "メモが空のため、保存するものがありません。",
                "Catatan kosong: tidak ada yang disimpan.");
        put("note_too_long", "Nota troppo lunga: massimo %d caratteri.",
                "Note too long: up to %d characters.",
                "メモが長すぎます。最大%d文字までです。",
                "Catatan terlalu panjang: hingga %d karakter.");
        put("notepad_full", "Blocco note pieno: massimo %d note.",
                "Notepad full: up to %d notes.",
                "メモ帳が満杯です。最大%d件までです。",
                "Buku catatan penuh: hingga %d catatan.");
        put("no_selection", "Nessuna selezione attiva.",
                "No active selection.", "選択範囲がありません。",
                "Tidak ada pilihan aktif.");
        put("note_empty_insert", "Nota vuota: niente da inserire.",
                "Empty note: nothing to insert.",
                "メモが空のため、挿入するものがありません。",
                "Catatan kosong: tidak ada yang disisipkan.");
        put("host_unavailable", "Campo ospite non disponibile.",
                "Host field unavailable.", "入力欄を利用できません。",
                "Kolom host tidak tersedia.");
        put("inserted_no_send",
                "Inserito nel campo, senza invio automatico.",
                "Inserted into the field, without automatic sending.",
                "入力欄に挿入しました。自動送信はしていません。",
                "Disisipkan ke kolom, tanpa pengiriman otomatis.");
        put("language_heading", "🌐  Lingua", "🌐  Language", "🌐  言語",
                "🌐  Bahasa");
        put("cursor_left", "Cursore sinistra", "Cursor left",
                "カーソルを左へ",
                "Kursor kiri");
        put("cursor_right", "Cursore destra", "Cursor right",
                "カーソルを右へ",
                "Kursor kanan");
        put("start", "Inizio", "Start", "行頭",
                "Awal");
        put("end", "Fine", "End", "行末",
                "Akhir");
        put("delete_forward", "Cancella avanti", "Delete forward",
                "前方削除",
                "Hapus ke depan");
        put("delete_word_label", "⌫ parola", "⌫ word", "⌫ 単語",
                "⌫ kata");
        put("delete_word", "Cancella parola", "Delete word", "単語を削除",
                "Hapus kata");
        put("select_label", "Seleziona", "Select", "選択",
                "Pilih");
        put("select_all", "Seleziona tutto", "Select all", "すべて選択",
                "Pilih semua");
        put("hide_label", "⌄ Nascondi", "⌄ Hide", "⌄ 隠す",
                "⌄ Sembunyikan");
        put("hide_keyboard", "Nascondi tastiera", "Hide keyboard",
                "キーボードを隠す",
                "Sembunyikan keyboard");
        put("shift", "Maiuscole", "Shift", "シフト",
                "Shift");
        put("backspace", "Cancella", "Backspace", "削除",
                "Backspace");
        put("language", "Lingua", "Language", "言語",
                "Bahasa");
        put("symbols_or_letters", "Simboli o lettere",
                "Symbols or letters", "記号／文字",
                "Simbol atau huruf");
        put("more_symbols", "Altri simboli", "More symbols",
                "その他の記号",
                "Simbol lainnya");
        put("space", "Spazio", "Space", "空白",
                "Spasi");
        put("enter", "Invio a capo", "Enter", "改行",
                "Enter");
        put("romaji_or_kana", "Romaji o kana", "Romaji or kana",
                "ローマ字／かな",
                "Romaji atau kana");
        put("send_disabled_note",
                "Blocco note aperto: Invia disattivato. Salva o "
                        + "inserisci esplicitamente.",
                "Notepad open: Send disabled. Save or insert "
                        + "explicitly.",
                "メモ帳が開いているため送信は無効です。明示的に保存または"
                        + "挿入してください。",
                "Buku catatan terbuka: Kirim dinonaktifkan. Simpan atau sisipkan secara eksplisit.");
        put("romaji_hint",
                "romaji → hiragana/kanji · spazio: candidato · invio: "
                        + "conferma",
                "romaji → hiragana/kanji · space: candidate · enter: "
                        + "confirm",
                "ローマ字 → ひらがな／漢字・空白：候補・改行：確定",
                "romaji → hiragana/kanji · spasi: kandidat · enter: konfirmasi");
        put("protected_field", "🔒 Campo protetto", "🔒 Protected field",
                "🔒 保護された入力欄",
                "🔒 Kolom terlindungi");
        put("untitled_note", "Nota senza titolo", "Untitled note",
                "無題のメモ",
                "Catatan tanpa judul");
        put("space_italian", "Italiano", "Italian", "イタリア語",
                "Italia");
        put("space_english", "Inglese", "English", "英語",
                "Inggris");
    }

    private Strings() {
    }

    static String get(Lang lang, String key) {
        String[] values = TABLE.get(key);
        if (values == null) {
            return key;
        }
        return values[lang.ordinal()];
    }

    static java.util.Set<String> keys() {
        return TABLE.keySet();
    }

    static boolean isComplete() {
        for (String[] values : TABLE.values()) {
            if (values.length != 4) {
                return false;
            }
            for (String value : values) {
                if (value == null || value.trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
