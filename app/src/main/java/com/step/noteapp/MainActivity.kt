package com.step.noteapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.step.noteapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // WARNING: the data lives INSIDE the Activity.
    // This will bite us the moment we rotate the screen (fixed in Session 3).
    private val notes = mutableListOf(
        Note(1, "Final exam prep", "Topics to review:\nRoom, MVVM, LiveData", isPinned = true),
        Note(2, "Groceries", "Milk\nEggs\nBread\nCoffee"),
        Note(3, "Book recommendations", "Atomic Habits\nDeep Work")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = NoteAdapter(notes) { note ->
            Toast.makeText(this, "Clicked: ${note.title}", Toast.LENGTH_SHORT).show()
        }
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        binding.fabAdd.setOnClickListener {
            // WARNING: creating data right inside the Activity — logic mixed with UI.
            val newId = (notes.maxOfOrNull { it.id } ?: 0) + 1
            notes.add(Note(newId, "Note $newId", "New content..."))
            adapter.setData(notes.toList())
        }
    }
}
