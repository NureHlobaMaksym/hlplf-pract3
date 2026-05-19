package com.example.hlplf_pract3.domain

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

fun filterDecimalInput(input: String, maxLength: Int = 12): String {
    val trimmed = input.trim().take(maxLength)
    if (trimmed.isEmpty()) return ""

    val builder = StringBuilder()
    var seenDecimalSeparator = false
    var seenSign = false

    trimmed.forEachIndexed { index, char ->
        when {
            char.isDigit() -> builder.append(char)
            char == '-' && index == 0 && !seenSign -> {
                builder.append(char)
                seenSign = true
            }
            (char == '.' || char == ',') && !seenDecimalSeparator -> {
                builder.append('.')
                seenDecimalSeparator = true
            }
        }
    }

    return builder.toString()
}

fun filterIntegerInput(input: String, maxLength: Int = 4): String {
    return input.filter { it.isDigit() }.take(maxLength)
}

fun filterRomanInput(input: String, maxLength: Int = 15): String {
    return input.uppercase()
        .filter { it in "IVXLCDM" }
        .take(maxLength)
}

fun parseDecimalInput(input: String): Double? {
    val normalized = input.trim().replace(',', '.')
    if (normalized.isEmpty()) return null

    val value = normalized.toDoubleOrNull() ?: return null
    return if (value.isFinite()) value else null
}

fun formatDecimal(value: Double): String {
    if (!value.isFinite()) {
        return if (value.isNaN()) "Помилка" else "Нескінченність"
    }

    val whole = value.toLong()
    if (abs(value - whole) < 1e-9) {
        return whole.toString()
    }

    return "%.4f".format(value)
        .trimEnd('0')
        .trimEnd('.')
}

fun formatScientificNumber(value: Double, digits: Int = 4): String {
    if (!value.isFinite()) {
        return if (value.isNaN()) "Помилка" else "Нескінченність"
    }

    if (value == 0.0) {
        return "0"
    }

    val exponent = floor(log10(abs(value))).toInt()
    val mantissa = value / 10.0.pow(exponent)
    val formattedMantissa = "%.${digits}f".format(Locale.US, mantissa)
        .trimEnd('0')
        .trimEnd('.')
    return "$formattedMantissa × 10^$exponent"
}

fun formatCalculationResult(value: Double): String {
    if (!value.isFinite()) {
        return "Нескінченність"
    }

    val absValue = abs(value)
    return if (absValue >= 1e6) {
        formatScientificNumber(value)
    } else {
        formatDecimal(value)
    }
}

fun formatPowerOverflow(base: Double, exponent: Double, result: Double): String {
    if (result.isFinite()) {
        return formatCalculationResult(result)
    }

    if (base == 0.0) {
        return "0"
    }

    if (base < 0 && exponent % 1.0 != 0.0) {
        return "Нескінченність"
    }

    val absBase = abs(base)
    if (absBase == 1.0) {
        return if (base < 0 && exponent.toLong() % 2L != 0L) "-1" else "1"
    }

    val log10Value = exponent * log10(absBase)
    if (!log10Value.isFinite()) {
        return "Нескінченність"
    }

    val exponentPart = floor(log10Value).toInt()
    val mantissa = 10.0.pow(log10Value - exponentPart)
    val sign = if (base < 0 && exponent.toLong() % 2L != 0L) "-" else ""
    return "$sign${formatDecimal(mantissa)} × 10^$exponentPart"
}
