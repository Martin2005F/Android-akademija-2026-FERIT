package com.example.zadaca3.notesApp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class ListViewModel : ViewModel() {
    val repository by lazy { NoteRepository }
    fun getNotes() = repository.notes
}

class EditViewModel : ViewModel() {
    val repository by lazy { NoteRepository }
    fun getNote(id: Int) = repository.getNoteById(id)
    fun saveNote(id: Int, title: String, description: String) {
        repository.upsert(id, title, description)
    }
}


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val listViewModel = remember { ListViewModel() }
    val editViewModel = remember { EditViewModel() }

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            NoteListScreen(
                viewModel = listViewModel,
                onAddNote = { navController.navigate("details/-1") },
                onEditNote = { id -> navController.navigate("details/$id") }
            )
        }
        composable(
            route = "details/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getInt("noteId") ?: -1
            NoteDetailScreen(
                noteId = noteId,
                viewModel = editViewModel,
                onSave = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun NoteListScreen(
    viewModel: ListViewModel,
    onAddNote: () -> Unit,
    onEditNote: (Int) -> Unit
) {
    val notes = viewModel.getNotes()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNote) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Text(
                text = "Notes",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(16.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes) { note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEditNote(note.id) },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = note.title, fontWeight = FontWeight.Bold)
                            Text(text = note.description, maxLines = 1)
                            Text(text = note.date, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteDetailScreen(
    noteId: Int,
    viewModel: EditViewModel,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val note = viewModel.getNote(noteId)
    var title by remember(note) { mutableStateOf(note?.title ?: "") }
    var description by remember(note) { mutableStateOf(note?.description ?: "") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        IconButton(onClick = onBack) {
            Text("←")
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Note content") },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )

        Button(
            onClick = {
                viewModel.saveNote(noteId, title, description)
                onSave()
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            enabled = title.isNotBlank()
        ) {
            Text("Done")
        }
    }
}