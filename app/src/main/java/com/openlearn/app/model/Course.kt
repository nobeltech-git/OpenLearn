package com.openlearn.app.model

import org.json.JSONArray
import org.json.JSONObject

/** A bilingual vocabulary item. [target] is in the language being learned, [native] in the learner's language. */
data class Item(
    val id: String,
    val target: String,
    val native: String,
)

data class Exercise(
    val type: String,
    val itemId: String? = null,
    val itemIds: List<String> = emptyList(),
)

data class Lesson(
    val id: String,
    val number: Int,
    val title: String,
    val kind: String,
    val xp: Int,
    val exercises: List<Exercise>,
)

/** Named CourseUnit (not Unit) so it never shadows kotlin.Unit. */
data class CourseUnit(
    val id: String,
    val levelId: String,
    val number: Int,
    val title: String,
    val colorIndex: Int,
    val items: List<Item>,
    val lessons: List<Lesson>,
)

data class Level(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val unitStart: Int,
    val unitCount: Int,
)

data class FlatLesson(
    val unit: CourseUnit,
    val lesson: Lesson,
    val position: Int,
)

data class Course(
    val id: String,
    val uiLanguage: String,
    val targetLanguage: String,
    val nativeLanguage: String,
    val targetName: String,
    val nativeName: String,
    val totalLessons: Int,
    val levels: List<Level>,
    val units: List<CourseUnit>,
) {
    val itemsById: Map<String, Item> by lazy {
        units.asSequence().flatMap { it.items.asSequence() }.associateBy { it.id }
    }

    val flatLessons: List<FlatLesson> by lazy {
        var pos = 0
        units.flatMap { unit ->
            unit.lessons.map { lesson -> FlatLesson(unit, lesson, pos++) }
        }
    }

    val lessonPosition: Map<String, Int> by lazy {
        flatLessons.withIndex().associate { (index, value) -> value.lesson.id to index }
    }

    val flatByLessonId: Map<String, FlatLesson> by lazy {
        flatLessons.associateBy { it.lesson.id }
    }

    fun lessonAt(position: Int): FlatLesson? = flatLessons.getOrNull(position)

    fun levelStartPosition(levelIndex: Int): Int {
        val level = levels.getOrNull(levelIndex) ?: return 0
        val unit = units.getOrNull(level.unitStart) ?: return 0
        return unit.lessons.firstOrNull()?.let { lessonPosition[it.id] } ?: 0
    }
}

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

fun parseCourse(json: String): Course {
    val root = JSONObject(json)
    val levels = root.getJSONArray("levels").objects().map { o ->
        Level(
            id = o.getString("id"),
            code = o.getString("code"),
            title = o.getString("title"),
            subtitle = o.getString("subtitle"),
            description = o.getString("description"),
            unitStart = o.getInt("unitStart"),
            unitCount = o.getInt("unitCount"),
        )
    }
    val units = root.getJSONArray("units").objects().map { u ->
        val items = u.getJSONArray("items").objects().map { i ->
            Item(
                id = i.getString("id"),
                target = i.getString("target"),
                native = i.getString("native"),
            )
        }
        val lessons = u.getJSONArray("lessons").objects().map { l ->
            val exercises = l.getJSONArray("exercises").objects().map { e ->
                val ids = e.optJSONArray("itemIds")?.let { arr ->
                    (0 until arr.length()).map { idx -> arr.getString(idx) }
                } ?: emptyList()
                Exercise(
                    type = e.getString("type"),
                    itemId = e.optString("itemId").takeIf { it.isNotBlank() && it != "null" },
                    itemIds = ids,
                )
            }
            Lesson(
                id = l.getString("id"),
                number = l.getInt("number"),
                title = l.getString("title"),
                kind = l.getString("kind"),
                xp = l.getInt("xp"),
                exercises = exercises,
            )
        }
        CourseUnit(
            id = u.getString("id"),
            levelId = u.getString("levelId"),
            number = u.getInt("number"),
            title = u.getString("title"),
            colorIndex = u.getInt("colorIndex"),
            items = items,
            lessons = lessons,
        )
    }
    return Course(
        id = root.getString("id"),
        uiLanguage = root.getString("uiLanguage"),
        targetLanguage = root.getString("targetLanguage"),
        nativeLanguage = root.getString("nativeLanguage"),
        targetName = root.getString("targetName"),
        nativeName = root.getString("nativeName"),
        totalLessons = root.getInt("totalLessons"),
        levels = levels,
        units = units,
    )
}
