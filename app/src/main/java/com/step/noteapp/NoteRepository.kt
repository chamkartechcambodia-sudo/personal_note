package com.step.noteapp

import kotlinx.coroutines.flow.Flow

/** The single source of truth for note data. */
class NoteRepository(private val dao: NoteDao) {

    val allNotes: Flow<List<Note>> = dao.observeAll()

    fun search(query: String): Flow<List<Note>> = dao.search(query)

    suspend fun getById(id: Int): Note? = dao.getById(id)

    suspend fun insert(note: Note): Long = dao.insert(note)

    suspend fun update(note: Note) = dao.update(note)

    suspend fun delete(note: Note) = dao.delete(note)
}
