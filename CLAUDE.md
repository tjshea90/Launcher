# Launcher — working agreement

## READ FIRST: the tablet these apps run on, `TABLET_SPEC.md`

**Before any audit, review, code change or build, open [`TABLET_SPEC.md`](TABLET_SPEC.md): all of it before an audit or a release, otherwise section 1 and every section your work touches.** Optimize for exactly this hardware and Android version, and judge findings against it. Put this in the brief of every worker and subagent.
This tablet is the only device the app is for. The stock look to match is a separate subject: `research/reference/stock/INDEX.md`.

The limits that break apps most often (the file has the rest, with evidence):
- Alps 711, MediaTek MT8168B: 4 slow Cortex-A53 cores on one shared clock, 2 GB RAM, **32-bit only** (`armeabi-v7a`).
- **Android 10 Go, API 29.** Java heap 128 MB, no `largeHeap`. Aim for 90 MB PSS or less and an installed size under 40 MB. Storage is nearly full.
- **Not available:** Google Play services, drawing over other apps, notification listeners, picture-in-picture, Vulkan (use OpenGL ES).
- Screen 600x1024 at 170 dpi: 564 dp wide in portrait, so `sw600dp` never applies. Font scale 1.2. Three-button navigation.
- **65.3 Hz, so 15.3 ms per frame;** never hard-code 16.67 ms. The GPU has one core: no blur, little overdraw. Animator scales can be 0.
- Only the accelerometer works, and `hasSystemFeature()` is wrong about sensors and the front camera. No AV1 and no 10-bit video.
- The system WebView is Chromium 74 for good: `?.` and `??` stop a whole script.
- Accessibility services always run, so every frequent screen change costs extra processor time.

Where an older hardware note in this repository differs, `TABLET_SPEC.md` wins, unless a later measurement on the tablet is written down. This repository's own rules win over advice in the spec (its `adb` commands, for example, are no permission to use ADB where a rule here forbids it). Values marked "live" change: read them at runtime.

**Before any work: read every standing rule in this file first** ("Standing rules for all work" below and all the others; Tj, 2026-12-26).

Tj's **Android 10 (API 29) Go-edition home-screen launcher**, `com.tj.launcher`, Java (a Launcher3 fork; no Kotlin sources), sideloaded (not on
the Play Store). GitHub Actions builds the APK; Claude writes the code. Worked on across many Claude Code
sessions — a new one may start on another account or device, or right after a usage cap killed the last one
mid-step. **Everything below exists to make that handoff lossless.** What is decided about the platform and what
is still open: `BRIEF.md`. The job list: `TASKS.md`. Where the last session stopped: `CHECKPOINT.md`.
**A session with NO prior context (new account/device): read `HANDOFF.md` first** — one page: what this is, first 10 minutes, release routine, test system, architecture map, decisions already made, what waits on Tj.

Sibling repos in this container (`novig`, `Mirage`) are the origin of this system; they are **read only** for
Launcher's work. Never commit, push or run their scripts from here.

## The stock launcher photos are the ground truth for the look (Tj, 2026-11-02, permanent)

**Standing instruction (verbatim):** "Remember these photos for reference at all times, even in a new Claude session." The custom launcher must look and function IDENTICALLY to the
stock Quickstep v10. Photos + measured facts: **`research/reference/stock/INDEX.md`** (`stock-home.png`, `stock-drawer.png`, power menu, device info). Before saying any look is matched,
open `stock-home.png` / `stock-drawer.png` next to the newest emulator or tablet screenshot and measure (grid, row pitch 113 px, scrim 50% white, no dock, no caret, 5 columns). Emulator runs:
`emulator.yml` (manual) at 600x1024, 170 dpi, font scale 1.2. Never rely on memory of the photos.

## The v0.9.33 double erase reset was ONE TIME ONLY (Tj, 2026-12-12, permanent; TASKS HS2)

**Tj (verbatim):** "For the launcher app, make all future versions ignore the last version update, which only changed launcher by restoring the double erase handshake on install. I don't want any future versions to do this. This was a one time fix"
v0.9.33 (HS1) switched the lock-screen method "Double erase" on once at its first start (`HandshakeReset`, marker in `tj_once`). It was removed from the code right after (HS2); every version after v0.9.33 leaves the unlock methods exactly as Tj stored them. **Tj (verbatim, 18:59Z):** "Ensure that if i already had the double erase turned on, new versions don't turn it off. They just shouldn't automatically turn it on" — so a stored ON stays ON across updates too. **Never bring it back, and never add any other "switch a method on / off at install or update" migration** unless Tj asks for that one again in his own words. Tj decided 19:04Z to KEEP the two older defaults as they are: Double erase is on when nothing is stored (fresh install, Clear data, Restore everything, crash reset), and it counts as on when every method is off (TASKS HS3d). Guards: `NoHandshakeResetGuardTest` (JVM) and a `tools/test_handoff.sh` check. A leftover `tj_once` prefs file on the tablet is harmless and is read by nothing.

## FIRST ACTION OF EVERY SESSION — install the hooks, don't assume they exist

Claude Code on the web does **not** load hooks from a repo's own `.claude/settings.json` when the repo sits under a
shared session root (`CLAUDE_PROJECT_DIR` is unset). So, before anything else:
```bash
bash tools/install-hooks.sh          # idempotent; MERGES, never overwrites other repos' hooks
bash tools/install-hooks.sh --check && echo installed || echo MISSING
```
`tools/ckpt.sh` and `tools/resume.sh` repair the hooks too, so a session that forgets still gets the net back at its
first checkpoint. Every hook is an absolute path into **this repo's** `tools/` only (marker
`launcher-checkpoint-hooks`); nothing here touches a sibling repo.
Verify over a few tool calls, not one: after 2-3 real edits, `git log --oneline -3` should show
`auto-checkpoint:` commits. If none appear, the hooks are not firing — run `bash tools/ckpt.sh "did" "next"` by hand
after every step for the rest of the session, and say so.

## Starting a session

The `SessionStart` hook ran `tools/resume.sh`, which fetched GitHub and printed: sync state, any
**INTERRUPTED MID-CHANGE** / **UNCOMMITTED WORK** warning, any *other branch with work this one lacks*,
`CHECKPOINT.md`, the open `TASKS.md` items, the `INBOX.md` tail and the rules (kept under Claude Code's 10,000-char
hook cap; `tools/test_handoff.sh` checks it). **Do not re-plan or re-read finished work.** Continue from
**Do this next**, or the first `[ ]` in `TASKS.md`. If you did not see the briefing: `bash tools/resume.sh`, and tell Tj
it did not fire.
- *INTERRUPTED MID-CHANGE* — the tree is clean only because a hook committed a half-written change, and
  `CHECKPOINT.md` is stale. Run the `git diff` it names, finish that change, `ckpt` — then new work.
- *Another branch has N commits this one lacks* — a cut-off session's work. Look (`git log --oneline HEAD..origin/X`),
  then `git merge origin/X`. If it contradicts this branch, tell Tj before merging blind.
- Check the `INBOX.md` tail against `TASKS.md`: anything in INBOX that TASKS lacks is a request nobody wrote down.
- **Taking over from a cut-off session or another Claude account** (Tj, 2026-11-06: "be very careful, do not lose progress or break anything"): follow `HANDOFF.md` section 0d (find the newest work, judge whether the other session is alive from its newest commit, read its "Do this next", check CI runs and Releases BEFORE dispatching anything, align your branch, ship one version at a time).

## The save ladder (assume you can be cut off at ANY moment)

| Rung | What | Who runs it | Saves |
| :- | :- | :- | :- |
| 0 | `tools/capture_inbox.sh` (UserPromptSubmit) | hook | every message Tj sends, verbatim (keys redacted), committed + pushed before any work |
| 0b | `tools/capture_outbox.sh` (called by autosave on Stop AND after tool calls) | hook | what Claude told Tj: the last reply of every turn and any substantial reply text (200+ chars), quoted, key-redacted, into `OUTBOX.md`; `resume.sh` prints its tail (2026-11-06: findings that lived only in a chat died with the chat) |
| 1 | `tools/autosave.sh` (PostToolUse Edit/Write/Bash, Stop) | hook | `git add -A`, secret scan, commit, push — after every tool call; no tests, no gate |
| 2 | `bash tools/ckpt.sh "did" "next"` | **you, after every completed step** | rewrites `CHECKPOINT.md` (did / next / state), fast checks, commit, push |
| 3 | `bash ship.sh "note"` | you, at real versions | full gate (handoff test, unit tests, lint, versionCode), push, queue the GitHub build |
| 4 | GitHub Actions | GitHub | builds + signs the APK, publishes the Release; `BUILDLOG.md` is the durable record |

Rules that make the ladder work:
- **"next" is the one thing no diff can reconstruct.** Make it specific: file, function, command. Run `ckpt` after
  every step, not at the end of the session. Never hold findings or intent only in the conversation or `/tmp`.
- **New request from Tj:** write it into `TASKS.md` in his own words as `[ ]` boxes and `ckpt` **before** any code.
  Tick a box only when written, tested and committed; name the test that proves it.
- **Low on usage?** Spend what is left on `ckpt` with an honest "next", not on one more edit.
- **Long conversation:** compaction is NORMAL now and the session carries on (it fires at ~392K tokens: `CLAUDE_AUTOCOMPACT_PCT_OVERRIDE=40` in
  `.claude/settings.json`; the SessionStart hook re-reads the briefing). `ckpt` with an exact "next" when `tools/ctxwatch.py` says so (it speaks at
  60 / 85 % of that point and ALARMS when TWO model calls in a row are above it = compaction is NOT firing; one oversized tool result or a lagging transcript can fake a single reading). Tell Tj to start a new session only on that alarm or
  when he asks. **Why (2026-11-09, TASKS BM1, `research/COMPACTION_BLOCKED_2026-11-09.md`):** four sessions died with "Prompt is too long" at
  969K-978K tokens because the account plugin `session-handoff` vetoes EVERY compaction unless `HANDOFF.md` was touched in the last 600 s. Protection:
  `tools/keepalive.sh` (daemon), `HANDOFF_STALE_SECONDS` env, `tools/compact_guard.sh` (one line in the briefing; a VETO line is the first thing to
  fix), `tools/ctxwatch.sh --report` / `--top` (how full, what filled it), PostToolUse matcher `*`. Never remove them; never add a PreCompact hook that
  can answer block. At effort max the model's own thinking is about half of a long turn's growth: say less, ckpt more.
- **Push failure is never silent.** Autosave warns when commits exist only in this container (they are lost when
  the session ends). Fix the connection and `git push origin HEAD` at once.

## Cut-off handoff rule (Tj, 2026-12-20, permanent)

Any session can be cut off by a usage limit at any moment, and the next session may be a different Claude account that has nothing but this GitHub repo. So:
- **Before any work:** read `CLAUDE.md` and `HANDOFF.md`, then what they point to (`CHECKPOINT.md`, `TASKS.md`).
- **During work:** commit and push after every finished step, never only at the end: `bash tools/ckpt.sh "did" "next"`. It pushes the session branch and `push.sh` mirrors it to `main` (see Branches). Work that is not pushed does not exist for the next account.
- **Keep the handoff current at every push:** `HANDOFF.md` (the entry point) and `CHECKPOINT.md` (the card `ckpt.sh` rewrites) must together always say what is done, what is in progress, the exact next step, the files touched (name them in ckpt's "did" text) and how to resume (branch and commands). If something in `HANDOFF.md` is no longer true, fix it in the same push.

## Audit and improvement rule (Tj, 2026-12-21, permanent)

Added on top of the standing rules in this file; it changes and removes none of them. In Tj's words:

> If I ask claude to audit or look for improvements in apps, do not make up improvements if there are none or if they are likely to cause regressions. It is a legitimate response for claude to respond that it could not find updates or changes worth building into the app. Updates and changes must be legitimate and worth building, and unlikely to cause regressions or problems or slow down the app or waste battery.

## Standing rules for all work (Tj, 2026-12-26, permanent)

Added on top of every other rule in this file; it changes and removes none of them. Where another rule here is stricter (a limit on subagents or on releases, for example), that one stands.
**Every session, on any account, reads all the standing rules by itself before any work starts: this section, the cut-off handoff rule, the audit and improvement rule and the rest of this file.** Tj should never have to ask for it. Copy them into the brief of every worker, thread and subagent. Rules 1 to 3 are in Tj's words:

**1. Tools, skills and plugins**

> for any app changes or builds or updates, claude may use any tool, skill, or plugin which can help claude complete the task in any way, such as by improving build quality, speed, efficient claude usage, gui improvements, android coding knowledge and efficiency, or anything else that can improve claude's ability to complete the task and any part of the task. For this, claude may review all current plugins and skills, and also request or make a card for additional plugins and skills not already connected which I can approve. If claude can automatically use plugins and skills without my approval, do so.

**2. A saving system before any work, and frequent checkpoints**

> ALWAYS, for any medium or large task, frequently save progress and data and checkpoint. Claude may save progress, data, checkpoints, and handoffs to the github repo and/or the vps. Always assume that claude usage can run out at any time and interrupt claude in the middle of any task. A fresh claude account and session with zero context should be able to pick up and continue what claude was working on when it was interrupted by usage limits. Ensure that claude sets up and uses a frequent checkpoint, data and progress and note saving system BEFORE beginning any work. Ensure that claude is made aware that it can be stopped abruptly by usage limits at any time and it must frequently save notes, findings, data, and checkpoint all progress for future claude accounts and sessions to resume work without loss of progress or data. This includes, but is not limited to, all findings and reports and research and emulator logs and findings, notes, code changes, code changes in progress, checkpoints, what is done and what needs to be done, etc.

**3. No harm before any release**

> For all future prompts in which I ask for any changes, updates, builds, reviews which result in new builds, our anything else resulting in a new app build and release for any of my apps, before the update is released, ensure that any changes, updates, or new features in the app do not cause regression, slow down the app or any features unnecessarily, break or slow down any features in the app, cause the app to use more battery cpu or ram than necessary (look for battery leaks and races), or otherwise negatively affect the app in any way. Updates to my apps should be positive only and never negatively affect the app. It is claude's discretion whether to thoroughly test the full app comprehensively to satisfy this requirement (such as after any major or important updates which could affect multiple parts of the app), or a small-scale quick test (light testing or targeted testing after small app changes unlikely to cause problems). Make sure that claude automatically sees this standing rule and the other standing rules on every session immediately before any work is started on any project. Make sure claude abides these standing rules and the prior standing rules set before starting any code session or build or change to any of my projects, apps, or github repos. Claude should read all of the rules automatically without any input from me.

**4. Models and effort** (Tj, 2026-12-19, the model updated 2026-12-21): "claude code workers should be deployed at Opus 5.6 at Their maximum Effort level. Agents and subagents should be opus 5.6 max". This holds wherever a model or an effort can be chosen; a session that can't choose its own carries on with the one it has. The best code quality comes before time and usage.

**5. Big Java jobs** (Tj, 2026-12-20): for a large job in Java code (many files, or a big round of changes), install the Java language server (jdtls) at the start of the session, so that the jdtls-lsp plugin catches errors while editing. Small jobs skip it, because the GitHub Actions build still catches compile errors.

**6. Review findings** (Tj, 2026-12-12): "Do not assume correctness". Check every finding in the code before you fix it.

**A new repository** gets all of these rules in its `CLAUDE.md`, and a `HANDOFF.md`, with its first commit.

## Auto-resume after a cut-off (Tj, 2026-11-09 17:14, permanent; TASKS BO1)

**Why:** 2026-11-09 07:20 UTC the 5-hour usage cap killed the session mid-step; nothing woke it until Tj typed again at 17:14 (about 10 h lost; the stated reset was 08:20). The save ladder keeps the WORK; this keeps the TIME.
**What exists:** `mcp__claude-code-remote__create_trigger` (a scheduled task on the server, survives container restarts) and `send_later` (one shot) deliver a message into THIS session (proven: the 04:53:45 UTC wake of this session, trigger `trig_017VWBL4...`). **What does not exist:** Claude cannot see the cap, a dead session cannot restart itself, a wake needs available usage (during the cap it fails and the next one retries), nothing helps if the session itself is deleted. Hooks cannot call these tools.
- **Heartbeat:** at the start of any long job (more than a couple of steps left) make sure ONE exists: `get_trigger` with the id in the latest ckpt "next" (never `list_triggers`: it prints ~20 KB of old reminders). Missing: `create_trigger`, name "Launcher auto-resume heartbeat", cron `0 */2 * * *`, `initiation` human_request, bound to this session, prompt = the six rules of the live one (read it with `get_trigger`, or TASKS BO1b). Put its id in every ckpt "next" while it lives (its prompt tells the woken session to look there).
- **A cut-off notice that names a reset time** ("resets 8:20am (UTC)"): `send_later` at that time + 2 minutes AT ONCE ("resume Launcher: bash tools/resume.sh, continue Do this next"), before anything else.
- **End it:** `delete_trigger` when the job is shipped or only Tj-blocked items remain (the heartbeat's own rules say so). It stands down for ONE firing, and never disables itself, only when another session's REAL work (a `ckpt N:` commit or a change to anything except INBOX.md / OUTBOX.md / CHECKPOINT.md) is under 60 minutes old; an `auto-checkpoint:` commit that only adds a worker-restart notice is NOT work (`research/HEARTBEAT_PROMPT.md` rule 2, TASKS BP2g). Only the owning account can see or delete its own trigger, so a session of the other account cannot check it. **Last known state (DT1, 2026-12-11): the heartbeat trig_01JwTaiAbCReLBFKDv68U9V4 was deleted after v0.9.32 shipped, none is armed.** At the start of the next long job arm exactly ONE (recipe above) and put its id in every ckpt. Old trigger ids and the dated history: `LESSONS.md`, last section.

## Messages from Tj (standing rule, 2026-11-03, permanent)

If Tj sends several messages while a task is running: **keep doing what you are already doing**, add each new message as the next step (write it into `TASKS.md` in his words, `ckpt`), **never drop or forget one**, and **answer every one of them**, including ones from earlier in the conversation that are still open (re-list them at the end of a reply until they are done). Before ending a turn, scan `INBOX.md`/`TASKS.md` for any message of his that has no answer yet.

**Live cable session (Tj, 2026-11-05, permanent):** when Tj is at the tablet with the OTG cable and time is short, send ONE short step per message and wait for the reply: no findings, no options, no explanations in the step message. Put every command in the LAST message of the turn: text written before a tool call can be missed on Tj's screen (twice Tj asked for a line that sat earlier in the same turn), so do the bookkeeping tool calls first and the step text last, with no tool call after it.

## Files from the tablet (Tj, 2026-11-05, permanent)

Tj: "make sure claude can save and use all necessary information from the tablet when connected." When he sends `tablet-report.txt` (or the `launcher-probe` folder, or a zip, or pastes the report text):
`bash tools/tablet-intake.sh <file|folder|zip>` (`-` reads standard input) → **read `research/tablet/LATEST.md` first** (red flags, then the answers) → `git add research/tablet && bash tools/ckpt.sh "tablet intake" "what to do about the red flags"` → write what the answers decide into `TASKS.md`.
Never commit a raw report or a tablet screenshot by hand: the intake redacts serial/IMEI/MAC/IP/e-mail/Wi-Fi names and refuses credentials (`research/tablet/README.md`; pinned by `tools/test_tablet_intake.sh`). A session that is cut off right after Tj sends the file loses nothing as long as the intake and a `ckpt` ran.

**Tj's PHOTOS stay OUT of the repo (Tj, 2026-11-06, permanent).** The repo is PUBLIC and autosave runs `git add -A` after every tool call, so anything copied into the repo folder is on GitHub within seconds, for good (history keeps it). Photos of the tablet show his name, an ID and the lock-screen number (he blurs some with a blue scribble, not all). Rules: view a photo where it was delivered (`/root/.claude/uploads/...`) or in the scratchpad, never `cp`/`mv` it into the repo; describe what it shows in TASKS.md in words with NO name, ID or number; the new photos he sends are "only Claude may see them". **To MEASURE a phone photo of the tablet** (card / number / patch sizes): `python3 -I tools/photo_rectify.py <photo> <scratchpad-dir> [--rotate 90]` rectifies it to a true 600 x 1024 screen (it refuses to write inside the repo; method, pitfalls and the 2026-11-06 results: its header, HANDOFF.md 0d and TASKS.md AH3 / AL1; best input: stock tablet and ours TOGETHER in one photo). Four old lock-screen screenshots from 2026-11-03 are already tracked in `research/uploads/2026-11-03/` (see TASKS.md AF2: his decision).

## Branches

Claude Code gives every session its own branch, so work can strand on a branch nobody opens. Rules:
- Develop and push on **the branch the session was assigned**; `push.sh` pushes it after every checkpoint.
- `tools/MIRROR_MAIN` (`on`/`off`, committed) makes every push also fast-forward `origin/main` (plain push, never forced). It is **on** (Tj approved, 2026-11-02): a fresh session opens `main` and must see the real state, and GitHub can only dispatch workflows that exist on the default branch, which is `main`. **NEVER switch it off** without writing WHY in TASKS.md and switching it back on in the same session (on 2026-11-06 it had sat `off` for three releases and Tj's prompts and findings looked lost); after a push check `git ls-remote origin refs/heads/main` equals your tip.
- `resume.sh` names every other remote branch with unmerged commits; merge deliberately, not blindly.

**What each branch is:** `main` = the mirror, the real current state. `claude/...` / `ccr-...` = one per Claude session, its working branch (the old `ccr-4ff66321-chzhhg` is a fully merged leftover, safe to delete). `dependabot/*` = bot update PRs; the old ones were rooted on a pre-2026-11-02 history and can never merge: do NOT merge such a branch, let Dependabot recreate it. `resume.sh` raises no alarm for `dependabot/*` or for a branch with no common history.

## GitHub Actions does the building (Tj's rule on all repos)

`.github/workflows/android.yml` builds the APK; `ci.yml` runs tests + lint on pull requests; Dependabot proposes
updates monthly. **Minutes are the scarce resource** — never add a `push:` branch trigger to any workflow
(autosave pushes after every tool call; `test_handoff.sh` fails if you do). Tags and manual dispatch only.
- **A brand-new workflow whose triggers are only tags + dispatch is invisible to the API (dispatch → 404) until one
  event touches it.** Register it once: add a temporary `push: branches: [<branch>, main]` + `paths: [that file]`,
  push, then remove it (Launcher's android.yml was registered this way on 2026-11-02). Dependabot/PR events register
  `ci.yml` by themselves.
- Check the setup for ~1 min: dispatch `android.yml` with `full_build=false` (gates only).
- No keystore secret yet → a full build makes a **PREVIEW** (debug-signed APK as a 14-day workflow artifact, not
  a Release). With `SIGNING_KEYSTORE_BASE64` set → signed release, certificate verified, Release published.
- **Release check first, every time (Tj, 2026-12-26; rule 3 of "Standing rules for all work" in `CLAUDE.md`):** before the release order below, compare with the last released version. Nothing that worked may be broken, slower or gone, and no more battery, CPU or RAM than needed (look for battery leaks and races). Write what was tested, and what was not, into the handoff.
- Release order: `bash ship.sh "note"` → trigger `android.yml` on the branch with `full_build=true`
  (`mcp__github__actions_run_trigger`, `run_workflow`) → confirm the Release (`get_release_by_tag`) →
  `bash tools/record-release.sh vX.Y.Z "note"` **only after the run is green** → give Tj the Release link as plain
  tappable text on its own line, never in a code block. A tag *push* from a container is refused (403); GitHub
  creates the tag server-side.
- Hand mechanical work to Actions instead of polling (builds, test runs, waiting on CI): trigger, end the turn or
  do other work, read the result when it lands. **To wait without spending tokens (2026-11-05):** `get_job_logs` answers 404 until the job ENDS, so polling it is
  pure waste. Dispatch, then start a background timer (Bash `run_in_background`, `until [ "$(date -u +%H%M)" -ge 0743 ]; do sleep 20; done; echo ready`) and read the log when it fires
  (one notification, no tokens meanwhile). Measured: a one-section run (`x`, `g,gc`) is done about **4.5 min** after dispatch, the FULL gate about **26 min**.
  Never `curl` api.github.com for the status (a hook blocks it; do not work around it).
- **The emulator gate is TIERED and short (Tj, 2026-11-06, standing rule: "Only keep reasonable tests from now on and make them as fast and efficient as possible").** `bash tools/gate.sh <base-rev>` reads `tools/gate-map.txt` and the diff, prints the sections THIS change needs and splits them into balanced PARALLEL runs (about 13 minutes each; `--full` for a milestone or big lock / unlock / power-menu changes; `--groups 2` if Actions minutes are scarce; `--list` shows the table). **`pt` and `rg` are always SOLO runs (gate.sh does it, 2026-11-09):** chained after other sections `pt` fails the same four checks (BC2 closetap + three PB: the emulator's stock scrim is 0.75 when phase C measures it, 0.80 again in phase D; gates of v0.8.4 and v0.8.13), alone it passes. **Tier 0** (every release, no emulator): `bash tools/gradle.sh testDebugUnitTest :app:lintDebug` + `bash tools/test_handoff.sh` (android.yml re-runs them). **Core** (every release that touches app/ or launcher3/): `base,n,o,ac,e1,x1,rb,last` = the lock-safety set (never locked out, never a crash loop, never a factory reset). **Opt** sections run only when a changed file or line matches (the table says which). **NOT in the gate any more:** `u s p rs rs2 rs3 rs4` (research: info lines, zero checks) and `g gc` (the phone guide; Tj did the adb steps); they stay in the scenario for manual runs. `emulator.yml` takes a `sections` input (comma list, all names in the workflow's own description); NEVER dispatch an empty one (everything incl. research, 42+ min). A new feature runs only its own section (e.g. `{"sections":"n6"}`, 3.5 min end to end; an AVD cache + snapshot was tried and DROPPED); runs may go side by side (the sections are part of the concurrency group). After every run the results hold `INFO  TIME <section> <s> s` lines: use them to cut further. **Fix a flaky or order-dependent test instead of rerunning the gate** (2026-11-06: four of five gate failures were test problems: AD5 test order, rt leftover marks, the guide section, a known emulator native crash; `tools/test_handoff.sh` now checks that gate-map.txt and the scenario agree).
- **Reading emulator results cheaply (2026-11-05; replaces "curl the signed artifact URL", which a hook now blocks in Bash: do not work around it):** the last step of `emulator.yml` prints a compact block (`===== RESULTS: n PASS, m FAIL, k INFO =====`, every FAIL, every INFO, `===== END RESULTS =====`) and the Gradle post-steps are silent, so `get_job_logs` with `return_content=true` and `tail_lines` about 80 shows everything (about 150 for a full run). Find the job id with `actions_list` method `list_workflow_jobs` (`resource_id` = the run id, `workflow_jobs_filter {"filter":"latest"}`, `per_page` 1; its step list says which step failed). **The only safe `list_workflow_runs` call is `workflow_runs_filter {"status":"in_progress"}` (or `"queued"`) right after dispatching** (about 1.6 KB per run; the id is in each entry): any other filter, `completed` and `head_sha` included, is ignored in practice and returns about 35 KB of old runs, and `per_page` is ignored too. **Update (2026-11-05, tested): `resource_id: emulator.yml` with `workflow_runs_filter {"branch":"main","event":"workflow_dispatch"}` and `perPage` N DOES filter and limit (N runs, newest first, with ids, run numbers and conclusions): use it to find a finished run.** The ids in those answers are **RUN ids**; `get_job_logs` needs a **JOB id** (from `list_workflow_jobs`, `resource_id` = the run id) unless you pass `run_id` with `failed_only=true` (a 404 means you passed the wrong kind of id). A *cancelled* run still prints its RESULTS block, so cancel a hung scenario (`cancel_workflow_run`) instead of waiting out the 35-minute step timeout. Every run listing echoes the head commit's message: keep `ckpt` messages short (detail belongs in the docs). `run_workflow` does not return the run id. A finished run's id is already known from that call; keep it in the checkpoint "next" text.
- **Log tail needed** (2026-11-05): the local action `.github/actions/results` prints the compact RESULTS block in its post step, so the block is within the last ~45 lines of the job log (`tail_lines` 60). Runs started before ckpt 297 still end with ~110 lines of Gradle cache chatter (use `tail_lines` 175).
- **A workflow file that does not parse silently loses its triggers** ("Workflow does not have 'workflow_dispatch' trigger"; a colon inside a step `name:` did it on 2026-11-05). `tools/test_handoff.sh` now parses every workflow file; run it (ckpt does) after touching `.github/workflows/*`.
- **One run of everything does not fit (2026-11-05, run 124):** it ran the whole 2100 s and was cut inside `rs4`. The step limit is now 2700 s, but never dispatch an empty `sections`: use `tools/gate.sh`. A run that stalls (the emulator went away after a native crash) prints its RESULTS block when cancelled or at the limit: read it, then split the sections into shorter runs (2026-11-06: run 180 stalled in `o`, the same sections passed in 8-13 minutes when split).
- **A native crash can poison a full emulator run (2026-11-04, runs 59/60):** one SIGSEGV of our process inside Android's own libraries (libz inflate / libhwui, seen about once per full run on the CI emulator; never a Java exception) clears the default-home setting (accepted B1 cost) and made ~19 later checks FAIL. The scenario's `heal()` now notices it, writes an `INFO  NATIVE CRASH` line (never silent), saves `native-crash-N.txt` and re-asserts the default home + helper. Read FAILs that sit within ~15 s after such a line as caused by the crash; rerun only the affected sections to confirm.
- Local builds are for tests, lint and debug only: `bash tools/gradle.sh <task>` (never `./gradlew` directly — it
  installs the SDK if missing and refuses a release build without the right keystore). Run **one** Gradle at a
  time; long builds go in the background and are polled with `tail`.

## Starting GitHub builds when the session has NO `mcp__github__*` tools (Tj, 2026-12-02, permanent)

**Tj (verbatim):** "Claude was always allowed to start github builds before. What changed? Fix it." **Standing authorization: Claude may start GitHub Actions runs (emulator.yml, android.yml) on this repo whenever the release / test routine calls for it.**
**What changed (found 2026-12-02):** earlier sessions had the GitHub MCP tools (`mcp__github__actions_run_trigger`, `actions_get`, `get_job_logs`, `get_release_by_tag`); a session can start without them (the system prompt then says "use `gh api`"). The only route is the REST API through the `gh` CLI, and the permission classifier of that session refused the first `gh api -X POST .../dispatches` (it had no word of Tj's in the transcript); it worked as soon as Tj's authorization was in the conversation. If it is refused again: do not work around it, show Tj this paragraph and the rule he can add (`Bash(gh api -X POST repos/tjshea90/launcher/actions/workflows/*)`).
**Recipe (all proven 2026-12-02, runs #66 and #67):**
- start: `gh api -X POST repos/tjshea90/launcher/actions/workflows/android.yml/dispatches -f ref=<branch> -f 'inputs[full_build]=true'` (emulator: `.../emulator.yml/dispatches -f ref=<branch> -f 'inputs[sections]=mu'`); no output = accepted (204).
- run id: `gh api 'repos/tjshea90/launcher/actions/workflows/android.yml/runs?branch=<branch>&per_page=1' --jq '.workflow_runs[]|"\(.id) #\(.run_number) \(.status) \(.head_sha[0:8])"'`
- wait without spending tokens: `until [ "$(gh api repos/tjshea90/launcher/actions/runs/<id> --jq .status)" = completed ]; do sleep 20; done` (Bash, run it in the background, one notification).
- result of an emulator run: `JOB=$(gh api repos/tjshea90/launcher/actions/runs/<id>/jobs --jq '.jobs[0].id'); gh api repos/tjshea90/launcher/actions/jobs/$JOB/logs | grep -E "===== RESULTS|^[0-9TZ:.-]+ FAIL"`
- the Release: `gh api repos/tjshea90/launcher/releases/tags/vX.Y.Z --jq '.html_url, (.assets[]|.name)'`, then `bash tools/record-release.sh vX.Y.Z "note"` only after the run is green.

## Credentials — never commit one

`tools/secretscan.sh` blocks autosave from committing anything shaped like a live credential, and
`capture_inbox.sh` redacts them from INBOX. If it trips, remove the credential — never bypass it. A pushed key must
be rotated, not deleted. The keystore `app/sideload.jks` is gitignored; only its SHA-256
(`tools/keystore.fingerprint`) is committed. Never paste secrets in chat; `tools/init-keystore.sh` prints the base64
command rather than the value, on purpose.

## Skills and tools for this project

**This repository's rules (this file, `BRIEF.md`, `TASKS.md`, the stock photos) win over ANY skill, plugin or default.** A skill is a checklist, not an order: where it disagrees with the repo (asks you to stop and ask, to run `./gradlew`, add a library, restyle a screen, shorten a `ckpt`), follow the repo. Don't install anything that costs money or sends repo data out without Tj's word.

What decides which skill fits: the app is **Java + Android Views (a Launcher3 fork), no Kotlin sources, no Compose, no coroutines**; minSdk 29, targetSdk 28 (on purpose, `BRIEF.md`); a 2 GB MediaTek MT8168 Go tablet. Load with the Skill tool, BEFORE the work:

| Before this kind of work | Load |
| :- | :- |
| manifest, HOME activity, app list, icons / bitmaps, memory, adding a dependency | `android-go-launcher` (this repo) and `tj-android-kit:low-ram-android` |
| any bug, failing test or odd behaviour, before proposing a fix | `tj-android-kit:systematic-debugging` |
| saying "done / fixed / passing", before a commit, `ckpt` or release | `tj-android-kit:verification-before-completion` (evidence here = a Gradle run, a CI run id, `tools/gate.sh`) |
| unlock / lock / power-menu paths, main-thread stalls, an ANR trace | `tj-android-kit:anr-audit-and-fix` |
| manifest exports, intents, permissions, Binder / helper, the accessibility service | `tj-android-kit:android-intent-security`, `tj-android-kit:android-permissions-security`, and `security-review` |
| R8 keep rules, APK size | `tj-android-kit:r8-analyzer` (read the R8 decisions in `BRIEF.md` first) |
| a NEW kind of test or test setup | `tj-android-kit:testing-setup` (`tools/gate.sh`, `emulator.yml`, `tools/test_handoff.sh` stay the standard) |
| 2+ independent read-only audits or reviews | `tj-android-kit:dispatching-parallel-agents` (neutral briefs); `code-review` on the diff before a release |
| driving the emulator by hand | `claude-android-qa-plugin:android-emulator-qa` (for adb tricks; the CI scenario is the gate) |

**Not for this repo:** `compose-*`, `material-3`, `adaptive`, `edge-to-edge`, `navigation-event` (Compose / SDK 36+; load them only if the UI-toolkit decision in `BRIEF.md` lands on Compose), `kotlin-concurrency-and-flow` (no Kotlin; the repo's old copy was removed 2026-11-27), `design-critique`, `ux-copy`, `accessibility-review` (the look and the wording must match the stock photos, `research/reference/stock/INDEX.md`). `ponytail` only when Tj asks for it, and never to shorten a `ckpt` "next".

## Lessons from earlier sessions live in `LESSONS.md`

Moved out of this file on 2026-11-27, word for word: they cost about 13K tokens on every turn. **Read the matching section BEFORE working in that area** (`grep -n '^## ' LESSONS.md` lists them; new lessons go at its END):
- lock screen, power menu, patch, scrim, battery saver, quick settings cover: v0.8.1, v0.8.2, v0.8.3, v0.9.2, v0.9.5
- home-screen patch and its timing: v0.8.9, v0.8.10
- animations, state machines, level-triggered holds, Wi-Fi / Bluetooth symbols: v0.8.6, v0.9.4
- shell helper, main thread, system settings that must be put back, notifications, clean start / Recents: BG1/BG2, v0.8.8, v0.8.5
- reading CI, gate triage, flakes, native crashes, sizing a gate: v0.8.11, v0.9.0, v0.9.1, v0.9.7, CV1, BW1
- the context limit and compaction ("Prompt is too long"), taking over from a cut-off or parallel session: BM1, v0.8.8, v0.9.1
- Settings look-alike and comparing screenshots with numbers: BN1; music app and icons: v0.9.6, BW1; keyboard: v0.9.7
- one launcher for both worlds (`unified_launcher`): CV1

## Project rules

`BRIEF.md`: platform decisions, the keystore rules, pinned toolchain, build traps, and what is still OPEN. Do not
decide an OPEN item for Tj — resolve it with him, one real decision at a time.

<!-- handoff:learnings:begin -->
## Session Learnings (auto-updated by handoff)

### Implicit Rules
- Stack: Java (not Kotlin), Android 10 API 29, Go-edition launcher; Tj's Android 16 preference does not apply here.
- First action each session: bash tools/install-hooks.sh. Checkpoint after every step: bash tools/ckpt.sh "did" "next" with short text.
- New Tj request goes into TASKS.md in his words before any code; a Tj message is answered, never dropped.
- Tj's photos never enter the repo (public repo, autosave git add -A). Describe photos in words without name, ID or number.
- Never commit secrets or keystore (app/sideload.jks gitignored; tools/keystore.fingerprint committed).
- GitHub MCP tools only (no gh CLI); hooks block curl to api.github.com; never work around.
- CI only via emulator.yml (sections input) and android.yml (full_build); no push triggers on workflows (minutes are scarce).
- Local Gradle only via bash tools/gradle.sh, one at a time; never ./gradlew directly.
- Live cable session with Tj: one short step per message, command in last message of turn.
- Refer to Tj by name; no gendered pronouns.
- Release order: bash ship.sh note, then android.yml full_build=true, get_release_by_tag, record-release.sh only after green, then Release link as plain text on own line.
- New Tj-facing behaviour switches default ON in release and OFF in debug (ScrimMeasure.defaultOn, recents_sweep, clean_start).
- Every polling loop checks its deadline first.
- Scenario must am force-stop the app before writing shared_prefs/tj_features.xml.
- CI RESULTS block lists only FAIL and INFO lines (PASS not listed); read with small tail_lines.
- ckpt text doubles as run log: put run ids in it.
- Never switch tools/MIRROR_MAIN off; after push check origin main equals branch tip.
- Fix flaky tests instead of rerunning the gate.
- Tablet/emulator: CI emulator is not Tj's tablet; stock menu differs (4th Emergency entry, scrim 0.75 or 0.80 by state); cmd uimode night does nothing on image; dark path proven by JVM tests.

### Key Decisions
- Decision: Recents guarantee by drawer MEMBERSHIP (new RecentsSweep, HiddenApps.isPackageShown), not origin tracking — Reason: origin heuristics missed window events and counted leftover tasks as custom (Telegram and Claude leak seen on tablet).
- Decision: clean start = no Solitaire stand-in; switch clean_start, release default ON, debug default OFF (same pattern as ScrimMeasure.defaultOn and recents_sweep) — Reason: debug keeps older emulator sections' Solitaire expectations; Tj delegated the choice ('if it is better'), so Claude decided; Tj can flip it in Launcher control.
- Decision: complete Recents clear only when custom session STARTS (Quickstep session ended, first unlock after boot, boot flag expires after 24 h), not every unlock — Reason: keeps apps Tj is actively using; HIDDEN_ONLY sweep gives the any-time guarantee.
- Decision: with adb shell helper, invisible sweeps by task id (same as swiping a card, no force-stop) at lock time, after plain unlock, when Recents opens, 0.4 s after a hidden app leaves screen. Without helper: on-screen recentsEmpty (Clear all, else Close every card via accessibility) behind black cover; settleHome removes cover as soon as custom home is in front — Reason: old cover waited for Solitaire cold start (seconds).
- Decision: patch hides at finger DOWN via FLAG_WATCH_OUTSIDE_TOUCH / ACTION_OUTSIDE; fast open path no longer refuses a merely 'away' patch; patch window pre-created while screen dark (lockPrepare / layerRefresh) — Reason: keyguard 'PIN pad coming' event arrives late when busy (emulator: hidden 64-73 ms after finger down); refusal of 'away' patch caused the Screenshot flash.
- Decision: run /code-review high on diff BEFORE gate, then gate once; tiered gate via tools/gate.sh and tools/gate-map.txt — Reason: review found 10 real bugs in ~700 lock-safety lines; tiered gate keeps Actions minutes low.

<!-- handoff:learnings:end -->
