#!/usr/bin/env bash
# test_lint_newapi.sh - self-test of tools/lint-newapi.sh (TASKS DS1 G4, DT1 F4/H4): a NewApi ERROR fails, a NewApi warning and other ids pass, a missing report warns locally and FAILS with --strict, several reports are all read.
set -u
D="$(cd "$(dirname "$0")/.." && pwd)"; T="$(mktemp -d)"; PASS=0; FAIL=0
check() { if eval "$2"; then PASS=$((PASS+1)); else FAIL=$((FAIL+1)); echo "FAIL: $1"; fi; }
cat > "$T/bad.xml" <<'X'
<issues format="6"><issue id="NewApi" severity="Error" message="Call requires API level 30"><location file="A.java" line="7"/></issue></issues>
X
cat > "$T/ok.xml" <<'X'
<issues format="6"><issue id="NewApi" severity="Warning" message="x"><location file="A.java" line="1"/></issue><issue id="UnusedResources" severity="Error" message="y"/></issues>
X
bash "$D/tools/lint-newapi.sh" "$T/bad.xml" >/dev/null 2>&1; check "a NewApi error fails" '[ $? -ne 0 ]'
O="$(bash "$D/tools/lint-newapi.sh" "$T/bad.xml" 2>&1)"; check "the error names the file and line" 'printf "%s" "$O" | grep -q "A.java:7"'
bash "$D/tools/lint-newapi.sh" "$T/ok.xml" >/dev/null 2>&1; check "warnings and other ids pass" '[ $? -eq 0 ]'
O="$(bash "$D/tools/lint-newapi.sh" "$T/none.xml" 2>&1)"; RC=$?; check "a missing report warns and passes" '[ $RC -eq 0 ] && printf "%s" "$O" | grep -q warning'
O="$(bash "$D/tools/lint-newapi.sh" --strict "$T/none.xml" 2>&1)"; RC=$?; check "--strict: a missing report fails" '[ $RC -ne 0 ] && printf "%s" "$O" | grep -q error'
: > "$T/empty.xml"; bash "$D/tools/lint-newapi.sh" --strict "$T/empty.xml" >/dev/null 2>&1; check "--strict: an empty report fails" '[ $? -ne 0 ]'
bash "$D/tools/lint-newapi.sh" --strict "$T/ok.xml" >/dev/null 2>&1; check "--strict: a clean report passes" '[ $? -eq 0 ]'
bash "$D/tools/lint-newapi.sh" --strict "$T/ok.xml" "$T/bad.xml" >/dev/null 2>&1; check "several reports: an error in the second fails" '[ $? -ne 0 ]'
bash "$D/tools/lint-newapi.sh" --strict "$T/ok.xml" "$T/none.xml" >/dev/null 2>&1; check "several reports: a missing second fails with --strict" '[ $? -ne 0 ]'
bash "$D/tools/lint-newapi.sh" --strict "$T/ok.xml" "$T/ok.xml" >/dev/null 2>&1; check "several clean reports pass" '[ $? -eq 0 ]'
rm -rf "$T"
echo "test_lint_newapi: $PASS passed, $FAIL failed"
[ "$FAIL" = 0 ]
