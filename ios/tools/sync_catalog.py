#!/usr/bin/env python3
"""Export this project's literal Kotlin catalog without retyping or translating it."""
import argparse
import json
from pathlib import Path
import re
import sys

IOS = Path(__file__).resolve().parents[1]
SOURCE = IOS.parent / 'app/src/main/java/com/example/data/HadithsData.kt'
OUTPUT = IOS / 'SmallDeeds/Catalog.json'
STRING = r'"(?:[^"\\\n]|\\.)*"'
CHAPTER = re.compile(rf' *Chapter\((\d+), ({STRING}), ({STRING}), (\d+)\.\.(\d+), ({STRING}), ({STRING})\),?')
FIELD = re.compile(rf'\s*(\w+) = ({STRING}|\d+),?')
FIELDS = {'id', 'chapter', 'chapterName', 'title', 'description', 'arabicText', 'translation', 'narrator', 'reference'}


def export(text):
    chapters, entries = [], []
    for line in text.splitlines():
        if line.strip().startswith('Chapter('):
            match = CHAPTER.fullmatch(line)
            if not match:
                raise ValueError(f'Unsupported chapter line: {line}')
            cid, title, subtitle, start, end, _, _ = match.groups()
            chapters.append(dict(id=int(cid), title=json.loads(title), subtitle=json.loads(subtitle),
                                 first=int(start), last=int(end)))

    for block in re.findall(r'^ *Hadith\(\n(.*?)^ *\),?$', text, re.M | re.S):
        entry = {}
        for line in block.splitlines():
            match = FIELD.fullmatch(line)
            if not match or match[1] in entry:
                raise ValueError(f'Unsupported catalog field: {line}')
            entry[match[1]] = json.loads(match[2])
        if set(entry) != FIELDS or not all(entry.values()):
            raise ValueError(f'Missing or unexpected field in hadith {entry.get("id")}')
        entries.append(entry)

    if not chapters or not entries or len(entries) != len(re.findall(r'^\s*Hadith\(', text, re.M)):
        raise ValueError('Catalog incomplete')
    if [c['id'] for c in chapters] != list(range(1, len(chapters) + 1)):
        raise ValueError('Chapter IDs must be consecutive')
    if [h['id'] for h in entries] != list(range(1, len(entries) + 1)):
        raise ValueError('Hadith IDs must be consecutive')
    for chapter in chapters:
        ids = [h['id'] for h in entries if h['chapter'] == chapter['id']]
        if ids != list(range(chapter['first'], chapter['last'] + 1)):
            raise ValueError(f'Inconsistent range for chapter {chapter["id"]}')
    for h in entries:
        if not 1 <= h['chapter'] <= len(chapters) or h['chapterName'] != chapters[h['chapter'] - 1]['title']:
            raise ValueError(f'Unknown chapter for hadith {h["id"]}')
    return json.dumps(dict(chapters=chapters, hadiths=entries), ensure_ascii=False, indent=2) + '\n'


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true', help='Fail if the checked-in catalog is stale')
    args = parser.parse_args()
    result = export(SOURCE.read_text(encoding='utf-8'))
    if args.check:
        if not OUTPUT.is_file() or OUTPUT.read_text(encoding='utf-8') != result:
            sys.exit('Catalog.json is out of date. Run python3 ios/tools/sync_catalog.py')
    else:
        OUTPUT.write_text(result, encoding='utf-8')
