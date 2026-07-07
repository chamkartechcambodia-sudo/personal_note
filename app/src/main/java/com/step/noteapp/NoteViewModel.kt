package com.step.noteapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * Holds the screen's data and survives configuration changes (like rotation).
 *
 * The Activity observes [notes] and calls [addNote]; it never sees the database.
 * Writes run in [viewModelScope], a coroutine scope that is cancelled automatically
 * when the ViewModel is cleared.
 */
class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    val notes: LiveData<List<Note>> = repository.allNotes

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.insert(
                Note(title = title, content = content, createdAt = now, updatedAt = now)
            )
        }
    }
}
