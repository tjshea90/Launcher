#!/bin/bash
R=repos/tjshea90/launcher/actions
J=$(gh api $R/runs/$1/jobs --jq '.jobs[0].id'); gh api $R/jobs/$J/logs 2>/dev/null | sed -E 's/^[0-9TZ:.-]+ //' > /tmp/log-$1.txt; echo "$1 $(wc -l < /tmp/log-$1.txt)"
