#!/bin/bash
# ck.sh "<message>": checkpoint by hand (hooks are not installed in this session)
cd "$(git -C "$(dirname "$0")" rev-parse --show-toplevel)" && git add -A && git commit -q -m "$1

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>" ; bash tools/push.sh; git fetch -q; echo "HEAD $(git rev-parse --short HEAD) branch $(git rev-parse --short origin/${SO_BRANCH:-claude/solitaire-return-speed}) main $(git rev-parse --short origin/main)"
