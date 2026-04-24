package com.example.expensetracker.data.otp

import kotlin.random.Random

class OtpCodeGenerator(
    private val random: Random = Random.Default
) {
    fun generate(length: Int = DEFAULT_LENGTH): String {
        return buildString(length) {
            repeat(length) {
                append(random.nextInt(0, 10))
            }
        }
    }

    private companion object {
        private const val DEFAULT_LENGTH = 6
    }
}
