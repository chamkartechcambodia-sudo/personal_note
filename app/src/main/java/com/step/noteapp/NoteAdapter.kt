package com.step.noteapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.step.noteapp.databinding.ItemNoteBinding

class NoteAdapter(
    private var notes: List<Note>,
    private val onClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    inner class NoteViewHolder(val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.binding.tvTitle.text = note.title
        holder.binding.tvPreview.text = note.content.lineSequence().firstOrNull() ?: ""
        holder.binding.tvTime.text = note.updatedAt.toString() // we'll format this later
        holder.binding.root.setOnClickListener { onClick(note) }
    }

    override fun getItemCount() = notes.size

    // Rebuilds the whole list. We replace this with DiffUtil in Session 4.
    fun setData(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}
