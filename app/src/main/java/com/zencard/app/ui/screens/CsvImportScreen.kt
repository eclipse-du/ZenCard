package com.zencard.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zencard.app.data.CardEntity
import com.zencard.app.data.CsvParseResult
import com.zencard.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvImportScreen(
    csvResult: CsvParseResult?,
    isImporting: Boolean,
    onBack: () -> Unit,
    onImport: (String) -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    var fileContent by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val content = context.contentResolver.openInputStream(it)
                    ?.bufferedReader()
                    ?.readText()
                if (content != null) {
                    fileContent = content
                    onImport(content)
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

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
                "IMPORT",
                style = MaterialTheme.typography.labelMedium,
                color = Stone,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "CSV Import",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "ADD BULK THOUGHTS",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = Stone,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Upload zone
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(
                    width = 2.dp,
                    color = Stone.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(24.dp)
                ),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            onClick = {
                filePicker.launch(arrayOf("text/*", "text/csv", "text/comma-separated-values", "*/*"))
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = SurfaceDark.copy(alpha = 0.5f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.CloudUpload,
                            "Upload",
                            tint = Charcoal,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Tap to select CSV",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "MAX 5MB · UTF-8",
                    style = MaterialTheme.typography.labelSmall,
                    color = Stone,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Format guide
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SurfaceDark.copy(alpha = 0.3f)
        ) {
            Text(
                "Format: Front / Back / Tag1,Tag2",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelSmall,
                color = Stone
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Results
        if (csvResult != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "DATA PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = Stone,
                    letterSpacing = 1.sp
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Sage.copy(alpha = 0.15f)
                ) {
                    Text(
                        "${csvResult.success.size} ROWS FOUND",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Sage
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = Sage.copy(alpha = 0.3f)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Success items
                itemsIndexed(csvResult.success) { index, card ->
                    CsvPreviewItem(
                        index = index + 1,
                        front = card.front,
                        back = card.back,
                        isError = false
                    )
                }

                // Error items
                itemsIndexed(csvResult.errors) { _, (lineNum, error) ->
                    CsvPreviewItem(
                        index = lineNum,
                        front = "Error",
                        back = error,
                        isError = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Complete button
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = csvResult.success.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = MutedCoral),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "✓ COMPLETE IMPORT",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (isImporting) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Sage)
            }
        }
    }
}

@Composable
private fun CsvPreviewItem(
    index: Int,
    front: String,
    back: String,
    isError: Boolean
) {
    val bgColor = if (isError) MutedCoral.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
    val indexColor = if (isError) MutedCoral else Sage

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = indexColor.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "$index",
                        style = MaterialTheme.typography.labelSmall,
                        color = indexColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = front,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = back,
                    style = MaterialTheme.typography.bodySmall,
                    color = Stone,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
