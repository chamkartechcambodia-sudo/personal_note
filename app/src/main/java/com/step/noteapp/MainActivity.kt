package com.step.noteapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.step.noteapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: NoteViewModel by viewModels {
        val dao = NoteDatabase.getInstance(this).noteDao()
        NoteViewModelFactory(NoteRepository(dao))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = NoteAdapter(
            onClick = { note ->
                Toast.makeText(this, "Clicked: ${note.title}", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        // The ViewModel hands us finished rows (headers + notes). We just submit them;
        // DiffUtil animates whatever actually changed.
        viewModel.rows.observe(this) { rows ->
            adapter.submitList(rows)
        }

        binding.fabAdd.setOnClickListener {
            viewModel.addNote(title = "Note", content = "New content...")
        }
    }
}
