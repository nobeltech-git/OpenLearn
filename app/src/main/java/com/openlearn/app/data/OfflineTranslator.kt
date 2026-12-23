package com.openlearn.app.data

import com.openlearn.app.model.Course

/**
 * Fully offline translator on top of the bundled course dictionary
 * (600 items per course). Exact phrases win; otherwise it translates
 * word by word, keeping unknown words and punctuation as-is.
 */
object OfflineTranslator {
    private data class Dict(
        val targetToNativePhrase: Map<String, String>,
        val nativeToTargetPhrase: Map<String, String>,
        val targetToNativeWord: Map<String, String>,
        val nativeToTargetWord: Map<String, String>,
    )

    @Volatile
    private var cachedCourseId: String? = null
    @Volatile
    private var cached: Dict? = null

    private fun dictFor(course: Course): Dict {
        if (cachedCourseId == course.id) cached?.let { return it }
        val t2nPhrase = mutableMapOf<String, String>()
        val n2tPhrase = mutableMapOf<String, String>()
        val t2nWord = mutableMapOf<String, String>()
        val n2tWord = mutableMapOf<String, String>()
        for (unit in course.units) {
            for (item in unit.items) {
                t2nPhrase[ExerciseEngine.normalize(item.target)] = item.native
                n2tPhrase[ExerciseEngine.normalize(item.native)] = item.target
                if (!item.target.contains(' ')) {
                    t2nWord.putIfAbsent(ExerciseEngine.normalize(item.target), item.native)
                }
                if (!item.native.contains(' ')) {
                    n2tWord.putIfAbsent(ExerciseEngine.normalize(item.native), item.target)
                }
            }
        }
        val dict = Dict(t2nPhrase, n2tPhrase, t2nWord, n2tWord)
        cached = dict
        cachedCourseId = course.id
        return dict
    }

    /**
     * @param targetToNative true: translate target -> native, false: native -> target.
     * Returns the translation, or null when nothing could be translated at all.
     */
    fun translate(course: Course, text: String, targetToNative: Boolean): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        val dict = dictFor(course)
        val phraseMap = if (targetToNative) dict.targetToNativePhrase else dict.nativeToTargetPhrase
        val wordMap = if (targetToNative) dict.targetToNativeWord else dict.nativeToTargetWord

        phraseMap[ExerciseEngine.normalize(trimmed)]?.let { return it }

        var translatedAny = false
        val result = trimmed.split(Regex("\\s+")).joinToString(" ") { token ->
            val leading = token.takeWhile { !it.isLetterOrDigit() }
            val trailing = token.takeLastWhile { !it.isLetterOrDigit() }
            val core = token.removePrefix(leading).removeSuffix(trailing)
            if (core.isEmpty()) {
                token
            } else {
                val hit = wordMap[ExerciseEngine.normalize(core)]
                if (hit == null) {
                    token
                } else {
                    translatedAny = true
                    val cased = if (core.firstOrNull()?.isUpperCase() == true && hit.isNotEmpty()) {
                        hit.replaceFirstChar { it.uppercaseChar() }
                    } else {
                        hit
                    }
                    leading + cased + trailing
                }
            }
        }
        return if (translatedAny) result else null
    }
}
