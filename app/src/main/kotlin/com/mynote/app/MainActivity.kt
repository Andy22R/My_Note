package com.mynote.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mynote.app.ui.theme.MyNotesTheme

// Warna Tema Aplikasi
val OrangeNote = Color(0xFFF9A825)
val CreamBackground = Color(0xFFFFFDE7)
val PurpleFab = Color(0xFFE1BEE7)

// Pilihan Warna untuk Note (Sticky Note Style)
val NoteColors = listOf(
    Color(0xFFFFFFFF), // Putih
    Color(0xFFFFF9C4), // Kuning
    Color(0xFFC8E6C9), // Hijau
    Color(0xFFB3E5FC), // Biru
    Color(0xFFF8BBD0), // Pink
    Color(0xFFE1BEE7)  // Ungu
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyNotesTheme {
                NoteApp()
            }
        }
    }
}

enum class Screen { List, Add, Edit, About }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteApp(viewModel: NoteViewModel = viewModel()) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    var currentScreen by remember { mutableStateOf(Screen.List) }
    var editingNote by remember { mutableStateOf<Note?>(null) }

    when (currentScreen) {
        Screen.List -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("MyNote 📝", fontWeight = FontWeight.Bold, color = Color.Black) },
                        actions = {
                            IconButton(onClick = { currentScreen = Screen.About }) {
                                Icon(Icons.Default.Info, contentDescription = "About", tint = Color.Black)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = OrangeNote)
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { 
                            editingNote = null
                            currentScreen = Screen.Add 
                        },
                        containerColor = PurpleFab,
                        contentColor = Color.Black,
                        shape = MaterialTheme.shapes.large
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Catatan", fontWeight = FontWeight.Medium)
                    }
                }
            ) { innerPadding ->
                Surface(
                    modifier = Modifier.padding(innerPadding).fillMaxSize(),
                    color = CreamBackground
                ) {
                    if (notes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "Belum ada catatan.\nTekan \"+ Catatan\" untuk memulai ✍️",
                                textAlign = TextAlign.Center,
                                fontSize = 18.sp,
                                color = Color.Gray,
                                lineHeight = 26.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(notes) { note ->
                                NoteItem(
                                    note = note, 
                                    onDelete = { viewModel.deleteNote(note) },
                                    onClick = {
                                        editingNote = note
                                        currentScreen = Screen.Edit
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        Screen.Add -> {
            AddNoteScreen(
                note = null,
                onBack = { currentScreen = Screen.List },
                onSave = { content, color ->
                    viewModel.addNote(content, color)
                    currentScreen = Screen.List
                }
            )
        }
        Screen.Edit -> {
            AddNoteScreen(
                note = editingNote,
                onBack = { currentScreen = Screen.List },
                onSave = { content, color ->
                    editingNote?.let { 
                        viewModel.updateNote(it.id, content, color)
                    }
                    currentScreen = Screen.List
                }
            )
        }
        Screen.About -> {
            AboutScreen(onBack = { currentScreen = Screen.List })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoteScreen(note: Note?, onBack: () -> Unit, onSave: (String, Int) -> Unit) {
    var content by remember { mutableStateOf(note?.content ?: "") }
    var selectedColor by remember { mutableStateOf(if (note != null) Color(note.color) else NoteColors[0]) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (note == null) "Catatan Baru" else "Edit Catatan", color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                actions = {
                    IconButton(onClick = { if (content.isNotBlank()) onSave(content, selectedColor.toArgb()) }) {
                        Icon(Icons.Default.Check, contentDescription = "Save", tint = Color.Gray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OrangeNote)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(CreamBackground)
        ) {
            // Pemilih Warna
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Warna:", fontWeight = FontWeight.Bold)
                NoteColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedColor == color) 2.dp else 1.dp,
                                color = if (selectedColor == color) Color.Black else Color.LightGray,
                                shape = CircleShape
                            )
                            .clickable { selectedColor = color }
                    )
                }
            }

            TextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("Tulis catatanmu di sini...", color = Color.Gray, fontSize = 18.sp) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = selectedColor.copy(alpha = 0.5f),
                    unfocusedContainerColor = selectedColor.copy(alpha = 0.3f),
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color.Black
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 18.sp)
            )
        }
    }
}

@Composable
fun NoteItem(note: Note, onDelete: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(note.color)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = note.content,
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                color = Color.Black
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tentang Aplikasi", fontWeight = FontWeight.SemiBold, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OrangeNote)
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            color = CreamBackground
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MyNotes App",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrangeNote
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Nama",
                                    modifier = Modifier.weight(0.3f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = ":  Andy Rivaldi",
                                    modifier = Modifier.weight(0.7f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "NIM",
                                    modifier = Modifier.weight(0.3f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = ":  23083000140",
                                    modifier = Modifier.weight(0.7f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Text(
                            text = "Juli 2026",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
