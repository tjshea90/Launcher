# HS9 - return-path A/B on the CI emulator (2026-12-15, run 49434277132, section `ra`, branch claude/launcher-audit-fixes-ok2ihd)
Method: one debug build, one boot, no shell helper, tile return, solitaire_mode ON, stand-in = Calendar; variants interleaved, 9 rounds each, round 1 = warm-up (8 counted). Debug-only switches in Exp.java (nopre, modeasync). x86 emulator on a fast host: ratios carry over, milliseconds do not.

| config | variant | first stand-in resume (median, ms) | last (ms) | resumes | main thread begin+home+finish (ms) | CPU ticks (10 ms) |
| :- | :- | -: | -: | -: | -: | -: |
| plain (debug defaults) | base | 149 | 2215 | 4 | 5+3+21 | 18 |
| plain | nopre | 2200 | 2205 | 2 | 6+4+26 | 20 |
| plain | modeasync | 152 | 2192 | 4 | 3+2+21 | 18 |
| plain | nopre+modeasync | 2178 | 2182 | 2 | 4+4+21 | 21 |
| release-like (tidy + clean start) | base | 880 | 880 | 1 | 7+3+14 | 14 |
| release-like | nopre | 873 | 873 | 1 | 5+3+14 | 15 |
| release-like | modeasync | 871 | 871 | 1 | 4+3+15 | 14 |
| release-like | nopre+modeasync | 857 | 857 | 1 | 3+3+21 | 13 |

Run-to-run spread of one variant: about +-50 ms on the 880 ms rows, so 880 vs 857-873 is noise.

Verdicts
- nopre (one Solitaire start instead of two): plain config: WORSE, Solitaire appears 2.2 s later (the early start is what puts it in front at 150 ms; the later one comes after the Recents clear). Release-like config: no difference, one resume already. DROP.
- modeasync (apply instead of commit in Mode.set): saves 2-3 ms of a 25 ms main-thread return, no CPU or end-to-end difference, and gives up the commit that makes the mode durable before anything else reads it. DROP.
- The whole main-thread cost of a return is about 25 ms; the 0.9 s (release-like) is the clean-up itself (Recents clear), not code that can be sped up by reordering.
- Not measured: ShellHelper.reachable (no helper: a refused local connect, milliseconds), the 5-launch verify cap (only with the accessibility helper off), label wait (the shipped skip needs notification rows; the emulator shows none). Tablet milliseconds: unknown.
