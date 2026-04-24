package com.example.expensetracker.feature.auth.facialverification.data

enum class LivenessChallengeStep(
    val label: String,
    val instruction: String
) {
    LOOK_RIGHT(
        label = "Look right",
        instruction = "Turn your face a little to the right"
    ),
    LOOK_LEFT(
        label = "Look left",
        instruction = "Turn your face a little to the left"
    ),
    BLINK_ONCE(
        label = "Blink once",
        instruction = "Blink one time, then keep your eyes open"
    ),
    SMILE(
        label = "Smile",
        instruction = "Give a short natural smile"
    )
}
