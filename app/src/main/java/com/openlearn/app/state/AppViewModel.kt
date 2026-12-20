package com.openlearn.app.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.openlearn.app.data.CourseRepository
import com.openlearn.app.data.ExerciseEngine
import com.openlearn.app.data.ProgressData
import com.openlearn.app.data.ProgressStore
import com.openlearn.app.data.ProgressData.Companion.HEART_REFILL_COST
import com.openlearn.app.data.ProgressData.Companion.HEART_REFILL_MS
import com.openlearn.app.model.Course
import com.openlearn.app.model.Exercise
import com.openlearn.app.model.FlatLesson
import com.openlearn.app.model.Item
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

enum class Tab { HOME, PRACTICE, PROFILE }

enum class LessonPhase { ANSWERING, CORRECT, WRONG, OUT_OF_HEARTS, COMPLETED }

data class ActiveLesson(
    val id: String,
    val title: String,
    val unitTitle: String?,
    val unitNumber: Int?,
    val kind: String,
    val xp: Int,
    val exercises: List<Exercise>,
    val poolItemIds: List<String>,
    val isPractice: Boolean,
)

data class LessonRun(
    val lesson: ActiveLesson,
    val index: Int = 0,
    val phase: LessonPhase = LessonPhase.ANSWERING,
    val correctFirstTry: Int = 0,
    val mistakes: Int = 0,
    val combo: Int = 0,
    val bestCombo: Int = 0,
    val xpGained: Int = 0,
    val gemsGained: Int = 0,
    val lastWrongItemId: String? = null,
    val perfectBonus: Boolean = false,
)

data class UiState(
    val loaded: Boolean = false,
    val loadError: Boolean = false,
    val language: String = "ru",
    val progress: ProgressData = ProgressData(),
    val course: Course? = null,
    val tab: Tab = Tab.HOME,
    val onboardingStep: Int = 0,
    val onboardingLanguage: String = "ru",
    val onboardingLevel: Int = 0,
    val onboardingGoal: Int = 20,
    val lesson: LessonRun? = null,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CourseRepository(application)
    private val store = ProgressStore(application)
    private var loadJob: Job? = null

    private val deviceLanguage = if (Locale.getDefault().language == "pl") "pl" else "ru"
    private val initialProgress = store.load()
    private val initialLanguage = if (initialProgress.onboarded) initialProgress.language else deviceLanguage

    private val _state = MutableStateFlow(
        UiState(
            language = initialLanguage,
            progress = initialProgress,
            onboardingLanguage = deviceLanguage,
            onboardingLevel = initialProgress.levelIndex,
            onboardingGoal = if (initialProgress.onboarded) initialProgress.dailyGoal else 20,
        )
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        loadCourse(initialLanguage)
    }

    // ------------------------------------------------------------------ course loading

    private fun loadCourse(language: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            try {
                val course = repository.load(language)
                val loadedState = _state.value.copy(
                    loaded = true,
                    loadError = false,
                    language = language,
                    course = course,
                )
                _state.value = loadedState
                refreshHearts()
            } catch (e: Exception) {
                _state.value = _state.value.copy(loaded = true, loadError = true)
            }
        }
    }

    fun retryLoad() {
        _state.value = _state.value.copy(loaded = false, loadError = false)
        loadCourse(_state.value.language)
    }

    // ------------------------------------------------------------------ onboarding

    fun setOnboardingLanguage(language: String) {
        if (_state.value.onboardingLanguage == language && _state.value.language == language) return
        _state.value = _state.value.copy(
            onboardingLanguage = language,
            language = language,
        )
        loadCourse(language)
    }

    fun setOnboardingStep(step: Int) {
        _state.value = _state.value.copy(onboardingStep = step.coerceIn(0, 1))
    }

    fun setOnboardingLevel(levelIndex: Int) {
        val max = (_state.value.course?.levels?.size ?: 5) - 1
        _state.value = _state.value.copy(onboardingLevel = levelIndex.coerceIn(0, max))
    }

    fun setOnboardingGoal(goal: Int) {
        _state.value = _state.value.copy(onboardingGoal = goal)
    }

    fun finishOnboarding() {
        val current = _state.value
        val course = current.course ?: return
        val level = current.onboardingLevel.coerceIn(0, course.levels.lastIndex)
        val start = course.levelStartPosition(level)
        val now = System.currentTimeMillis()
        val progress = ProgressData(
            onboarded = true,
            language = current.onboardingLanguage,
            levelIndex = level,
            dailyGoal = current.onboardingGoal,
            gems = 150,
            hearts = ProgressData.MAX_HEARTS,
            maxUnlocked = start,
            dailyDate = LocalDate.now().toString(),
        )
        _state.value = current.copy(
            language = current.onboardingLanguage,
            progress = progress,
            tab = Tab.HOME,
            onboardingStep = 0,
        )
        store.save(progress)
        if (current.course?.language != progress.language) loadCourse(progress.language)
        refreshHearts(now)
    }

    // ------------------------------------------------------------------ hearts & daily reset

    private fun normalize(progress: ProgressData, now: Long): ProgressData {
        val today = LocalDate.now().toString()
        var p = progress
        if (p.dailyDate != today) {
            p = p.copy(dailyDate = today, dailyXp = 0)
        }
        if (p.hearts >= ProgressData.MAX_HEARTS) {
            return p.copy(hearts = ProgressData.MAX_HEARTS, heartRefillAt = 0L)
        }
        if (p.heartRefillAt == 0L) {
            return p.copy(heartRefillAt = now + HEART_REFILL_MS)
        }
        if (now >= p.heartRefillAt) {
            val gained = 1 + ((now - p.heartRefillAt) / HEART_REFILL_MS).toInt()
            val hearts = min(ProgressData.MAX_HEARTS, p.hearts + gained)
            val next = if (hearts >= ProgressData.MAX_HEARTS) 0L else p.heartRefillAt + gained * HEART_REFILL_MS
            p = p.copy(hearts = hearts, heartRefillAt = next)
        }
        return p
    }

    private fun updateProgress(transform: (ProgressData) -> ProgressData): ProgressData {
        val updated = transform(_state.value.progress)
        _state.value = _state.value.copy(progress = updated)
        store.save(updated)
        return updated
    }

    fun refreshHearts() {
        refreshHearts(System.currentTimeMillis())
    }

    private fun refreshHearts(now: Long) {
        val current = _state.value
        if (!current.progress.onboarded) return
        val updated = normalize(current.progress, now)
        if (updated != current.progress) {
            _state.value = current.copy(progress = updated)
            store.save(updated)
        }
    }

    // ------------------------------------------------------------------ navigation & settings

    fun selectTab(tab: Tab) {
        refreshHearts()
        _state.value = _state.value.copy(tab = tab)
    }

    fun setLanguage(language: String) {
        val current = _state.value
        if (current.language == language) return
        _state.value = current.copy(
            language = language,
            onboardingLanguage = language,
            course = if (current.course?.language == language) current.course else null,
        )
        if (current.progress.onboarded) {
            updateProgress { it.copy(language = language) }
        }
        loadCourse(language)
    }

    fun setDailyGoal(goal: Int) {
        updateProgress { it.copy(dailyGoal = goal) }
    }

    /** Moves the learning path to the chosen level while keeping all completed lessons. */
    fun studyLevel(levelIndex: Int) {
        val course = _state.value.course ?: return
        val safeIndex = levelIndex.coerceIn(0, course.levels.lastIndex)
        val start = course.levelStartPosition(safeIndex)
        updateProgress { p ->
            val flat = course.flatLessons
            var frontier = start.coerceIn(0, (flat.size - 1).coerceAtLeast(0))
            while (frontier < flat.lastIndex && flat[frontier].lesson.id in p.completed) {
                frontier++
            }
            p.copy(
                levelIndex = safeIndex,
                maxUnlocked = frontier,
            )
        }
    }

    /** Resumes a paused lesson after a heart regenerated while the learner was waiting. */
    fun resumeIfHeartsAvailable() {
        val current = _state.value
        val run = current.lesson ?: return
        if (run.phase == LessonPhase.OUT_OF_HEARTS && current.progress.hearts > 0) {
            _state.value = current.copy(lesson = run.copy(phase = LessonPhase.ANSWERING))
        }
    }

    fun resetProgress() {
        val course = _state.value.course ?: return
        val current = _state.value.progress
        val start = course.levelStartPosition(current.levelIndex)
        val fresh = ProgressData(
            onboarded = true,
            language = current.language,
            levelIndex = current.levelIndex,
            dailyGoal = current.dailyGoal,
            gems = 150,
            hearts = ProgressData.MAX_HEARTS,
            maxUnlocked = start,
            dailyDate = LocalDate.now().toString(),
        )
        _state.value = _state.value.copy(progress = fresh, lesson = null, tab = Tab.HOME)
        store.save(fresh)
    }

    // ------------------------------------------------------------------ lessons

    fun isUnlocked(position: Int): Boolean = position <= _state.value.progress.maxUnlocked

    fun startLesson(flat: FlatLesson): Boolean {
        val current = _state.value
        val course = current.course ?: return false
        val position = course.lessonPosition[flat.lesson.id] ?: return false
        if (position > current.progress.maxUnlocked) return false
        val active = ActiveLesson(
            id = flat.lesson.id,
            title = flat.lesson.title,
            unitTitle = flat.unit.title,
            unitNumber = flat.unit.number,
            kind = flat.lesson.kind,
            xp = flat.lesson.xp,
            exercises = flat.lesson.exercises,
            poolItemIds = flat.unit.items.map { it.id },
            isPractice = false,
        )
        beginLesson(active)
        return true
    }

    fun startSmartReview(): Boolean {
        val current = _state.value
        val course = current.course ?: return false
        val progress = current.progress
        val completedItems = course.flatLessons
            .filter { it.lesson.id in progress.completed }
            .flatMap { it.unit.items }
            .map { it.id }
            .distinct()
        if (completedItems.isEmpty()) return false

        val selected = mutableListOf<String>()
        // 1) Items the learner got wrong, most frequent first.
        progress.mistakes.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .forEach { entry ->
                if (selected.size < 5 && entry.key in course.itemsById) selected.add(entry.key)
            }
        // 2) A few recently encountered learned items.
        val filler = completedItems.filter { it !in selected }.shuffled()
        for (id in filler) {
            if (selected.size >= 5) break
            selected.add(id)
        }
        if (selected.isEmpty()) return false

        val exercises = buildPracticeExercises(selected)
        val active = ActiveLesson(
            id = "practice-review",
            title = "",
            unitTitle = null,
            unitNumber = null,
            kind = "practice",
            xp = 10,
            exercises = exercises,
            poolItemIds = course.units.flatMap { u -> u.items.map { it.id } },
            isPractice = true,
        )
        beginLesson(active)
        return true
    }

    private fun buildPracticeExercises(selected: List<String>): List<Exercise> {
        val result = mutableListOf<Exercise>()
        if (selected.size >= 3) {
            result.add(Exercise(type = "match", itemIds = selected.take(4)))
        }
        val rotation = listOf(
            listOf("choice_native", "listening"),
            listOf("choice_english", "word_bank"),
            listOf("typing", "choice_native"),
            listOf("listening", "word_bank"),
            listOf("choice_english", "typing"),
        )
        for ((i, id) in selected.withIndex()) {
            for (type in rotation[i % rotation.size]) {
                if (result.size >= 10) break
                result.add(Exercise(type = type, itemId = id))
            }
        }
        return result
    }

    private fun beginLesson(active: ActiveLesson) {
        val now = System.currentTimeMillis()
        val progress = normalize(_state.value.progress, now)
        if (progress != _state.value.progress) {
            _state.value = _state.value.copy(progress = progress)
            store.save(progress)
        }
        val phase = if (progress.hearts <= 0) LessonPhase.OUT_OF_HEARTS else LessonPhase.ANSWERING
        _state.value = _state.value.copy(
            lesson = LessonRun(lesson = active, phase = phase),
        )
    }

    fun submitAnswer(correct: Boolean, itemId: String?) {
        val run = _state.value.lesson ?: return
        if (run.phase != LessonPhase.ANSWERING) return
        val now = System.currentTimeMillis()
        if (correct) {
            val nextCombo = run.combo + 1
            val updatedRun = run.copy(
                phase = LessonPhase.CORRECT,
                correctFirstTry = run.correctFirstTry + 1,
                combo = nextCombo,
                bestCombo = max(run.bestCombo, nextCombo),
                lastWrongItemId = null,
            )
            _state.value = _state.value.copy(lesson = updatedRun)
            if (itemId != null && itemId in _state.value.progress.mistakes) {
                updateProgress { p -> p.copy(mistakes = p.mistakes - itemId) }
            }
        } else {
            val normalized = normalize(_state.value.progress, now)
            var hearts = max(0, normalized.hearts - 1)
            var refillAt = normalized.heartRefillAt
            if (hearts < ProgressData.MAX_HEARTS && refillAt == 0L) {
                refillAt = now + HEART_REFILL_MS
            }
            if (hearts >= ProgressData.MAX_HEARTS) refillAt = 0L
            val mistakes = if (itemId != null) {
                normalized.mistakes + (itemId to ((normalized.mistakes[itemId] ?: 0) + 1))
            } else normalized.mistakes
            updateProgress { p ->
                p.copy(
                    hearts = hearts,
                    heartRefillAt = refillAt,
                    mistakes = mistakes,
                    dailyDate = normalized.dailyDate,
                    dailyXp = normalized.dailyXp,
                )
            }
            val updatedRun = run.copy(
                phase = LessonPhase.WRONG,
                mistakes = run.mistakes + 1,
                combo = 0,
                lastWrongItemId = itemId,
            )
            _state.value = _state.value.copy(lesson = updatedRun)
        }
    }

    /** Called by the match exercise for every incorrect pair. */
    fun recordMatchMistake(itemId: String?) {
        val run = _state.value.lesson ?: return
        if (run.phase != LessonPhase.ANSWERING) return
        val progress = _state.value.progress
        val mistakes = if (itemId != null) {
            progress.mistakes + (itemId to ((progress.mistakes[itemId] ?: 0) + 1))
        } else progress.mistakes
        updateProgress { it.copy(mistakes = mistakes) }
        _state.value = _state.value.copy(
            lesson = run.copy(mistakes = run.mistakes + 1, combo = 0),
        )
    }

    fun continueLesson() {
        val run = _state.value.lesson ?: return
        if (run.phase != LessonPhase.CORRECT && run.phase != LessonPhase.WRONG) return
        if (run.index >= run.lesson.exercises.lastIndex) {
            completeLesson(run)
            return
        }
        if (_state.value.progress.hearts <= 0) {
            _state.value = _state.value.copy(lesson = run.copy(phase = LessonPhase.OUT_OF_HEARTS))
            return
        }
        _state.value = _state.value.copy(
            lesson = run.copy(index = run.index + 1, phase = LessonPhase.ANSWERING, lastWrongItemId = null),
        )
    }

    private fun completeLesson(run: LessonRun) {
        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val todayText = today.toString()
        val normalized = normalize(_state.value.progress, now)
        val course = _state.value.course

        val perfect = run.mistakes == 0
        val xpGain = run.lesson.xp + if (perfect) 5 else 0
        val goalReachedNow = normalized.dailyXp < normalized.dailyGoal &&
            normalized.dailyXp + xpGain >= normalized.dailyGoal
        val baseGems = if (run.lesson.kind == "test") 10 else 5
        val gemsGain = baseGems + if (goalReachedNow) 10 else 0

        val streak = when {
            normalized.lastActiveDate == todayText -> normalized.streak.coerceAtLeast(1)
            normalized.lastActiveDate == today.minusDays(1).toString() -> normalized.streak + 1
            else -> 1
        }

        var maxUnlocked = normalized.maxUnlocked
        var completed = normalized.completed
        if (!run.lesson.isPractice) {
            completed = completed + run.lesson.id
            val position = course?.lessonPosition?.get(run.lesson.id)
            if (position != null && position == maxUnlocked) {
                maxUnlocked = min((course.totalLessons - 1).coerceAtLeast(0), maxUnlocked + 1)
            }
        }

        val updated = normalized.copy(
            xp = normalized.xp + xpGain,
            gems = normalized.gems + gemsGain,
            streak = streak,
            lastActiveDate = todayText,
            dailyXp = normalized.dailyXp + xpGain,
            dailyDate = todayText,
            maxUnlocked = maxUnlocked,
            completed = completed,
            totalAnswers = normalized.totalAnswers + run.lesson.exercises.size,
            correctAnswers = normalized.correctAnswers + run.correctFirstTry,
            perfectLessons = normalized.perfectLessons + if (perfect) 1 else 0,
        )
        _state.value = _state.value.copy(
            progress = updated,
            lesson = run.copy(
                phase = LessonPhase.COMPLETED,
                xpGained = xpGain,
                gemsGained = gemsGain,
                perfectBonus = perfect,
            ),
        )
        store.save(updated)
    }

    fun refillHeartsAndContinue() {
        val current = _state.value
        if (current.progress.gems < HEART_REFILL_COST) return
        val updated = updateProgress {
            it.copy(
                gems = it.gems - HEART_REFILL_COST,
                hearts = ProgressData.MAX_HEARTS,
                heartRefillAt = 0L,
            )
        }
        val run = current.lesson ?: return
        if (run.phase == LessonPhase.OUT_OF_HEARTS && updated.hearts > 0) {
            _state.value = _state.value.copy(lesson = run.copy(phase = LessonPhase.ANSWERING))
        }
    }

    fun exitLesson() {
        _state.value = _state.value.copy(lesson = null)
        refreshHearts()
    }

    // ------------------------------------------------------------------ helpers for UI

    fun itemFor(id: String?): Item? {
        if (id == null) return null
        return _state.value.course?.itemsById?.get(id)
    }

    fun poolItems(ids: List<String>): List<Item> {
        val map = _state.value.course?.itemsById ?: return emptyList()
        return ids.mapNotNull { map[it] }
    }

    fun seedFor(run: LessonRun, exerciseIndex: Int, salt: Int = 0): Long =
        ExerciseEngine.seedFor(run.lesson.id, exerciseIndex, salt)
}
