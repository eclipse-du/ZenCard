package com.zencard.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zencard.app.data.CardEntity
import com.zencard.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    deletedCards: List<CardEntity>,
    onBack: () -> Unit,
    onRestore: (Long) -> Unit,
    onEmptyTrash: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                onClick = onBack
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.ArrowBack, "Back")
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "The Bin",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "ITEMS AUTO-DELETE IN 7 DAYS",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = Stone,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (deletedCards.isEmpty()) {
            // Empty state
            Spacer(modifier = Modifier.weight(1f))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🗑", fontSize = 32.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "That's all the waste.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Stone,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(deletedCards, key = { it.id }) { card ->
                    TrashItem(
                        card = card,
                        onRestore = { onRestore(card.id) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🗑", fontSize = 24.sp, color = Stone)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "That's all the waste.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Stone,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Empty bin button
        if (deletedCards.isNotEmpty()) {
            Button(
                onClick = onEmptyTrash,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MutedCoral),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "✕ EMPTY BIN",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun TrashItem(
    card: CardEntity,
    onRestore: () -> Unit
) {
    val deletedAgo = card.deletedAt?.let { formatDeletedAgo(it) } ?: ""

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.front,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Deleted $deletedAgo",
                    style = MaterialTheme.typography.labelSmall,
                    color = Stone
                )
            }

            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                onClick = onRestore
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.RestartAlt,
                        "Restore",
                        tint = Stone,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDeletedAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val days = diff / (1000 * 60 * 60 * 24)
    val weeks = days / 7

    return when {
        days < 1 -> "today"
        days == 1L -> "1d ago"
        days < 7 -> "${days}d ago"
        weeks == 1L -> "1w ago"
        else -> "${weeks}w ago"
    }
}
