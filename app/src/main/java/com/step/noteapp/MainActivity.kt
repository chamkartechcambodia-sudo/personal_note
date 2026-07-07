package com.step.noteapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.step.noteapp.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The notes now live in a database, not in a list field on the Activity.
        // We still reach into it straight from here — that's the mess Session 3 tidies up.
        val dao = NoteDatabase.getInstance(this).noteDao()

        val adapter = NoteAdapter(emptyList()) { note ->
            Toast.makeText(this, "Clicked: ${note.title}", Toast.LENGTH_SHORT).show()
        }
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        // Observe the LiveData once. Every future DB change re-delivers the list here.
        dao.observeAll().observe(this) { notes ->
            adapter.setData(notes)
        }

        binding.fabAdd.setOnClickListener {
            val now = System.currentTimeMillis()
            // insert() is a suspend function, so we call it inside a coroutine.
            // We do NOT touch the adapter afterwards: the insert changes the table,
            // Room re-emits, and the observer above refreshes the list. One source of truth.
            lifecycleScope.launch {
                dao.insert(
                    Note(
                        title = "Note",
                        content = "New content...",
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
    }
}
