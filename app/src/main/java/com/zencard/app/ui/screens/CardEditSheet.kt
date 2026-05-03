package com.zencard.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zencard.app.data.CardEntity
import com.zencard.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardEditSheet(
    card: CardEntity? = null,
    onSave: (front: String, back: String, tags: String) -> Unit,
    onCancel: () -> Unit
) {
    var front by remember { mutableStateOf(card?.front ?: "") }
    var back by remember { mutableStateOf(card?.back ?: "") }
    var tagsText by remember { mutableStateOf(card?.tags ?: "") }

    val frontValid = front.isNotBlank()
    val backValid = back.isNotBlank()
    val canSave = frontValid && backValid

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // Handle bar
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp),
                    shape = RoundedCornerShape(2.dp),
                    color = Stone.copy(alpha = 0.3f)
                ) {}
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Title
            Text(
                text = if (card != null) "Edit Thought" else "New Thought",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Text(
                text = "DIGITAL WABI-SABI",
                style = MaterialTheme.typography.labelMedium,
                color = Stone,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Front Side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "FRONT SIDE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "QUESTION",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedCoral
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = front,
                onValueChange = { front = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                placeholder = { Text("Concept...", color = Stone) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Sage,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = SurfaceDark.copy(alpha = 0.5f),
                    unfocusedContainerColor = SurfaceDark.copy(alpha = 0.3f)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // Character counter
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceDark
                ) {
                    Text(
                        text = "${front.length} 字",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Stone
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Back Side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "BACK SIDE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "ANSWER",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedCoral
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = back,
                onValueChange = { back = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                placeholder = { Text("Meaning...", color = Stone) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Sage,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = SurfaceDark.copy(alpha = 0.5f),
                    unfocusedContainerColor = SurfaceDark.copy(alpha = 0.3f)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // Back character count (informational only, no limit)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceDark
                ) {
                    Text(
                        text = "${back.length} 字",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Stone
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tags
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Tags (comma separated)...", color = Stone) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                leadingIcon = {
                    Text("# ", color = Sage, fontWeight = FontWeight.Bold)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Sage,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = SurfaceDark.copy(alpha = 0.5f),
                    unfocusedContainerColor = SurfaceDark.copy(alpha = 0.3f)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Save button
            Button(
                onClick = { onSave(front.trim(), back.trim(), tagsText.trim()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MutedCoral,
                    disabledContainerColor = MutedCoral.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "SAVE THOUGHT ✓",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cancel
            TextButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "CANCEL",
                    style = MaterialTheme.typography.labelMedium,
                    color = Stone,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
