package com.step.noteapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.step.noteapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Build the ViewModel through its Factory. The Factory wires up the Repository,
    // which wires up the DAO — so this one block is the only place that assembly happens.
    private val viewModel: NoteViewModel by viewModels {
        val dao = NoteDatabase.getInstance(this).noteDao()
        NoteViewModelFactory(NoteRepository(dao))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = NoteAdapter(emptyList()) { note ->
            Toast.makeText(this, "Clicked: ${note.title}", Toast.LENGTH_SHORT).show()
        }
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        // The Activity now only knows the ViewModel. No NoteDatabase, no NoteDao here.
        viewModel.notes.observe(this) { notes ->
            adapter.setData(notes)
        }

        binding.fabAdd.setOnClickListener {
            viewModel.addNote(title = "Note", content = "New content...")
        }
    }
}
