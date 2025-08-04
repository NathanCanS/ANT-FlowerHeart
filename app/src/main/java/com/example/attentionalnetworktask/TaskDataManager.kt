// TaskDataManager.kt
package com.example.attentionalnetworktask

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TaskDataManager {
    private const val PREFS_NAME = "AttentionTaskPrefs"
    private const val KEY_RESULTS = "task_results"

    fun saveResults(context: Context, results: List<TaskResult>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val gson = Gson()
        val json = gson.toJson(results)
        prefs.edit().putString(KEY_RESULTS, json).apply()
    }

    fun getResults(context: Context): List<TaskResult> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_RESULTS, null) ?: return emptyList()
        val gson = Gson()
        val type = object : TypeToken<List<TaskResult>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearResults(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_RESULTS).apply()
    }
}