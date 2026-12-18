package com.urekadev.kiddytime.data.repository

import android.content.Context
import android.content.SharedPreferences

class ParentPinManager(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getPin(): String {
        return prefs.getString(KEY_PIN, DEFAULT_PIN) ?: DEFAULT_PIN
    }

    fun setPin(newPin: String): Boolean {
        if (newPin.isBlank() || newPin.length < 4) {
            return false
        }
        val editor = prefs.edit() ?: return false
        editor.putString(KEY_PIN, newPin.trim())
        return editor.commit()
    }

    fun validatePin(inputPin: String): Boolean {
        val currentPin = getPin()
        return currentPin.trim() == inputPin.trim()
    }

    fun isPinSet(): Boolean {
        return prefs.contains(KEY_PIN)
    }

    fun resetPinToDefault(): Boolean {
        val editor = prefs.edit() ?: return false
        editor.putString(KEY_PIN, DEFAULT_PIN)
        return editor.commit()
    }

    companion object {
        private const val PREFS_NAME = "kiddy_parent_pin_prefs"
        private const val KEY_PIN = "parent_pin"
        const val DEFAULT_PIN = "1234"

        @Volatile
        private var instance: ParentPinManager? = null

        fun getInstance(context: Context): ParentPinManager {
            return instance ?: synchronized(this) {
                instance ?: ParentPinManager(context).also { instance = it }
            }
        }
    }
}
