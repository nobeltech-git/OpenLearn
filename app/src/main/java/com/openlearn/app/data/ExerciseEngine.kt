package com.openlearn.app.data

import com.openlearn.app.model.Item
import java.text.Normalizer
import java.util.Locale
import kotlin.random.Random

data class BankToken(val id: Int, val text: String)

object ExerciseEngine {
    /**
     * Normalizes answers and tokens: case, punctuation, apostrophes, extra spaces AND
     * diacritics are ignored, so typing `c` counts for `ć`, `l` for `ł`, `e` for `ё`, etc.
     */
    fun normalize(text: String): String {
        val lowered = text.lowercase(Locale.ROOT)
            .replace('’', '\'')
            .replace('‘', '\'')
            // Letters that do not decompose under NFD:
            .replace('ł', 'l').replace('ø', 'o').replace('đ', 'd')
            .replace("æ", "ae").replace("œ", "oe").replace("ß", "ss")
        val decomposed = Normalizer.normalize(lowered, Normalizer.Form.NFD)
        val cleaned = decomposed
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return cleaned
    }

    fun seedFor(lessonId: String, exerciseIndex: Int, salt: Int = 0): Long =
        lessonId.hashCode().toLong() * 1_000_003L + exerciseIndex * 9_973L + salt * 7_919L

    /** Builds four options. [useNative] = true offers native translations for a target prompt. */
    fun choiceOptions(target: Item, pool: List<Item>, useNative: Boolean, seed: Long): List<String> {
        val random = Random(seed)
        val targetText = if (useNative) target.native else target.target
        val seen = mutableSetOf(normalize(targetText))
        val candidates = mutableListOf<String>()
        for (item in pool.shuffled(random)) {
            if (item.id == target.id) continue
            val text = if (useNative) item.native else item.target
            val key = normalize(text)
            if (key.isNotEmpty() && seen.add(key)) {
                candidates.add(text)
                if (candidates.size == 3) break
            }
        }
        val options = (candidates + targetText).toMutableList()
        options.shuffle(random)
        return options
    }

    /** Splits the target phrase into words and adds a few distractor words from the same unit. */
    fun buildBank(target: Item, pool: List<Item>, seed: Long): List<BankToken> {
        val random = Random(seed)
        val targetTokens = target.target.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val targetNorm = targetTokens.map { normalize(it) }.toSet()
        val extras = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        for (item in pool.shuffled(random)) {
            if (item.id == target.id) continue
            for (token in item.target.trim().split(Regex("\\s+"))) {
                val norm = normalize(token)
                if (norm.isNotEmpty() && norm !in targetNorm && seen.add(norm)) {
                    extras.add(token)
                }
            }
            if (extras.size >= 3) break
        }
        val tokens = (targetTokens + extras.take(3)).shuffled(random)
        return tokens.mapIndexed { index, text -> BankToken(index, text) }
    }

    fun shuffledItems(ids: List<String>, seed: Long): List<String> =
        ids.shuffled(Random(seed))
}

fun normalizeAnswerText(text: String): String = ExerciseEngine.normalize(text)
