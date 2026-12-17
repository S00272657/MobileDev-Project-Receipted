package com.example.receipted.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.receipted.logic.ExpenseValidator
import com.example.receipted.logic.StatusCalculator
import com.example.receipted.logic.WarrantyStatus
import com.example.receipted.ui.AppViewModelProvider
import com.example.receipted.ui.components.PhotoThumbnail
import com.example.receipted.ui.theme.categoryColor
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledTonalButton

private val detailDateFormat = DateTimeFormatter.ofPattern("d MMM yyyy")

@Composable
fun ExpenseDetailsScreen(
    onEditClick: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: ExpenseDetailsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var fullSizePath by remember { mutableStateOf<String?>(null) }     // photo being viewed full size, or null

    // nothing to show yet (still loading, or it has just been deleted)
    val expense = uiState.expense ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // amount and title
        Column {
            Text(
                text = "€" + ExpenseValidator.centsToText(expense.amountCents),
                style = MaterialTheme.typography.displaySmall
            )
            Text(text = expense.title, style = MaterialTheme.typography.titleLarge)
        }

        // category dot, category name and date
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(categoryColor(uiState.colourIndex))
            )
            Text(
                text = "${uiState.categoryName} · ${LocalDate.ofEpochDay(expense.date).format(detailDateFormat)}",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // note card, only if there is a note
        if (expense.note.isNotBlank()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Note", style = MaterialTheme.typography.labelMedium)
                    Text(expense.note, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // warranty card, only if there is a warranty date
        if (expense.warrantyEndDate != null) {
            val endDate = LocalDate.ofEpochDay(expense.warrantyEndDate)
            val status = StatusCalculator.warrantyStatus(endDate, LocalDate.now())
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Warranty ends", style = MaterialTheme.typography.labelMedium)
                        Text(endDate.format(detailDateFormat), style = MaterialTheme.typography.bodyLarge)
                    }
                    WarrantyBadge(status)
                }
            }
        }

        // receipts: a row of photos; tap one to see it full size
        Text("Receipts (${uiState.photos.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        if (uiState.photos.isEmpty()) {
            Text(
                "No receipt photos yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (photo in uiState.photos) {
                    PhotoThumbnail(
                        path = photo.filePath,
                        modifier = Modifier.size(width = 150.dp, height = 190.dp),
                        onClick = { fullSizePath = photo.filePath }
                    )
                }
            }
        }

        // edit and delete buttons
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // tonal so edit stands out next to the red delete button
            FilledTonalButton(onClick = onEditClick, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Text("Edit", modifier = Modifier.padding(start = 8.dp))
            }
            Button(
                onClick = { showDeleteDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Text("Delete", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this expense?") },
            text = { Text("This also deletes its receipt photos. It can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    coroutineScope.launch {
                        viewModel.deleteExpense()
                        onDeleted()
                    }
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
    // full-size photo; tap it or outside it to close
    val pathToShow = fullSizePath
    if (pathToShow != null) {
        // full screen with a dark background behind the photo. tap anywhere or the X to close
        Dialog(
            onDismissRequest = { fullSizePath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)    // let it fill the whole screen
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable { fullSizePath = null }
            ) {
                AsyncImage(
                    model = File(pathToShow),
                    contentDescription = "Receipt photo, full size",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                )
                IconButton(
                    onClick = { fullSizePath = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

// small coloured badge: OK, Ending soon or Expired
@Composable
private fun WarrantyBadge(status: WarrantyStatus) {
    val colour = when (status) {
        WarrantyStatus.Ok -> MaterialTheme.colorScheme.secondaryContainer
        WarrantyStatus.EndingSoon -> MaterialTheme.colorScheme.tertiaryContainer
        WarrantyStatus.Expired -> MaterialTheme.colorScheme.errorContainer
    }
    Surface(color = colour, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}