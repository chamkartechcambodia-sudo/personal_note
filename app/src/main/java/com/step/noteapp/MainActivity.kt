package com.step.noteapp

import android.content.Intent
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
            onClick = { note -> openEdit(note.id) },
            onLongClick = { note ->
                // note.isPinned is the state BEFORE the toggle, so the message
                // describes what the tap is about to do.
                viewModel.togglePin(note)
                Toast.makeText(
                    this,
                    if (note.isPinned) R.string.toast_unpinned else R.string.toast_pinned,
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        viewModel.rows.observe(this) { rows ->
            adapter.submitList(rows)
        }

        // The FAB now opens the editor in "new note" mode (no id passed).
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, EditActivity::class.java))
        }
    }

    /** Open the editor for an existing note. */
    private fun openEdit(id: Int) {
        startActivity(Intent(this, EditActivity::class.java).apply {
            putExtra(EditActivity.EXTRA_ID, id)
        })
    }
}
