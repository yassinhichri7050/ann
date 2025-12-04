package com.pronotes.app.model

/**
 * Data class representing a Note
 * 
 * @property id Unique identifier for the note
 * @property title Title of the note
 * @property content Content/body of the note
 * @property imageUri Optional URI string pointing to an image associated with the note
 */
data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val imageUri: String? = null
)
