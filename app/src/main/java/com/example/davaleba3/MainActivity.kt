package com.example.davaleba3

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.davaleba3.data.DataModel
import com.example.davaleba3.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.*
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: RecyclerViewAdapter
    private lateinit var database: FirebaseDatabase
    private lateinit var notesRef: DatabaseReference
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        database = FirebaseDatabase.getInstance(" https://daval-3-default-rtdb.europe-west1.firebasedatabase.app/")
        notesRef = database.getReference("notes")
        adapter = RecyclerViewAdapter { note ->
            deleteNoteFromFirebase(note.id)
        }
        binding.notesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.notesRecyclerView.adapter = adapter
        loadNotesFromFirebase()
        binding.saveButton.setOnClickListener {
            saveNoteToFirebase()
        }
        binding.cancelButton.setOnClickListener {
            clearInputFields()
        }
    }
    private fun saveNoteToFirebase() {
        val title = binding.titleInputLayout.text.toString().trim()
        val tags = binding.categoryInputLayout.text.toString().trim()
        val content = binding.contentInputLayout.text.toString().trim()
        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Please enter title and note content", Toast.LENGTH_SHORT).show()
            return
        }
        val noteId = UUID.randomUUID().toString()
        val tagsList = if (tags.isNotEmpty()) {
            tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } else emptyList()
        val note = DataModel(
            id = noteId,
            title = title,
            tags = tagsList,
            content = content,
        )
        notesRef.child(noteId).setValue(note)
            .addOnSuccessListener {
                Toast.makeText(this, "Note saved successfully!", Toast.LENGTH_SHORT).show()
                clearInputFields()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Failed to save note: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
    private fun loadNotesFromFirebase() {
        notesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val notesList = mutableListOf<DataModel>()

                for (noteSnapshot in snapshot.children) {
                    try {
                        val note = noteSnapshot.getValue(DataModel::class.java)
                        note?.let {
                            notesList.add(it)
                        }
                    } catch (e: Exception) {
                        Log.e("Firebase", "Error parsing note: ${e.message}")
                    }
                }
                runOnUiThread {
                    adapter.submitList(notesList)

                    if (notesList.isEmpty()) {
                        Snackbar.make(binding.root, "No notes yet. Create your first note!",
                            Snackbar.LENGTH_LONG).show()
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to load notes: ${error.message}")
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Failed to load notes", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun deleteNoteFromFirebase(noteId: String) {
        notesRef.child(noteId).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Delete failed: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
    private fun clearInputFields() {
        binding.titleInputLayout.text.clear()
        binding.categoryInputLayout.text.clear()
        binding.contentInputLayout.text.clear()
    }
    override fun onResume() {
        super.onResume()
        // Refresh notes when activity resumes
        notesRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Data will be refreshed automatically by the ongoing listener
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Refresh failed: ${error.message}")
            }
        })
    }
}

