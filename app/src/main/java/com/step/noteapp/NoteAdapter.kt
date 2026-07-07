package com.step.noteapp

import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.step.noteapp.databinding.ItemHeaderBinding
import com.step.noteapp.databinding.ItemNoteBinding

class NoteAdapter(
    private val onClick: (Note) -> Unit,
    private val onLongClick: (Note) -> Unit
) : ListAdapter<NoteRow, RecyclerView.ViewHolder>(DIFF) {

    override fun getItemViewType(position: Int): Int =
        if (getItem(position) is NoteRow.Header) TYPE_HEADER else TYPE_ITEM

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(ItemHeaderBinding.inflate(inflater, parent, false))
        } else {
            NoteViewHolder(ItemNoteBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = getItem(position)) {
            is NoteRow.Header -> (holder as HeaderViewHolder).bind(row)
            is NoteRow.Item -> (holder as NoteViewHolder).bind(row.note)
        }
    }

    inner class HeaderViewHolder(
        private val binding: ItemHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: NoteRow.Header) {
            binding.tvHeader.setText(header.titleRes)
            // Only the "Pinned" section shows the pin icon, like the prototype.
            binding.ivHeaderPin.visibility =
                if (header.titleRes == R.string.section_pinned) View.VISIBLE else View.GONE
        }
    }

    inner class NoteViewHolder(
        private val binding: ItemNoteBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: Note) {
            val ctx = binding.root.context
            binding.tvTitle.text = note.title.ifBlank { ctx.getString(R.string.untitled) }
            binding.tvPreview.text = note.content.lineSequence()
                .firstOrNull { it.isNotBlank() }
                ?: ctx.getString(R.string.no_content)
            binding.tvTime.text = TimeFormat.relative(note.updatedAt)
            binding.ivPin.visibility = if (note.isPinned) View.VISIBLE else View.GONE
            // Pinned notes get a subtle cream background, like the prototype.
            binding.root.setBackgroundColor(
                ctx.getColor(if (note.isPinned) R.color.pinned_bg else android.R.color.transparent)
            )
            binding.root.setOnClickListener { onClick(note) }
            binding.root.setOnLongClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                onLongClick(note)
                true
            }
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1

        private val DIFF = object : DiffUtil.ItemCallback<NoteRow>() {
            override fun areItemsTheSame(oldItem: NoteRow, newItem: NoteRow): Boolean = when {
                oldItem is NoteRow.Header && newItem is NoteRow.Header ->
                    oldItem.titleRes == newItem.titleRes
                oldItem is NoteRow.Item && newItem is NoteRow.Item ->
                    oldItem.note.id == newItem.note.id
                else -> false
            }

            override fun areContentsTheSame(oldItem: NoteRow, newItem: NoteRow): Boolean =
                oldItem == newItem
        }
    }
}
