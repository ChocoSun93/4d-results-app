package com.fourdresults.app.data

import android.content.Context

class SavedNumbersStore(context: Context) {
    private val prefs = context.getSharedPreferences("four_d_prefs", Context.MODE_PRIVATE)
    private val key = "saved_numbers"

    fun getSavedNumbers(): List<String> =
        (prefs.getStringSet(key, emptySet()) ?: emptySet()).sorted()

    fun addNumber(number: String): List<String> {
        val current = (prefs.getStringSet(key, emptySet()) ?: emptySet()).toMutableSet()
        current.add(number)
        prefs.edit().putStringSet(key, current).apply()
        return current.sorted()
    }

    fun removeNumber(number: String): List<String> {
        val current = (prefs.getStringSet(key, emptySet()) ?: emptySet()).toMutableSet()
        current.remove(number)
        prefs.edit().putStringSet(key, current).apply()
        return current.sorted()
    }
}
