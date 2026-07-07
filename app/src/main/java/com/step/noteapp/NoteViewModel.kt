package com.step.noteapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * Holds the screen's data, the search query, and all note operations.
 *
 * The DAO sorts; the ViewModel groups. When a search is active we show a flat list
 * (no sections); when it's empty we show the grouped "Pinned / All notes" list.
 */
class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    private val query = MutableLiveData("")
    val searchQuery: LiveData<String> = query

    /**
     * The rows to render. `switchMap` swaps which source we listen to whenever the
     * query changes: the full list when the box is empty, the search results when
     * it isn't. `map` then turns whichever list into rows.
     */
    val rows: LiveData<List<NoteRow>> = query.switchMap { q ->
        val source = if (q.isBlank()) repository.allNotes else repository.search(q)
        source.map { notes -> buildRows(notes, searching = q.isNotBlank()) }
    }

    fun setQuery(q: String) {
        query.value = q
    }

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

    /**
     * Groups notes into rows. While searching we return a flat list of items with
     * no section headers (spec F7.6). Otherwise we split into Pinned / All notes,
     * emitting a header only for a non-empty section.
     */
    private fun buildRows(notes: List<Note>, searching: Boolean): List<NoteRow> {
        if (notes.isEmpty()) return emptyList()
        if (searching) return notes.map { NoteRow.Item(it) }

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
