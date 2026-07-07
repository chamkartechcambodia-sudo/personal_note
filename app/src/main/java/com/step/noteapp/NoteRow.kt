package com.step.noteapp

import androidx.annotation.StringRes

/**
 * One entry in the list. The list mixes two kinds of rows, so we model them as a
 * single sealed type: every row is EITHER a section header OR a note.
 */
sealed interface NoteRow {
    data class Header(@get:StringRes val titleRes: Int) : NoteRow
    data class Item(val note: Note) : NoteRow
}
