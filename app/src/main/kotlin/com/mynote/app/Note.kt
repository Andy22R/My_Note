package com.mynote.app

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Note(
    val id: Long = System.currentTimeMillis(),
    val content: String,
    val color: Int = 0xFFFFFFFF.toInt() // Default Putih
)

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val sharedPreferences = application.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _notes = MutableStateFlow<List<Note>>(loadNotes())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    fun addNote(content: String, color: Int) {
        if (content.isBlank()) return
        val newNote = Note(content = content, color = color)
        _notes.update { it + newNote }
        saveNotes(_notes.value)
    }

    fun updateNote(id: Long, content: String, color: Int) {
        _notes.update { list ->
            list.map { if (it.id == id) it.copy(content = content, color = color) else it }
        }
        saveNotes(_notes.value)
    }

    fun deleteNote(note: Note) {
        _notes.update { it.filter { n -> n.id != note.id } }
        saveNotes(_notes.value)
    }

    private fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        sharedPreferences.edit().putString("notes_list", json).apply()
    }

    private fun loadNotes(): List<Note> {
        val json = sharedPreferences.getString("notes_list", null) ?: return emptyList()
        val type = object : TypeToken<List<Note>>() {}.type
        return gson.fromJson(json, type)
    }
}
