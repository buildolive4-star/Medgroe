package com.example.util

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.DoctorAccountProfile
import com.example.data.DoctorPrescriptionRecord
import com.example.data.MedicineItem
import com.example.data.Prescription
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class SavedPdfResult(
    val fileName: String,
    val shareUri: Uri,
    val localFilePath: String,
    val savedToPublicDownloads: Boolean
)

data class PdfOpenOutcome(
    val openedExternally: Boolean,
    val result: SavedPdfResult
)

object PrescriptionPdfHelper {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    suspend fun copyPickedImageToInternal(context: Context, sourceUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val outDir = File(context.filesDir, "rx_uploads").apply { mkdirs() }
                val outFile = File(outDir, "rx_${System.currentTimeMillis()}.jpg")

                // First inspect image bounds to safely downsample huge camera images
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }

                val maxDim = 1400
                var sampleSize = 1
                while (boundsOpts.outWidth / sampleSize > maxDim || boundsOpts.outHeight / sampleSize > maxDim) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }

                if (decoded != null) {
                    FileOutputStream(outFile).use { fos ->
                        decoded.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                    }
                    decoded.recycle()
                } else {
                    // Fallback direct copy if decoder couldn't parse
                    context.contentResolver.openInputStream(sourceUri)?.use { input ->
                        FileOutputStream(outFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: error("Unable to read selected image")
                }
                outFile.absolutePath
            }
        }

    /**
     * Creates a FileProvider-backed output URI inside filesDir/rx_uploads (registered in @xml/file_paths)
     * so ActivityResultContracts.TakePicture() can write a live camera photo without storage permissions.
     */
    fun createCameraCaptureTarget(context: Context): Pair<Uri, File> {
        val outDir = File(context.filesDir, "rx_uploads").apply { mkdirs() }
        val photoFile = File(outDir, "prescription_cam_${System.currentTimeMillis()}.jpg")
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, photoFile)
        return contentUri to photoFile
    }

    /**
     * Downscales and optimizes a camera-captured prescription photo in place for fast preview & PDF embedding.
     */
    suspend fun finalizeCameraCaptureFile(photoFile: File): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!photoFile.exists() || photoFile.length() == 0L) {
                    error("Captured photo was empty")
                }
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(photoFile.absolutePath, bounds)
                val maxDim = 1400
                if (bounds.outWidth > maxDim || bounds.outHeight > maxDim) {
                    var sample = 1
                    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                        sample *= 2
                    }
                    val decoded = BitmapFactory.decodeFile(
                        photoFile.absolutePath,
                        BitmapFactory.Options().apply { inSampleSize = sample }
                    )
                    if (decoded != null) {
                        FileOutputStream(photoFile).use { fos ->
                            decoded.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                        }
                        decoded.recycle()
                    }
                }
                photoFile.absolutePath
            }
        }

    fun decodeScaledBitmap(path: String, maxSize: Int = 1200): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > maxSize || bounds.outHeight / sample > maxSize) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(path, opts)
    }

    suspend fun generatePatientPrescriptionPdf(
        context: Context,
        rx: Prescription
    ): Result<SavedPdfResult> = withContext(Dispatchers.IO) {
        runCatching {
            val safeId = rx.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val fileName = "MediCare_Prescription_${safeId}.pdf"
            val pdfBytes = buildPrescriptionPdfBytes(
                hospitalName = "MediCare Multi-Specialty Hospital",
                hospitalSub = "OPD & Digital EMR Center • NABH Accredited",
                rxId = rx.id,
                date = rx.date,
                doctorName = rx.doctorName,
                doctorQual = rx.doctorQualification,
                department = rx.department,
                regNo = "KMC-48219",
                patientName = rx.patientName,
                patientId = rx.patientId,
                ageGender = if (rx.uploadedBy.isNotBlank()) "Uploaded by ${rx.uploadedBy}" else "Registered Patient",
                diagnosis = rx.diagnosis,
                symptoms = rx.symptoms,
                medicines = rx.medicines,
                labRecommendations = rx.labRecommendations.joinToString(", ").ifBlank { "None" },
                advice = rx.advice,
                followUpDate = rx.followUpDate,
                imagePath = rx.imagePath
            )
            persistPdfBytes(context, fileName, pdfBytes)
        }
    }

    suspend fun generateDoctorPrescriptionPdf(
        context: Context,
        rx: DoctorPrescriptionRecord,
        doctor: DoctorAccountProfile
    ): Result<SavedPdfResult> = withContext(Dispatchers.IO) {
        runCatching {
            val safeId = rx.id.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val fileName = "MediCare_Prescription_${safeId}.pdf"
            val pdfBytes = buildPrescriptionPdfBytes(
                hospitalName = doctor.hospitalName,
                hospitalSub = doctor.clinicAddress.ifBlank { "MediCare OPD & Digital EMR Center" },
                rxId = rx.id,
                date = rx.date,
                doctorName = doctor.fullName,
                doctorQual = doctor.qualification,
                department = doctor.department,
                regNo = doctor.registrationNumber,
                patientName = rx.patientName,
                patientId = rx.patientId,
                ageGender = rx.ageGender,
                diagnosis = rx.diagnosis,
                symptoms = rx.symptoms,
                medicines = rx.medicines,
                labRecommendations = rx.labRecommendations.ifBlank { "None" },
                advice = rx.advice,
                followUpDate = rx.followUpDate,
                imagePath = rx.imagePath
            )
            persistPdfBytes(context, fileName, pdfBytes)
        }
    }

    fun tryOpenPdfExternally(context: Context, shareUri: Uri): Boolean {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(shareUri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            val resolved = context.packageManager.queryIntentActivities(viewIntent, 0)
            if (resolved.isNotEmpty()) {
                context.startActivity(Intent.createChooser(viewIntent, "Open Prescription PDF").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                true
            } else {
                false
            }
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun sharePdfExternally(context: Context, shareUri: Uri, fileName: String): Boolean {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            putExtra(Intent.EXTRA_SUBJECT, "MediCare Prescription - $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return try {
            context.startActivity(Intent.createChooser(shareIntent, "Share or Print Prescription PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun persistPdfBytes(context: Context, fileName: String, pdfBytes: ByteArray): SavedPdfResult {
        // 1. Always write to app cache/pdfs for reliable FileProvider URI & in-app PdfRenderer
        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val cacheFile = File(pdfDir, fileName)
        FileOutputStream(cacheFile).use { it.write(pdfBytes) }

        val authority = "${context.packageName}.fileprovider"
        val shareUri = FileProvider.getUriForFile(context, authority, cacheFile)

        // 2. Also save to public Downloads folder (MediaStore on API 29+, app external Downloads on API 24-28)
        var savedPublic = false
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/MediCare")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (itemUri != null) {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        out.write(pdfBytes)
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                    savedPublic = true
                }
            } else {
                val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                if (extDir != null) {
                    extDir.mkdirs()
                    FileOutputStream(File(extDir, fileName)).use { it.write(pdfBytes) }
                    savedPublic = true
                }
            }
        } catch (_: Exception) {
            savedPublic = false
        }

        return SavedPdfResult(
            fileName = fileName,
            shareUri = shareUri,
            localFilePath = cacheFile.absolutePath,
            savedToPublicDownloads = savedPublic
        )
    }

    private fun buildPrescriptionPdfBytes(
        hospitalName: String,
        hospitalSub: String,
        rxId: String,
        date: String,
        doctorName: String,
        doctorQual: String,
        department: String,
        regNo: String,
        patientName: String,
        patientId: String,
        ageGender: String,
        diagnosis: String,
        symptoms: String,
        medicines: List<MedicineItem>,
        labRecommendations: String,
        advice: String,
        followUpDate: String,
        imagePath: String
    ): ByteArray {
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas

        val tealColor = Color.rgb(13, 124, 123)
        val darkColor = Color.rgb(15, 23, 42)
        val mutedColor = Color.rgb(71, 85, 105)
        val softBgColor = Color.rgb(236, 250, 249)
        val borderColor = Color.rgb(203, 213, 225)

        val headerBgPaint = Paint().apply { color = tealColor; style = Paint.Style.FILL }
        val softBoxPaint = Paint().apply { color = softBgColor; style = Paint.Style.FILL }
        val borderPaint = Paint().apply { color = borderColor; style = Paint.Style.STROKE; strokeWidth = 1f }
        val whiteTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val whiteSubPaint = Paint().apply {
            color = Color.rgb(226, 252, 249)
            textSize = 10.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = tealColor
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val boldPaint = Paint().apply {
            color = darkColor
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = darkColor
            textSize = 10.5f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = mutedColor
            textSize = 9.5f
            isAntiAlias = true
        }

        // Top Hospital Letterhead Banner
        canvas.drawRoundRect(RectF(MARGIN, 28f, PAGE_WIDTH - MARGIN, 114f), 12f, 12f, headerBgPaint)
        canvas.drawText(hospitalName, MARGIN + 16f, 54f, whiteTitlePaint)
        canvas.drawText(hospitalSub, MARGIN + 16f, 70f, whiteSubPaint)
        canvas.drawText("$doctorName  •  $doctorQual", MARGIN + 16f, 88f, whiteSubPaint)
        canvas.drawText("$department  •  Reg: $regNo", MARGIN + 16f, 102f, whiteSubPaint)

        // Prescription ID & Date Box
        var y = 134f
        canvas.drawRoundRect(RectF(MARGIN, y - 14f, PAGE_WIDTH - MARGIN, y + 62f), 8f, 8f, softBoxPaint)
        canvas.drawRoundRect(RectF(MARGIN, y - 14f, PAGE_WIDTH - MARGIN, y + 62f), 8f, 8f, borderPaint)
        canvas.drawText("Patient: $patientName ($patientId)", MARGIN + 12f, y + 4f, boldPaint)
        canvas.drawText("Prescription ID: $rxId", PAGE_WIDTH - MARGIN - 165f, y + 4f, boldPaint)
        canvas.drawText("Details: $ageGender", MARGIN + 12f, y + 22f, bodyPaint)
        canvas.drawText("Date: $date", PAGE_WIDTH - MARGIN - 165f, y + 22f, bodyPaint)
        canvas.drawText("Diagnosis: ${diagnosis.take(66)}", MARGIN + 12f, y + 40f, boldPaint)
        if (symptoms.isNotBlank()) {
            canvas.drawText("Notes: ${symptoms.take(76)}", MARGIN + 12f, y + 54f, mutedPaint)
        }
        y += 84f

        // Medicines Section
        canvas.drawText("Prescribed Medicines (${medicines.size})", MARGIN, y, sectionPaint)
        y += 10f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, borderPaint)
        y += 16f

        if (medicines.isEmpty()) {
            canvas.drawText("Attached handwritten / scanned prescription image (see below).", MARGIN, y, bodyPaint)
            y += 20f
        } else {
            medicines.forEachIndexed { idx, m ->
                if (y > PAGE_HEIGHT - 130f) {
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = 50f
                }
                val schedule = "${if (m.morning) "1" else "0"}-${if (m.afternoon) "1" else "0"}-${if (m.night) "1" else "0"}"
                canvas.drawText("${idx + 1}. ${m.name}  (${m.dosage})", MARGIN + 4f, y, boldPaint)
                y += 14f
                canvas.drawText("    Dose: $schedule   •   ${m.timingNote}   •   Duration: ${m.duration}", MARGIN + 4f, y, mutedPaint)
                y += 18f
            }
        }

        // Clinical Advice & Follow-up
        y += 6f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, borderPaint)
        y += 18f
        canvas.drawText("Clinical Advice & Follow-Up", MARGIN, y, sectionPaint)
        y += 16f
        y = drawWrappedText(canvas, "Lab Advice: $labRecommendations", MARGIN, y, PAGE_WIDTH - 2 * MARGIN, bodyPaint)
        y = drawWrappedText(canvas, "Instructions: $advice", MARGIN, y, PAGE_WIDTH - 2 * MARGIN, bodyPaint)
        canvas.drawText("Follow-Up Date: $followUpDate", MARGIN, y + 4f, boldPaint)
        y += 28f

        // Embedded Prescription Image (if attached!)
        val attachedBitmap = decodeScaledBitmap(imagePath, maxSize = 1000)
        if (attachedBitmap != null) {
            val availWidth = PAGE_WIDTH - 2 * MARGIN
            val aspect = attachedBitmap.height.toFloat() / attachedBitmap.width.coerceAtLeast(1).toFloat()
            val targetH = (availWidth * aspect).coerceAtMost(360f)
            val targetW = (targetH / aspect).coerceAtMost(availWidth)

            if (y + targetH + 70f > PAGE_HEIGHT - 40f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
            canvas.drawText("Attached Prescription Image", MARGIN, y, sectionPaint)
            y += 10f
            val left = MARGIN + (availWidth - targetW) / 2f
            val destRect = RectF(left, y, left + targetW, y + targetH)
            canvas.drawBitmap(attachedBitmap, null, destRect, null)
            canvas.drawRect(destRect, borderPaint)
            attachedBitmap.recycle()
            y += targetH + 20f
        }

        // Digital Signature Footer
        val footerY = maxOf(y + 12f, PAGE_HEIGHT - 72f).coerceAtMost(PAGE_HEIGHT - 56f)
        canvas.drawLine(MARGIN, footerY - 14f, PAGE_WIDTH - MARGIN, footerY - 14f, borderPaint)
        canvas.drawText("Digitally Signed — $doctorName ($regNo)", PAGE_WIDTH - MARGIN - 240f, footerY + 2f, boldPaint)
        canvas.drawText("Generated by MediCare HMS • Valid Digital E-Prescription", MARGIN, footerY + 2f, mutedPaint)

        doc.finishPage(page)

        val baos = ByteArrayOutputStream()
        doc.writeTo(baos)
        doc.close()
        return baos.toByteArray()
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth) {
                canvas.drawText(line.toString(), x, y, paint)
                y += 14f
                line = StringBuilder(word)
            } else {
                line = StringBuilder(candidate)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += 16f
        }
        return y
    }
}
