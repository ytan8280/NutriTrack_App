package com.fit2081.yanyi33524378.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

object AuthManager {
    private const val PREFS_NAME = "app_prefs"
    private const val KEY_USER_ID = "userId"

    val _userId: MutableState<String?> = mutableStateOf(null)

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _userId.value = prefs.getString(KEY_USER_ID, null)
    }
    fun login(context: Context, userId: String) {
        _userId.value = userId
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun logout(context: Context) {
        _userId.value = null
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_USER_ID).apply()
    }

    fun getPatientId(): String? {
        return _userId.value
    }
}
