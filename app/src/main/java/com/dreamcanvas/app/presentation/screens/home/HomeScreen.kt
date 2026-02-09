package com.dreamcanvas.app.presentation.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToEntry: (String?) -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val dreams by viewModel.dreams.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DreamCanvas") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToEntry(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Dream")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(dreams) { dream ->
                DreamItem(dream = dream, onClick = { onNavigateToEntry(dream.id) })
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun DreamItem(
    dream: com.dreamcanvas.app.domain.model.Dream,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(dream.title.ifBlank { "Untitled Dream" }) },
        supportingContent = {
            Text(
                dream.description,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        overlineContent = {
            Text(SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(dream.createdAt)))
        },
        modifier = Modifier.clickable { onClick() }
    )
}
