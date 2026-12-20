package com.openlearn.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Progress of a single course. Every course (EN for RU, PL for RU, EN for PL) keeps its own progress. */
data class ProgressData(
    val levelIndex: Int = 0,
    val dailyGoal: Int = 20,
    val xp: Int = 0,
    val gems: Int = 150,
    val streak: Int = 0,
    val lastActiveDate: String = "",
    val dailyXp: Int = 0,
    val dailyDate: String = "",
    val maxUnlocked: Int = 0,
    val completed: Set<String> = emptySet(),
    val mistakes: Map<String, Int> = emptyMap(),
    val hearts: Int = MAX_HEARTS,
    val heartRefillAt: Long = 0L,
    val totalAnswers: Int = 0,
    val correctAnswers: Int = 0,
    val perfectLessons: Int = 0,
) {
    companion object {
        const val MAX_HEARTS = 5
        const val HEART_REFILL_MS = 5 * 60 * 1000L
        const val HEART_REFILL_COST = 50
    }
}

/** App-wide settings, also read by the reminder worker. */
data class GlobalSettings(
    val onboarded: Boolean = false,
    val courseId: String = "en_ru",
    val language: String = "ru",
    val reminders: Boolean = true,
    val reminderPromptDone: Boolean = false,
    val lastLessonAt: Long = 0L,
)

/**
 * Persists per-course progress and app-wide settings in SharedPreferences.
 * [ReminderWorker] reads the same file directly, so settings saved here must never overwrite
 * keys that only the worker writes (it keeps its own "lastReminderCheckAt" timestamp).
 */
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): GlobalSettings {
        val language = prefs.getString("language", "ru") ?: "ru"
        val savedCourse = prefs.getString("courseId", null)
        return GlobalSettings(
            onboarded = prefs.getBoolean("onboarded", false),
            courseId = savedCourse ?: if (language == "pl") "en_pl" else "en_ru",
            language = language,
            reminders = prefs.getBoolean("reminders", true),
            reminderPromptDone = prefs.getBoolean("reminderPromptDone", false),
            lastLessonAt = prefs.getLong("lastLessonAt", 0L),
        )
    }

    fun saveSettings(settings: GlobalSettings) {
        prefs.edit()
            .putBoolean("onboarded", settings.onboarded)
            .putString("courseId", settings.courseId)
            .putString("language", settings.language)
            .putBoolean("reminders", settings.reminders)
            .putBoolean("reminderPromptDone", settings.reminderPromptDone)
            .putLong("lastLessonAt", settings.lastLessonAt)
            .apply()
    }

    fun setLastLessonAt(now: Long) {
        prefs.edit().putLong("lastLessonAt", now).apply()
    }

    fun loadProgress(courseId: String): ProgressData {
        val raw = prefs.getString(progressKey(courseId), null) ?: return ProgressData()
        return try {
            decodeProgress(JSONObject(raw))
        } catch (_: Exception) {
            ProgressData()
        }
    }

    fun saveProgress(courseId: String, data: ProgressData) {
        prefs.edit().putString(progressKey(courseId), encodeProgress(data).toString()).apply()
    }

    private fun progressKey(courseId: String) = "progress_$courseId"

    private fun encodeProgress(data: ProgressData): JSONObject {
        val completed = JSONArray()
        data.completed.forEach { completed.put(it) }
        val mistakes = JSONObject()
        data.mistakes.forEach { (key, value) -> mistakes.put(key, value) }
        return JSONObject()
            .put("levelIndex", data.levelIndex)
            .put("dailyGoal", data.dailyGoal)
            .put("xp", data.xp)
            .put("gems", data.gems)
            .put("streak", data.streak)
            .put("lastActiveDate", data.lastActiveDate)
            .put("dailyXp", data.dailyXp)
            .put("dailyDate", data.dailyDate)
            .put("maxUnlocked", data.maxUnlocked)
            .put("completed", completed)
            .put("mistakes", mistakes)
            .put("hearts", data.hearts)
            .put("heartRefillAt", data.heartRefillAt)
            .put("totalAnswers", data.totalAnswers)
            .put("correctAnswers", data.correctAnswers)
            .put("perfectLessons", data.perfectLessons)
    }

    private fun decodeProgress(o: JSONObject): ProgressData {
        val completed = mutableSetOf<String>()
        o.optJSONArray("completed")?.let { arr ->
            for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { completed.add(it) }
        }
        val mistakes = mutableMapOf<String, Int>()
        o.optJSONObject("mistakes")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                mistakes[key] = obj.optInt(key, 0)
            }
        }
        return ProgressData(
            levelIndex = o.optInt("levelIndex", 0),
            dailyGoal = o.optInt("dailyGoal", 20),
            xp = o.optInt("xp", 0),
            gems = o.optInt("gems", 150),
            streak = o.optInt("streak", 0),
            lastActiveDate = o.optString("lastActiveDate", ""),
            dailyXp = o.optInt("dailyXp", 0),
            dailyDate = o.optString("dailyDate", ""),
            maxUnlocked = o.optInt("maxUnlocked", 0),
            completed = completed,
            mistakes = mistakes,
            hearts = o.optInt("hearts", ProgressData.MAX_HEARTS).coerceIn(0, ProgressData.MAX_HEARTS),
            heartRefillAt = o.optLong("heartRefillAt", 0L),
            totalAnswers = o.optInt("totalAnswers", 0),
            correctAnswers = o.optInt("correctAnswers", 0),
            perfectLessons = o.optInt("perfectLessons", 0),
        )
    }

    companion object {
        const val PREFS_NAME = "openlearn_progress"
    }
}
