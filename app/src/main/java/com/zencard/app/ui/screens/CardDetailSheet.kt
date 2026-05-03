package com.zencard.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zencard.app.data.CardEntity
import com.zencard.app.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailSheet(
    card: CardEntity,
    onEdit: () -> Unit,
    onClose: () -> Unit,
    onAutoSkip: () -> Unit // Passed in from DeckFlowScreen
) {
    val scrollState = rememberScrollState()
    
    // Auto-progress mirror: idle -> trigger slide out
    var interactionTick by remember { mutableIntStateOf(0) }
    var showProgress by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    fun resetTimer() {
        interactionTick++
    }

    LaunchedEffect(interactionTick, card.id) {
        showProgress = false
        progress = 0f
        delay(10000L) // 10s idle wait
        showProgress = true
        val start = System.currentTimeMillis()
        while (progress < 1f) {
            delay(40L) // ~25fps
            progress = ((System.currentTimeMillis() - start) / 30000f).coerceAtMost(1f)
        }
        onAutoSkip()
    }
    
    // Auto-reset timer if the user scrolls
    val scrollValue by rememberUpdatedState(scrollState.value)
    LaunchedEffect(scrollValue) {
        if (scrollValue > 0) resetTimer()
    }

    Surface(
        modifier = Modifier.fillMaxSize(), // Much larger than Edit sheet, fill max
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Handle bar / Header
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Drag handle
                Surface(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .align(Alignment.TopCenter),
                    shape = RoundedCornerShape(2.dp),
                    color = Stone.copy(alpha = 0.3f)
                ) {}
                
                // Edit Button in top right
                Text(
                    text = "EDIT",
                    style = MaterialTheme.typography.labelLarge,
                    color = Sage,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clickable { onEdit() }
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TAGS
                if (card.tags.isNotBlank()) {
                    Text(
                        text = card.getTagList().joinToString(" • ") { it.uppercase() },
                        style = MaterialTheme.typography.labelMedium,
                        color = Stone,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // FRONT SIDE (Title/Concept)
                Text(
                    text = card.front,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Divider(
                    modifier = Modifier.width(60.dp),
                    color = Stone.copy(alpha = 0.3f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // BACK SIDE (Answer/Full Text)
                Text(
                    text = card.back,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CharcoalLight,
                    textAlign = TextAlign.Start,
                    lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(60.dp)) // bottom padding
            }
            
            // Auto-progress bar (bottom of sheet)
            if (showProgress) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    // Track background
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MutedCoral.copy(alpha = 0.15f))
                    )
                    // Progress fill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MutedCoral.copy(alpha = 0.6f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Close Button
            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "CLOSE",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
