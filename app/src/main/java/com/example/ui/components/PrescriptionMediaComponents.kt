package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import com.example.util.PrescriptionPdfHelper
import com.example.util.SavedPdfResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Displays a locally stored prescription image with tap-to-zoom full-screen preview.
 */
@Composable
fun LocalPrescriptionImage(
    imagePath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    allowFullScreenZoom: Boolean = true
) {
    var bitmap by remember(imagePath) { mutableStateOf<ImageBitmap?>(null) }
    var showFullScreen by remember { mutableStateOf(false) }

    LaunchedEffect(imagePath) {
        bitmap = withContext(Dispatchers.IO) {
            PrescriptionPdfHelper.decodeScaledBitmap(imagePath, maxSize = 1200)?.asImageBitmap()
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                .then(if (allowFullScreenZoom) Modifier.clickable { showFullScreen = true } else Modifier)
        ) {
            Image(
                bitmap = loaded,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (allowFullScreenZoom) {
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tap to view", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }
    }

    if (showFullScreen && loaded != null) {
        Dialog(
            onDismissRequest = { showFullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        bitmap = loaded,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                    IconButton(
                        onClick = { showFullScreen = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close image preview", tint = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * Play-Policy compliant zero-permission Prescription Image Uploader card
 * using ActivityResultContracts.PickVisualMedia (ImageOnly).
 */
@Composable
fun PrescriptionImagePickerCard(
    title: String,
    subtitle: String,
    currentImagePath: String,
    buttonLabel: String = if (currentImagePath.isBlank()) "Upload Prescription Image" else "Change Prescription Image",
    testTagPrefix: String = "rx_image_picker",
    onImageSaved: (String) -> Unit,
    onClearImage: (() -> Unit)? = null,
    onError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isProcessing by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessing = true
            scope.launch {
                val res = PrescriptionPdfHelper.copyPickedImageToInternal(context, uri)
                isProcessing = false
                res.onSuccess { savedPath ->
                    onImageSaved(savedPath)
                }.onFailure { err ->
                    onError(err.localizedMessage ?: "Could not load selected image")
                }
            }
        }
    }

    MediCareCard(
        containerColor = MediTealSoft.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = MediTealDark, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (currentImagePath.isNotBlank() && onClearImage != null) {
                IconButton(onClick = onClearImage) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Remove prescription image", tint = MediDanger)
                }
            }
        }

        if (currentImagePath.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            LocalPrescriptionImage(
                imagePath = currentImagePath,
                contentDescription = "Uploaded prescription image preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            enabled = !isProcessing,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MediTeal),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("${testTagPrefix}_button")
        ) {
            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Saving Image...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(buttonLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * In-app PDF Viewer Dialog backed by Android's built-in PdfRenderer so every
 * downloaded prescription PDF opens reliably even if no external PDF reader is installed.
 */
@Composable
fun InAppPdfViewerDialog(
    pdfResult: SavedPdfResult,
    onOpenExternal: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    var renderedPages by remember(pdfResult.localFilePath) { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var isLoading by remember(pdfResult.localFilePath) { mutableStateOf(true) }

    LaunchedEffect(pdfResult.localFilePath) {
        isLoading = true
        renderedPages = withContext(Dispatchers.IO) {
            val pages = mutableListOf<ImageBitmap>()
            try {
                val file = File(pdfResult.localFilePath)
                if (file.exists()) {
                    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            for (i in 0 until renderer.pageCount) {
                                renderer.openPage(i).use { page ->
                                    val scale = 2
                                    val bmp = Bitmap.createBitmap(
                                        page.width * scale,
                                        page.height * scale,
                                        Bitmap.Config.ARGB_8888
                                    )
                                    bmp.eraseColor(AndroidColor.WHITE)
                                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    pages.add(bmp.asImageBitmap())
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep empty; user can still share/open externally
            }
            pages
        }
        isLoading = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MediTeal)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pdfResult.fileName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (pdfResult.savedToPublicDownloads) {
                                "Saved to Downloads/MediCare"
                            } else {
                                "PDF Ready to View & Share"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close PDF viewer", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = MediTeal)
                    } else if (renderedPages.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = MediTeal, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("PDF saved successfully!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Tap below to open or share in another app.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(renderedPages) { index, pageBitmap ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Image(
                                        bitmap = pageBitmap,
                                        contentDescription = "Prescription PDF Page ${index + 1}",
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenExternal,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pdf_viewer_open_external_btn")
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open App", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onShare,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pdf_viewer_share_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share / Print", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
