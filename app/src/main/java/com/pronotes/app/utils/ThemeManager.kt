package com.pronotes.app.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import com.pronotes.app.R

/**
 * ThemeManager handles theme selection and application
 * Supports three themes: Light, Dark, and Green
 * Persists theme selection in SharedPreferences
 */
class ThemeManager(context: Context) {

    companion object {
        private const val PREFS_NAME = "theme_prefs"
        private const val KEY_THEME = "selected_theme"
        
        // Theme constants
        const val THEME_LIGHT = 0
        const val THEME_DARK = 1
        const val THEME_GREEN = 2
    }

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Get the currently selected theme
     * 
     * @return Theme constant (THEME_LIGHT, THEME_DARK, or THEME_GREEN)
     */
    fun getSelectedTheme(): Int {
        return sharedPreferences.getInt(KEY_THEME, THEME_LIGHT)
    }

    /**
     * Save the selected theme
     * 
     * @param theme Theme constant to save
     */
    fun saveTheme(theme: Int) {
        sharedPreferences.edit().putInt(KEY_THEME, theme).apply()
    }

    /**
     * Apply the currently selected theme
     * Should be called before setContentView() in Activities
     * 
     * @param context Context to apply theme to
     */
    fun applyTheme(context: Context) {
        when (getSelectedTheme()) {
            THEME_LIGHT -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                context.setTheme(R.style.Theme_ProNotes)
            }
            THEME_DARK -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                context.setTheme(R.style.Theme_ProNotes_Dark)
            }
            THEME_GREEN -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                context.setTheme(R.style.Theme_ProNotes_Green)
            }
        }
    }

    /**
     * Get theme name for display
     * 
     * @param theme Theme constant
     * @return Human-readable theme name
     */
    fun getThemeName(theme: Int): String {
        return when (theme) {
            THEME_LIGHT -> "Light"
            THEME_DARK -> "Dark"
            THEME_GREEN -> "Green"
            else -> "Light"
        }
    }

    /**
     * Get array of all available theme names
     * 
     * @return Array of theme names
     */
    fun getThemeNames(): Array<String> {
        return arrayOf("Light", "Dark", "Green")
    }

    /**
     * Get array of all theme constants
     * 
     * @return Array of theme constants
     */
    fun getThemeValues(): IntArray {
        return intArrayOf(THEME_LIGHT, THEME_DARK, THEME_GREEN)
    }
}
