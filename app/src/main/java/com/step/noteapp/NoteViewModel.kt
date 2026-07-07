package com.step.noteapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * Holds the screen's data and survives configuration changes.
 *
 * The DAO already sorts notes (pinned first, then newest). The **grouping** into
 * "Pinned" / "All notes" sections happens here in the ViewModel — the database
 * just returns a flat, sorted list.
 */
class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    /** Ready-to-render rows: section headers + note items. `map` re-runs [buildRows]
     *  every time the underlying notes change. */
    val rows: LiveData<List<NoteRow>> = repository.allNotes.map { notes -> buildRows(notes) }

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.insert(
                Note(title = title, content = content, createdAt = now, updatedAt = now)
            )
        }
    }

    /** Groups notes into Pinned / All notes. A header is only emitted when its
     *  section actually has notes (so an empty section shows no header at all). */
    private fun buildRows(notes: List<Note>): List<NoteRow> {
        if (notes.isEmpty()) return emptyList()

        val rows = mutableListOf<NoteRow>()
        val pinned = notes.filter { it.isPinned }
        val others = notes.filter { !it.isPinned }
        if (pinned.isNotEmpty()) {
            rows += NoteRow.Header(R.string.section_pinned)
            rows += pinned.map { NoteRow.Item(it) }
        }
        if (others.isNotEmpty()) {
            rows += NoteRow.Header(R.string.section_all)
            rows += others.map { NoteRow.Item(it) }
        }
        return rows
    }
}
