package com.example.data

enum class ChallengeMode(val label: String) {
    TRIVIA("Bible Trivia"),
    MEMORY_VERSE("Memory Verse")
}

enum class ChallengeDifficulty(
    val label: String,
    val ageHint: String,
    val promptGuidance: String
) {
    KIDS(
        label = "Kids",
        ageHint = "Ages 5–10",
        promptGuidance = "simple, encouraging, well-known Bible stories suitable for children ages 5–10 with short, easy-to-read sentences and friendly words"
    ),
    YOUTH(
        label = "Youth",
        ageHint = "Ages 11–17",
        promptGuidance = "engaging questions covering Bible stories, people, parables, and teachings suitable for teens and youth groups"
    ),
    ALL_AGES(
        label = "All Ages",
        ageHint = "Family & Adults",
        promptGuidance = "thoughtful, varied questions spanning Old and New Testament books, prophets, psalms, parables, and early church history suitable for families and adults"
    )
}

data class TriviaQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val reference: String,
    val explanation: String
)

data class MemoryVerseChallenge(
    val id: String,
    val reference: String,
    val beforeBlank: String,
    val answerWord: String,
    val afterBlank: String,
    val options: List<String>,
    val hint: String
)

sealed interface BibleChallengeResult<out T> {
    data class Success<T>(val data: T) : BibleChallengeResult<T>
    data class Error(val message: String) : BibleChallengeResult<Nothing>
}
