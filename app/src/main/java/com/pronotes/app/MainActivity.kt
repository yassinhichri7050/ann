package com.pronotes.app

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.pronotes.app.databinding.ActivityMainBinding
import com.pronotes.app.utils.ThemeManager

/**
 * MainActivity - Welcome screen
 * Displays app title, description, and button to open notes
 * Includes theme selection in the toolbar menu
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before setContentView
        themeManager = ThemeManager(this)
        themeManager.applyTheme(this)
        
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup toolbar
        setSupportActionBar(binding.toolbar)

        // Setup button click listener to open NotesActivity
        binding.openNotesButton.setOnClickListener {
            val intent = Intent(this, NotesActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_change_theme -> {
                showThemeSelectionDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * Show dialog for theme selection
     * Presents three options: Light, Dark, Green
     */
    private fun showThemeSelectionDialog() {
        val themeNames = themeManager.getThemeNames()
        val themeValues = themeManager.getThemeValues()
        val currentTheme = themeManager.getSelectedTheme()
        
        // Find the index of current theme
        val currentIndex = themeValues.indexOf(currentTheme)

        AlertDialog.Builder(this)
            .setTitle(R.string.theme_dialog_title)
            .setSingleChoiceItems(themeNames, currentIndex) { dialog, which ->
                val selectedTheme = themeValues[which]
                
                // Save the selected theme
                themeManager.saveTheme(selectedTheme)
                
                // Apply the new theme and recreate the activity
                themeManager.applyTheme(this)
                recreate()
                
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
