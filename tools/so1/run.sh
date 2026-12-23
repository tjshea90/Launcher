#!/bin/bash
# run.sh <plan> [sections]: dispatch the emulator run, print its id
R=repos/tjshea90/launcher/actions
S="${2:-so}"
gh api -X POST $R/workflows/emulator.yml/dispatches -f ref=${SO_BRANCH:-claude/solitaire-return-speed} -f "inputs[sections]=$S" -f 'inputs[device]=go' -f "inputs[plan]=$1"
sleep 8
gh api "$R/workflows/emulator.yml/runs?branch=${SO_BRANCH:-claude/solitaire-return-speed}&per_page=1" --jq '.workflow_runs[0]|"\(.id) \(.status) \(.head_sha[0:8]) \(.display_title)"'
