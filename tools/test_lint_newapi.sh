#!/usr/bin/env bash
# test_lint_newapi.sh - self-test of tools/lint-newapi.sh (TASKS DS1 G4): a NewApi ERROR fails, a NewApi warning, other ids and a missing report pass.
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
rm -rf "$T"
echo "test_lint_newapi: $PASS passed, $FAIL failed"
[ "$FAIL" = 0 ]
