import pathlib, re
root = pathlib.Path(__file__).resolve().parent.parent
java = root/"app/src/main/java/app/privacy/keyboard"
svc = (java/"PrivacyKeyboardService.java").read_text()
strings = (java/"Strings.java").read_text()
langs = {
 "ITALIAN":   dict(ui="IT", source='"it"', layout="qwertyuiop", selector="Italiano"),
 "ENGLISH":   dict(ui="EN", source='"en"', layout="qwertyuiop", selector="English"),
 "JAPANESE_ROMAJI": dict(ui="JP", source='"ja"', layout="qwertyuiop", selector="日本語 romaji"),
 "JAPANESE_KANA":   dict(ui="JP", source='"ja"', layout="あいうえおかきくけこ", selector="日本語 かな"),
 "INDONESIAN":dict(ui="ID", source='"id"', layout="qwertyuiop", selector="Bahasa Indonesia"),
}
cases = 0
for lang, exp in langs.items():
    checks = [
        (lang in svc, "enum"),
        (exp["selector"] in svc, "selector"),
        (exp["layout"] in svc, "layout"),
        (exp["source"] in svc, "source tag"),
        ("saveLanguagePreference" in svc, "persistence"),
        ("LanguagePreference.decide" in svc, "default EN"),
    ]
    for ok, name in checks:
        cases += 1
        assert ok, (lang, name)
    print(lang, "OK", len(checks), "checks")
# shared per-language features present once, language-independent
for token in ["ALTERNATIVES", "SYMBOLS_PAGE_1", "SYMBOLS_JAPANESE",
              "translate_replace", "NameMasker.mask", "notes_heading",
              "clipboard_heading", "protected_field"]:
    cases += 1
    assert token in svc or token in strings, token
# translate targets
for code in ['"it"','"en"','"ja"','"es"','"fr"','"de"','"id"']:
    cases += 1
    assert code in svc, code
print(f"language matrix OK: {cases} cases, 5 languages")
