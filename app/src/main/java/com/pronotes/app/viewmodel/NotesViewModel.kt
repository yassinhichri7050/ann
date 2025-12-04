package com.pronotes.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pronotes.app.model.Note

/**
 * ViewModel for managing notes
 * Uses LiveData to provide observable data to the UI
 * Currently stores notes in memory - can be extended to use Room database later
 */
class NotesViewModel : ViewModel() {

    // Private mutable list of notes
    private val _notes = MutableLiveData<List<Note>>(emptyList())
    
    // Public immutable LiveData exposed to observers
    val notes: LiveData<List<Note>> = _notes

    // Counter for generating unique note IDs
    private var nextId: Long = 1L

    /**
     * Add a new note to the list
     * 
     * @param title Title of the note
     * @param content Content of the note
     * @param imageUri Optional image URI
     */
    fun addNote(title: String, content: String, imageUri: String? = null) {
        val currentNotes = _notes.value.orEmpty().toMutableList()
        val newNote = Note(
            id = nextId++,
            title = title,
            content = content,
            imageUri = imageUri
        )
        currentNotes.add(0, newNote) // Add at the beginning to show latest first
        _notes.value = currentNotes
    }

    /**
     * Delete a note by its ID
     * 
     * @param id ID of the note to delete
     */
    fun deleteNote(id: Long) {
        val currentNotes = _notes.value.orEmpty().toMutableList()
        currentNotes.removeIf { it.id == id }
        _notes.value = currentNotes
    }

    /**
     * Get a note by its ID
     * 
     * @param id ID of the note to retrieve
     * @return Note if found, null otherwise
     */
    fun getNoteById(id: Long): Note? {
        return _notes.value?.find { it.id == id }
    }

    /**
     * Clear all notes
     */
    fun clearAllNotes() {
        _notes.value = emptyList()
    }
}
