package com.step.noteapp

import androidx.lifecycle.LiveData

/**
 * The single source of truth for note data.
 *
 * The rest of the app (the ViewModel) talks to this class, never to the DAO or
 * the database directly. Today it just forwards to the DAO — but this is the seam
 * where you'd later add a network source, caching, or logging without the UI noticing.
 */
class NoteRepository(private val dao: NoteDao) {

    val allNotes: LiveData<List<Note>> = dao.observeAll()

    fun search(query: String): LiveData<List<Note>> = dao.search(query)

    suspend fun getById(id: Int): Note? = dao.getById(id)

    suspend fun insert(note: Note): Long = dao.insert(note)

    suspend fun update(note: Note) = dao.update(note)

    suspend fun delete(note: Note) = dao.delete(note)
}
