package ru.kre4.chad.api

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.core.content.edit

object Session {

    private const val PREFS = "session"
    private const val KEY_NAME = "name"
    private const val KEY_PWD = "pwd"
    private const val KEY_TOKEN = "token"

    private lateinit var prefs: SharedPreferences

    private val _token = MutableStateFlow("")
    val token: StateFlow<String> = _token.asStateFlow()

    var name: String
        get() = prefs.getString(KEY_NAME, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_NAME, value).apply()

    var pwd: String
        get() = prefs.getString(KEY_PWD, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_PWD, value).apply()

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _token.value = prefs.getString(KEY_TOKEN, "").orEmpty()
    }

    fun setToken(value: String) {
        prefs.edit { putString(KEY_TOKEN, value) }
        _token.value = value
    }

    fun clearToken() {
        prefs.edit { remove(KEY_TOKEN) }
        _token.value = ""
    }
}
