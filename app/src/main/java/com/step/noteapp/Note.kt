package com.step.noteapp

// A plain data class for now.
// In Session 2 this becomes a Room @Entity (a database table).
data class Note(
    val id: Int,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
