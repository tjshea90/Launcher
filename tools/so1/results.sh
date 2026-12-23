#!/bin/bash
# results.sh <run id>: fetch a FINISHED emulator run's job log to /tmp/log-<id>.txt, save its result block to research/so1-results/<id>.txt (run logs expire) and print the short form
cd "$(git -C "$(dirname "$0")" rev-parse --show-toplevel)" || exit 1
bash tools/so1/getlog.sh "$1"
awk '/===== RESULTS/{f=1} f' "/tmp/log-$1.txt" | sed -E 's/\| after:.*//' | cut -c1-420 > "research/so1-results/$1.txt"
grep -E 'SO |^FAIL|RESULTS:' "research/so1-results/$1.txt" | grep -vE "throttle|push ok|clear:|bench|device:" | cut -c1-300
