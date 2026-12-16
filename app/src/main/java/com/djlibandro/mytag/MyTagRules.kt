package com.djlibandro.mytag

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

data class GenreRule(
    val genre: String,
    val questions: List<String>,
    val minYes: Int = 2
)

data class Question(
    val ruleName: String,
    val questionIndex: Int,
    val totalQuestions: Int,
    val text: String
) {
    val questionNumber: Int get() = questionIndex + 1
}

val GENRE_RULES: List<GenreRule> = listOf(
    GenreRule(
        genre = "Sample",
        questions = listOf(
            "Is it short or a loop?",
            "Does it lack a full song structure (intro, verse, drop)?",
            "Is it just one element (drums, vocal, or FX)?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "Jersey Club",
        questions = listOf(
            "Is the kick fast and syncopated, not four-on-the-floor?",
            "Are there rapid chopped vocals or bed-squeak sounds?",
            "Does the title mention Jersey?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "Baile/Miami",
        questions = listOf(
            "Is there a long, booming 808 bass?",
            "Is there busy Brazilian-style percussion?",
            "Does the title mention Baile, Miami, Funk, or Booty?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "UK Garage",
        questions = listOf(
            "Does the rhythm skip or shuffle instead of hitting every beat?",
            "Is the bass deep and bouncy?",
            "Are there chopped R&B vocals?",
            "Does the title mention UKG, Garage, Bassline, or 2-Step?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "Afro",
        questions = listOf(
            "Does it have a round log-drum bass or African percussion?",
            "Does the title mention Amapiano or Afro?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "Bass",
        questions = listOf(
            "Does it have wobble or growl bass?",
            "Is the drop heavy and aggressive?",
            "Does the title mention Dubstep or Bass?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "Breaks",
        questions = listOf(
            "Are the drums broken beats without a straight kick?",
            "Does the title mention Breaks?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "House",
        questions = listOf(
            "Is there a steady four-on-the-floor kick on every beat?",
            "Are there off-beat open hi-hats between the kicks?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "Hip-Hop",
        questions = listOf(
            "Is there rapping in the track?",
            "Is it a trap beat (fast hi-hats) or boom-bap (heavy snare)?",
            "Is the artist a rapper?"
        ),
        minYes = 2
    ),
    GenreRule(
        genre = "R&B",
        questions = listOf(
            "Are the vocals smooth or sensual?",
            "Is the tempo slow or a blend?",
            "Does the title mention R&B, RNB, Blend, or Slowed?"
        ),
        minYes = 2
    )
)

data class VocalRule(
    val tag: String,
    val question: String
)

val VOCAL_RULES: List<VocalRule> = listOf(
    VocalRule("Instrumental", "No lead vocals, or only short chops and ad-libs?"),
    VocalRule("Indo", "Are the lyrics in Indonesian?"),
    VocalRule("Rap", "Is there a rap section?"),
    VocalRule("R&B", "Are the vocals smooth, soulful, or diva-style?"),
    VocalRule("Pop", "Is there a catchy sing-along hook?")
)

class GenreWizard(
    initialRuleIndex: Int = 0,
    initialQuestionIndex: Int = 0,
    initialYesCount: Int = 0,
    initialResult: String? = null
) {
    var ruleIndex: Int by mutableIntStateOf(initialRuleIndex)
        private set
    var questionIndex: Int by mutableIntStateOf(initialQuestionIndex)
        private set
    var yesCountInCurrentRule: Int by mutableIntStateOf(initialYesCount)
        private set
    var result: String? by mutableStateOf(initialResult)
        private set

    val current: Question?
        get() {
            if (result != null || ruleIndex >= GENRE_RULES.size) return null
            val rule = GENRE_RULES[ruleIndex]
            return Question(
                ruleName = rule.genre,
                questionIndex = questionIndex,
                totalQuestions = rule.questions.size,
                text = rule.questions[questionIndex]
            )
        }

    private data class GenreWizardState(
        val ruleIndex: Int,
        val questionIndex: Int,
        val yesCountInCurrentRule: Int
    )

    private val history = mutableListOf<GenreWizardState>()

    fun answer(yes: Boolean) {
        if (result != null || ruleIndex >= GENRE_RULES.size) return

        history.add(GenreWizardState(ruleIndex, questionIndex, yesCountInCurrentRule))

        val newYesCount = if (yes) yesCountInCurrentRule + 1 else yesCountInCurrentRule
        val rule = GENRE_RULES[ruleIndex]

        if (newYesCount >= rule.minYes) {
            result = rule.genre
            return
        }

        val remainingQuestions = rule.questions.size - 1 - questionIndex
        if (newYesCount + remainingQuestions < rule.minYes) {
            // Cannot reach minYes for this rule, advance to next rule
            ruleIndex++
            questionIndex = 0
            yesCountInCurrentRule = 0
            if (ruleIndex >= GENRE_RULES.size) {
                result = MyTagValues.GENRE_FALLBACK
            }
        } else {
            // Still possible, move to next question in this rule
            questionIndex++
            yesCountInCurrentRule = newYesCount
        }
    }

    fun back() {
        if (history.isNotEmpty()) {
            val prevState = history.removeAt(history.lastIndex)
            ruleIndex = prevState.ruleIndex
            questionIndex = prevState.questionIndex
            yesCountInCurrentRule = prevState.yesCountInCurrentRule
            result = null
        }
    }
}

@Composable
fun rememberGenreWizard(): GenreWizard = rememberSaveable(
    saver = Saver(
        save = { listOf(it.ruleIndex, it.questionIndex, it.yesCountInCurrentRule, it.result) },
        restore = { list ->
            GenreWizard(
                initialRuleIndex = list[0] as Int,
                initialQuestionIndex = list[1] as Int,
                initialYesCount = list[2] as Int,
                initialResult = list[3] as String?
            )
        }
    )
) {
    GenreWizard()
}

class VocalWizard(
    initialCurrentIndex: Int = 0,
    initialResult: String? = null,
    initialIsCompleted: Boolean = false
) {
    var currentIndex: Int by mutableIntStateOf(initialCurrentIndex)
        private set
    var result: String? by mutableStateOf(initialResult)
        private set
    var isCompleted: Boolean by mutableStateOf(initialIsCompleted)
        private set

    val current: Question?
        get() {
            if (isCompleted || currentIndex >= VOCAL_RULES.size) return null
            val rule = VOCAL_RULES[currentIndex]
            return Question(
                ruleName = rule.tag,
                questionIndex = currentIndex,
                totalQuestions = VOCAL_RULES.size,
                text = rule.question
            )
        }

    private data class VocalWizardState(
        val currentIndex: Int,
        val result: String?,
        val isCompleted: Boolean
    )

    private val history = mutableListOf<VocalWizardState>()

    fun answer(yes: Boolean) {
        if (isCompleted || currentIndex >= VOCAL_RULES.size) return

        history.add(VocalWizardState(currentIndex, result, isCompleted))

        if (yes) {
            result = VOCAL_RULES[currentIndex].tag
            isCompleted = true
        } else {
            currentIndex++
            if (currentIndex >= VOCAL_RULES.size) {
                result = null
                isCompleted = true
            }
        }
    }

    fun back() {
        if (history.isNotEmpty()) {
            val prevState = history.removeAt(history.lastIndex)
            currentIndex = prevState.currentIndex
            result = prevState.result
            isCompleted = prevState.isCompleted
        }
    }
}

@Composable
fun rememberVocalWizard(): VocalWizard = rememberSaveable(
    saver = Saver(
        save = { listOf(it.currentIndex, it.result, it.isCompleted) },
        restore = { list ->
            VocalWizard(
                initialCurrentIndex = list[0] as Int,
                initialResult = list[1] as String?,
                initialIsCompleted = list[2] as Boolean
            )
        }
    )
) {
    VocalWizard()
}
