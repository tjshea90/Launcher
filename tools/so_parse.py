#!/usr/bin/env python3
"""SO1: reads the saved logs of section `so` (so-raw-<way>-<scenario>-<keepout>-<variant>-<round>.txt, logcat -v epoch) and prints one line per variant: medians of every step in ms after the start of the return.
Round 1 of each variant is a warm-up and not counted when there are 3 or more. Usage: so_parse.py <dir> <way> <scenario> <keepout> <variant>..."""
import glob, os, re, statistics as st, sys

LINE = re.compile(r'^\s*(\d+\.\d+)\s+\d+\s+\d+\s+\w\s+(\S+?)\s*:\s?(.*)$')

def parse(path):
    d, after, t0, early = {}, "", None, None
    for raw in open(path, errors='replace'):
        if raw.startswith('AFTER '):
            after = raw.strip()[6:]; continue
        if raw.startswith('COST '):
            d.update({k: int(x) for k, x in re.findall(r'(\w+)=(-?\d+)', raw)}); continue
        m = LINE.match(raw)
        if not m: continue
        t, tag, msg = float(m.group(1)), m.group(2), m.group(3)
        if tag == 'TjA11y' and 'UNLOCKPICK enter tapped' in msg and t0 is None:   # a PIN return is timed from the Enter key
            t0 = t; d['why'] = msg; d['pin'] = 1
        if tag == 'SOLI' and t0 is None and msg.split()[0] in ('focus', 'resume'): early = t   # Solitaire can be in front a moment before the launcher hears of the Enter key
        if tag == 'RA' and (msg.startswith('begin exp') or msg.startswith('beginReturn')) and t0 is None:
            t0 = t; d['why'] = msg
        if t0 is None: continue
        ms = (t - t0) * 1000
        def once(k): d.setdefault(k, ms)
        if tag == 'TjA11y':
            if 'RESET cover shown' in msg:
                if 'late' in d: d.setdefault('first', max(d.get('frame', 0), d.get('focus', 0), d.get('uncover', 0))); d['lateup'] = ms   # SO2: mail that was posted after the return is cleared once more, behind the cover
                elif 'uncover' in d and 'focus' in d: d['again'] = d.get('again', 0) + 1   # the black cover came back over a game that was already on the screen
                once('cover')
            if 'RESET cover removed' in msg: d['uncover'] = ms
            if 'RESET recents (complete)' in msg: once('cleared'); d['how'] = msg.split('(complete)')[1].strip()[:60]
        if tag == 'SOLI':
            k = msg.split()[0]
            if k in ('create', 'resume', 'frame', 'focus'): d[k] = ms      # the LAST start counts (the first copy may have been closed by the clear)
            if k == 'create': d['creates'] = d.get('creates', 0) + 1; d['cold'] = 'COLD' in msg
            if k == 'pause' : d['pauses'] = d.get('pauses', 0) + 1
        if tag == 'TjPush' and (msg.startswith('push ok') or msg.startswith('push FAILED')): tag, msg = 'RA', msg.replace('canary=', 'canaries=')
        if tag == 'TjPush' and msg.startswith('tick'): d['tick'] = 'seen' if 'done' in msg else 'NOT SEEN'
        if tag == 'TjPush' and 'was launched' in msg: d['launched'] = d.get('launched', 0) + 1
        if tag == 'RA':
            if msg.startswith('push ok'): d['push'] = 'ok'; d['pushed'] = ms; d['pushms'] = int(re.search(r'total (\d+)', msg).group(1))
            if msg.startswith('push FAILED'): d['push'] = 'FAILED'; d['pushmsg'] = msg
            if msg.startswith('shade='): d['shade'] = msg[:120]
            if msg.startswith('push and kill'): d['killed'] = ms
            if msg.startswith('late clear'): d['late'] = ms
    if 'pin' in d and 'focus' not in d and early is not None: d['focus'] = (early - t0) * 1000
    if 'focus' in d and ('frame' in d or 'create' not in d):   # no start at all = Solitaire already stood there (behind the lock screen)
        d['seen'] = d['first'] if 'first' in d else max(d.get('frame', 0), d['focus'], d.get('uncover', 0))
    d['after'] = after
    return d

def med(xs):
    xs = [x for x in xs if x is not None]
    return '-' if not xs else '%d' % round(st.median(xs))

def main():
    out, way, sc, ko, variants = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4], sys.argv[5:]
    for v in variants:
        fs = sorted(glob.glob(os.path.join(out, 'so-raw-%s-%s-%s-%s-*.txt' % (way, sc, ko, v.replace(',', '+')))), key=lambda p: int(re.search(r'-(\d+)\.txt$', p).group(1)))
        ds = [parse(f) for f in fs]
        use = ds[1:] if len(ds) >= 3 else ds
        ok = [d for d in use if 'seen' in d]
        g = lambda k: med([d.get(k) for d in ok])
        print('%s/%s/keepout=%s %-14s SEEN %s ms (n=%d of %d; %s) | cover up %s, cards cleared %s, Solitaire created %s resumed %s frame %s focus %s, cover gone %s | starts %s cold %d/%d pauses %s | processor %s0 ms, free %s MB' % (
            way, sc, ko, v, g('seen'), len(ok), len(use), ' '.join('%d' % d['seen'] for d in ok), g('cover'), g('cleared'), g('create'), g('resume'), g('frame'), g('focus'), g('uncover'), g('creates'), sum(1 for d in ok if d.get('cold')), len(ok), g('pauses'), g('busy'), g('memavail')))
        mid = st.median([d['seen'] for d in ok]) if ok else 0
        slow = [i for i, d in enumerate(ds, 1) if i > 1 and v not in ('old', 'failpush') and (d.get('again') or 'seen' in d and d['seen'] > mid * 1.6 + 120)]
        if slow: print('   %-14s SLOWROUND %s' % (v, ' '.join(map(str, slow))))   # so_section.sh prints the order of events of these rounds
        bad = [i for i, d in enumerate(ds, 1) if 'NOT' in d.get('how', '') or 'nothing was cleared' in d.get('how', '') or 'no Clear all' in d.get('how', '')]
        again = [i for i, d in enumerate(ds, 1) if d.get('again')]
        late = ['%d (at %d ms, %d ms)' % (i, d['late'], d['uncover'] - d['lateup']) for i, d in enumerate(ds, 1) if 'late' in d and 'lateup' in d and 'uncover' in d]
        if late: print('   %-14s mail posted after the return was cleared once more behind the cover in round(s) %s' % (v, ', '.join(late)))
        if again: print('   %-14s the cover came BACK over the game in round(s) %s' % (v, ','.join(map(str, again))))
        ends = []   # what every round left behind: cards that are not ours or Solitaire's, live processes of the opened apps, notifications
        for d in ds:
            r, al, no = re.search(r'recents=(\S*)', d['after']), re.search(r'alive=(.*?) notes=', d['after']), re.search(r'notes=(\d+)', d['after'])
            cards = [x.split('/')[0] for x in (r.group(1).split(',') if r else []) if x]
            cards = [x for x in cards if x not in ('t.launcher', 'a.launcher3', 'a.settings.FallbackHome') and 'soli' not in x]
            lf = re.search(r'left=(\S*)', d['after'])
            ends.append('cards %s, alive %s, notes %s' % ('+'.join(sorted(set(cards))) or '0', (al.group(1).strip(', ') if al else '?') or '0', ('+'.join(sorted(set(x.split(':')[0] for x in lf.group(1).split(',') if x))) or '0') if lf else no.group(1) if no else '?'))
        bare = [i for i, d in enumerate(ds, 1) if d.get('cold') and 'frame' in d and 'uncover' in d and d['uncover'] < d['frame'] - 1]   # the cover went before a freshly started game had drawn: its empty start window could show
        if bare: print('   %-14s cover gone BEFORE the first picture of a new start in round(s) %s (by %s ms)' % (v, ','.join(map(str, bare)), ' '.join('%d' % (ds[i-1]['frame'] - ds[i-1]['uncover']) for i in bare)))
        early = [i for i, d in enumerate(ds, 1) if 'pin' in d and 'seen' not in d and 'front=' in d['after'] and 'soli' in d['after'].split('front=')[1]]
        if any(d.get('tick') == 'NOT SEEN' for d in ds): print('   %-14s the tick after the push was NOT SEEN in %d round(s)' % (v, sum(d.get('tick') == 'NOT SEEN' for d in ds)))
        if early: print('   %-14s Solitaire was in front before the launcher heard of the Enter key in round(s) %s: no time to take' % (v, ','.join(map(str, early))))
        print('   %-14s left behind: %s' % (v, ' | '.join('%dx %s' % (ends.count(e), e) for e in sorted(set(ends), key=ends.count, reverse=True))))
        nogame = [i for i, d in enumerate(ds, 1) if 'front=' in d['after'] and 'soli' not in d['after'].split('front=')[1]]
        if nogame: print('   %-14s SLOWROUND %s' % (v, ' '.join(map(str, nogame[:2]))))   # their order of events too: was a return started at all, or did the script's tap get lost?
        if nogame: print('   %-14s Solitaire was NOT in front at the end of round(s) %s (warm-up included)' % (v, ','.join(map(str, nogame))))
        if bad: print('   %-14s Recents was NOT cleared in round(s) %s' % (v, ','.join(map(str, bad))))
        last = use[-1] if use else {}
        extra = 'push %s at %s took %s ms, processes closed %s, blank cards launched %s | ' % ('/'.join(str(d.get('push', '-')) for d in use), g('pushed'), g('pushms'), g('killed'), sum(d.get('launched', 0) for d in use)) if any('push' in d for d in use) else ('clear: %s | ' % last.get('how', '-'))
        print('   %-14s %sshade %s | after: %s' % (v, extra, last.get('shade', '-'), ' || '.join(d['after'] for d in use[-2:])))
        for d in use:
            if d.get('push') == 'FAILED': print('   FAILED: ' + d['pushmsg']); break

main()
