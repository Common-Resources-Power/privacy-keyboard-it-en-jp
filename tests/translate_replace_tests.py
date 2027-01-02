# Regression tests for translation replacement (logic mirror of
# TranslateReplaceDecider + source checks).
import pathlib
src = pathlib.Path("app/src/main/java/app/privacy/keyboard/PrivacyKeyboardService.java").read_text()
assert "translateOriginal = translateSource" in src
assert "ic.deleteSurroundingText(originalLength, 0)" in src
assert "getExtractedText" in src
assert "setSelection" in src
assert "KEYCODE_DEL" in src  # fallback
assert "translateOriginal = \"\";" in src  # external paste

def decide(mode, orig_len, sel_active):
    if mode == 4 or orig_len <= 0: return "insert"
    if mode in (0, 2) and sel_active: return "commit-replaces"
    return "delete-original"

def apply(host, mode, original, edited_preview, result, sel_active=False):
    action = decide(mode, len(original), sel_active)
    if action == "delete-original":
        # delete exactly original length, not edited preview length
        assert host.endswith(original), host
        host = host[:-len(original)]
    elif action == "commit-replaces":
        assert host.endswith(original)
        host = host[:-len(original)]
    return host + result

# session text replaced, not appended
assert apply("ciao mondo", 3, "ciao mondo", "ciao mondo", "hello world") == "hello world"
# preview edited shorter/longer: original still fully removed
assert apply("prefix ciao mondo", 3, "ciao mondo", "ciao", "hello") == "prefix hello"
assert apply("ciao", 3, "ciao", "ciao mondo lungo", "hello") == "hello"
# host selection still active
assert apply("xx ciao", 2, "ciao", "ciao", "hello", True) == "xx hello"
# host selection lost: delete original span
assert apply("xx ciao", 2, "ciao", "ciao!", "hello", False) == "xx hello"
# external paste: insert only, pre-existing untouched
assert apply("testo esistente ", 4, "", "externo", "external") == "testo esistente external"
print("translate replace regression tests OK")

# 1.27 extended cases (logic mirror)
def apply_host(host, cursor, original, result, delete_works=True):
    # exact span search (moved cursor / lost selection)
    found = host.rfind(original, 0, max(cursor, 1)) if cursor else -1
    if found < 0: found = host.find(original)
    if found >= 0:
        return host[:found] + result + host[found+len(original):]
    # delete-before-cursor with verified DEL fallback
    before = host[:cursor]
    if delete_works:
        before = before[:-len(original)] if len(before) >= len(original) else ""
    else:
        # editor ignores deleteSurroundingText: DEL per code point
        for _ in range(len(original)):
            before = before[:-1]
    return before + result + host[cursor:]

cases = [
    # session text
    apply_host("ciao mondo", 10, "ciao mondo", "hello world") == "hello world",
    # selected text mid-host
    apply_host("xx ciao yy", 7, "ciao", "hello") == "xx hello yy",
    # cursor moved away, selection lost
    apply_host("ciao mondo fine", 15, "ciao mondo", "hello world") == "hello world fine",
    # edited preview: original still removed fully
    apply_host("prefix ciao mondo", 17, "ciao mondo", "hello") == "prefix hello",
    # editor ignores deleteSurroundingText, original not found as span
    apply_host("abcdefghij", 10, "abcdefghij", "X", delete_works=False) == "X",
    # no residue, no duplication: result appears once
    apply_host("ciao", 4, "ciao", "hello").count("hello") == 1,
    # external paste insert-only already covered above
]
assert all(cases), cases
print(f"translate replace extended OK: {len(cases)+6} cases")

# 1.28: safe order - all deletions before insertion, commit last
src = pathlib.Path("app/src/main/java/app/privacy/keyboard/PrivacyKeyboardService.java").read_text()
body = src[src.index("private void replaceInHost"):src.index("private int residueLength")]
assert body.rindex("KEYCODE_DEL") < body.rindex("commitText"), "DEL after commit"
assert body.rindex("deleteSurroundingText") < body.rindex("commitText")
assert "residueLength" in src

def apply_ordered(host, cursor, original, result, partial=0):
    ops = []
    # deletion phase (partial = chars editor actually deletes)
    before, after = host[:cursor], host[cursor:]
    deleted = min(partial if partial else len(original), len(original))
    before = before[:len(before)-deleted] if deleted else before
    ops.append("delete")
    residue = len(original) - deleted
    if residue > 0:
        before = before[:len(before)-residue]
        ops.append("del-fallback")
    ops.append("commit")
    assert ops[-1] == "commit" and "del-fallback" not in ops[ops.index("commit"):]
    return before + result + after

cases128 = [
    apply_ordered("ciao mondo", 10, "ciao mondo", "hello world") == "hello world",
    # partial deletion: residue removed before insertion
    apply_ordered("ciao mondo", 10, "ciao mondo", "hello", partial=4) == "hello",
    # repeated identical phrases: only the cursor occurrence replaced
    apply_host("ciao ciao", 9, "ciao", "hello") == "ciao hello",
    # selection lost / cursor moved
    apply_host("ciao mondo fine", 15, "ciao mondo", "hello world") == "hello world fine",
    # edited preview
    apply_host("prefix ciao mondo", 17, "ciao mondo", "hello") == "prefix hello",
    # external paste insert-only
    apply("testo esistente ", 4, "", "externo", "external") == "testo esistente external",
    # translation present exactly once, not deleted after
    apply_ordered("ciao", 4, "ciao", "hello").count("hello") == 1,
]
assert all(cases128), cases128
print(f"translate replace 1.28 OK: {len(cases128)} cases, commit last")
