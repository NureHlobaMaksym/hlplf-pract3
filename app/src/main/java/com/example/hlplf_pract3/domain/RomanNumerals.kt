package com.example.hlplf_pract3.domain

object RomanNumerals {
    private val values = linkedMapOf(
        "M" to 1000,
        "CM" to 900,
        "D" to 500,
        "CD" to 400,
        "C" to 100,
        "XC" to 90,
        "L" to 50,
        "XL" to 40,
        "X" to 10,
        "IX" to 9,
        "V" to 5,
        "IV" to 4,
        "I" to 1
    )

    fun toInt(value: String): Int? {
        if (value.isBlank()) return null
        if (value.any { it !in "IVXLCDM" }) return null

        var index = 0
        var total = 0
        while (index < value.length) {
            val pair = value.substring(index, minOf(index + 2, value.length))
            val pairValue = values[pair]
            if (pairValue != null) {
                total += pairValue
                index += 2
            } else {
                val single = values[value.substring(index, index + 1)] ?: return null
                total += single
                index += 1
            }
        }

        return if (total in 1..3999 && toRoman(total) == value) total else null
    }

    fun toRoman(number: Int): String {
        require(number in 1..3999)

        var remaining = number
        val builder = StringBuilder()
        values.forEach { (roman, value) ->
            while (remaining >= value) {
                builder.append(roman)
                remaining -= value
            }
        }
        return builder.toString()
    }
}
