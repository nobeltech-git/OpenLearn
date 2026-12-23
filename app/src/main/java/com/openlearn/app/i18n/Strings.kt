package com.openlearn.app.i18n

/** All UI copy in Russian and Polish. The language follows the selected course's interface language. */
class Strings(val lang: String) {
    private val pl = lang == "pl"
    private fun s(ru: String, pl: String): String = if (this.pl) pl else ru

    // ------------------------------------------------------------------ common
    val appName = "OpenLearn"
    val tagline = s("Языки — шаг за шагом", "Języki — krok po kroku")
    val heroSubtitle = s(
        "550 уроков, 50 разделов и 5 уровней в каждом курсе. Учись в своём темпе — онлайн и офлайн.",
        "550 lekcji, 50 sekcji i 5 poziomów w każdym kursie. Ucz się we własnym tempie — online i offline."
    )
    val continueBtn = s("Продолжить", "Kontynuuj")
    val back = s("Назад", "Wstecz")
    val cancel = s("Отмена", "Anuluj")
    val save = s("Сохранить", "Zapisz")
    val close = s("Закрыть", "Zamknij")
    val done = s("Готово", "Gotowe")
    val retry = s("Попробовать снова", "Spróbuj ponownie")
    val loading = s("Загружаем уроки…", "Wczytujemy lekcje…")
    val loadErrorTitle = s("Не удалось загрузить курс", "Nie udało się wczytać kursu")
    val loadErrorText = s(
        "Проверь свободное место на устройстве и попробуй ещё раз.",
        "Sprawdź wolne miejsce na urządzeniu i spróbuj ponownie."
    )

    // ------------------------------------------------------------------ onboarding
    fun stepOfThree(n: Int): String = s("Шаг $n из 3", "Krok $n z 3")
    val uiLanguageStepTitle = s("Язык интерфейса", "Język interfejsu")
    val uiLanguageStepHint = s(
        "На каком языке удобнее читать задания и подсказки? Его можно сменить в профиле.",
        "W jakim języku wygodniej czytać zadania i podpowiedzi? Zmienisz go w profilu."
    )
    val chooseCourseTitle = s("Что будем учить?", "Czego chcesz się uczyć?")
    val chooseCourseHint = s(
        "Выбери язык, который хочешь освоить. У каждого курса свой отдельный прогресс.",
        "Wybierz język, którego chcesz się uczyć. Każdy kurs ma własny, osobny postęp."
    )
    val uiLanguageLabel = s("Язык интерфейса", "Język interfejsu")
    val languageRussian = "Русский"
    val languagePolish = "Polski"
    val nativeSampleRu = "Привет! Как дела?"
    val nativeSamplePl = "Cześć! Jak się masz?"

    fun sampleFor(lang: String): String = when (lang) {
        "en" -> "Hello! How are you?"
        "pl" -> "Cześć! Jak się masz?"
        else -> "Привет! Как дела?"
    }

    fun courseName(courseId: String): String = when (courseId) {
        "en_ru" -> "Английский"
        "pl_ru" -> "Польский"
        "en_pl" -> "Angielski"
        "ru_pl" -> "Rosyjski"
        else -> courseId
    }

    fun courseSubtitle(courseId: String): String = when (courseId) {
        "en_ru", "pl_ru" -> "интерфейс на русском"
        "en_pl", "ru_pl" -> "interfejs po polsku"
        else -> ""
    }

    fun courseNativeLabel(courseId: String): String = when (courseId) {
        "en_ru", "pl_ru" -> s("для русскоговорящих", "dla rosyjskojęzycznych")
        "en_pl", "ru_pl" -> s("для польскоговорящих", "dla polskojęzycznych")
        else -> ""
    }

    fun courseProfileLabel(courseId: String): String = when (courseId) {
        "en_ru" -> "Английский · с русского"
        "pl_ru" -> "Польский · с русского"
        "en_pl" -> "Angielski · z polskiego"
        "ru_pl" -> "Rosyjski · z polskiego"
        else -> courseId
    }

    val onboardingStartTitle = s("Какой у тебя уровень?", "Jaki masz poziom?")
    val onboardingStartHint = s(
        "Выбери, сколько языка ты уже знаешь. Уровень можно изменить в профиле.",
        "Wybierz, ile już umiesz. Poziom możesz zmienić w profilu."
    )
    val onboardingGoalTitle = s("Цель на каждый день", "Cel na każdy dzień")
    val onboardingGoalHint = s(
        "Небольшая ежедневная цель помогает не бросать учёбу.",
        "Mały codzienny cel pomaga nie przerywać nauki."
    )
    val onboardingReminderNote = s(
        "Если за целый час не пройдёшь ни одного урока, OpenLearn напомнит о занятии — на языке приложения.",
        "Jeśli przez całą godzinę nie ukończysz żadnej lekcji, OpenLearn przypomni o nauce — w języku aplikacji."
    )
    val startLearning = s("Начать учиться", "Zacznij naukę")
    val startFrom = s("Старт с урока", "Start od lekcji")
    val levelLabel = s("Уровень", "Poziom")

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

    // ------------------------------------------------------------------ reminders
    val reminderTitle = s("Делай урок — не откладывай!", "Rób lekcję — nie odkładaj!")
    val reminderText = s(
        "Ты не занимался целый час. Открой OpenLearn и пройди урок прямо сейчас — это займёт пару минут.",
        "Nie uczyłeś się od godziny. Otwórz OpenLearn i zrób lekcję już teraz — to zajmie chwilę."
    )
    val reminderChannelName = s("Напоминания об уроках", "Przypomnienia o lekcjach")
    val reminderPromptTitle = s("Напоминать каждый час?", "Przypominać co godzinę?")
    val reminderPromptText = s(
        "Если за целый час ты не пройдёшь ни одного урока, OpenLearn пришлёт уведомление и напомнит позаниматься.",
        "Jeśli przez całą godzinę nie ukończysz żadnej lekcji, OpenLearn wyśle powiadomienie i przypomni o nauce."
    )
    val reminderEnable = s("Включить напоминания", "Włącz przypomnienia")
    val reminderNotNow = s("Не сейчас", "Nie teraz")
    val remindersSetting = s("Напоминания об уроках", "Przypomnienia o lekcjach")
    val remindersSettingDesc = s(
        "Каждый час без урока — уведомление на языке приложения",
        "Każda godzina bez lekcji — powiadomienie w języku aplikacji"
    )

    // ------------------------------------------------------------------ backup & debug

    val backupTitle = s("Резервная копия", "Kopia zapasowa")
    val backupDesc = s(
        "Сохрани прогресс всех курсов в файл. После переустановки приложения импортируй его — всё восстановится.",
        "Zapisz postęp wszystkich kursów w pliku. Po ponownej instalacji zaimportuj go — wszystko zostanie przywrócone."
    )
    val backupExport = s("Экспорт прогресса", "Eksportuj postęp")
    val backupImport = s("Импорт прогресса", "Importuj postęp")
    val backupDone = s("Готово", "Gotowe")
    val backupError = s("Не удалось прочитать этот файл", "Nie udało się odczytać tego pliku")
    val debugMenuTitle = s("Секретное меню (debug)", "Sekretne menu (debug)")

    val shopTitle = s("Магазин", "Sklep")
    val shopDesc = s("Трать XP на улучшения. XP начисляют уроки.", "Wydawaj XP na ulepszenia. XP dają lekcje.")
    val shopInfinity = s("Бесконечные сердца", "Nieskończone serca")
    val shopInfinityDesc = s("Навсегда: сердца никогда не заканчиваются", "Na zawsze: serca nigdy się nie kończą")
    val shopOwned = s("Куплено", "Kupiono")
    val shopHeartsRefill = s("Полные сердца сейчас", "Pełne serca teraz")
    val shopHeartsRefillDesc = s("Мгновенно восстановить все 5 сердец", "Natychmiast odnów wszystkie 5 serc")
    val shopGems = s("+500 кристаллов", "+500 kryształów")
    val shopGemsDesc = s("Кристаллы для восстановления сердец", "Kryształy do odnawiania serc")
    val shopStreak = s("+1 день к серии", "+1 dzień do serii")
    val shopStreakDesc = s("Серия вырастет на один день", "Seria wzrośnie o jeden dzień")
    val shopClearMistakes = s("Сбросить все ошибки", "Wyczyść wszystkie błędy")
    val shopClearMistakesDesc = s("Список слабых слов станет пустым", "Lista słabych słów będzie pusta")
    val shopUnlock = s("Открыть +5 уроков", "Odblokuj +5 lekcji")
    val shopUnlockDesc = s("Пропусти вперёд пять уроков пути", "Pomiń pięć kolejnych lekcji")
    val shopBuy = s("Купить", "Kup")
    val shopNotEnough = s("Не хватает XP", "Za mało XP")
    val shopBought = s("Куплено!", "Kupiono!")
    val unlimitedLives = s("Бесконечность", "Nieskończoność")

    val translatorTitle = s("Переводчик", "Tłumacz")
    val translatorHint = s(
        "Работает офлайн по словарю курса. Произношение озвучит голос телефона.",
        "Działa offline na słowniku kursu. Wymowę przeczyta głos telefonu."
    )
    val translatorInputHint = s("Введи слово или фразу…", "Wpisz słowo lub zwrot…")
    val translatorButton = s("Перевести", "Przetłumacz")
    fun translatorLeft(left: Int, total: Int): String =
        s("Осталось переводов сегодня: $left из $total", "Zostało tłumaczeń na dziś: $left z $total")
    val translatorNoTries = s(
        "Лимит на сегодня исчерпан. Завтра попытки обновятся.",
        "Limit na dziś wyczerpany. Próby odnowią się jutro."
    )
    val translatorNotFound = s(
        "Такого слова нет в словаре курса — попробуй другое.",
        "Nie ma takiego słowa w słowniku kursu — spróbuj innego."
    )
    val translatorListen = s("Слушать", "Posłuchaj")

    // ------------------------------------------------------------------ home
    fun greeting(hour: Int): String = when {
        hour < 5 -> s("Доброй ночи!", "Dobrej nocy!")
        hour < 12 -> s("Доброе утро!", "Dzień dobry!")
        hour < 18 -> s("Добрый день!", "Miłego dnia!")
        else -> s("Добрый вечер!", "Dobry wieczór!")
    }

    fun homeSubtitle(targetName: String): String = s("Твой курс: $targetName", "Twój kurs: $targetName")
    val dailyGoal = s("Цель на сегодня", "Cel na dziś")
    val dailyGoalDone = s("Цель выполнена! Отличная работа", "Cel osiągnięty! Świetna robota")
    fun xpToGo(n: Int): String = if (pl) "Jeszcze $n XP do celu" else "Ещё $n XP до цели"
    val streakShort = s("Серия", "Seria")
    val gemsShort = s("Кристаллы", "Kryształy")
    val heartsShort = s("Сердца", "Serca")
    val continueLesson = s("Продолжить урок", "Kontynuuj lekcję")
    val courseProgress = s("Прогресс курса", "Postęp kursu")
    val unitCompleted = s("Раздел пройден", "Sekcja ukończona")
    val lockedLesson = s("Сначала пройди предыдущие уроки", "Najpierw ukończ poprzednie lekcje")
    val replayLesson = s("Повторить урок", "Powtórz lekcję")
    val currentLabel = s("Сейчас", "Teraz")
    fun unitN(n: Int): String = s("Раздел $n", "Sekcja $n")
    val lessonsUnitProgress = s("уроков", "lekcji")
    val courseDoneTitle = s("Курс пройден!", "Kurs ukończony!")
    val courseDoneText = s(
        "Ты прошёл все 550 уроков. Повторяй слова в разделе «Практика» или открой новый курс в профиле.",
        "Ukończyłeś wszystkie 550 lekcji. Powtarzaj słowa w sekcji „Praktyka” lub wybierz nowy kurs w profilu."
    )

    fun lessonKindLabel(kind: String): String = when (kind) {
        "review" -> s("Повторение", "Powtórka")
        "practice" -> s("Практика", "Praktyka")
        "listening" -> s("Аудирование", "Słuchanie")
        "translation" -> s("Перевод", "Tłumaczenie")
        "test" -> s("Тест раздела", "Test sekcji")
        else -> s("Новая тема", "Nowy temat")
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
    val courseSetting = s("Язык и курс", "Język i kurs")
    val courseSettingDesc = s(
        "У каждого курса свой отдельный прогресс",
        "Każdy kurs ma własny, osobny postęp"
    )
    val chooseCourseSetting = s("Курс", "Kurs")
    val chooseCourseSettingDesc = s(
        "Выбери курс — прогресс по каждому сохраняется отдельно",
        "Wybierz kurs — postęp każdego z nich zapisuje się osobno"
    )
    fun unitProgressShort(done: Int, total: Int): String = s("$done из $total", "$done z $total")
    val appLanguage = s("Язык приложения", "Język aplikacji")
    val learningLevel = s("Уровень обучения", "Poziom nauki")
    val learningLevelDesc = s("Открыть уроки выбранного уровня", "Odblokuj lekcje wybranego poziomu")
    val dailyGoalSetting = s("Дневная цель", "Dzienny cel")
    val resetProgress = s("Сбросить прогресс курса", "Resetuj postęp kursu")
    val resetTitle = s("Сбросить прогресс курса?", "Zresetować postęp kursu?")
    val resetText = s(
        "XP, серия, достижения, сердца и пройденные уроки этого курса будут удалены. Язык, курс, уровень и цель сохранятся. Прогресс других курсов не изменится.",
        "XP, seria, osiągnięcia, serca i ukończone lekcje tego kursu zostaną usunięte. Język, kurs, poziom i cel pozostaną. Postęp innych kursów się nie zmieni."
    )
    val resetConfirm = s("Сбросить", "Resetuj")
    val aboutTitle = s("О приложении", "O aplikacji")
    val aboutText = s(
        "OpenLearn — офлайн-тренажёр языков. Четыре курса: английский с русского, польский с русского, английский с польского и русский с польского. В каждом — 550 уроков, 50 разделов, 5 уровней и 4600 упражнений. Весь прогресс хранится только на этом устройстве.",
        "OpenLearn to offline'owy trener języków. Cztery kursy: angielski z rosyjskiego, polski z rosyjskiego, angielski z polskiego i rosyjski z polskiego. W każdym — 550 lekcji, 50 sekcji, 5 poziomów i 4600 zadań. Cały postęp jest przechowywany tylko na tym urządzeniu."
    )
    val versionLabel = s("Версия 1.2.5 · Android 10+ · 64-bit", "Wersja 1.2.5 · Android 10+ · 64-bit")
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
    val navShop = s("Магазин", "Sklep")
    val navProfile = s("Профиль", "Profil")

    // ------------------------------------------------------------------ lesson player
    val questionOf = s("Вопрос", "Pytanie")
    val ofWord = s("из", "z")
    val chooseTranslation = s("Выбери перевод", "Wybierz tłumaczenie")

    fun chooseTarget(targetLang: String): String = when (targetLang) {
        "en" -> s("Выбери перевод на английский", "Wybierz tłumaczenie na angielski")
        "pl" -> s("Выбери перевод на польский", "Wybierz tłumaczenie na polski")
        else -> s("Выбери перевод на русский", "Wybierz tłumaczenie na rosyjski")
    }

    val whatHeard = s("Что ты услышал?", "Co usłyszałeś?")
    val tapToListen = s("Нажми, чтобы прослушать", "Dotknij, aby posłuchać")

    fun typeInTarget(targetLang: String): String = when (targetLang) {
        "en" -> s("Напиши по-английски", "Napisz po angielsku")
        "pl" -> s("Напиши по-польски", "Napisz po polsku")
        else -> s("Напиши по-русски", "Napisz po rosyjsku")
    }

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
    val refillHearts = s("Восстановить за 50", "Odnów za 50")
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
    fun gemsPlus(n: Int): String = "+$n"
    val testBadge = s("Итоговый тест раздела", "Test końcowy sekcji")
    val lessonWord = s("Урок", "Lekcja")
    val rewardLabel = s("Награда", "Nagroda")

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

    private fun plPlural(n: Int, one: String, few: String, many: String): String {
        if (n == 1) return one
        val mod10 = n % 10
        val mod100 = n % 100
        return if (mod10 in 2..4 && mod100 !in 12..14) few else many
    }

    private fun plural(n: Int, one: String, few: String, many: String): String =
        if (pl) plPlural(n, one, few, many) else ruPlural(n, one, few, many)

    fun lessonsCount(n: Int): String =
        if (pl) "$n ${plPlural(n, "lekcja", "lekcje", "lekcji")}"
        else "$n ${ruPlural(n, "урок", "урока", "уроков")}"

    fun streakDays(n: Int): String =
        if (pl) "$n ${plPlural(n, "dzień", "dni", "dni")}"
        else "$n ${ruPlural(n, "день", "дня", "дней")}"

    fun unitsCount(n: Int): String =
        if (pl) "$n ${plPlural(n, "sekcja", "sekcje", "sekcji")}"
        else "$n ${ruPlural(n, "раздел", "раздела", "разделов")}"

    fun wordsN(n: Int): String = if (pl) {
        when {
            n == 1 -> "1 słowo"
            n % 10 in 2..4 && n % 100 !in 12..14 -> "$n słowa"
            else -> "$n słów"
        }
    } else {
        "$n ${ruPlural(n, "слово", "слова", "слов")}"
    }
}
