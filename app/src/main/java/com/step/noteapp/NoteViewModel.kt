package com.step.noteapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    val searchQuery: StateFlow<String> = query.asStateFlow()

    /** The rows to render: section headers + note items, reacting to the search query. */
    val rows: StateFlow<List<NoteRow>> = query
        .flatMapLatest { q ->
            val source = if (q.isBlank()) repository.allNotes else repository.search(q)
            source.map { notes -> buildRows(notes, searching = q.isNotBlank()) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun setQuery(q: String) {
        query.value = q
    }

    suspend fun getNote(id: Int): Note? = repository.getById(id)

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

    /** Flip a note's pinned state (used by long-press). Does not change updatedAt. */
    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.update(note.copy(isPinned = !note.isPinned))
        }
    }

    /** Groups notes into Pinned / All notes sections (no sections while searching). */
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
