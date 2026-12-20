package com.openlearn.app.data

import android.content.Context
import com.openlearn.app.model.Course
import com.openlearn.app.model.parseCourse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CourseRepository(private val context: Context) {
    private val cache = mutableMapOf<String, Course>()

    suspend fun load(language: String): Course = withContext(Dispatchers.IO) {
        cache[language]?.let { return@withContext it }
        val json = context.assets.open("course_$language.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        parseCourse(json).also { cache[language] = it }
    }
}
