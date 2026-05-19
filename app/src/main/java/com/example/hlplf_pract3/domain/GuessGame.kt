package com.example.hlplf_pract3.domain

import kotlin.random.Random

data class GuessCheckResult(
    val exactMatches: Int,
    val presentDigits: Int
)

fun createSecretNumber(): String {
    val availableDigits = ('0'..'9').toMutableList()
    val firstDigit = ('1'..'9').random()
    availableDigits.remove(firstDigit)

    val builder = StringBuilder().append(firstDigit)
    repeat(3) {
        builder.append(availableDigits.removeAt(Random.nextInt(availableDigits.size)))
    }
    return builder.toString()
}

fun checkGuess(secret: String, guess: String): GuessCheckResult {
    val exactMatches = secret.zip(guess).count { (secretChar, guessChar) -> secretChar == guessChar }
    val presentDigits = guess.count { it in secret }
    return GuessCheckResult(exactMatches = exactMatches, presentDigits = presentDigits)
}

fun validateGuessCode(code: String): String? {
    return when {
        code.length != 4 -> "Потрібно ввести 4 цифри."
        code.any { !it.isDigit() } -> "Використовуйте тільки цифри."
        code.first() == '0' -> "Перша цифра не може бути нулем."
        code.toSet().size != 4 -> "Усі 4 цифри мають бути різними."
        else -> null
    }
}
