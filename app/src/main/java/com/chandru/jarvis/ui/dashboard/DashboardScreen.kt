package com.chandru.jarvis.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(
    onVoiceClick: () -> Unit = {},
    onSendCommand: (String) -> Unit = {}
) {
    var commandText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("JARVIS Ready") }
    var listening by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "CHANDRU JARVIS AI",
                style = MaterialTheme.typography.headlineMedium
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Status", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = statusText)
                }
            }

            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Enter command") },
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        listening = !listening
                        statusText = if (listening) "Listening..." else "JARVIS Ready"
                        onVoiceClick()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (listening) "Stop Voice" else "Voice")
                }

                Button(
                    onClick = {
                        if (commandText.isNotBlank()) {
                            statusText = "Sent: $commandText"
                            onSendCommand(commandText.trim())
                            commandText = ""
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Send")
                }
            }
        }
    }
}

