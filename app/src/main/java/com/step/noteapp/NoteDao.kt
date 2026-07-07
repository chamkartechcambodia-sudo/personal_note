package com.step.noteapp

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/**
 * How we talk to the "notes" table. Room writes the actual SQL implementation for us.
 *
 * Note the two kinds of methods:
 *  - Reads return [LiveData]: Room keeps the query live and re-delivers the whole
 *    list every time the table changes. You observe it once; it updates forever.
 *  - Writes are `suspend`: they run once, on a background thread (via a coroutine),
 *    so they never block the UI.
 */
@Dao
interface NoteDao {

    /** All notes: pinned first, then most-recently-updated. */
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): LiveData<List<Note>>

    /** One note by id, or null if it's gone. Used to pre-fill the editor. */
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Int): Note?

    /** Notes whose title OR content contains [q] (substring; LIKE is case-insensitive
     *  for ASCII). Also a live query — results refresh as the table changes. */
    @Query(
        "SELECT * FROM notes " +
            "WHERE title LIKE '%' || :q || '%' OR content LIKE '%' || :q || '%' " +
            "ORDER BY isPinned DESC, updatedAt DESC"
    )
    fun search(q: String): LiveData<List<Note>>

    @Insert
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)
}
