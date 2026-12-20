package com.openlearn.app.i18n

/** All UI copy in Russian and Polish. The language switch in the app updates instantly. */
class Strings(val lang: String) {
    private val pl = lang == "pl"
    private fun s(ru: String, pl: String): String = if (this.pl) pl else ru

    // ------------------------------------------------------------------ common
    val appName = "OpenLearn"
    val tagline = s("Английский — шаг за шагом", "Angielski — krok po kroku")
    val heroSubtitle = s(
        "550 уроков, 50 разделов и 5 уровней. Учись в своём темпе — онлайн и офлайн.",
        "550 lekcji, 50 sekcji i 5 poziomów. Ucz się we własnym tempie — online i offline."
    )
    val continueBtn = s("Продолжить", "Kontynuuj")
    val back = s("Назад", "Wstecz")
    val cancel = s("Отмена", "Anuluj")
    val save = s("Сохранить", "Zapisz")
    val close = s("Закрыть", "Zamknij")
    val done = s("Готово", "Gotowe")
    val retry = s("Повторить", "Spróbuj ponownie")
    val loading = s("Загружаем уроки…", "Wczytujemy lekcje…")
    val loadErrorTitle = s("Не удалось загрузить курс", "Nie udało się wczytać kursu")
    val loadErrorText = s(
        "Проверь свободное место на устройстве и попробуй ещё раз.",
        "Sprawdź wolne miejsce na urządzeniu i spróbuj ponownie."
    )

    // ------------------------------------------------------------------ onboarding
    val stepOfTwo = s("Шаг 1 из 2", "Krok 1 z 2")
    val chooseLanguage = s("Выбери язык приложения", "Wybierz język aplikacji")
    val chooseLanguageHint = s(
        "На этом языке будут задания, переводы и весь интерфейс.",
        "W tym języku będą zadania, tłumaczenia i cały interfejs."
    )
    val languageRussian = "Русский"
    val languagePolish = "Polski"
    val languageRussianHint = s("Учим английский с русского", "Angielski z rosyjskiego")
    val languagePolishHint = s("Учим английский с польского", "Angielski z polskiego")
    val selectedLabel = s("Выбрано", "Wybrano")
    val onboardingStartTitle = s("Какой у тебя уровень?", "Jaki masz poziom?")
    val onboardingStartHint = s(
        "Выбери, сколько английского ты уже знаешь. Уровень можно изменить в профиле.",
        "Wybierz, ile już umiesz. Poziom możesz zmienić w profilu."
    )
    val onboardingGoalTitle = s("Цель на каждый день", "Cel na każdy dzień")
    val onboardingGoalHint = s(
        "Небольшая ежедневная цель помогает не бросать учёбу.",
        "Mały codzienny cel pomaga nie przerywać nauki."
    )
    val startLearning = s("Начать учиться", "Zacznij naukę")
    val startFrom = s("Старт с урока", "Start od lekcji")
    val levelLabel = s("Уровень", "Poziom")
    val labelsLevelStart = s("Выбрать этот уровень", "Wybierz ten poziom")

    fun goalName(xp: Int): String = when (xp) {
        10 -> s("Лёгкий старт", "Spokojny start")
        30 -> s("Серьёзный настрой", "Poważne podejście")
        50 -> s("Максимум", "Maksimum")
        else -> s("Обычный темп", "Regularne tempo")
    }

    fun goalMinutes(xp: Int): String = when (xp) {
        10 -> s("≈ 5 минут в день", "≈ 5 minut dziennie")
        30 -> s("≈ 15 минут в день", "≈ 15 minut dziennie")
        50 -> s("≈ 25 минут в день", "≈ 25 minut dziennie")
        else -> s("≈ 10 минут в день", "≈ 10 minut dziennie")
    }

    // ------------------------------------------------------------------ home
    fun greeting(hour: Int): String = when {
        hour < 5 -> s("Доброй ночи!", "Dobrej nocy!")
        hour < 12 -> s("Доброе утро!", "Dzień dobry!")
        hour < 18 -> s("Добрый день!", "Miłego dnia!")
        else -> s("Добрый вечер!", "Dobry wieczór!")
    }

    val homeSubtitle = s("Продолжим английский?", "Kontynuujemy angielski?")
    val dailyGoal = s("Цель на сегодня", "Cel na dziś")
    val dailyGoalDone = s("Цель выполнена! Отличная работа", "Cel osiągnięty! Świetna robota")
    fun xpToGo(n: Int): String = if (pl) "Jeszcze $n XP do celu" else "Ещё $n XP до цели"
    val streakShort = s("Серия", "Seria")
    val gemsShort = s("Кристаллы", "Kryształy")
    val heartsShort = s("Сердца", "Serca")
    val continueLesson = s("Продолжить урок", "Kontynuuj lekcję")
    val courseProgress = s("Пройдено уроков", "Ukończone lekcje")
    val unitCompleted = s("Раздел пройден", "Sekcja ukończona")
    val lockedLesson = s("Сначала пройди предыдущие уроки", "Najpierw ukończ poprzednie lekcje")
    val replayLesson = s("Повторить урок", "Powtórz lekcję")
    val currentLabel = s("Сейчас", "Teraz")
    fun unitN(n: Int): String = s("Раздел $n", "Sekcja $n")
    val courseTitle = s("Английский · Русский", "Angielski · Polski")
    val lessonsUnitProgress = s("уроков", "lekcji")

    fun lessonKindLabel(kind: String): String = when (kind) {
        "review" -> s("Повторение", "Powtórka")
        "practice" -> s("Практика", "Praktyka")
        "listening" -> s("Аудирование", "Słuchanie")
        "translation" -> s("Перевод", "Tłumaczenie")
        "test" -> s("Тест раздела", "Test sekcji")
        else -> s("Новая тема", "Nowy temat")
    }

    fun lessonKindEmoji(kind: String): String = when (kind) {
        "review" -> "🔄"
        "practice" -> "✨"
        "listening" -> "🎧"
        "translation" -> "✍️"
        "test" -> "🏆"
        else -> "📘"
    }

    // ------------------------------------------------------------------ practice
    val practiceTitle = s("Практика", "Praktyka")
    val practiceSubtitle = s(
        "Повтори слабые места и закрепи то, что уже выучил.",
        "Powtórz słabe miejsca i utrwal to, czego się już nauczyłeś."
    )
    val smartReviewTitle = s("Умное повторение", "Inteligentna powtórka")
    val smartReviewDesc = s(
        "Слова и фразы, в которых ты ошибался, плюс несколько изученных выражений. Ошибки постепенно исчезают, когда ты отвечаешь верно.",
        "Słowa i zwroty, w których popełniałeś błędy, plus kilka poznanych wyrażeń. Błędy znikają, gdy odpowiadasz poprawnie."
    )
    val startReview = s("Начать повторение", "Rozpocznij powtórkę")
    val reviewNeedsLesson = s(
        "Сначала пройди хотя бы один урок — тогда здесь появится персональная тренировка.",
        "Najpierw ukończ co najmniej jedną lekcję — wtedy pojawi się tu osobisty trening."
    )
    val mistakesTitle = s("Слова, требующие внимания", "Słowa wymagające uwagi")
    val noMistakes = s("Ошибок пока нет — так держать!", "Na razie brak błędów — tak trzymaj!")
    val learnedWordsTitle = s("Изученные слова и фразы", "Poznane słowa i zwroty")
    fun wordsN(n: Int): String = if (pl) {
        when {
            n == 1 -> "1 słowo"
            n % 10 in 2..4 && n % 100 !in 12..14 -> "$n słowa"
            else -> "$n słów"
        }
    } else {
        "$n ${plural(n, "слово", "слова", "слов")}"
    }
    val practiceTipTitle = s("Совет дня", "Wskazówka na dziś")
    val practiceTip = s(
        "10 минут каждый день полезнее, чем час раз в неделю. Серия важнее рекордов.",
        "10 minut każdego dnia działa lepiej niż godzina raz w tygodniu. Seria jest ważniejsza od rekordów."
    )
    val practiceHistoryTitle = s("Последние результаты", "Ostatnie wyniki")
    val successfulAnswers = s("Верных ответов", "Poprawne odpowiedzi")
    val perfectLessonsLabel = s("Уроков без ошибок", "Lekcje bez błędów")
    val weakWordsShort = s("Слабые слова", "Słabe słowa")
    val learnedShort = s("Выучено слов", "Poznane słowa")
    val moreWords = s("и ещё", "i jeszcze")

    // ------------------------------------------------------------------ profile
    val profileTitle = s("Профиль", "Profil")
    val learnerName = s("Ученик OpenLearn", "Uczeń OpenLearn")
    val totalXp = s("Всего XP", "Łącznie XP")
    val lessonsDone = s("Уроков пройдено", "Ukończone lekcje")
    val accuracy = s("Точность", "Dokładność")
    val achievements = s("Достижения", "Osiągnięcia")
    val settings = s("Настройки", "Ustawienia")
    val appLanguage = s("Язык приложения", "Język aplikacji")
    val learningLevel = s("Уровень обучения", "Poziom nauki")
    val learningLevelDesc = s("Открыть уроки выбранного уровня", "Odblokuj lekcje wybranego poziomu")
    val dailyGoalSetting = s("Дневная цель", "Dzienny cel")
    val resetProgress = s("Сбросить прогресс", "Resetuj postęp")
    val resetTitle = s("Сбросить весь прогресс?", "Zresetować cały postęp?")
    val resetText = s(
        "XP, серия, достижения, сердца и пройденные уроки будут удалены. Язык, уровень и цель сохранятся.",
        "XP, seria, osiągnięcia, serca i ukończone lekcje zostaną usunięte. Język, poziom i cel pozostaną."
    )
    val resetConfirm = s("Сбросить", "Resetuj")
    val aboutTitle = s("О приложении", "O aplikacji")
    val aboutText = s(
        "OpenLearn — офлайн-тренажёр английского языка. 550 уроков, 50 разделов, 5 уровней и 4600 упражнений. Весь прогресс хранится только на этом устройстве.",
        "OpenLearn to offline'owy trener języka angielskiego. 550 lekcji, 50 sekcji, 5 poziomów i 4600 zadań. Cały postęp jest przechowywany tylko na tym urządzeniu."
    )
    val versionLabel = s("Версия 1.0.0 · Android 10+ · 64-bit", "Wersja 1.0.0 · Android 10+ · 64-bit")
    val chooseLevelTitle = s("Выбери уровень обучения", "Wybierz poziom nauki")
    val chooseLevelHint = s(
        "Уроки выбранного уровня откроются сразу. Прогресс и достижения сохранятся.",
        "Lekcje wybranego poziomu odblokują się od razu. Postęp i osiągnięcia zostaną zachowane."
    )
    val chooseGoalTitle = s("Выбери дневную цель", "Wybierz dzienny cel")
    val achFirstTitle = s("Первый шаг", "Pierwszy krok")
    val achFirstDesc = s("Пройди первый урок", "Ukończ pierwszą lekcję")
    val achStreak3Title = s("В ударе", "Rozpęd")
    val achStreak3Desc = s("3 дня подряд", "3 dni z rzędu")
    val achStreak7Title = s("Неделя силы", "Tydzień mocy")
    val achStreak7Desc = s("7 дней подряд", "7 dni z rzędu")
    val achXpTitle = s("500 XP", "500 XP")
    val achXpDesc = s("Набери 500 XP", "Zdobądź 500 XP")
    val achLessonsTitle = s("25 уроков", "25 lekcji")
    val achLessonsDesc = s("Пройди 25 уроков", "Ukończ 25 lekcji")
    val achUnitTitle = s("Покоритель раздела", "Mistrz sekcji")
    val achUnitDesc = s("Пройди все уроки одного раздела", "Ukończ wszystkie lekcje jednej sekcji")

    // ------------------------------------------------------------------ navigation
    val navLearn = s("Учиться", "Nauka")
    val navPractice = s("Практика", "Praktyka")
    val navProfile = s("Профиль", "Profil")

    // ------------------------------------------------------------------ lesson player
    val questionOf = s("Вопрос", "Pytanie")
    val ofWord = s("из", "z")
    val chooseTranslation = s("Выбери перевод", "Wybierz tłumaczenie")
    val chooseEnglish = s("Выбери перевод на английский", "Wybierz tłumaczenie na angielski")
    val whatHeard = s("Что ты услышал?", "Co usłyszałeś?")
    val tapToListen = s("Нажми, чтобы прослушать", "Dotknij, aby posłuchać")
    val listenAgain = s("Прослушать ещё раз", "Posłuchaj jeszcze raz")
    val translateToEnglish = s("Переведи на английский", "Przetłumacz na angielski")
    val typeInEnglish = s("Напиши по-английски", "Napisz po angielsku")
    val typeHere = s("Введи ответ…", "Wpisz odpowiedź…")
    val buildSentence = s("Собери предложение из слов", "Ułóż zdanie ze słów")
    val bankEmptyHint = s("Нажимай на слова ниже", "Dotykaj słów poniżej")
    val matchPairs = s("Соедини пары", "Połącz pary")
    val matchPairsHint = s(
        "Нажми на слово слева, затем на его перевод справа.",
        "Dotknij słowa po lewej, a potem jego tłumaczenia po prawej."
    )
    val allPairsMatched = s("Все пары соединены!", "Wszystkie pary połączone!")
    val check = s("Проверить", "Sprawdź")
    val correct = s("Верно!", "Dobrze!")
    val perfect = s("Идеально!", "Perfekcyjnie!")
    val wrong = s("Не совсем", "Nie do końca")
    val correctAnswer = s("Правильный ответ:", "Poprawna odpowiedź:")
    val exitLessonTitle = s("Выйти из урока?", "Wyjść z lekcji?")
    val exitLessonText = s(
        "Прогресс этого урока не сохранится, а потраченные сердца не вернутся.",
        "Postęp tej lekcji nie zostanie zapisany, a zużyte serca nie wrócą."
    )
    val exit = s("Выйти", "Wyjdź")
    val stay = s("Остаться", "Zostań")
    val heartsOutTitle = s("Сердца закончились", "Skończyły się serca")
    val heartsOutText = s(
        "Восстанови сердца за кристаллы или подожди — они пополняются сами по одному каждые 5 минут.",
        "Odnów serca za kryształy lub poczekaj — uzupełniają się same, po jednym co 5 minut."
    )
    val refillHearts = s("Восстановить за 50 💎", "Odnów za 50 💎")
    val notEnoughGems = s("Не хватает кристаллов", "Za mało kryształów")
    fun nextHeartIn(minutes: Int): String = s("Следующее сердце через $minutes мин", "Następne serce za $minutes min")
    val goHome = s("На главную", "Do strony głównej")
    val lessonComplete = s("Урок пройден!", "Lekcja ukończona!")
    val practiceComplete = s("Повторение завершено!", "Powtórka ukończona!")
    val testComplete = s("Тест сдан!", "Test zaliczony!")
    val xpEarned = s("Получено XP", "Zdobyte XP")
    val comboBest = s("Лучшая серия", "Najlepsza seria")
    val mistakesLabel = s("Ошибки", "Błędy")
    val perfectBonus = s("Бонус за урок без ошибок: +5 XP", "Bonus za lekcję bez błędów: +5 XP")
    fun xpPlus(n: Int): String = "+$n XP"
    fun gemsPlus(n: Int): String = "+$n 💎"
    val testBadge = s("Итоговый тест раздела", "Test końcowy sekcji")
    val lessonWord = s("Урок", "Lekcja")

    // ------------------------------------------------------------------ plural helpers
    private fun ruPlural(n: Int, one: String, few: String, many: String): String {
        val mod100 = n % 100
        val mod10 = n % 10
        return when {
            mod100 in 11..14 -> many
            mod10 == 1 -> one
            mod10 in 2..4 -> few
            else -> many
        }
    }

    private fun plural(n: Int, one: String, few: String, many: String): String =
        if (pl) plPlural(n, one, few, many) else ruPlural(n, one, few, many)

    private fun plPlural(n: Int, one: String, few: String, many: String): String {
        if (n == 1) return one
        val mod10 = n % 10
        val mod100 = n % 100
        return if (mod10 in 2..4 && mod100 !in 12..14) few else many
    }

    fun lessonsCount(n: Int): String =
        if (pl) "$n ${plPlural(n, "lekcja", "lekcje", "lekcji")}"
        else "$n ${ruPlural(n, "урок", "урока", "уроков")}"

    fun streakDays(n: Int): String =
        if (pl) "$n ${plPlural(n, "dzień", "dni", "dni")}"
        else "$n ${ruPlural(n, "день", "дня", "дней")}"

    fun unitsCount(n: Int): String =
        if (pl) "$n ${plPlural(n, "sekcja", "sekcje", "sekcji")}"
        else "$n ${ruPlural(n, "раздел", "раздела", "разделов")}"
}
