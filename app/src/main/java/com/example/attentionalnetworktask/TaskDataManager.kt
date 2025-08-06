package com.example.attentionalnetworktask

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TaskDataManager {
    private const val PREFS_NAME = "AttentionTaskPrefs"
    private const val KEY_RESULTS = "task_results"
    private const val KEY_SUBJECT_NUMBER = "subject_number"
    private const val KEY_TEST_NUMBER = "test_number"

    fun saveResults(context: Context, results: List<TaskResult>, subjectNumber: String = "", testNumber: String = "") {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val gson = Gson()
        val json = gson.toJson(results)
        prefs.edit()
            .putString(KEY_RESULTS, json)
            .putString(KEY_SUBJECT_NUMBER, subjectNumber)
            .putString(KEY_TEST_NUMBER, testNumber)
            .apply()
    }

    fun getResults(context: Context): List<TaskResult> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_RESULTS, null) ?: return emptyList()
        val gson = Gson()
        val type = object : TypeToken<List<TaskResult>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getSubjectNumber(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_SUBJECT_NUMBER, "000") ?: "000"
    }

    fun getTestNumber(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_TEST_NUMBER, "0") ?: "0"
    }

    fun clearResults(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(KEY_RESULTS)
            .remove(KEY_SUBJECT_NUMBER)
            .remove(KEY_TEST_NUMBER)
            .apply()
    }
}
