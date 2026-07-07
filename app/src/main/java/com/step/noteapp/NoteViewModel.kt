package com.step.noteapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * Holds the screen's data and all the note operations (create / update / pin / delete).
 *
 * The DAO already sorts notes; the **grouping** into "Pinned" / "All notes" sections
 * happens here in the ViewModel — the database just returns a flat, sorted list.
 */
class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    /** Ready-to-render rows: section headers + note items. */
    val rows: LiveData<List<NoteRow>> = repository.allNotes.map { notes -> buildRows(notes) }

    /** Load one note to pre-fill the editor. `suspend`, so callers use a coroutine. */
    suspend fun getNote(id: Int): Note? = repository.getById(id)

    /**
     * Save from the editor. `id == 0` means a brand-new note (insert); otherwise we
     * update the existing row. An empty title is stored as "Untitled" (spec F2.6).
     */
    fun saveNote(id: Int, title: String, content: String, isPinned: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (id == 0) {
                repository.insert(
                    Note(
                        title = title.ifBlank { "Untitled" },
                        content = content,
                        isPinned = isPinned,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else {
                val existing = repository.getById(id) ?: return@launch
                repository.update(
                    existing.copy(
                        title = title.ifBlank { "Untitled" },
                        content = content,
                        isPinned = isPinned,
                        updatedAt = now
                    )
                )
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { repository.delete(note) }
    }

    /** Flip a note's pinned state (long-press on the list). Deliberately does NOT
     *  touch updatedAt — pinning isn't an "edit" (spec F4.4 / Q2). */
    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.update(note.copy(isPinned = !note.isPinned))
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
