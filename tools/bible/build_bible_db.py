import os
import sqlite3
import urllib.request
import zipfile
import re

USFM_URL = "https://ebible.org/Scriptures/eng-web-c_usfm.zip"
OUTPUT_DIR = os.path.dirname(os.path.abspath(__file__))
ASSETS_DIR = os.path.abspath(os.path.join(OUTPUT_DIR, "../../app/src/main/assets/databases"))
DB_PATH = os.path.join(ASSETS_DIR, "faith_content.db")
CSV_PATH = os.path.join(OUTPUT_DIR, "verse_of_day.csv")

# Canonical USFM codes used in the database (standard names for lectionary mapping)
# WEB-C edition uses ESG for Esther (with Greek additions merged) and DAG for Daniel (with Greek additions merged)
# We map these to standard codes EST and DAN for lectionary compatibility.
BOOKS_META = [
    ("GEN", "Genesis", "OT", 1),
    ("EXO", "Exodus", "OT", 2),
    ("LEV", "Leviticus", "OT", 3),
    ("NUM", "Numbers", "OT", 4),
    ("DEU", "Deuteronomy", "OT", 5),
    ("JOS", "Joshua", "OT", 6),
    ("JDG", "Judges", "OT", 7),
    ("RUT", "Ruth", "OT", 8),
    ("1SA", "1 Samuel", "OT", 9),
    ("2SA", "2 Samuel", "OT", 10),
    ("1KI", "1 Kings", "OT", 11),
    ("2KI", "2 Kings", "OT", 12),
    ("1CH", "1 Chronicles", "OT", 13),
    ("2CH", "2 Chronicles", "OT", 14),
    ("EZR", "Ezra", "OT", 15),
    ("NEH", "Nehemiah", "OT", 16),
    ("TOB", "Tobit", "DEUTEROCANON", 17),
    ("JDT", "Judith", "DEUTEROCANON", 18),
    ("EST", "Esther", "OT", 19),          # mapped from ESG
    ("1MA", "1 Maccabees", "DEUTEROCANON", 20),
    ("2MA", "2 Maccabees", "DEUTEROCANON", 21),
    ("JOB", "Job", "OT", 22),
    ("PSA", "Psalms", "OT", 23),
    ("PRO", "Proverbs", "OT", 24),
    ("ECC", "Ecclesiastes", "OT", 25),
    ("SNG", "Song of Solomon", "OT", 26),
    ("WIS", "Wisdom of Solomon", "DEUTEROCANON", 27),
    ("SIR", "Sirach", "DEUTEROCANON", 28),
    ("ISA", "Isaiah", "OT", 29),
    ("JER", "Jeremiah", "OT", 30),
    ("LAM", "Lamentations", "OT", 31),
    ("BAR", "Baruch", "DEUTEROCANON", 32),
    ("EZK", "Ezekiel", "OT", 33),
    ("DAN", "Daniel", "OT", 34),         # mapped from DAG
    ("HOS", "Hosea", "OT", 35),
    ("JOL", "Joel", "OT", 36),
    ("AMO", "Amos", "OT", 37),
    ("OBA", "Obadiah", "OT", 38),
    ("JON", "Jonah", "OT", 39),
    ("MIC", "Micah", "OT", 40),
    ("NAM", "Nahum", "OT", 41),
    ("HAB", "Habakkuk", "OT", 42),
    ("ZEP", "Zephaniah", "OT", 43),
    ("HAG", "Haggai", "OT", 44),
    ("ZEC", "Zechariah", "OT", 45),
    ("MAL", "Malachi", "OT", 46),
    ("MAT", "Matthew", "NT", 47),
    ("MRK", "Mark", "NT", 48),
    ("LUK", "Luke", "NT", 49),
    ("JHN", "John", "NT", 50),
    ("ACT", "Acts", "NT", 51),
    ("ROM", "Romans", "NT", 52),
    ("1CO", "1 Corinthians", "NT", 53),
    ("2CO", "2 Corinthians", "NT", 54),
    ("GAL", "Galatians", "NT", 55),
    ("EPH", "Ephesians", "NT", 56),
    ("PHP", "Philippians", "NT", 57),
    ("COL", "Colossians", "NT", 58),
    ("1TH", "1 Thessalonians", "NT", 59),
    ("2TH", "2 Thessalonians", "NT", 60),
    ("1TI", "1 Timothy", "NT", 61),
    ("2TI", "2 Timothy", "NT", 62),
    ("TIT", "Titus", "NT", 63),
    ("PHM", "Philemon", "NT", 64),
    ("HEB", "Hebrews", "NT", 65),
    ("JAS", "James", "NT", 66),
    ("1PE", "1 Peter", "NT", 67),
    ("2PE", "2 Peter", "NT", 68),
    ("1JN", "1 John", "NT", 69),
    ("2JN", "2 John", "NT", 70),
    ("3JN", "3 John", "NT", 71),
    ("JUD", "Jude", "NT", 72),
    ("REV", "Revelation", "NT", 73)
]

# WEB-C edition specific: maps canonical code -> USFM file ID in the extracted zip
WEB_C_USFM_MAP = {
    "EST": "ESG",   # Esther (Greek) contains full Esther with additions merged
    "DAN": "DAG",   # Daniel (Greek) contains Daniel 1-12 + additions (ch13=Susanna, ch14=Bel/Dragon; ch3 extended)
}

def clean_usfm_text(text):
    text = re.sub(r'\\f\b.*?\\f\*', '', text, flags=re.DOTALL)
    text = re.sub(r'\\x\b.*?\\x\*', '', text, flags=re.DOTALL)
    text = re.sub(r'\\\+?w\s+([^|\\]+?)(?:\|[^\\]*?)?\\\+?w\*', r'\1', text, flags=re.DOTALL)
    text = re.sub(r'\\(?:\+)?(?:wj|bk|qs|wh|nd|add|it|qt|tl)\*?', '', text)
    text = re.sub(r'\\[a-z0-9]+\b.*?\*', '', text, flags=re.DOTALL)
    text = re.sub(r'\\[a-z0-9+]+\s*', '', text)
    text = re.sub(r'\s+', ' ', text).strip()
    return text

def parse_usfm_file(filepath):
    with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()

    chapters = {}
    current_chapter = 0
    lines = content.split('\n')
    current_verse = 0
    current_verse_text = []

    def flush_verse():
        nonlocal current_verse, current_verse_text
        if current_chapter > 0 and current_verse > 0:
            vtext = clean_usfm_text(" ".join(current_verse_text))
            if vtext:
                if current_chapter not in chapters:
                    chapters[current_chapter] = {}
                chapters[current_chapter][current_verse] = vtext
        current_verse_text = []

    for line in lines:
        line_stripped = line.strip()
        if line_stripped.startswith('\\c '):
            flush_verse()
            try:
                current_chapter = int(line_stripped[3:].strip().split()[0])
            except:
                pass
            current_verse = 0
        elif line_stripped.startswith('\\v '):
            flush_verse()
            parts = line_stripped[3:].strip().split(maxsplit=1)
            if parts:
                v_str = parts[0]
                v_num_clean = re.sub(r'[^0-9]', '', v_str)
                if v_num_clean.isdigit():
                    current_verse = int(v_num_clean)
                else:
                    current_verse = 1
                if len(parts) > 1:
                    current_verse_text = [parts[1]]
                else:
                    current_verse_text = []
        else:
            if current_verse > 0:
                cleaned_line = line_stripped
                if cleaned_line.startswith('\\'):
                    parts = cleaned_line.split(maxsplit=1)
                    if len(parts) > 1:
                        cleaned_line = parts[1]
                    else:
                        cleaned_line = ''
                if cleaned_line:
                    current_verse_text.append(cleaned_line)

    flush_verse()
    return chapters

def generate_default_vod_csv():
    samples = [
        ("PSA", 23, 1, 3), ("PSA", 46, 1, 2), ("PSA", 121, 1, 2), ("PRO", 3, 5, 6),
        ("ISA", 40, 31, 31), ("MAT", 6, 33, 33), ("ROM", 8, 28, 28), ("PHP", 4, 6, 7),
        ("JHN", 14, 27, 27), ("WIS", 3, 1, 3), ("SIR", 2, 1, 3), ("PSA", 27, 1, 1)
    ]
    lines = ["dayOfYear,bookCode,chapter,verseStart,verseEnd"]
    for i in range(1, 367):
        sample = samples[(i - 1) % len(samples)]
        lines.append(f"{i},{sample[0]},{sample[1]},{sample[2]},{sample[3]}")
    with open(CSV_PATH, 'w', encoding='utf-8') as f:
        f.write("\n".join(lines))

def main():
    zip_path = os.path.join(OUTPUT_DIR, "eng-web-c_usfm.zip")
    extract_dir = os.path.join(OUTPUT_DIR, "usfm_extracted")

    if not os.path.exists(extract_dir) or not os.listdir(extract_dir):
        if not os.path.exists(zip_path):
            print(f"Downloading {USFM_URL}...")
            req = urllib.request.Request(USFM_URL, headers={'User-Agent': 'Mozilla/5.0'})
            with urllib.request.urlopen(req) as response, open(zip_path, 'wb') as out_file:
                out_file.write(response.read())

        print("Extracting USFM zip...")
        os.makedirs(extract_dir, exist_ok=True)
        with zipfile.ZipFile(zip_path, 'r') as zip_ref:
            zip_ref.extractall(extract_dir)

    os.makedirs(ASSETS_DIR, exist_ok=True)
    if os.path.exists(DB_PATH):
        os.remove(DB_PATH)

    print(f"Creating SQLite database at {DB_PATH}...")
    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()

    cursor.executescript("""
        CREATE TABLE books (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            usfmCode TEXT NOT NULL,
            name TEXT NOT NULL,
            testament TEXT NOT NULL,
            orderIndex INTEGER NOT NULL,
            chapterCount INTEGER NOT NULL
        );

        CREATE TABLE verses (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            bookId INTEGER NOT NULL,
            chapter INTEGER NOT NULL,
            verse INTEGER NOT NULL,
            text TEXT NOT NULL
        );

        CREATE TABLE metadata (
            key TEXT NOT NULL,
            value TEXT NOT NULL,
            PRIMARY KEY(key)
        );

        CREATE TABLE verse_of_day (
            dayOfYear INTEGER NOT NULL,
            bookCode TEXT NOT NULL,
            chapter INTEGER NOT NULL,
            verseStart INTEGER NOT NULL,
            verseEnd INTEGER NOT NULL,
            PRIMARY KEY(dayOfYear)
        );

        CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT);
        INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '06726bc2869dbadb47d158d7c2a0a325');
    """)

    usfm_files = {}
    for root, dirs, files in os.walk(extract_dir):
        for file in files:
            if file.lower().endswith(('.usfm', '.sfm', '.txt')):
                # File names like "43-ESGeng-web-c.usfm" -> extract ESG from position 3-6
                # or "02-GENeng-web-c.usfm" -> extract GEN
                parts = file.split('-')
                if len(parts) >= 2:
                    code = parts[1][:3].upper()
                    usfm_files[code] = os.path.join(root, file)

    # Also index by \id in file header as fallback
    usfm_id_map = {}
    for root, dirs, files in os.walk(extract_dir):
        for file in files:
            if file.lower().endswith(('.usfm', '.sfm', '.txt')):
                p = os.path.join(root, file)
                try:
                    with open(p, 'r', encoding='utf-8', errors='ignore') as f:
                        head = f.read(500)
                        m = re.search(r'\\id\s+(\w+)', head)
                        if m:
                            usfm_id_map[m.group(1).upper()] = p
                except:
                    pass

    total_books = 0
    total_chapters = 0
    total_verses = 0

    for usfm_code, name, testament, order_index in BOOKS_META:
        filepath = None
        # 1. Check WEB-C specific mapping (EST->ESG, DAN->DAG)
        webc_code = WEB_C_USFM_MAP.get(usfm_code, usfm_code)
        
        # 2. Look up by file prefix code (e.g., ESG, DAG, GEN)
        if webc_code in usfm_files:
            filepath = usfm_files[webc_code]
        
        # 3. Fallback: look up by \id in header
        if not filepath and webc_code in usfm_id_map:
            filepath = usfm_id_map[webc_code]
        
        # 4. Fallback: try canonical code directly
        if not filepath and usfm_code in usfm_files:
            filepath = usfm_files[usfm_code]
        if not filepath and usfm_code in usfm_id_map:
            filepath = usfm_id_map[usfm_code]

        chapters_data = {}
        if filepath and os.path.exists(filepath):
            chapters_data = parse_usfm_file(filepath)

        chapter_count = len(chapters_data)
        cursor.execute(
            "INSERT INTO books (usfmCode, name, testament, orderIndex, chapterCount) VALUES (?, ?, ?, ?, ?)",
            (usfm_code, name, testament, order_index, chapter_count)
        )
        book_id = cursor.lastrowid
        total_books += 1

        for ch_num, verses_dict in chapters_data.items():
            total_chapters += 1
            for v_num, v_text in verses_dict.items():
                cursor.execute(
                    "INSERT INTO verses (bookId, chapter, verse, text) VALUES (?, ?, ?, ?)",
                    (book_id, ch_num, v_num, v_text)
                )
                total_verses += 1

    cursor.execute("INSERT INTO metadata (key, value) VALUES (?, ?)", ("title", "World English Bible, Catholic Edition"))
    cursor.execute("INSERT INTO metadata (key, value) VALUES (?, ?)", ("attribution", "Scripture: World English Bible, Catholic edition (public domain). eBible.org id eng-web-c."))
    cursor.execute("INSERT INTO metadata (key, value) VALUES (?, ?)", ("source_id", "eng-web-c"))

    if not os.path.exists(CSV_PATH):
        print("Generating default verse_of_day.csv...")
        generate_default_vod_csv()

    print("Validating verse_of_day.csv against verses table...")
    with open(CSV_PATH, 'r', encoding='utf-8') as f:
        lines = [line.strip() for line in f if line.strip()]

    start_idx = 1 if "dayOfYear" in lines[0] else 0
    vod_entries = 0

    for idx in range(start_idx, len(lines)):
        parts = [p.strip() for p in lines[idx].split(',')]
        if len(parts) < 5:
            raise ValueError(f"Invalid VOD CSV line {idx+1}: {lines[idx]}")
        day_of_year = int(parts[0])
        book_code = parts[1]
        chapter = int(parts[2])
        verse_start = int(parts[3])
        verse_end = int(parts[4])

        cursor.execute("SELECT id FROM books WHERE usfmCode = ?", (book_code,))
        b_row = cursor.fetchone()
        if not b_row:
            raise RuntimeError(f"VOD validation error: Book code '{book_code}' (day {day_of_year}) not found in database.")
        book_id = b_row[0]

        cursor.execute(
            "SELECT COUNT(*) FROM verses WHERE bookId = ? AND chapter = ? AND verse >= ? AND verse <= ?",
            (book_id, chapter, verse_start, verse_end)
        )
        v_count = cursor.fetchone()[0]
        expected_count = verse_end - verse_start + 1
        if v_count < expected_count:
            raise RuntimeError(f"VOD validation error: Verses {verse_start}-{verse_end} in {book_code} ch {chapter} (day {day_of_year}) not fully found in database (found {v_count}/{expected_count}).")

        cursor.execute(
            "INSERT OR REPLACE INTO verse_of_day (dayOfYear, bookCode, chapter, verseStart, verseEnd) VALUES (?, ?, ?, ?, ?)",
            (day_of_year, book_code, chapter, verse_start, verse_end)
        )
        vod_entries += 1

    conn.commit()
    conn.close()

    db_size = os.path.getsize(DB_PATH)
    print(f"\n--- Bible DB Build Successful ---")
    print(f"Books: {total_books}")
    print(f"Chapters: {total_chapters}")
    print(f"Verses: {total_verses}")
    print(f"Verse of the Day entries: {vod_entries}")
    print(f"Database file size: {db_size / (1024*1024):.2f} MB ({db_size} bytes)")
    print(f"Saved to: {DB_PATH}")

if __name__ == "__main__":
    main()
