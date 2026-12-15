# GO1 - Launcher speed A/B on an Android 10 Go emulator (2026-12-15) - DRAFT, being filled in

Tj (2026-12-15 05:21Z, verbatim): "Start a github runner with an android 10 go emulator which matches my tablet specs as much as possible and install the launcher app from my github repo. Do extensive a/b testing and logging. Experiment with different viable ways to speed up any part of the launcher and improve the code efficiency by testing different settings, different code, etc. Build a report with any verified improvements based on data from the emulator"
Tj (05:32Z): "The testing may take as long as needed"

How to rerun: `emulator.yml`, ref = branch, inputs `sections=gb`, `device=go` (optional `exp=<switches>` for a code variant, `shots=true`). Section code: `tools/gb_section.sh` (research, ZERO checks); frame parser `tools/gb_frames.py`; trace parser `tools/gb_trace.py`. Each run writes `gb-raw.csv` (every sample) and `gb-summary.txt` (median/min/max/n) and prints them as `INFO GB` lines in the job log.

(results below)
