package com.dreamcanvas.app.presentation.screens.entry

import android.Manifest
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DreamEntryScreen(
    dreamId: String?,
    onNavigateBack: () -> Unit,
    viewModel: DreamEntryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Voice Recognition Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText: ArrayList<String>? =
                result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!spokenText.isNullOrEmpty()) {
                viewModel.onEvent(DreamEntryEvent.TranscriptionChanged(spokenText[0]))
                // Also append to description if empty?
                if (uiState.description.isBlank()) {
                     viewModel.onEvent(DreamEntryEvent.DescriptionChanged(spokenText[0]))
                } else {
                     viewModel.onEvent(DreamEntryEvent.DescriptionChanged(uiState.description + " " + spokenText[0]))
                }
            }
        }
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (dreamId == null) "New Dream" else "Edit Dream") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(DreamEntryEvent.SaveDream) }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                }
                speechLauncher.launch(intent)
            }) {
                Icon(Icons.Default.Mic, contentDescription = "Record Dream")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.onEvent(DreamEntryEvent.TitleChanged(it)) },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.onEvent(DreamEntryEvent.DescriptionChanged(it)) },
                label = { Text("Dream Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { viewModel.onEvent(DreamEntryEvent.GenerateImage) },
                enabled = !uiState.isGenerating && uiState.description.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Generate AI Image")
                }
            }
            
            if (uiState.generatedImageUrl != null) {
                Spacer(modifier = Modifier.height(16.dp))
                AsyncImage(
                    model = uiState.generatedImageUrl,
                    contentDescription = "Generated Dream Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = { viewModel.onEvent(DreamEntryEvent.RegenerateImage) },
                        enabled = !uiState.isGenerating
                    ) {
                        if (uiState.isGenerating) {
                             CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        } else {
                            Text("Regenerate")
                        }
                    }
                    
                    OutlinedButton(
                        onClick = { viewModel.onEvent(DreamEntryEvent.DownloadImage) },
                        enabled = !uiState.isDownloading
                    ) {
                         if (uiState.isDownloading) {
                             CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        } else {
                            Text("Download")
                        }
                    }
                }
            }
            
            uiState.error?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
