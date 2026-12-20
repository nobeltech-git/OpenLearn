package com.openlearn.app.data

import android.content.Context
import com.openlearn.app.model.Item
import org.json.JSONObject
import java.util.Locale
import kotlin.random.Random

data class BankToken(val id: Int, val text: String)

object ExerciseEngine {
    /** Normalizes English answers and tokens: case, punctuation and extra spaces are ignored. */
    fun normalize(text: String): String {
        val cleaned = text.lowercase(Locale.ROOT)
            .replace('’', '\'')
            .replace('‘', '\'')
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return cleaned
    }

    fun seedFor(lessonId: String, exerciseIndex: Int, salt: Int = 0): Long =
        lessonId.hashCode().toLong() * 1_000_003L + exerciseIndex * 9_973L + salt * 7_919L

    fun choiceOptions(target: Item, pool: List<Item>, useNative: Boolean, seed: Long): List<String> {
        val random = Random(seed)
        val targetText = if (useNative) target.native else target.en
        val seen = mutableSetOf(normalize(targetText))
        val candidates = mutableListOf<String>()
        for (item in pool.shuffled(random)) {
            if (item.id == target.id) continue
            val text = if (useNative) item.native else item.en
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

    fun buildBank(target: Item, pool: List<Item>, seed: Long): List<BankToken> {
        val random = Random(seed)
        val targetTokens = target.en.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val targetNorm = targetTokens.map { normalize(it) }.toSet()
        val extras = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        for (item in pool.shuffled(random)) {
            if (item.id == target.id) continue
            for (token in item.en.trim().split(Regex("\\s+"))) {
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
