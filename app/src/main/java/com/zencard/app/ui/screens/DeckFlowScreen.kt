package com.zencard.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zencard.app.data.CardEntity
import com.zencard.app.ui.DeckFlowState
import com.zencard.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.sign
import androidx.compose.ui.layout.onSizeChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckFlowScreen(
    state: DeckFlowState,
    onFlip: () -> Unit,
    onUnflip: () -> Unit,
    onAgain: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onSkip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTagSelected: (String?) -> Unit,
    onMenuClick: () -> Unit,
    onShowDetails: (CardEntity) -> Unit
) {
    val card = state.currentCard

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
    ) {
        // Top bar: Tag filter + Menu button
        TopBar(
            selectedTag = state.selectedTag,
            allTags = state.allTags,
            onTagSelected = onTagSelected,
            onMenuClick = onMenuClick
        )

        // Card area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (state.isEmpty || card == null) {
                EmptyState()
            } else {
                FlashCard(
                    card = card,
                    isFlipped = state.isFlipped,
                    onFlip = onFlip,
                    onUnflip = onUnflip,
                    onAgain = onAgain,
                    onSwipeLeft = onSwipeLeft,
                    onSwipeRight = onSwipeRight,
                    onSkip = onSkip,
                    onToggleFavorite = onToggleFavorite,
                    onShowDetails = { onShowDetails(card) }
                )
            }
        }
    }
}

@Composable
private fun TopBar(
    selectedTag: String?,
    allTags: List<String>,
    onTagSelected: (String?) -> Unit,
    onMenuClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Tag dropdown
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(
                    text = selectedTag ?: "ALL",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = " ∨",
                    style = MaterialTheme.typography.titleLarge,
                    color = Stone
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("ALL", fontWeight = FontWeight.Bold) },
                    onClick = {
                        onTagSelected(null)
                        expanded = false
                    }
                )
                allTags.forEach { tag ->
                    DropdownMenuItem(
                        text = { Text(tag) },
                        onClick = {
                            onTagSelected(tag)
                            expanded = false
                        }
                    )
                }
            }
        }

        // Menu button
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            onClick = onMenuClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Menu",
                    tint = Sage
                )
            }
        }
    }
}

@Composable
private fun FlashCard(
    card: CardEntity,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    onUnflip: () -> Unit,
    onAgain: () -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onSkip: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShowDetails: () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }   // dampened for display
    var rawOffsetY by remember { mutableFloatStateOf(0f) } // raw for threshold
    var isDragging by remember { mutableStateOf(false) }
    var flyOut by remember { mutableIntStateOf(0) } // -1=left, 1=right, 2=up, 0=none

    // State for detecting if back face text overflows visually
    var hasOverflow by remember(card.id) { mutableStateOf(true) }

    // Idle timer / auto-progress state
    var interactionTick by remember { mutableIntStateOf(0) }
    var showProgress by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isAutoSkipping by remember { mutableStateOf(false) }

    fun resetTimer() {
        interactionTick++
        isAutoSkipping = false
    }

    // Auto-skip dissolve animation (PPT-like zoom out + fade)
    val autoSkipAlpha by animateFloatAsState(
        targetValue = if (isAutoSkipping) 0f else 1f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        finishedListener = {
            if (isAutoSkipping) {
                isAutoSkipping = false
                onSkip()
            }
        },
        label = "autoSkipAlpha"
    )
    val autoSkipScale by animateFloatAsState(
        targetValue = if (isAutoSkipping) 0.85f else 1f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "autoSkipScale"
    )

    // Auto-progress: 10s idle → show bar, 30s burn → trigger dissolve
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
        // Trigger dissolve animation instead of instant skip
        isAutoSkipping = true
    }

    val swipeThreshold = 250f
    val swipeUpThreshold = 250f

    // Flip animation
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "flip"
    )

    // Fly-out animation (horizontal for left/right, vertical for up)
    val flyOutTarget = when (flyOut) {
        -1 -> -1500f
        1 -> 1500f
        2 -> -1500f
        else -> 0f
    }
    val flyOutAnimated by animateFloatAsState(
        targetValue = flyOutTarget,
        animationSpec = tween(300, easing = EaseInCubic),
        finishedListener = {
            when (flyOut) {
                -1 -> onSwipeLeft()
                1 -> onSwipeRight()
                2 -> onSkip()
            }
            if (flyOut != 0) {
                flyOut = 0
                offsetX = 0f
                offsetY = 0f
                rawOffsetY = 0f
            }
        },
        label = "flyOut"
    )

    // Compute which axis the fly-out applies to
    val flyOutX = if (flyOut == -1 || flyOut == 1) flyOutAnimated else 0f
    val flyOutY = if (flyOut == 2) flyOutAnimated else 0f

    // Swipe feedback intensity
    val hSwipeProgress = (abs(offsetX) / swipeThreshold).coerceIn(0f, 1.2f)
    val vSwipeProgress = (abs(rawOffsetY) / swipeUpThreshold).coerceIn(0f, 1.2f)
    val labelAlpha = when {
        abs(rawOffsetY) > abs(offsetX) * 1.2f && rawOffsetY < -30f -> (vSwipeProgress * 1.5f).coerceIn(0f, 1f)
        else -> (hSwipeProgress * 1.5f).coerceIn(0f, 1f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Card + swipe action labels container
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .height(420.dp)
                // Touch detector: any touch resets idle timer
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        interactionTick++
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // ===== Swipe action labels (behind the card) =====
            if (isDragging || flyOut != 0 || offsetX != 0f || rawOffsetY != 0f) {
                // Determine active direction
                val activeDirection = when {
                    flyOut == -1 -> -1
                    flyOut == 1 -> 1
                    flyOut == 2 -> 2
                    rawOffsetY < -swipeUpThreshold && abs(rawOffsetY) > abs(offsetX) * 1.2f -> 2
                    offsetX < -swipeThreshold && abs(offsetX) > abs(rawOffsetY) -> -1
                    offsetX > swipeThreshold && abs(offsetX) > abs(rawOffsetY) -> 1
                    else -> 0
                }

                val targetBgColor = when (activeDirection) {
                    -1 -> MutedCoral.copy(alpha = 0.15f)
                    1 -> WarmGold.copy(alpha = 0.15f)
                    2 -> Sage.copy(alpha = 0.15f)
                    else -> Color.Transparent
                }
                val animatedBgColor by animateColorAsState(targetBgColor, animationSpec = tween(200), label = "bg")

                val delColor by animateColorAsState(if (activeDirection == -1) MutedCoral else Stone.copy(alpha = 0.5f), label = "dc")
                val delScale by animateFloatAsState(if (activeDirection == -1) 1.15f else 0.85f, label = "ds")

                val hideColor by animateColorAsState(if (activeDirection == 1) WarmGold else Stone.copy(alpha = 0.5f), label = "hc")
                val hideScale by animateFloatAsState(if (activeDirection == 1) 1.15f else 0.85f, label = "hs")

                val skipColor by animateColorAsState(if (activeDirection == 2) Sage else Stone.copy(alpha = 0.5f), label = "sc")
                val skipScale by animateFloatAsState(if (activeDirection == 2) 1.15f else 0.85f, label = "ss")

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(32.dp))
                        .background(animatedBgColor)
                ) {
                    // Delete (Left Swipe -> Right Side)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 56.dp).scale(delScale)
                    ) {
                        Text(text = "\uD83D\uDDD1", fontSize = 28.sp, color = delColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\u5220\u9664",
                            style = MaterialTheme.typography.titleMedium,
                            color = delColor,
                            fontWeight = if (activeDirection == -1) FontWeight.ExtraBold else FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }

                    // Hide (Right Swipe -> Left Side)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.CenterStart).padding(start = 56.dp).scale(hideScale)
                    ) {
                        Text(text = "\uD83D\uDCA4", fontSize = 28.sp, color = hideColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\u9690\u85CF7\u5929",
                            style = MaterialTheme.typography.titleMedium,
                            color = hideColor,
                            fontWeight = if (activeDirection == 1) FontWeight.ExtraBold else FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }

                    // Skip (Up Swipe -> Bottom Side)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp).scale(skipScale)
                    ) {
                        Text(text = "\u00BB", fontSize = 36.sp, color = skipColor, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\u8DF3\u8FC7",
                            style = MaterialTheme.typography.titleMedium,
                            color = skipColor,
                            fontWeight = if (activeDirection == 2) FontWeight.ExtraBold else FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            // ===== The actual card (on top, draggable) =====
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        IntOffset(
                            (offsetX + flyOutX).roundToInt(),
                            (offsetY + flyOutY).roundToInt()
                        )
                    }
                    .graphicsLayer {
                        rotationY = rotation
                        rotationZ = offsetX / swipeThreshold * 5f
                        cameraDistance = 12f * density
                        // Auto-skip dissolve animation (PPT zoom-out + fade)
                        alpha = autoSkipAlpha
                        scaleX = autoSkipScale
                        scaleY = autoSkipScale
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                isDragging = true
                                resetTimer()
                            },
                            onDragEnd = {
                                isDragging = false
                                val isVerticalDominant = abs(rawOffsetY) > abs(offsetX) * 1.2f

                                if (isVerticalDominant && rawOffsetY < -swipeUpThreshold) {
                                    // Swipe up → next
                                    flyOut = 2
                                } else if (abs(offsetX) > swipeThreshold) {
                                    flyOut = if (offsetX < 0) -1 else 1
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                    rawOffsetY = 0f
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                                offsetX = 0f
                                offsetY = 0f
                                rawOffsetY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                
                                // Rubber-band hard caps (approx max visual travel before strong wall)
                                val maxSwipeHorizontal = swipeThreshold + 300f
                                val maxSwipeVertical = swipeUpThreshold + 1500f

                                // Calculate proposed new offsets
                                val proposedX = offsetX + dragAmount.x
                                val proposedY = rawOffsetY + dragAmount.y

                                // Apply rubber-banding (less resistance so they can pull it further)
                                offsetX = if (abs(proposedX) > swipeThreshold) {
                                    val excess = abs(proposedX) - swipeThreshold
                                    val dampenedExcess = excess * 0.5f
                                    (swipeThreshold + dampenedExcess).coerceIn(0f, maxSwipeHorizontal) * sign(proposedX)
                                } else {
                                    proposedX
                                }

                                rawOffsetY = if (proposedY < -swipeUpThreshold) {
                                    val excess = abs(proposedY + swipeUpThreshold)
                                    val dampenedExcess = excess * 1.0f // 1:1 finger tracking
                                    -(swipeUpThreshold + dampenedExcess).coerceIn(0f, maxSwipeVertical)
                                } else if (proposedY > 100f) { // don't let them drag down too far at all
                                    val excess = proposedY - 100f
                                    val dampenedExcess = excess * 0.1f
                                    100f + dampenedExcess
                                } else {
                                    proposedY
                                }

                                offsetY = rawOffsetY * 1.2f // Accelerate card movement faster than the finger!
                            }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            resetTimer()
                            if (!isFlipped) onFlip() else onUnflip()
                        }
                    )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        if (rotation <= 90f) {
                            FrontFace(card = card, onToggleFavorite = {
                                resetTimer()
                                onToggleFavorite()
                            })
                        } else {
                            BackFace(
                                card = card,
                                onToggleFavorite = {
                                    resetTimer()
                                    onToggleFavorite()
                                },
                                onScrolled = { resetTimer() },
                                onOverflowChanged = { overflow ->
                                    if (hasOverflow != overflow) {
                                        hasOverflow = overflow
                                    }
                                },
                                modifier = Modifier.graphicsLayer { rotationY = 180f }
                            )
                        }
                    }
                }

                // ===== Auto-progress bar (bottom of card) =====
                if (showProgress) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 8.dp)
                            .graphicsLayer {
                                if (rotation > 90f) {
                                    rotationY = 180f // Un-mirror the progress bar for B-face
                                }
                            }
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
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action buttons (shown after flip)
        if (isFlipped) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Again button
                Button(
                    onClick = {
                        resetTimer()
                        onAgain()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MutedCoral
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "\u21BB Again",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                // Details button
                Button(
                    onClick = {
                        resetTimer()
                        onShowDetails()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    enabled = hasOverflow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Sage,
                        disabledContainerColor = Sage.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "\uD83D\uDD0D Details",
                        color = if (hasOverflow) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun FrontFace(card: CardEntity, onToggleFavorite: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Center content area
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tag label
            if (card.tags.isNotBlank()) {
                Text(
                    text = card.getTagList().firstOrNull()?.uppercase() ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = Stone,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Front text
            Text(
                text = card.front,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
        }

        // Bottom: Favorite + Last seen
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (card.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (card.isFavorite) MutedCoral else Stone,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onToggleFavorite() }
            )

            Spacer(modifier = Modifier.weight(1f))

            card.lastSeenAt?.let { lastSeen ->
                val ago = formatTimeAgo(lastSeen)
                Text(
                    text = "Last seen: $ago",
                    style = MaterialTheme.typography.labelSmall,
                    color = Stone
                )
            }
        }
    }
}

@Composable
private fun BackFace(
    card: CardEntity, 
    onToggleFavorite: () -> Unit, 
    onScrolled: () -> Unit = {}, 
    onOverflowChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var viewportHeight by remember { mutableIntStateOf(0) }

    // Detect scroll activity and notify parent to reset idle timer
    val scrollValue by rememberUpdatedState(scrollState.value)
    LaunchedEffect(scrollValue) {
        if (scrollValue > 0) onScrolled()
    }

    Column(modifier = modifier.fillMaxSize()) {
        // --- Static Header ---
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tag label
            if (card.tags.isNotBlank()) {
                Text(
                    text = card.getTagList().firstOrNull() ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = Stone,
                    fontStyle = FontStyle.Italic
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Front (title)
            Text(
                text = card.front,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Divider(
                modifier = Modifier.width(60.dp),
                color = Stone.copy(alpha = 0.3f)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- Scrollable Body (Paginated via Tap) ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Text(
                text = card.back,
                style = MaterialTheme.typography.bodyLarge,
                color = CharcoalLight,
                textAlign = TextAlign.Start,
                lineHeight = 28.sp,
                onTextLayout = { textLayoutResult ->
                    onOverflowChanged(textLayoutResult.hasVisualOverflow)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp) // naturally clipped, no scrolling
            )
        }

        // --- Static Footer ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(top = 16.dp, bottom = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                card.lastSeenAt?.let { lastSeen ->
                    Text(
                        text = "LAST VIEWED: ${formatTimeAgo(lastSeen).uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Stone,
                        letterSpacing = 0.5.sp
                    )
                } ?: Spacer(modifier = Modifier.width(1.dp)) // Maintain height if no lastSeenAt

                Icon(
                    imageVector = if (card.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (card.isFavorite) MutedCoral else Stone,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onToggleFavorite() }
                )
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Surface(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .height(420.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        border = ButtonDefaults.outlinedButtonBorder
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "All clear.\nAdd a thought?",
                style = MaterialTheme.typography.titleMedium,
                color = Stone,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> "${days}d ago"
        hours > 0 -> "${hours}h ago"
        minutes > 0 -> "${minutes}m ago"
        else -> "just now"
    }
}

private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val EaseInCubic = CubicBezierEasing(0.32f, 0f, 0.67f, 0f)
