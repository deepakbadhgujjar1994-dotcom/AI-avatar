package com.example.ytautoskip

import android.content.Context

object Prefs {
    private const val FILE = "prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_COUNT = "count"

    private fun sp(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isEnabled(c: Context) = sp(c).getBoolean(KEY_ENABLED, true)
    fun setEnabled(c: Context, v: Boolean) = sp(c).edit().putBoolean(KEY_ENABLED, v).apply()

    fun count(c: Context) = sp(c).getInt(KEY_COUNT, 0)
    fun increment(c: Context) = sp(c).edit().putInt(KEY_COUNT, count(c) + 1).apply()
}
