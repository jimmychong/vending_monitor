package com.vending.inventory.ui.results

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vending.inventory.domain.model.DetectedItem
import com.vending.inventory.domain.model.ShelfSection
import java.io.File

/**
 * Screen 2: Shows captured photo, per-row counts, and detected text list.
 * OCR runs on-device when this screen opens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    imagePath: String,
    onBack: () -> Unit,
    viewModel: ResultsViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
      topBar = {
        TopAppBar(
            title = { Text("Detection Results") },
            navigationIcon = {
              IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
              }
            },
        )
      },
  ) { padding ->
    when {
      uiState.isLoading -> {
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          CircularProgressIndicator()
          Spacer(modifier = Modifier.height(16.dp))
          Text("Running on-device OCR…")
        }
      }

      uiState.errorMessage != null && uiState.scanResult == null -> {
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(uiState.errorMessage ?: "Unknown error")
          TextButton(onClick = { viewModel.retry() }) { Text("Retry") }
        }
      }

      else -> {
        val result = uiState.scanResult
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            CapturedImageCard(imagePath = imagePath)
          }

          item {
            SummaryCard(
                totalCount = result?.totalCount ?: 0,
                textBlockCount = result?.allTextBlocks?.size ?: 0,
                warning = uiState.errorMessage,
            )
          }

          val sections = result?.sections.orEmpty()
          if (sections.isEmpty()) {
            item { Text("No shelf sections detected.") }
          } else {
            items(sections, key = { it.sectionIndex }) { section ->
              ShelfSectionCard(section = section)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CapturedImageCard(imagePath: String) {
  val bitmap = File(imagePath).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) }

  Card(modifier = Modifier.fillMaxWidth()) {
    if (bitmap != null) {
      Image(
          bitmap = bitmap.asImageBitmap(),
          contentDescription = "Captured shelf",
          modifier = Modifier.fillMaxWidth().height(200.dp),
          contentScale = ContentScale.Crop,
      )
    } else {
      Text("Image not found", modifier = Modifier.padding(16.dp))
    }
  }
}

@Composable
private fun SummaryCard(
    totalCount: Int,
    textBlockCount: Int,
    warning: String?,
) {
  Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
      modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text("Estimated visible items: $totalCount", fontWeight = FontWeight.Bold)
      Text("OCR text lines: $textBlockCount")
      if (warning != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(warning, color = MaterialTheme.colorScheme.error)
      }
    }
  }
}

@Composable
private fun ShelfSectionCard(section: ShelfSection) {
  Card(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(section.label, style = MaterialTheme.typography.titleMedium)
        Text("Count: ${section.count}", fontWeight = FontWeight.SemiBold)
      }

      Spacer(modifier = Modifier.height(8.dp))

      section.items.forEach { item ->
        DetectedItemRow(item)
      }
    }
  }
}

@Composable
private fun DetectedItemRow(item: DetectedItem) {
  val box = item.boundingBox
  val tag = if (item.isPrice) "PRICE" else "LABEL"
  Text(
      text = "[$tag] ${item.text}  (box: ${box.left},${box.top}–${box.right},${box.bottom})",
      style = MaterialTheme.typography.bodySmall,
      modifier = Modifier.padding(vertical = 2.dp),
  )
}
