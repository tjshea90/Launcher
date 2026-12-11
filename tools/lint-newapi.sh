#!/usr/bin/env bash
# lint-newapi.sh [--strict] REPORT.xml... - fail when a lint XML report holds a NewApi error (TASKS DS1 G4, DT1 F4/H4).
# Lint stays advisory (app/build.gradle.kts: abortOnError = false) EXCEPT this one check: compileSdk 36 and no desugaring (app minSdk 29, eleven 28, phoneguide 21),
# so a call above the minSdk that lint flags is a crash on an older device (the tablet is Android 10).
# A missing / empty report: a warning locally; with --strict (android.yml) an ERROR: in CI it means the report path or the toolchain changed and the gate would be dead in silence.
set -u
STRICT=0
if [ "${1:-}" = "--strict" ]; then STRICT=1; shift; fi
[ $# -gt 0 ] || set -- app/build/reports/lint-results-debug.xml
RC=0
for R in "$@"; do
  if [ ! -s "$R" ]; then
    if [ "$STRICT" = 1 ]; then echo "::error::lint report $R not found: the NewApi check could not run"; RC=1; else echo "::warning::lint report $R not found: the NewApi check could not run"; fi
    continue
  fi
  python3 -I - "$R" <<'PY' || RC=1
import sys, xml.etree.ElementTree as ET
root = ET.parse(sys.argv[1]).getroot()
bad = []
for i in root.iter("issue"):
    if i.get("id") == "NewApi" and (i.get("severity") or "").lower() in ("error", "fatal"):
        loc = i.find("location")
        where = (loc.get("file", "?") + ":" + loc.get("line", "?")) if loc is not None else "?"
        bad.append(where + "  " + (i.get("message") or ""))
for b in bad: print("::error::NewApi " + b)
print("lint NewApi errors in %s: %d" % (sys.argv[1], len(bad)))
sys.exit(1 if bad else 0)
PY
done
exit $RC
