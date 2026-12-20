# -*- coding: utf-8 -*-
"""Validates the generated OpenLearn course assets. Used locally and in CI."""
import json
import os
import sys
from collections import Counter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")

VALID_TYPES = {"choice_native", "choice_english", "listening", "word_bank", "typing", "match"}
ALLOWED_KINDS = {"lesson", "review", "practice", "listening", "translation", "test"}
EXPECTED_LEVELS = ["a0", "a1", "a2", "b1", "b2"]
MIN_LESSONS = 500


def fail(msg):
    print("FAIL:", msg)
    raise SystemExit(1)


def validate(lang):
    path = os.path.join(ASSETS, f"course_{lang}.json")
    if not os.path.exists(path):
        fail(f"missing {path}; run python tools/generate_course.py")
    with open(path, encoding="utf-8") as f:
        course = json.load(f)

    total = 0
    unit_counter = 0
    lesson_ids = set()
    item_ids = set()
    types = Counter()
    kinds = Counter()
    en_strings = Counter()

    levels = course["levels"]
    if [lv["id"] for lv in levels] != EXPECTED_LEVELS:
        fail(f"{lang}: unexpected levels")
    if len(levels) != 5:
        fail(f"{lang}: expected 5 levels")
    for lv in levels:
        for key in ("code", "title", "subtitle", "description"):
            if not str(lv.get(key, "")).strip():
                fail(f"{lang}: level {lv.get('id')} missing {key}")

    units = course["units"]
    if len(units) != 50:
        fail(f"{lang}: expected 50 units, got {len(units)}")
    per_level = Counter(u["levelId"] for u in units)

    for ui, unit in enumerate(units):
        unit_counter += 1
        expected_unit_id = f"{unit['levelId']}-u{ui % 10 + 1}"
        if unit["id"] != expected_unit_id:
            fail(f"{lang}: bad unit id {unit['id']}")
        if not (unit["title"].strip() and unit["emoji"].strip()):
            fail(f"{lang}: unit {unit['id']} missing title/emoji")
        items = unit["items"]
        if len(items) != 12:
            fail(f"{lang}: unit {unit['id']} has {len(items)} items")
        unit_item_ids = set()
        for item in items:
            for key in ("id", "en", "native"):
                if not str(item.get(key, "")).strip():
                    fail(f"{lang}: item missing {key} in {unit['id']}")
            if item["id"] in item_ids or item["id"] in unit_item_ids:
                fail(f"{lang}: duplicate item id {item['id']}")
            item_ids.add(item["id"])
            unit_item_ids.add(item["id"])
            en_strings[item["en"].lower()] += 1
        natives = [i["native"].strip().lower() for i in items]
        if len(set(natives)) != len(natives):
            fail(f"{lang}: duplicate native translations in {unit['id']}")
        if len({i["en"].lower() for i in items}) != len(items):
            fail(f"{lang}: duplicate English in {unit['id']}")

        if len(unit["lessons"]) != 11:
            fail(f"{lang}: unit {unit['id']} has {len(unit['lessons'])} lessons")
        for li, lesson in enumerate(unit["lessons"]):
            total += 1
            expected_lesson_id = f"{unit['id']}-l{li + 1:02d}"
            if lesson["id"] != expected_lesson_id:
                fail(f"{lang}: bad lesson id {lesson['id']}")
            if lesson["id"] in lesson_ids:
                fail(f"{lang}: duplicate lesson id {lesson['id']}")
            lesson_ids.add(lesson["id"])
            if not lesson["title"].strip():
                fail(f"{lang}: empty title {lesson['id']}")
            if lesson["kind"] not in ALLOWED_KINDS:
                fail(f"{lang}: bad kind {lesson['kind']} in {lesson['id']}")
            kinds[lesson["kind"]] += 1
            if not isinstance(lesson["xp"], int) or lesson["xp"] <= 0:
                fail(f"{lang}: bad xp in {lesson['id']}")
            exercises = lesson["exercises"]
            if not (6 <= len(exercises) <= 12):
                fail(f"{lang}: {lesson['id']} has {len(exercises)} exercises")
            prev_sig = None
            for ex in exercises:
                t = ex["type"]
                if t not in VALID_TYPES:
                    fail(f"{lang}: unknown type {t}")
                types[t] += 1
                if t == "match":
                    ids = ex.get("itemIds", [])
                    if not (3 <= len(ids) <= 4) or len(set(ids)) != len(ids):
                        fail(f"{lang}: bad match in {lesson['id']}")
                    for iid in ids:
                        if iid not in unit_item_ids:
                            fail(f"{lang}: match references unknown item {iid}")
                    sig = ("match", tuple(ids))
                else:
                    iid = ex.get("itemId")
                    if iid not in unit_item_ids:
                        fail(f"{lang}: exercise references unknown item {iid}")
                    sig = (t, iid)
                if sig == prev_sig:
                    fail(f"{lang}: consecutive duplicate exercise in {lesson['id']}")
                prev_sig = sig

            if lesson["kind"] == "test" and len(exercises) < 10:
                fail(f"{lang}: test {lesson['id']} is too short")

    if total != course["totalLessons"]:
        fail(f"{lang}: totalLessons mismatch {total} != {course['totalLessons']}")
    if total < MIN_LESSONS:
        fail(f"{lang}: only {total} lessons, need at least {MIN_LESSONS}")
    for lv in EXPECTED_LEVELS:
        if per_level[lv] != 10:
            fail(f"{lang}: level {lv} has {per_level[lv]} units")
    if any(v > 1 for v in en_strings.values()):
        dups = [k for k, v in en_strings.items() if v > 1]
        fail(f"{lang}: duplicate English items: {dups}")

    print(f"[{lang}] units=50 lessons={total} items={len(item_ids)} "
          f"exercises={sum(types.values())} kinds={dict(kinds)} types={dict(types)}")
    return course


def main():
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:
        pass
    courses = [validate("ru"), validate("pl")]
    ru, pl = courses
    if ru["totalLessons"] != pl["totalLessons"]:
        fail("RU and PL courses have different lesson counts")
    for ru_u, pl_u in zip(ru["units"], pl["units"]):
        if ru_u["id"] != pl_u["id"] or len(ru_u["lessons"]) != len(pl_u["lessons"]):
            fail(f"structure mismatch between RU and PL in {ru_u['id']}")
    print("PASS: OpenLearn course structure is valid.")


if __name__ == "__main__":
    main()
