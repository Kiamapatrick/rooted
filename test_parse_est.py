import sys
sys.path.insert(0, 'tools/lectionary')
from build_lectionary import parse_reference, BOOK_MAP

# Test parsing
ref = "Esther C:12, 14-16, 23-25"
segments = parse_reference(ref)
print("Parsed segments for:", ref)
for seg in segments:
    print(seg)

# Also test the book map
print("\nBOOK_MAP['ESTHER'] =", BOOK_MAP.get('ESTHER'))
print("BOOK_MAP['EST'] =", BOOK_MAP.get('EST'))