package com.step.noteapp

import androidx.annotation.StringRes

/** A row shown in the list: either a section header or a note. */
sealed interface NoteRow {
    data class Header(@get:StringRes val titleRes: Int) : NoteRow
    data class Item(val note: Note) : NoteRow
}
