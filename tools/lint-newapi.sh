#!/usr/bin/env bash
# lint-newapi.sh REPORT.xml - fail when the lint XML report holds a NewApi error (TASKS DS1 G4).
# Lint stays advisory (app/build.gradle.kts: abortOnError = false) EXCEPT this one check: minSdk 29, compileSdk 36 and no desugaring,
# so a call to an API above 29 that lint flags is a crash on the tablet (Android 10). Missing report = a warning, never a pass in silence.
set -u
R="${1:-app/build/reports/lint-results-debug.xml}"
if [ ! -s "$R" ]; then echo "::warning::lint report $R not found: the NewApi check could not run"; exit 0; fi
python3 -I - "$R" <<'PY'
import sys, xml.etree.ElementTree as ET
root = ET.parse(sys.argv[1]).getroot()
bad = []
for i in root.iter("issue"):
    if i.get("id") == "NewApi" and (i.get("severity") or "").lower() in ("error", "fatal"):
        loc = i.find("location")
        where = (loc.get("file", "?") + ":" + loc.get("line", "?")) if loc is not None else "?"
        bad.append(where + "  " + (i.get("message") or ""))
for b in bad: print("::error::NewApi " + b)
print("lint NewApi errors: %d" % len(bad))
sys.exit(1 if bad else 0)
PY
