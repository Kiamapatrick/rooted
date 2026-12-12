import os
import sys
import time
import datetime
import re
import math
import sqlite3
import hashlib
import requests
from concurrent.futures import ThreadPoolExecutor, as_completed
from bs4 import BeautifulSoup

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
CACHE_DIR = os.path.join(SCRIPT_DIR, "cache")
ASSETS_DIR = os.path.abspath(os.path.join(SCRIPT_DIR, "../../app/src/main/assets/databases"))
DB_PATH = os.path.join(ASSETS_DIR, "faith_content.db")

BOOK_MAP = {
    "GENESIS": "GEN", "GEN": "GEN",
    "EXODUS": "EXO", "EX": "EXO", "EXO": "EXO",
    "LEVITICUS": "LEV", "LEV": "LEV",
    "NUMBERS": "NUM", "NUM": "NUM",
    "DEUTERONOMY": "DEU", "DT": "DEU", "DEU": "DEU",
    "JOSHUA": "JOS", "JOSH": "JOS", "JOS": "JOS",
    "JUDGES": "JDG", "JDG": "JDG",
    "RUTH": "RUT", "RUT": "RUT",
    "1 SAMUEL": "1SA", "1SAMUEL": "1SA", "1 SAM": "1SA", "1SA": "1SA",
    "2 SAMUEL": "2SA", "2SAMUEL": "2SA", "2 SAM": "2SA", "2SA": "2SA",
    "1 KINGS": "1KI", "1KINGS": "1KI", "1 KGS": "1KI", "1KI": "1KI",
    "2 KINGS": "2KI", "2KINGS": "2KI", "2 KGS": "2KI", "2KI": "2KI",
    "1 CHRONICLES": "1CH", "1 CHR": "1CH", "1CH": "1CH",
    "2 CHRONICLES": "2CH", "2 CHR": "2CH", "2CH": "2CH",
    "EZRA": "EZR", "EZR": "EZR",
    "NEHEMIAH": "NEH", "NEH": "NEH",
    "TOBIT": "TOB", "TOB": "TOB",
    "JUDITH": "JDT", "JDT": "JDT",
    "ESTHER": "EST", "EST": "EST",
    "1 MACCABEES": "1MA", "1 MACC": "1MA", "1MA": "1MA",
    "2 MACCABEES": "2MA", "2 MACC": "2MA", "2MA": "2MA",
    "JOB": "JOB",
    "PSALM": "PSA", "PSALMS": "PSA", "PS": "PSA", "PSA": "PSA",
    "PROVERBS": "PRO", "PROV": "PRO", "PRO": "PRO",
    "ECCLESIASTES": "ECC", "ECCL": "ECC", "ECC": "ECC",
    "SONG OF SONGS": "SNG", "SONG OF SOLOMON": "SNG", "SNG": "SNG",
    "WISDOM": "WIS", "WISDOM OF SOLOMON": "WIS", "WIS": "WIS",
    "SIRACH": "SIR", "SIRARCH": "SIR", "SIR": "SIR",
    "ISAIAH": "ISA", "IS": "ISA", "ISA": "ISA",
    "JEREMIAH": "JER", "JER": "JER",
    "LAMENTATIONS": "LAM", "LAM": "LAM",
    "BARUCH": "BAR", "BAR": "BAR",
    "EZEKIEL": "EZK", "EZEK": "EZK", "EZK": "EZK",
    "DANIEL": "DAN", "DAN": "DAN",
    "HOSEA": "HOS", "HOS": "HOS",
    "JOEL": "JOL", "JOL": "JOL",
    "AMOS": "AMO", "AMO": "AMO",
    "OBADIAH": "OBA", "OBA": "OBA",
    "JONAH": "JON", "JON": "JON",
    "MICAH": "MIC", "MIC": "MIC",
    "NAHUM": "NAM", "NAM": "NAM",
    "HABAKKUK": "HAB", "HAB": "HAB",
    "ZEPHANIAH": "ZEP", "ZEP": "ZEP",
    "HAGGAI": "HAG", "HAG": "HAG",
    "ZECHARIAH": "ZEC", "ZEC": "ZEC",
    "MALACHI": "MAL", "MAL": "MAL",
    "MATTHEW": "MAT", "MT": "MAT", "MAT": "MAT",
    "MARK": "MRK", "MK": "MRK", "MRK": "MRK",
    "LUKE": "LUK", "LK": "LUK", "LUK": "LUK",
    "JOHN": "JHN", "JN": "JHN", "JHN": "JHN",
    "ACTS": "ACT", "ACTS OF THE APOSTLES": "ACT", "ACT": "ACT",
    "ROMANS": "ROM", "ROM": "ROM",
    "1 CORINTHIANS": "1CO", "1 COR": "1CO", "1CO": "1CO",
    "2 CORINTHIANS": "2CO", "2 COR": "2CO", "2CO": "2CO",
    "GALATIANS": "GAL", "GAL": "GAL",
    "EPHESIANS": "EPH", "EPH": "EPH",
    "PHILIPPIANS": "PHP", "PHIL": "PHP", "PHP": "PHP",
    "COLOSSIANS": "COL", "COL": "COL",
    "1 THESSALONIANS": "1TH", "1 THESS": "1TH", "1TH": "1TH",
    "2 THESSALONIANS": "2TH", "2 THESS": "2TH", "2TH": "2TH",
    "1 TIMOTHY": "1TI", "1 TIM": "1TI", "1TI": "1TI",
    "2 TIMOTHY": "2TI", "2 TIM": "2TI", "2TI": "2TI",
    "TITUS": "TIT", "TIT": "TIT",
    "PHILEMON": "PHM", "PHLM": "PHM", "PHM": "PHM",
    "HEBREWS": "HEB", "HEB": "HEB",
    "JAMES": "JAS", "JAS": "JAS",
    "1 PETER": "1PE", "1 PT": "1PE", "1 PET": "1PE", "1PE": "1PE",
    "2 PETER": "2PE", "2 PT": "2PE", "2 PET": "2PE", "2PE": "2PE",
    "1 JOHN": "1JN", "1 JN": "1JN", "1JN": "1JN",
    "2 JOHN": "2JN", "2 JN": "2JN", "2JN": "2JN",
    "3 JOHN": "3JN", "3 JN": "3JN", "3JN": "3JN",
    "JUDE": "JUD", "JUD": "JUD",
    "REVELATION": "REV", "REV": "REV"
}

def count_leading_zero_bits(hex_str):
    count = 0
    for char in hex_str:
        val = int(char, 16)
        if val == 0:
            count += 4
        else:
            count += (4 - val.bit_length())
            break
    return count

def solve_obolus_and_get(url, session):
    headers = {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 RootedLectionaryBuilder/1.0',
        'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8',
        'Accept-Language': 'en-US,en;q=0.9'
    }
    r = session.get(url, headers=headers)
    if r.status_code == 200 and '<title>Checking connection</title>' not in r.text:
        return r

    html = r.text
    if 'CONFIG' not in html:
        return r

    nonce = re.search(r"nonce:\s*'([^']+)'", html).group(1)
    challengeToken = re.search(r"challengeToken:\s*'([^']+)'", html).group(1)
    challengeTimestamp = re.search(r"challengeTimestamp:\s*'([^']+)'", html).group(1)
    diff_match = re.search(r"difficulty:\s*'([^']+)'", html).group(1)

    benchmarkElapsed = 200
    if diff_match == 'adaptive':
        hashesPerMs = 4096 / benchmarkElapsed
        targetTime = 4000 * 0.75
        expectedAttempts = targetTime * hashesPerMs
        difficulty = max(12, min(18, int(math.log2(expectedAttempts))))
    else:
        difficulty = int(diff_match)

    miningNonce = 0
    while True:
        inp = f'{nonce}:mine:{miningNonce}'.encode('utf-8')
        h = hashlib.sha256(inp).hexdigest()
        bits = count_leading_zero_bits(h)
        if bits >= difficulty:
            break
        miningNonce += 1

    proof = f'{challengeTimestamp}:{nonce}:{challengeToken}:{benchmarkElapsed}:{miningNonce}'
    session.cookies.set('X_Obolus_Proof', proof, domain='bible.usccb.org', path='/')

    r2 = session.get(url, headers=headers)
    return r2

def fetch_url(url, session):
    headers = {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 RootedLectionaryBuilder/1.0',
        'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8',
        'Accept-Language': 'en-US,en;q=0.9'
    }
    for attempt in range(5):
        r = session.get(url, headers=headers)
        if r.status_code == 200 and '<title>Checking connection</title>' not in r.text:
            return r
        r = solve_obolus_and_get(url, session)
        if r.status_code == 200 and '<title>Checking connection</title>' not in r.text:
            return r
        time.sleep(1)
    return r

def clean_verse_num(v_str):
    v_str = re.sub(r'[a-zA-Z]', '', v_str).strip()
    return int(v_str) if v_str.isdigit() else 0

def parse_reference(raw_ref):
    raw_ref = re.sub(r'\s+', ' ', raw_ref.replace('\xa0', ' ')).strip()
    norm_ref = raw_ref.replace('—', '-').replace('–', '-').strip()

    if ' or ' in norm_ref.lower():
        parts = re.split(r'\s+or\s+', norm_ref, flags=re.IGNORECASE)
        ref_to_parse = parts[0].strip()
    else:
        ref_to_parse = norm_ref

    ref_to_parse = re.sub(r'^(cf\.|see)\s+', '', ref_to_parse, flags=re.IGNORECASE).strip()

    book_code = None
    book_name_len = 0
    ref_upper = ref_to_parse.upper()
    sorted_keys = sorted(BOOK_MAP.keys(), key=len, reverse=True)
    for k in sorted_keys:
        if ref_upper.startswith(k):
            rem = ref_upper[len(k):]
            if rem == "" or rem[0] in " 0123456789:.":
                book_code = BOOK_MAP[k]
                book_name_len = len(k)
                break

    if not book_code:
        return []

    rest = ref_to_parse[book_name_len:].strip()
    if not rest:
        return []

    semicolon_parts = rest.split(';')
    segments = []
    current_chapter = None

    for part in semicolon_parts:
        part = part.strip().rstrip('.')
        if not part:
            continue

        cross_ch = re.match(r'^(\d+)\s*:\s*(\d+[a-zA-Z]?)\s*-\s*(\d+)\s*:\s*(\d+[a-zA-Z]?)$', part)
        if cross_ch:
            ch1 = int(cross_ch.group(1))
            v1 = clean_verse_num(cross_ch.group(2))
            ch2 = int(cross_ch.group(3))
            v2 = clean_verse_num(cross_ch.group(4))
            segments.append({
                'bookCode': book_code,
                'chapter': ch1,
                'verseStart': v1,
                'chapterEnd': ch2,
                'verseEnd': v2
            })
            current_chapter = ch2
            continue

        if ':' in part:
            ch_str, verses_str = part.split(':', 1)
            ch_str = ch_str.strip()
            if not ch_str.isdigit():
                return []
            current_chapter = int(ch_str)
        else:
            verses_str = part

        if current_chapter is None:
            current_chapter = 1

        verses_str = re.sub(r'\s+and\s+', ', ', verses_str, flags=re.IGNORECASE)
        v_parts = verses_str.split(',')
        min_v = 999999
        max_v = 0
        valid = False
        part_chapter = current_chapter

        for vp in v_parts:
            vp = vp.strip().rstrip('.')
            if not vp:
                continue
            sub_cross = re.match(r'^(\d+[a-zA-Z]?)\s*-\s*(\d+)\s*:\s*(\d+[a-zA-Z]?)$', vp)
            if sub_cross:
                if valid:
                    segments.append({
                        'bookCode': book_code,
                        'chapter': part_chapter,
                        'verseStart': min_v,
                        'chapterEnd': part_chapter,
                        'verseEnd': max_v
                    })
                    min_v = 999999
                    max_v = 0
                    valid = False
                v1 = clean_verse_num(sub_cross.group(1))
                ch2 = int(sub_cross.group(2))
                v2 = clean_verse_num(sub_cross.group(3))
                segments.append({
                    'bookCode': book_code,
                    'chapter': part_chapter,
                    'verseStart': v1,
                    'chapterEnd': ch2,
                    'verseEnd': v2
                })
                current_chapter = ch2
                part_chapter = ch2
                continue

            if '-' in vp:
                sub_nums = [clean_verse_num(x) for x in vp.split('-')]
                sub_nums = [n for n in sub_nums if n > 0]
                if sub_nums:
                    min_v = min(min_v, min(sub_nums))
                    max_v = max(max_v, max(sub_nums))
                    valid = True
            else:
                v_s = clean_verse_num(vp)
                if v_s > 0:
                    min_v = min(min_v, v_s)
                    max_v = max(max_v, v_s)
                    valid = True

        if valid:
            segments.append({
                'bookCode': book_code,
                'chapter': part_chapter,
                'verseStart': min_v,
                'chapterEnd': part_chapter,
                'verseEnd': max_v
            })

    segments.sort(key=lambda s: (s['chapter'], s['verseStart']))
    return segments

def determine_season(title, date_obj):
    t = title.upper()
    if "ADVENT" in t:
        return "ADVENT"
    elif "CHRISTMAS" in t or "NATIVITY" in t:
        return "CHRISTMAS"
    elif "LENT" in t or "ASH WEDNESDAY" in t or "HOLY WEEK" in t or "PASSION" in t or "PALM SUNDAY" in t:
        return "LENT"
    elif "EASTER" in t or "PASCHAL" in t or "RESURRECTION" in t:
        return "EASTER"
    else:
        return "ORDINARY_TIME"

def map_kind(name_str):
    s = re.sub(r'\s+', ' ', name_str.replace('\xa0', ' ')).strip().upper()
    if s.startswith("OR"):
        return None
    if "GOSPEL" in s and "VERSE BEFORE" not in s:
        return "GOSPEL"
    elif "PSALM" in s or s == "RESPONSORIAL":
        return "PSALM"
    elif "READING 2" in s or "READING II" in s or "SECOND READING" in s or "EPISTLE" in s:
        return "SECOND_READING"
    elif "READING 1" in s or "READING I" in s or "FIRST READING" in s or s.startswith("READING "):
        return "FIRST_READING"
    else:
        return None

def fetch_and_cache_date(d_obj):
    mmddyy = d_obj.strftime("%m%d%y")
    cache_file = os.path.join(CACHE_DIR, f"{mmddyy}.html")

    if os.path.exists(cache_file):
        return True, mmddyy

    url = f"https://bible.usccb.org/bible/readings/{mmddyy}.cfm"
    session = requests.Session()
    r = fetch_url(url, session)
    html = r.text
    with open(cache_file, "w", encoding="utf-8") as f:
        f.write(html)

    # Check daytime link
    soup = BeautifulSoup(html, "html.parser")
    daytime_link = None
    for a in soup.find_all('a'):
        href = a.get('href', '')
        if '-Day.cfm' in href or '-day.cfm' in href:
            daytime_link = href
            break

    headers = soup.find_all('header', class_='content-header')
    if not headers and daytime_link:
        if not daytime_link.startswith('http'):
            if daytime_link.startswith('/'):
                daytime_link = 'https://bible.usccb.org' + daytime_link
            else:
                daytime_link = f'https://bible.usccb.org/bible/readings/{daytime_link}'
        day_cache_file = os.path.join(CACHE_DIR, f"{mmddyy}_day.html")
        if not os.path.exists(day_cache_file):
            r_day = fetch_url(daytime_link, session)
            with open(day_cache_file, "w", encoding="utf-8") as f:
                f.write(r_day.text)

    time.sleep(1.0)
    return False, mmddyy

def main():
    offline_only = "--offline" in sys.argv
    os.makedirs(CACHE_DIR, exist_ok=True)

    start_date = datetime.date(2026, 12, 1)
    end_date = datetime.date(2029, 12, 31)
    curr_date = start_date

    all_dates = []
    while curr_date <= end_date:
        all_dates.append(curr_date)
        curr_date += datetime.timedelta(days=1)

    print(f"Total dates in range: {len(all_dates)} (from {start_date} to {end_date})", flush=True)

    if offline_only:
        print("Offline mode: using cached HTML files only (no network requests).", flush=True)
    else:
        # Phase 1: Parallel fetch with caching
        print("Fetching and caching HTML pages...", flush=True)
        with ThreadPoolExecutor(max_workers=5) as executor:
            futures = {executor.submit(fetch_and_cache_date, d): d for d in all_dates}
            completed_count = 0
            for future in as_completed(futures):
                completed_count += 1
                if completed_count % 100 == 0 or completed_count == len(all_dates):
                    print(f"Fetched/cached {completed_count}/{len(all_dates)} pages...", flush=True)

    print("Processing cached HTML pages and updating DB...", flush=True)

    if not os.path.exists(DB_PATH):
        print(f"Error: Database file not found at {DB_PATH}", flush=True)
        sys.exit(1)

    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()

    cursor.execute("SELECT usfmCode, id FROM books")
    db_books = {row[0]: row[1] for row in cursor.fetchall()}

    cursor.execute("SELECT bookId, chapter, verse FROM verses")
    verse_set = set(cursor.fetchall())

    cursor.executescript("""
        CREATE TABLE IF NOT EXISTS readings (
            date TEXT NOT NULL,
            position INTEGER NOT NULL,
            kind TEXT NOT NULL,
            displayReference TEXT NOT NULL,
            title TEXT NOT NULL,
            season TEXT NOT NULL,
            hasAlternates INTEGER NOT NULL,
            PRIMARY KEY(date, position)
        );

        CREATE TABLE IF NOT EXISTS reading_segments (
            date TEXT NOT NULL,
            position INTEGER NOT NULL,
            segmentIndex INTEGER NOT NULL,
            bookCode TEXT NOT NULL,
            chapter INTEGER NOT NULL,
            verseStart INTEGER NOT NULL,
            chapterEnd INTEGER NOT NULL,
            verseEnd INTEGER NOT NULL,
            PRIMARY KEY(date, position, segmentIndex)
        );

        DELETE FROM readings;
        DELETE FROM reading_segments;

        CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT);
        INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES(42, 'f7c2fd2ea42cc22bcc285ee440632e65');
        PRAGMA user_version = 2;
    """)

    total_readings = 0
    parsed_ok = 0
    dates_with_readings = 0
    skipped_uncached = 0
    skipped_404 = 0
    skipped_empty_multi = []
    unresolved_readings = []
    missing_web_verses = []

    for d_obj in all_dates:
        date_iso = d_obj.strftime("%Y-%m-%d")
        mmddyy = d_obj.strftime("%m%d%y")
        cache_file = os.path.join(CACHE_DIR, f"{mmddyy}.html")

        if not os.path.exists(cache_file):
            skipped_uncached += 1
            continue

        with open(cache_file, "r", encoding="utf-8") as f:
            html = f.read()

        if '<title>Checking connection</title>' in html or '404 - We couldn' in html:
            skipped_404 += 1
            continue

        soup = BeautifulSoup(html, "html.parser")

        title = ""
        inner = soup.find('div', class_='innerblock')
        if inner and inner.find('h2'):
            title = inner.find('h2').get_text(strip=True)
        if not title:
            og_title = soup.find('meta', property='og:title')
            if og_title:
                title = og_title.get('content', '').strip()
        if not title:
            title = "Mass Readings"

        season = determine_season(title, d_obj)

        has_alternates = False
        daytime_link = None
        for a in soup.find_all('a'):
            href = a.get('href', '')
            if '-Day.cfm' in href or '-day.cfm' in href:
                daytime_link = href
                has_alternates = True
                break
            elif any(x in href for x in ['-Vigil.cfm', '-Night.cfm', '-Dawn.cfm', '-EveningMass.cfm', '-YearA.cfm', '-YearB.cfm', '-YearC.cfm', '-Ascension.cfm', '-Thanksgiving.cfm', '-Chrism.cfm', '-Mass.cfm']):
                has_alternates = True

        headers = soup.find_all('header', class_='content-header')
        if not headers and daytime_link:
            day_cache_file = os.path.join(CACHE_DIR, f"{mmddyy}_day.html")
            if os.path.exists(day_cache_file):
                with open(day_cache_file, "r", encoding="utf-8") as f:
                    day_html = f.read()
                soup = BeautifulSoup(day_html, "html.parser")
                headers = soup.find_all('header', class_='content-header')

        if not headers:
            skipped_empty_multi.append((date_iso, title))
            continue

        readings_list = []
        for h in headers:
            name_tag = h.find(class_='name')
            addr_tag = h.find(class_='address')
            if not name_tag or not addr_tag:
                continue
            kind_raw = re.sub(r'\s+', ' ', name_tag.get_text(strip=True).replace('\xa0', ' '))
            addr_raw = re.sub(r'\s+', ' ', addr_tag.get_text(strip=True).replace('\xa0', ' '))

            if 'afternoon or evening mass' in kind_raw.lower():
                has_alternates = True

            mapped_k = map_kind(kind_raw)
            if not mapped_k or not addr_raw:
                continue

            readings_list.append((mapped_k, addr_raw))

        if not readings_list:
            continue

        dates_with_readings += 1
        pos = 0
        for kind, display_ref in readings_list:
            total_readings += 1
            segments = parse_reference(display_ref)

            segments_ok = True
            validated_segments = []

            if not segments:
                segments_ok = False
            else:
                for seg in segments:
                    b_code = seg['bookCode']
                    ch1 = seg['chapter']
                    v1 = seg['verseStart']
                    ch2 = seg['chapterEnd']
                    v2 = seg['verseEnd']

                    if b_code not in db_books:
                        segments_ok = False
                        break

                    b_id = db_books[b_code]
                    if ch1 == ch2:
                        found = [v for v in range(v1, v2 + 1) if (b_id, ch1, v) in verse_set]
                        missing = [v for v in range(v1, v2 + 1) if (b_id, ch1, v) not in verse_set]
                        if not found:
                            segments_ok = False
                            missing_web_verses.append((date_iso, display_ref, f"{b_code} {ch1}:{v1}-{v2} (none found in WEB)"))
                            break
                        elif missing:
                            missing_str = ",".join(str(v) for v in missing[:8]) + ("..." if len(missing) > 8 else "")
                            missing_web_verses.append((date_iso, display_ref, f"{b_code} {ch1}: missing v.{missing_str}"))
                    else:
                        cursor.execute(
                            "SELECT COUNT(*) FROM verses WHERE bookId = ? AND ((chapter > ? AND chapter < ?) OR (chapter = ? AND verse >= ?) OR (chapter = ? AND verse <= ?))",
                            (b_id, ch1, ch2, ch1, v1, ch2, v2)
                        )
                        cnt = cursor.fetchone()[0]
                        if cnt == 0:
                            segments_ok = False
                            missing_web_verses.append((date_iso, display_ref, f"{b_code} {ch1}:{v1}-{ch2}:{v2} (none found in WEB)"))
                            break

                    validated_segments.append(seg)

            cursor.execute(
                "INSERT INTO readings (date, position, kind, displayReference, title, season, hasAlternates) VALUES (?, ?, ?, ?, ?, ?, ?)",
                (date_iso, pos, kind, display_ref, title, season, 1 if has_alternates else 0)
            )

            if segments_ok and validated_segments:
                parsed_ok += 1
                for s_idx, seg in enumerate(validated_segments):
                    cursor.execute(
                        "INSERT INTO reading_segments (date, position, segmentIndex, bookCode, chapter, verseStart, chapterEnd, verseEnd) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        (date_iso, pos, s_idx, seg['bookCode'], seg['chapter'], seg['verseStart'], seg['chapterEnd'], seg['verseEnd'])
                    )
            else:
                unresolved_readings.append((date_iso, display_ref))

            pos += 1

    conn.commit()
    conn.execute("VACUUM")
    conn.close()

    db_size = os.path.getsize(DB_PATH)

    print("\n================ LECTIONARY BUILD REPORT ================", flush=True)
    print(f"Total dates in range: {len(all_dates)}", flush=True)
    print(f"Dates stored with readings: {dates_with_readings}", flush=True)
    print(f"Skipped (not cached): {skipped_uncached}", flush=True)
    print(f"Skipped (404/unpublished): {skipped_404}", flush=True)
    print(f"Skipped (multi-mass landing without cached day): {len(skipped_empty_multi)}", flush=True)
    for d_iso, ttl in skipped_empty_multi:
        print(f"  - {d_iso}: {ttl}", flush=True)
    print(f"Total readings stored: {total_readings}", flush=True)
    print(f"Readings parsed OK with segments: {parsed_ok}", flush=True)
    print(f"Unresolved readings (reference only, segments empty): {len(unresolved_readings)}", flush=True)
    if unresolved_readings:
        print("Unresolved readings list:", flush=True)
        for date_iso, ref in unresolved_readings:
            print(f"  - {date_iso}: {ref}", flush=True)
    print(f"Missing WEB verses reported: {len(missing_web_verses)}", flush=True)
    if missing_web_verses:
        print("Missing WEB verses (first 30):", flush=True)
        for date_iso, ref, detail in missing_web_verses[:30]:
            print(f"  - {date_iso} ({ref}): {detail}", flush=True)
    print(f"Database size: {db_size / (1024*1024):.2f} MB ({db_size} bytes)", flush=True)
    print("=========================================================\n", flush=True)

if __name__ == "__main__":
    main()
