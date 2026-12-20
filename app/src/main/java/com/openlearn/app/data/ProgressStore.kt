package com.openlearn.app.data

import android.content.Context
import org.json.JSONObject

data class ProgressData(
    val onboarded: Boolean = false,
    val language: String = "ru",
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

class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("openlearn_progress", Context.MODE_PRIVATE)

    fun load(): ProgressData {
        if (!prefs.getBoolean("onboarded", false)) {
            return ProgressData()
        }
        val completed = prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()
        val mistakes = mutableMapOf<String, Int>()
        val rawMistakes = prefs.getString("mistakes", "{}") ?: "{}"
        try {
            val obj = JSONObject(rawMistakes)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                mistakes[key] = obj.optInt(key, 0)
            }
        } catch (_: Exception) {
            // Ignore a corrupted mistakes map; progress is still usable.
        }
        return ProgressData(
            onboarded = true,
            language = prefs.getString("language", "ru") ?: "ru",
            levelIndex = prefs.getInt("levelIndex", 0),
            dailyGoal = prefs.getInt("dailyGoal", 20),
            xp = prefs.getInt("xp", 0),
            gems = prefs.getInt("gems", 150),
            streak = prefs.getInt("streak", 0),
            lastActiveDate = prefs.getString("lastActiveDate", "") ?: "",
            dailyXp = prefs.getInt("dailyXp", 0),
            dailyDate = prefs.getString("dailyDate", "") ?: "",
            maxUnlocked = prefs.getInt("maxUnlocked", 0),
            completed = completed,
            mistakes = mistakes,
            hearts = prefs.getInt("hearts", ProgressData.MAX_HEARTS).coerceIn(0, ProgressData.MAX_HEARTS),
            heartRefillAt = prefs.getLong("heartRefillAt", 0L),
            totalAnswers = prefs.getInt("totalAnswers", 0),
            correctAnswers = prefs.getInt("correctAnswers", 0),
            perfectLessons = prefs.getInt("perfectLessons", 0),
        )
    }

    fun save(data: ProgressData) {
        val mistakesObj = JSONObject()
        data.mistakes.forEach { (key, value) -> mistakesObj.put(key, value) }
        prefs.edit()
            .putBoolean("onboarded", data.onboarded)
            .putString("language", data.language)
            .putInt("levelIndex", data.levelIndex)
            .putInt("dailyGoal", data.dailyGoal)
            .putInt("xp", data.xp)
            .putInt("gems", data.gems)
            .putInt("streak", data.streak)
            .putString("lastActiveDate", data.lastActiveDate)
            .putInt("dailyXp", data.dailyXp)
            .putString("dailyDate", data.dailyDate)
            .putInt("maxUnlocked", data.maxUnlocked)
            .putStringSet("completed", data.completed.toSet())
            .putString("mistakes", mistakesObj.toString())
            .putInt("hearts", data.hearts)
            .putLong("heartRefillAt", data.heartRefillAt)
            .putInt("totalAnswers", data.totalAnswers)
            .putInt("correctAnswers", data.correctAnswers)
            .putInt("perfectLessons", data.perfectLessons)
            .apply()
    }
}
