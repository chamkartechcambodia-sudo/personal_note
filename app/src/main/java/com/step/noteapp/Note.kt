package com.step.noteapp

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single note. As of Session 2 this is also a Room table (called "notes").
 *
 * Two timestamps: [createdAt] never changes; [updatedAt] moves every time the
 * user edits the note (that's what the list sorts by).
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
