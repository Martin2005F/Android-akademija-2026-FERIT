package com.example.zadaca3.notesApp

import androidx.compose.runtime.mutableStateListOf

object NoteRepository {
    private val _notes = mutableStateListOf<Note>()
    val notes: List<Note> = _notes

    fun getNoteById(id: Int): Note? = _notes.find { it.id == id }

    fun upsert(id: Int, title: String, description: String) {
        val existingNote = _notes.find { it.id == id }

        if (existingNote != null) {
            val index = _notes.indexOf(existingNote)
            _notes[index] = existingNote.copy(title = title, description = description)
        } else {
            val newId = if (_notes.isEmpty()) 1 else _notes.maxOf { it.id } + 1
            _notes.add(Note(id = newId, title = title, description = description, date = "26.04.2026."))
        }
    }
}