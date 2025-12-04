package com.pronotes.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.pronotes.app.adapter.NotesAdapter
import com.pronotes.app.databinding.ActivityNotesBinding
import com.pronotes.app.utils.ThemeManager
import com.pronotes.app.viewmodel.NotesViewModel

/**
 * NotesActivity - Main notes screen
 * Contains form to create new notes and RecyclerView to display existing notes
 * Supports image selection from gallery
 */
class NotesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotesBinding
    private lateinit var themeManager: ThemeManager
    private val viewModel: NotesViewModel by viewModels()
    private lateinit var notesAdapter: NotesAdapter
    
    // Selected image URI for current note being created
    private var selectedImageUri: Uri? = null

    /**
     * ActivityResultLauncher for requesting storage permissions
     */
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openImagePicker()
        } else {
            Toast.makeText(
                this,
                "Permission denied. Cannot access images.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * ActivityResultLauncher for picking images from gallery
     */
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            // Take persistable URI permission for long-term access
            contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            
            selectedImageUri = it
            displayImagePreview(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply theme before setContentView
        themeManager = ThemeManager(this)
        themeManager.applyTheme(this)
        
        super.onCreate(savedInstanceState)
        
        // Initialize ViewBinding
        binding = ActivityNotesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup toolbar with back navigation
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Setup RecyclerView
        setupRecyclerView()

        // Setup button listeners
        setupClickListeners()

        // Observe notes from ViewModel
        observeNotes()
    }

    /**
     * Setup RecyclerView with adapter and layout manager
     */
    private fun setupRecyclerView() {
        notesAdapter = NotesAdapter()
        binding.notesRecyclerView.apply {
            adapter = notesAdapter
            layoutManager = LinearLayoutManager(this@NotesActivity)
        }
    }

    /**
     * Setup click listeners for buttons
     */
    private fun setupClickListeners() {
        // Add image button
        binding.addImageButton.setOnClickListener {
            checkPermissionAndOpenPicker()
        }

        // Remove image button
        binding.removeImageButton.setOnClickListener {
            clearImageSelection()
        }

        // Save note button
        binding.saveNoteButton.setOnClickListener {
            saveNote()
        }
    }

    /**
     * Observe notes LiveData and update UI
     */
    private fun observeNotes() {
        viewModel.notes.observe(this) { notes ->
            if (notes.isEmpty()) {
                binding.emptyStateText.visibility = View.VISIBLE
                binding.notesRecyclerView.visibility = View.GONE
            } else {
                binding.emptyStateText.visibility = View.GONE
                binding.notesRecyclerView.visibility = View.VISIBLE
                notesAdapter.submitList(notes)
            }
        }
    }

    /**
     * Check storage permission and open image picker
     */
    private fun checkPermissionAndOpenPicker() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        when {
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED -> {
                openImagePicker()
            }
            else -> {
                requestPermissionLauncher.launch(permission)
            }
        }
    }

    /**
     * Open image picker using ACTION_OPEN_DOCUMENT
     */
    private fun openImagePicker() {
        pickImageLauncher.launch(arrayOf("image/*"))
    }

    /**
     * Display selected image in preview
     */
    private fun displayImagePreview(uri: Uri) {
        binding.imagePreviewCard.visibility = View.VISIBLE
        binding.imagePreview.setImageURI(uri)
    }

    /**
     * Clear image selection
     */
    private fun clearImageSelection() {
        selectedImageUri = null
        binding.imagePreviewCard.visibility = View.GONE
        binding.imagePreview.setImageURI(null)
    }

    /**
     * Save note to ViewModel
     */
    private fun saveNote() {
        val title = binding.titleInput.text?.toString()?.trim() ?: ""
        val content = binding.contentInput.text?.toString()?.trim() ?: ""

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show()
            return
        }

        // Add note to ViewModel
        viewModel.addNote(
            title = title,
            content = content,
            imageUri = selectedImageUri?.toString()
        )

        // Clear form
        binding.titleInput.text?.clear()
        binding.contentInput.text?.clear()
        clearImageSelection()

        // Show success message
        Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show()

        // Hide keyboard
        binding.titleInput.clearFocus()
        binding.contentInput.clearFocus()
    }
}
