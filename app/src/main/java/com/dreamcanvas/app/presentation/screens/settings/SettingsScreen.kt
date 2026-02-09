package com.dreamcanvas.app.presentation.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dreamcanvas.app.domain.model.AIProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("AI Generator Provider", style = MaterialTheme.typography.titleMedium)
            Row {
                RadioButton(
                    selected = uiState.provider == AIProvider.OPENAI,
                    onClick = { viewModel.onEvent(SettingsEvent.ProviderChanged(AIProvider.OPENAI)) }
                )
                Text("OpenAI (DALL-E)", modifier = Modifier.padding(top = 12.dp))
                
                Spacer(modifier = Modifier.width(16.dp))
                
                RadioButton(
                    selected = uiState.provider == AIProvider.BANANA,
                    onClick = { viewModel.onEvent(SettingsEvent.ProviderChanged(AIProvider.BANANA)) }
                )
                Text("Banana.dev", modifier = Modifier.padding(top = 12.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.apiKey,
                onValueChange = { viewModel.onEvent(SettingsEvent.ApiKeyChanged(it)) },
                label = { Text("API Key") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Button(
                onClick = { viewModel.onEvent(SettingsEvent.SaveApiKey) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Save API Key")
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            Text("Subscription", style = MaterialTheme.typography.titleMedium)
            Text(if (uiState.isPremium) "Premium Active" else "Free Plan")
            Text("Generations Used: ${uiState.freeGenerationsUsed} / 3 (Free)")

            if (!uiState.isPremium) {
                Button(
                    onClick = { /* Check Billing */ },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("Upgrade to Premium ($1.99/mo)")
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = { 
                    viewModel.onEvent(SettingsEvent.Logout) 
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Log Out")
            }
        }
    }
}
