package com.example.hlplf_pract3.domain

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun buildHistoryFileText(entries: List<String>): String {
    val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    return buildString {
        appendLine("Історія обчислень")
        appendLine("Оновлено: $timestamp")
        appendLine()
        entries.forEachIndexed { index, entry ->
            appendLine("${index + 1}. $entry")
        }
    }
}

fun Context.savePrivateTextFile(fileName: String, content: String) {
    openFileOutput(fileName, Context.MODE_PRIVATE).bufferedWriter().use { writer ->
        writer.write(content)
    }
}
