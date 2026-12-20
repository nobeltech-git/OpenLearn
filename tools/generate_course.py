# -*- coding: utf-8 -*-
"""Builds the OpenLearn offline course assets from the curated source data.

Run from the repository root:
    python tools/generate_course.py
Outputs:
    app/src/main/assets/course_en_ru.json   (English for Russian speakers)
    app/src/main/assets/course_en_pl.json   (English for Polish speakers)
    app/src/main/assets/course_pl_ru.json   (Polish for Russian speakers)
    app/src/main/assets/course_ru_pl.json   (Russian for Polish speakers)
"""
from __future__ import annotations

import json
import os
import sys
from collections import Counter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from course_source_a import UNITS_A  # noqa: E402
from course_source_b import UNITS_B  # noqa: E402
from course_source_c import UNITS_C  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS_DIR = os.path.join(ROOT, "app", "src", "main", "assets")

LEVELS = [
    dict(
        id="a0", code="A0",
        title_ru="С нуля", subtitle_ru="Первые слова и фразы",
        description_ru="Я только начинаю учить язык",
        title_pl="Od zera", subtitle_pl="Pierwsze słowa i zwroty",
        description_pl="Dopiero zaczynam naukę języka",
    ),
    dict(
        id="a1", code="A1",
        title_ru="Начальный", subtitle_ru="Простая повседневная речь",
        description_ru="Знаю базовые слова и простые фразы",
        title_pl="Podstawowy", subtitle_pl="Prosta codzienna komunikacja",
        description_pl="Znam podstawowe słowa i proste zwroty",
    ),
    dict(
        id="a2", code="A2",
        title_ru="Средний", subtitle_ru="Уверенное общение в быту",
        description_ru="Могу поддержать простой разговор",
        title_pl="Średniozaawansowany", subtitle_pl="Pewna komunikacja na co dzień",
        description_pl="Potrafię poprowadzić prostą rozmowę",
    ),
    dict(
        id="b1", code="B1",
        title_ru="Выше среднего", subtitle_ru="Мнения, работа и путешествия",
        description_ru="Говорю на знакомые темы и выражаю мысли",
        title_pl="Wyższy średni", subtitle_pl="Opinie, praca i podróże",
        description_pl="Mówię na znane tematy i wyrażam myśli",
    ),
    dict(
        id="b2", code="B2",
        title_ru="Продвинутый", subtitle_ru="Сложные темы и дискуссии",
        description_ru="Свободно обсуждаю абстрактные и рабочие темы",
        title_pl="Zaawansowany", subtitle_pl="Trudne tematy i dyskusje",
        description_pl="Swobodnie rozmawiam o tematach abstrakcyjnych i zawodowych",
    ),
]

LESSON_TITLES = {
    "ru": {
        "new": ["Новые слова 1", "Новые слова 2", "Новые слова 3", "Новые слова 4"],
        "review1": "Повторение 1",
        "review2": "Повторение 2",
        "practice": "Смешанная практика",
        "listening": "Аудирование",
        "translation": "Перевод",
        "big_review": "Большое повторение",
        "test": "Итоговый тест",
    },
    "pl": {
        "new": ["Nowe słowa 1", "Nowe słowa 2", "Nowe słowa 3", "Nowe słowa 4"],
        "review1": "Powtórka 1",
        "review2": "Powtórka 2",
        "practice": "Praktyka mieszana",
        "listening": "Słuchanie",
        "translation": "Tłumaczenie",
        "big_review": "Wielka powtórka",
        "test": "Test końcowy",
    },
}

# (course id, interface language, target language, native language, target name, native name)
COURSES = [
    ("en_ru", "ru", "en", "ru", "Английский", "Русский"),
    ("en_pl", "pl", "en", "pl", "Angielski", "Polski"),
    ("pl_ru", "ru", "pl", "ru", "Польский", "Русский"),
    ("ru_pl", "pl", "ru", "pl", "Rosyjski", "Polski"),
]


# (type, item indices) recipes
def plan_new(a: int, b: int, c: int):
    return [
        ("choice_native", [a]),
        ("choice_native", [b]),
        ("choice_native", [c]),
        ("choice_target", [a]),
        ("listening", [b]),
        ("word_bank", [c]),
        ("typing", [a]),
        ("match", [a, b, c]),
    ]


def unit_lesson_plans():
    return [
        ("new", 10, plan_new(0, 1, 2)),
        ("new", 10, plan_new(3, 4, 5)),
        ("new", 10, plan_new(6, 7, 8)),
        ("new", 10, plan_new(9, 10, 11)),
        ("review", 12, [
            ("match", [0, 1, 2, 3]), ("choice_native", [4]), ("choice_target", [5]),
            ("listening", [0]), ("word_bank", [1]), ("typing", [2]),
            ("choice_target", [3]), ("choice_native", [5]),
        ]),
        ("review", 12, [
            ("match", [6, 7, 8, 9]), ("choice_native", [10]), ("choice_target", [11]),
            ("listening", [6]), ("word_bank", [7]), ("typing", [8]),
            ("choice_target", [9]), ("choice_native", [11]),
        ]),
        ("practice", 12, [
            ("match", [0, 3, 6, 9]), ("choice_native", [1]), ("choice_target", [2]),
            ("listening", [4]), ("word_bank", [5]), ("typing", [7]),
            ("choice_native", [8]), ("choice_target", [10]), ("word_bank", [11]),
        ]),
        ("listening", 12, [
            ("listening", [0]), ("listening", [2]), ("listening", [4]), ("listening", [6]),
            ("listening", [8]), ("listening", [10]), ("listening", [1]), ("listening", [5]),
        ]),
        ("translation", 12, [
            ("word_bank", [0]), ("typing", [1]), ("word_bank", [3]), ("typing", [4]),
            ("word_bank", [6]), ("typing", [7]), ("word_bank", [9]), ("typing", [10]),
        ]),
        ("review", 15, [
            ("match", [1, 4, 7, 10]), ("choice_native", [0]), ("choice_target", [2]),
            ("listening", [3]), ("word_bank", [5]), ("typing", [6]),
            ("choice_target", [8]), ("word_bank", [9]), ("typing", [11]),
        ]),
        ("test", 20, [
            ("listening", [0]), ("choice_native", [1]), ("choice_target", [2]),
            ("word_bank", [3]), ("typing", [4]), ("listening", [5]),
            ("match", [6, 7, 8, 9]), ("typing", [10]), ("word_bank", [11]),
            ("choice_target", [8]),
        ]),
    ]


LESSON_META = {
    0: ("new", "lesson", 0),
    1: ("new", "lesson", 1),
    2: ("new", "lesson", 2),
    3: ("new", "lesson", 3),
    4: ("review1", "review", None),
    5: ("review2", "review", None),
    6: ("practice", "practice", None),
    7: ("listening", "listening", None),
    8: ("translation", "translation", None),
    9: ("big_review", "review", None),
    10: ("test", "test", None),
}


def validate_source(all_units):
    errors = []
    if len(all_units) != 50:
        errors.append(f"expected 50 units, got {len(all_units)}")
    per_level = Counter(u["level"] for u in all_units)
    for lv in LEVELS:
        if per_level[lv["id"]] != 10:
            errors.append(f"level {lv['id']} has {per_level[lv['id']]} units, expected 10")

    # English and Polish must be unique across the whole course because they are the target
    # language in two courses. Russian is the target only in ru_pl; three Russian words have two
    # meanings ("карта", "предложение", "фотография"), so uniqueness is enforced per unit for it.
    seen_target = {"en": {}, "pl": {}}
    seen_ids = set()
    for ui, unit in enumerate(all_units):
        uid = f"{unit['level']}-u{ui % 10 + 1}"
        if uid in seen_ids:
            errors.append(f"duplicate unit id {uid}")
        seen_ids.add(uid)
        if len(unit["items"]) != 12:
            errors.append(f"{unit['title_ru']}: expected 12 items, got {len(unit['items'])}")
        for field in ("title_ru", "title_pl"):
            if not unit.get(field):
                errors.append(f"{uid}: missing {field}")
        seen_ru, seen_pl = set(), set()
        for ii, item in enumerate(unit["items"]):
            if len(item) != 3:
                errors.append(f"{uid} item {ii}: expected (en, ru, pl)")
                continue
            en, ru, pl = (s.strip() for s in item)
            if not en or not ru or not pl:
                errors.append(f"{uid} item {ii}: empty value")
            for lang, value, seen in (("en", en, seen_target["en"]), ("pl", pl, seen_target["pl"])):
                key = value.lower()
                if key in seen:
                    errors.append(f"duplicate {lang} '{value}' ({uid} and {seen[key]})")
                seen[key] = uid
            if ru.lower() in seen_ru:
                errors.append(f"{uid}: duplicate Russian '{ru}'")
            if pl.lower() in seen_pl:
                errors.append(f"{uid}: duplicate Polish '{pl}'")
            seen_ru.add(ru.lower())
            seen_pl.add(pl.lower())

    plans = unit_lesson_plans()
    if len(plans) != 11:
        errors.append("expected 11 lesson plans per unit")
    exercise_types = Counter()
    for kind, _, plan in plans:
        exercise_types.update(t for t, _ in plan)
        for t, idxs in plan:
            if t == "match":
                if not (3 <= len(idxs) <= 4) or len(set(idxs)) != len(idxs):
                    errors.append(f"bad match payload {idxs}")
            elif len(idxs) != 1 or not (0 <= idxs[0] < 12):
                errors.append(f"bad exercise payload {t} {idxs}")
    return errors, exercise_types


def build_course(course_id, ui_lang, target_lang, native_lang, target_name, native_name, raw_units):
    titles = LESSON_TITLES[ui_lang]
    plans = unit_lesson_plans()
    target_key = {"en": 0, "ru": 1, "pl": 2}[target_lang]
    native_key = {"en": 0, "ru": 1, "pl": 2}[native_lang]
    course_levels = []
    course_units = []
    unit_counter = 0
    lesson_counter = 0
    for level_index, level in enumerate(LEVELS):
        level_units = raw_units[level_index * 10:(level_index + 1) * 10]
        for local_index, raw in enumerate(level_units):
            unit_counter += 1
            unit_id = f"{level['id']}-u{local_index + 1}"
            items = []
            for ii, raw_item in enumerate(raw["items"]):
                items.append({
                    "id": f"{unit_id}-i{ii + 1:02d}",
                    "target": raw_item[target_key].strip(),
                    "native": raw_item[native_key].strip(),
                })
            lessons = []
            for slot, (kind, xp_reward, plan) in enumerate(plans):
                lesson_counter += 1
                meta_key, lesson_kind, title_idx = LESSON_META[slot]
                title = titles[meta_key][title_idx] if title_idx is not None else titles[meta_key]
                exercises = []
                for ex_type, idxs in plan:
                    if ex_type == "match":
                        exercises.append({"type": "match", "itemIds": [items[i]["id"] for i in idxs]})
                    else:
                        exercises.append({"type": ex_type, "itemId": items[idxs[0]]["id"]})
                lessons.append({
                    "id": f"{unit_id}-l{slot + 1:02d}",
                    "number": slot + 1,
                    "title": title,
                    "kind": lesson_kind,
                    "xp": xp_reward,
                    "exercises": exercises,
                })
            course_units.append({
                "id": unit_id,
                "levelId": level["id"],
                "number": unit_counter,
                "title": raw["title_pl"] if ui_lang == "pl" else raw["title_ru"],
                "colorIndex": (unit_counter - 1) % 10,
                "items": items,
                "lessons": lessons,
            })
        course_levels.append({
            "id": level["id"],
            "code": level["code"],
            "title": level[f"title_{ui_lang}"],
            "subtitle": level[f"subtitle_{ui_lang}"],
            "description": level[f"description_{ui_lang}"],
            "unitStart": level_index * 10,
            "unitCount": 10,
        })

    return {
        "version": 2,
        "id": course_id,
        "uiLanguage": ui_lang,
        "targetLanguage": target_lang,
        "nativeLanguage": native_lang,
        "targetName": target_name,
        "nativeName": native_name,
        "totalLessons": lesson_counter,
        "levels": course_levels,
        "units": course_units,
    }


def main():
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:
        pass
    all_units = UNITS_A + UNITS_B + UNITS_C
    errors, exercise_types = validate_source(all_units)
    if errors:
        print("Course source errors:")
        for err in errors:
            print("  -", err)
        raise SystemExit(1)

    os.makedirs(ASSETS_DIR, exist_ok=True)
    # Remove assets from earlier versions of the schema.
    for old_name in ("course_ru.json", "course_pl.json"):
        old_path = os.path.join(ASSETS_DIR, old_name)
        if os.path.exists(old_path):
            os.remove(old_path)

    for course_id, ui_lang, target_lang, native_lang, target_name, native_name in COURSES:
        course = build_course(course_id, ui_lang, target_lang, native_lang, target_name, native_name, all_units)
        path = os.path.join(ASSETS_DIR, f"course_{course_id}.json")
        with open(path, "w", encoding="utf-8") as f:
            json.dump(course, f, ensure_ascii=False, separators=(",", ":"))
        print(f"Wrote course_{course_id}.json: {course['totalLessons']} lessons, "
              f"{len(course['units'])} units, {len(json.dumps(course, ensure_ascii=False))} chars")

    print("Exercise types:", dict(exercise_types))
    print(f"Items per language: {sum(len(u['items']) for u in all_units)}")
    print("PASS")


if __name__ == "__main__":
    main()
