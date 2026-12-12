# CHECKPOINT 1922 — read me first, then TASKS.md

**Written:** 2026-12-12T19:05Z (by hand: this session could not install the hooks, so tools/ckpt.sh was not run)
**Branch:** `claude/hs2-no-handshake-reset` · **builds on:** `28eb90d`

## Just done
HS2 (Tj, 2026-12-12 18:50Z): v0.9.33's one-time double erase reset is REMOVED from the code (HandshakeReset.java, its TjApplication call, HandshakeResetTest). App sources == v0.9.32 again. Guards: JVM NoHandshakeResetGuardTest + tools/test_handoff.sh check + CLAUDE.md / HANDOFF.md rule. No new release cut: versionCode stays 72 / 0.9.33; the next release is v0.9.34 / code 73 and carries no reset.

## Do this next
HS3 done too (stored ON stays ON, guard both ways; ci.yml 49013410355 green). Open question to Tj: change the pre-existing defaults (double erase on when nothing is stored / after Restore everything or the crash breaker)? Only if Tj says so.
Nothing Claude-owned for HS2 (HS2d green: ci.yml run 49012806640, android.yml gates run 49012701563). Waiting on Tj: tablet check of v0.9.33; HS1d triple-Home fix if Tj says yes.
