package com.scannya.app.ui.screens.filter

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.scannya.app.domain.engine.ImageProcessor
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    imagePath: String,
    onFilterApplied: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val imageProcessor = remember { ImageProcessor(context) }

    var originalBitmap = remember {
        BitmapFactory.decodeFile(imagePath)
    }

    var selectedFilter by remember { mutableStateOf("original") }
    var brightness by remember { mutableFloatStateOf(1f) }
    var contrast by remember { mutableFloatStateOf(1f) }

    val processedBitmap = remember(selectedFilter, brightness, contrast, originalBitmap) {
        var bitmap = originalBitmap?.copy(originalBitmap.config ?: android.graphics.Bitmap.Config.ARGB_8888, true) ?: return@remember null

        // Apply filter first
        bitmap = when (selectedFilter) {
            "black_and_white" -> imageProcessor.applyBlackAndWhiteFilter(bitmap)
            "scan" -> imageProcessor.applyScanFilter(bitmap)
            "color_enhanced" -> imageProcessor.applyColorEnhancedFilter(bitmap)
            else -> bitmap
        }

        // Apply brightness
        if (brightness != 1f) {
            bitmap = imageProcessor.adjustBrightness(bitmap, brightness)
        }

        // Apply contrast
        if (contrast != 1f) {
            bitmap = imageProcessor.adjustContrast(bitmap, contrast)
        }

        bitmap
    }

    val filters = listOf(
        "original" to "Original",
        "black_and_white" to "Blanco y Negro",
        "scan" to "Escaneo",
        "color_enhanced" to "Color Mejorado"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mejorar Imagen") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Save processed image
                    processedBitmap?.let { bitmap ->
                        val outputFile = File(
                            context.filesDir,
                            "processed_${System.currentTimeMillis()}.jpg"
                        )
                        imageProcessor.saveBitmap(bitmap, outputFile)
                        onFilterApplied(outputFile.absolutePath)
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Aplicar",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Image preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                processedBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Documento escaneado",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // Filter selection
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Filtros",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { (filterId, filterName) ->
                        FilterChip(
                            selected = selectedFilter == filterId,
                            onClick = { selectedFilter = filterId },
                            label = { Text(filterName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Brightness
                Text(
                    text = "Brillo: ${(brightness * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = brightness,
                    onValueChange = { brightness = it },
                    valueRange = 0.5f..1.5f,
                    modifier = Modifier.fillMaxWidth()
                )

                // Contrast
                Text(
                    text = "Contraste: ${(contrast * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = contrast,
                    onValueChange = { contrast = it },
                    valueRange = 0.5f..1.5f,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
