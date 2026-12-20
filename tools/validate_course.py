# -*- coding: utf-8 -*-
"""Validates the generated OpenLearn course assets. Used locally and in CI."""
import json
import os
import sys
from collections import Counter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")

VALID_TYPES = {"choice_native", "choice_target", "listening", "word_bank", "typing", "match"}
ALLOWED_KINDS = {"lesson", "review", "practice", "listening", "translation", "test"}
EXPECTED_LEVELS = ["a0", "a1", "a2", "b1", "b2"]
MIN_LESSONS = 500

# (course id, asset file, ui language, target language, native language)
COURSES = [
    ("en_ru", "course_en_ru.json", "ru", "en", "ru"),
    ("en_pl", "course_en_pl.json", "pl", "en", "pl"),
    ("pl_ru", "course_pl_ru.json", "ru", "pl", "ru"),
    ("ru_pl", "course_ru_pl.json", "pl", "ru", "pl"),
]


def fail(msg):
    print("FAIL:", msg)
    raise SystemExit(1)


def course_signature(course):
    """Structural fingerprint that must be identical across all courses."""
    sig = []
    for unit in course["units"]:
        lessons = []
        for lesson in unit["lessons"]:
            exercises = []
            for ex in lesson["exercises"]:
                if ex["type"] == "match":
                    exercises.append(("match", tuple(ex["itemIds"])))
                else:
                    exercises.append((ex["type"], ex["itemId"]))
            lessons.append((lesson["id"], lesson["kind"], lesson["xp"], tuple(exercises)))
        sig.append((unit["id"], tuple(i["id"] for i in unit["items"]), tuple(lessons)))
    return sig


def validate(course_id, filename, ui_lang, target_lang, native_lang):
    path = os.path.join(ASSETS, filename)
    if not os.path.exists(path):
        fail(f"missing {path}; run python tools/generate_course.py")
    with open(path, encoding="utf-8") as f:
        course = json.load(f)

    if course.get("version") != 2:
        fail(f"{course_id}: unexpected schema version")
    for key, expected in (
        ("id", course_id), ("uiLanguage", ui_lang),
        ("targetLanguage", target_lang), ("nativeLanguage", native_lang),
    ):
        if course.get(key) != expected:
            fail(f"{course_id}: {key} is {course.get(key)!r}, expected {expected!r}")
    for key in ("targetName", "nativeName"):
        if not str(course.get(key, "")).strip():
            fail(f"{course_id}: missing {key}")

    total = 0
    lesson_ids = set()
    item_ids = set()
    types = Counter()
    kinds = Counter()
    target_strings = Counter()

    levels = course["levels"]
    if [lv["id"] for lv in levels] != EXPECTED_LEVELS:
        fail(f"{course_id}: unexpected levels")
    for lv in levels:
        for key in ("code", "title", "subtitle", "description"):
            if not str(lv.get(key, "")).strip():
                fail(f"{course_id}: level {lv.get('id')} missing {key}")

    units = course["units"]
    if len(units) != 50:
        fail(f"{course_id}: expected 50 units, got {len(units)}")
    per_level = Counter(u["levelId"] for u in units)

    for ui, unit in enumerate(units):
        expected_unit_id = f"{unit['levelId']}-u{ui % 10 + 1}"
        if unit["id"] != expected_unit_id:
            fail(f"{course_id}: bad unit id {unit['id']}")
        if not str(unit.get("title", "")).strip():
            fail(f"{course_id}: unit {unit['id']} missing title")
        if "emoji" in unit:
            fail(f"{course_id}: unit {unit['id']} should not contain emoji data")
        items = unit["items"]
        if len(items) != 12:
            fail(f"{course_id}: unit {unit['id']} has {len(items)} items")
        unit_item_ids = set()
        for item in items:
            for key in ("id", "target", "native"):
                if not str(item.get(key, "")).strip():
                    fail(f"{course_id}: item missing {key} in {unit['id']}")
            if "en" in item:
                fail(f"{course_id}: legacy item field 'en' found in {unit['id']}")
            if item["id"] in item_ids or item["id"] in unit_item_ids:
                fail(f"{course_id}: duplicate item id {item['id']}")
            item_ids.add(item["id"])
            unit_item_ids.add(item["id"])
            target_strings[item["target"].strip().lower()] += 1
        natives = [i["native"].strip().lower() for i in items]
        if len(set(natives)) != len(natives):
            fail(f"{course_id}: duplicate native translations in {unit['id']}")
        if len({i["target"].strip().lower() for i in items}) != len(items):
            fail(f"{course_id}: duplicate target words in {unit['id']}")

        if len(unit["lessons"]) != 11:
            fail(f"{course_id}: unit {unit['id']} has {len(unit['lessons'])} lessons")
        for li, lesson in enumerate(unit["lessons"]):
            total += 1
            expected_lesson_id = f"{unit['id']}-l{li + 1:02d}"
            if lesson["id"] != expected_lesson_id:
                fail(f"{course_id}: bad lesson id {lesson['id']}")
            if lesson["id"] in lesson_ids:
                fail(f"{course_id}: duplicate lesson id {lesson['id']}")
            lesson_ids.add(lesson["id"])
            if not str(lesson.get("title", "")).strip():
                fail(f"{course_id}: empty title {lesson['id']}")
            if lesson["kind"] not in ALLOWED_KINDS:
                fail(f"{course_id}: bad kind {lesson['kind']} in {lesson['id']}")
            kinds[lesson["kind"]] += 1
            if not isinstance(lesson["xp"], int) or lesson["xp"] <= 0:
                fail(f"{course_id}: bad xp in {lesson['id']}")
            exercises = lesson["exercises"]
            if not (6 <= len(exercises) <= 12):
                fail(f"{course_id}: {lesson['id']} has {len(exercises)} exercises")
            prev_sig = None
            for ex in exercises:
                t = ex["type"]
                if t not in VALID_TYPES:
                    fail(f"{course_id}: unknown type {t}")
                types[t] += 1
                if t == "match":
                    ids = ex.get("itemIds", [])
                    if not (3 <= len(ids) <= 4) or len(set(ids)) != len(ids):
                        fail(f"{course_id}: bad match in {lesson['id']}")
                    for iid in ids:
                        if iid not in unit_item_ids:
                            fail(f"{course_id}: match references unknown item {iid}")
                    sig = ("match", tuple(ids))
                else:
                    iid = ex.get("itemId")
                    if iid not in unit_item_ids:
                        fail(f"{course_id}: exercise references unknown item {iid}")
                    sig = (t, iid)
                if sig == prev_sig:
                    fail(f"{course_id}: consecutive duplicate exercise in {lesson['id']}")
                prev_sig = sig
            if lesson["kind"] == "test" and len(exercises) < 10:
                fail(f"{course_id}: test {lesson['id']} is too short")

    if total != course["totalLessons"]:
        fail(f"{course_id}: totalLessons mismatch {total} != {course['totalLessons']}")
    if total < MIN_LESSONS:
        fail(f"{course_id}: only {total} lessons, need at least {MIN_LESSONS}")
    for lv in EXPECTED_LEVELS:
        if per_level[lv] != 10:
            fail(f"{course_id}: level {lv} has {per_level[lv]} units")
    # en and pl are target languages of other courses and must be unique everywhere.
    # Russian is the target only in ru_pl, where three words have two meanings; per-unit
    # uniqueness is still enforced above.
    if target_lang != "ru":
        dups = [k for k, v in target_strings.items() if v > 1]
        if dups:
            fail(f"{course_id}: duplicate target items: {dups[:10]}")

    print(f"[{course_id}] ui={ui_lang} {native_lang}->{target_lang} units=50 lessons={total} "
          f"items={len(item_ids)} exercises={sum(types.values())} kinds={dict(kinds)} types={dict(types)}")
    return course


def main():
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:
        pass
    courses = [validate(*spec) for spec in COURSES]
    reference = course_signature(courses[0])
    for course in courses[1:]:
        if course["totalLessons"] != courses[0]["totalLessons"]:
            fail("courses have different lesson counts")
        if course_signature(course) != reference:
            fail(f"{course['id']}: exercise structure differs from en_ru")
    expected_files = {spec[1] for spec in COURSES}
    for name in os.listdir(ASSETS):
        if name.startswith("course_") and name.endswith(".json") and name not in expected_files:
            fail(f"unexpected stale course asset: {name}")
    print("PASS: OpenLearn course structure is valid for all courses.")


if __name__ == "__main__":
    main()
