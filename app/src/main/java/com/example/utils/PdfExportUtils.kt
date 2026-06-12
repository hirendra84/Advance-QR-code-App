package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.models.IdentityModel
import java.io.File
import java.io.FileOutputStream

object PdfExportUtils {

    /**
     * Generates a beautifully formatted PDF report of the given IdentityModel
     * fully offline, using standard Android canvas drawing APIs.
     */
    fun generateIdentityPdf(context: Context, model: IdentityModel): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size: 595 x 842 pt
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            isAntiAlias = true
        }
        
        // 1. Draw a Header Banner (Dark slate accent)
        paint.color = Color.parseColor("#1A2E3B") // Dark Blue/Slate
        canvas.drawRect(0f, 0f, 595f, 110f, paint)

        // Write App Title inside header
        paint.color = Color.WHITE
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ADV QR READER REPORT", 30f, 50f, paint)

        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.parseColor("#A0FFFFFF")
        canvas.drawText("Base64 Binary Payload Data Extraction Report", 30f, 75f, paint)

        // 2. Report Status Badge
        paint.color = Color.parseColor("#2E7D32") // Off-line Verified green
        canvas.drawRoundRect(410f, 35f, 565f, 70f, 8f, 8f, paint)
        
        paint.color = Color.WHITE
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("SECURE OFFLINE DECODE", 420f, 56f, paint)

        // 3. Document Details Section
        var y = 150f
        paint.color = Color.BLACK
        paint.textSize = 15f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Extracted Identity Profile", 30f, y, paint)
        
        y += 8f
        paint.color = Color.parseColor("#B0BEC5")
        paint.strokeWidth = 1.5f
        canvas.drawLine(30f, y, 565f, y, paint)

        val leftColX = 35f
        val rightColX = 220f
        
        fun drawRow(label: String, value: String) {
            y += 24f
            // Label
            paint.color = Color.parseColor("#546E7A")
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(label.uppercase(), leftColX, y, paint)
            
            // Value
            paint.color = Color.parseColor("#212121")
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            val valText = if (value.isBlank()) "N/A" else value
            canvas.drawText(valText, rightColX, y, paint)

            // Horizontal separator
            y += 6f
            paint.color = Color.parseColor("#ECEFF1")
            paint.strokeWidth = 1f
            canvas.drawLine(30f, y, 565f, y, paint)
        }

        drawRow("English Name", model.fullName)
        drawRow("नेपाली नाम", model.nepaliName)
        drawRow("Citizenship No", model.citizenshipNo)
        drawRow("Gender / लिङ्ग", model.gender)
        drawRow("DOB (AD)", model.dobAD)
        drawRow("DOB (BS) / जन्म मिति", model.dobBS)
        drawRow("Issue Date / नागरिकता जारी", model.issueDateBS)
        drawRow("Primary Address", model.address)
        drawRow("Mobile Number", model.mobileNumber)

        // Draw additional fields if any
        if (model.additionalFields.isNotEmpty()) {
            y += 35f
            paint.color = Color.BLACK
            paint.textSize = 13f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Raw Metadata Elements", 30f, y, paint)

            y += 8f
            paint.color = Color.parseColor("#B0BEC5")
            paint.strokeWidth = 1.5f
            canvas.drawLine(30f, y, 565f, y, paint)

            for (pair in model.additionalFields) {
                if (y > 770f) break // Avoid page overflow, keep it neat single-page
                y += 22f
                
                paint.color = Color.parseColor("#546E7A")
                paint.textSize = 10f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText(pair.first, leftColX, y, paint)

                paint.color = Color.parseColor("#212121")
                paint.textSize = 10f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(pair.second, rightColX, y, paint)

                y += 6f
                paint.color = Color.parseColor("#ECEFF1")
                paint.strokeWidth = 1f
                canvas.drawLine(30f, y, 565f, y, paint)
            }
        }

        // Draw Footer
        paint.color = Color.parseColor("#78909C")
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        canvas.drawText("Report automatically compiled locally. Advanced base64 decoder engine © 2026.", 30f, 805f, paint)

        pdfDocument.finishPage(page)

        val outputFile = File(context.cacheDir, "AdvQR_Identity_Report.pdf")
        val outputStream = FileOutputStream(outputFile)
        pdfDocument.writeTo(outputStream)
        outputStream.flush()
        outputStream.close()
        pdfDocument.close()

        return outputFile
    }
}
