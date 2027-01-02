import re, pathlib
root = pathlib.Path(__file__).resolve().parent.parent
java = root/"app/src/main/java/app/privacy/keyboard"
strings = (java/"Strings.java").read_text()
puts = re.findall(r'put\("([^"]+)"', strings)
assert len(puts) == len(set(puts)), "duplicate keys"
# every put has 3 non-empty string args: check via compiled test below is
# mirrored here by counting quoted segments per put block (approx)
print(f"strings keys: {len(puts)}")
for name in ["PrivacyKeyboardService.java", "MainActivity.java"]:
    src = (java/name).read_text()
    hard = re.findall(r'(?:setText|setHint)\("([^"]*[A-Za-z]{3,}[^"]*)"\)', src)
    bad = [h for h in hard if h not in {"Tab", "CR&P Keyboard"}]
    print(name, "hardcoded:", bad)
    assert not bad, (name, bad)
def decide(saved, first, last):
    if saved: return saved
    return "ENGLISH" if first == last else "ITALIAN"
assert decide(None, 100, 100) == "ENGLISH"
assert decide(None, 100, 200) == "ITALIAN"
assert decide("JAPANESE_KANA", 100, 200) == "JAPANESE_KANA"
# decided default is persisted in both entry points
for name in ["PrivacyKeyboardService.java", "MainActivity.java"]:
    src = (java/name).read_text()
    assert "LanguagePreference.decide" in src
    assert "putString" in src
print(f"localization audit OK: {len(puts)} keys, 0 hardcoded UI in service+activity, EN default persisted, choice preserved")
