package com.step.noteapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.step.noteapp.databinding.ItemHeaderBinding
import com.step.noteapp.databinding.ItemNoteBinding

/**
 * Renders a list of [NoteRow]s — some rows are section headers, the rest are notes.
 *
 * This is a [ListAdapter], so instead of `notifyDataSetChanged()` we hand it a new
 * list via `submitList()` and DiffUtil figures out exactly which rows changed,
 * animating just those. Two view types means two layouts and two view holders.
 */
class NoteAdapter(
    private val onClick: (Note) -> Unit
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
            // Only the "Pinned" header shows the little pin icon.
            binding.ivHeaderPin.visibility =
                if (header.titleRes == R.string.section_pinned) View.VISIBLE else View.GONE
        }
    }

    inner class NoteViewHolder(
        private val binding: ItemNoteBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: Note) {
            val ctx = binding.root.context
            // Fallbacks straight from the spec: empty title -> "Untitled",
            // preview = first non-blank line of content, or "No content".
            binding.tvTitle.text = note.title.ifBlank { ctx.getString(R.string.untitled) }
            binding.tvPreview.text = note.content.lineSequence()
                .firstOrNull { it.isNotBlank() }
                ?: ctx.getString(R.string.no_content)
            binding.tvTime.text = TimeFormat.relative(note.updatedAt)
            // The pin icon + pinned background arrive in Session 5, together with
            // the pin action itself — there's nothing to pin yet.
            binding.root.setOnClickListener { onClick(note) }
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1

        private val DIFF = object : DiffUtil.ItemCallback<NoteRow>() {
            // "Are these the same row?" — compare identity (header key / note id).
            override fun areItemsTheSame(oldItem: NoteRow, newItem: NoteRow): Boolean = when {
                oldItem is NoteRow.Header && newItem is NoteRow.Header ->
                    oldItem.titleRes == newItem.titleRes
                oldItem is NoteRow.Item && newItem is NoteRow.Item ->
                    oldItem.note.id == newItem.note.id
                else -> false
            }

            // "Did the contents change?" — data classes make this a free `==`.
            override fun areContentsTheSame(oldItem: NoteRow, newItem: NoteRow): Boolean =
                oldItem == newItem
        }
    }
}
