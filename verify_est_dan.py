import sqlite3
conn = sqlite3.connect('app/src/main/assets/databases/faith_content.db')
cursor = conn.cursor()
cursor.execute('SELECT usfmCode, name, chapterCount FROM books WHERE usfmCode IN ("EST", "DAN") ORDER BY usfmCode')
for row in cursor.fetchall():
    print(row)
cursor.execute('SELECT bookId, COUNT(*) FROM verses WHERE bookId IN (SELECT id FROM books WHERE usfmCode IN ("EST", "DAN")) GROUP BY bookId')
for row in cursor.fetchall():
    print('Verses:', row)