#!/bin/bash
# ck.sh "<what was just done>" ["<exact next step>"]: checkpoint by hand (the autosave hooks are not installed in the Claude Duet sessions). Commits everything, pushes the branch and mirrors main. With a second text it also
# rewrites CHECKPOINT.md, which a new session reads first: give it whenever the next step changes.
cd "$(git -C "$(dirname "$0")" rev-parse --show-toplevel)" || exit 1
B="${SO_BRANCH:-claude/solitaire-return-speed}"
if [ -n "${2:-}" ]; then
  cat > CHECKPOINT.md <<EOM
# CHECKPOINT (SO1, written by tools/so1/ck.sh) — read me first, then TASKS.md

**Written:** $(date -u +%FT%TZ) · **Branch:** \`$B\` (mirrored to \`main\`) · **builds on:** \`$(git rev-parse --short HEAD)\` (this checkpoint is the commit after it)

## Just done
$1

## Do this next
$2

Everything else a new session needs (Tj's words, runs under way, switches, how to build / run / read the tests): \`research/SO1_SOLITAIRE_RETURN_2026-12-23.md\`, section "State". Boxes: TASKS.md, SO1f to SO1i.

*(resuming? CLAUDE.md's "FIRST ACTION OF EVERY SESSION" comes before "Starting a session". The SO1 session runs without the autosave hooks: it saves with \`bash tools/so1/ck.sh "did" "next"\`.)*

## Last ten commits
\`\`\`
$(git log --format='  %h %s' -10 | cut -c1-160)
\`\`\`
EOM
fi
git add -A && git commit -q -m "$1

Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>"; bash tools/push.sh; git fetch -q; echo "HEAD $(git rev-parse --short HEAD) branch $(git rev-parse --short origin/$B) main $(git rev-parse --short origin/main)"
