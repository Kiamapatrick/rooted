import sqlite3
conn = sqlite3.connect('app/src/main/assets/databases/faith_content.db')
cursor = conn.cursor()
cursor.execute('SELECT verse, text FROM verses WHERE bookId = (SELECT id FROM books WHERE usfmCode = "ROM") AND chapter = 14 ORDER BY verse')
for row in cursor.fetchall():
    print('v' + str(row[0]) + ': ' + row[1][:150])
print("---")
cursor.execute('SELECT verse, text FROM verses WHERE bookId = (SELECT id FROM books WHERE usfmCode = "ROM") AND chapter = 15 ORDER BY verse')
for row in cursor.fetchall():
    print('v' + str(row[0]) + ': ' + row[1][:150])