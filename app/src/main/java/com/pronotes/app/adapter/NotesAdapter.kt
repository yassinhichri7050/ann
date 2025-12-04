package com.pronotes.app.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pronotes.app.databinding.ItemNoteBinding
import com.pronotes.app.model.Note

/**
 * RecyclerView Adapter for displaying notes
 * Uses ListAdapter with DiffUtil for efficient updates
 */
class NotesAdapter : ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * ViewHolder for note items
     */
    class NoteViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.noteTitle.text = note.title
            binding.noteContent.text = note.content

            // Handle image thumbnail
            if (note.imageUri != null) {
                binding.noteImageThumbnail.visibility = View.VISIBLE
                try {
                    binding.noteImageThumbnail.setImageURI(Uri.parse(note.imageUri))
                } catch (e: Exception) {
                    // If image loading fails, hide the thumbnail
                    binding.noteImageThumbnail.visibility = View.GONE
                }
            } else {
                binding.noteImageThumbnail.visibility = View.GONE
            }
        }
    }

    /**
     * DiffUtil callback for efficient list updates
     */
    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }
}
