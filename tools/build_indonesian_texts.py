"""Build Hafizh Hub's Indonesian ayah assets (stage 3).

1. assets/translation-id/<surah>.json: {"t": [...]} — the Indonesian translation of the
   Qur'an published by Kementerian Agama RI, fetched from the free EQuran.id API
   (https://equran.id/api/v2/surat/<n>, field ayat[].teksIndonesia; EQuran.id credits
   "Ayat Al-Quran: Kementerian Agama RI" as its data source).
2. assets/tafsir/mukhtasar-id/<surah>.json: {"t": [...], "g": {...}} — Al-Mukhtasar fi
   Tafsir al-Quran al-Karim (Tafsir Center for Quranic Studies), Indonesian edition
   (indonesian_mokhtasar) from QuranEnc.com, the same source and format as the bundled
   Arabic/English editions (see tools/build_daily_ayat.py). "g" marks ayat explained
   together with a neighbour (text starts "3 - 4. "); the prefix is stripped.

Both are bundled for offline use with attribution in the app and README.
Usage: python3 tools/build_indonesian_texts.py [cache-dir]
"""
import json
import os
import re
import sys
import time
import urllib.request

ASSETS = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'assets')
CACHE = sys.argv[1] if len(sys.argv) > 1 else '/tmp/hafizhhub-id-cache'
os.makedirs(CACHE, exist_ok=True)

RANGE = re.compile(r'^\s*(\d+)\s*-\s*(\d+)\s*\.\s*')
NUM = re.compile(r'^\s*\d+\s*\.\s*')


def fetch(name, url):
    path = os.path.join(CACHE, name)
    if not os.path.exists(path):
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0 (HafizhHub build script)'})
        with urllib.request.urlopen(req, timeout=60) as r:
            data = r.read()
        with open(path, 'wb') as f:
            f.write(data)
        time.sleep(0.15)  # be polite to the free APIs
    return json.load(open(path))


quran = json.load(open(os.path.join(ASSETS, 'quran.json')))
by_id = {s['id']: s for s in quran}
os.makedirs(os.path.join(ASSETS, 'translation-id'), exist_ok=True)
os.makedirs(os.path.join(ASSETS, 'tafsir', 'mukhtasar-id'), exist_ok=True)

total_tr = total_tf = 0
for s in range(1, 115):
    n = by_id[s]['total_verses']
    # Resume: skip surahs whose assets are already complete (delete them to force a refetch).
    tr_path = os.path.join(ASSETS, 'translation-id', f'{s}.json')
    tf_path = os.path.join(ASSETS, 'tafsir', 'mukhtasar-id', f'{s}.json')
    if os.path.exists(tr_path) and os.path.exists(tf_path):
        try:
            if len(json.load(open(tr_path))['t']) == n and len(json.load(open(tf_path))['t']) == n:
                total_tr += n
                total_tf += n
                continue
        except Exception:
            pass

    surat = fetch(f'equran-{s}.json', f'https://equran.id/api/v2/surat/{s}')['data']
    tr = {a['nomorAyat']: a['teksIndonesia'].strip() for a in surat['ayat']}
    assert len(tr) == n and all(tr.get(a) for a in range(1, n + 1)), f'translation surah {s}'
    with open(os.path.join(ASSETS, 'translation-id', f'{s}.json'), 'w') as f:
        json.dump({'t': [tr[a] for a in range(1, n + 1)]}, f, ensure_ascii=False, separators=(',', ':'))

    rows = fetch(f'mokhtasar-id-{s}.json',
                 f'https://quranenc.com/api/v1/translation/sura/indonesian_mokhtasar/{s}')['result']
    tf = {int(r['aya']): r['translation'].strip() for r in rows}
    assert len(tf) == n and all(tf.get(a) for a in range(1, n + 1)), f'tafsir surah {s}'
    out = {'t': [], 'g': {}}
    for a in range(1, n + 1):
        t = tf[a]
        m = RANGE.match(t)
        if m:
            out['g'][str(a)] = [int(m.group(1)), int(m.group(2))]
        out['t'].append(NUM.sub('', RANGE.sub('', t)))
    if not out['g']:
        del out['g']
    with open(os.path.join(ASSETS, 'tafsir', 'mukhtasar-id', f'{s}.json'), 'w') as f:
        json.dump(out, f, ensure_ascii=False, separators=(',', ':'))

    total_tr += n
    total_tf += n
    print(s, n)

print('ayat terjemahan:', total_tr, 'ayat tafsir:', total_tf)
