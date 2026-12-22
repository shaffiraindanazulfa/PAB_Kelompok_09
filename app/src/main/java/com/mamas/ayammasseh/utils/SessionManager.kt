package com.mamas.ayammasseh.utils

import android.content.Context
import com.mamas.ayammasseh.data.model.User

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    fun saveLogin(user: User) {
        prefs.edit()
            .putString("token", user.token)
            .putInt("user_id", user.id)
            .putString("name", user.name)
            .putString("role", user.role)
            .apply()
    }

    fun getToken(): String? = prefs.getString("token", null)

    fun getName(): String = prefs.getString("name", "") ?: ""

    fun getRole(): String = prefs.getString("role", "") ?: ""

    fun isLoggedIn(): Boolean = getToken() != null

    fun isAdmin(): Boolean = getRole() == Constants.ROLE_ADMIN

    fun clear() {
        prefs.edit().clear().apply()
    }
}
