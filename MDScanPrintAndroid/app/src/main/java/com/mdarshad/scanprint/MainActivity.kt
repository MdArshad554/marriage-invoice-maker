package com.mdarshad.scanprint

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private var scannedBitmap: Bitmap? = null
    private lateinit var preview: ImageView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    @Deprecated("Camera activity result API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 41 && resultCode == Activity.RESULT_OK) {
            val bitmap = data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                scannedBitmap = bitmap
                preview.setImageBitmap(bitmap)
                status.text = "Scan ready. Save as PDF or print."
            } else status.text = "Camera did not return a photo. Try again."
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(246, 248, 252))
        }
        root.addView(TextView(this).apply {
            text = "MD Scan & Print"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(20, 35, 70))
        }, matchWrap())
        root.addView(TextView(this).apply {
            text = "Scan a paper • Save PDF • Print"
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 20)
        }, matchWrap())
        preview = ImageView(this).apply {
            setBackgroundColor(Color.WHITE)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Scanned document preview"
        }
        root.addView(preview, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        status = TextView(this).apply {
            text = "Tap Scan Document to photograph your paper."
            textSize = 14f
            setPadding(0, 14, 0, 10)
        }
        root.addView(status, matchWrap())
        root.addView(makeButton("Scan Document") { openCamera() }, matchWrap())
        root.addView(makeButton("Save as PDF") { savePdf() }, matchWrap())
        root.addView(makeButton("Print Document") { printDocument() }, matchWrap())
        root.addView(TextView(this).apply {
            text = "Connect or add your printer through Android print settings first."
            textSize = 12f
            setTextColor(Color.GRAY)
        }, matchWrap())
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 9 }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { action() }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) startActivityForResult(intent, 41)
        else status.text = "No camera app is available."
    }

    private fun createPdf(): File? {
        val bitmap = scannedBitmap ?: run {
            status.text = "Scan a document first."
            return null
        }
        return try {
            val pdf = PdfDocument()
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
            val scale = minOf(535f / bitmap.width, 782f / bitmap.height)
            val w = bitmap.width * scale
            val h = bitmap.height * scale
            val left = (595f - w) / 2f
            val top = (842f - h) / 2f
            page.canvas.drawBitmap(bitmap, null,
                android.graphics.RectF(left, top, left + w, top + h),
                Paint(Paint.ANTI_ALIAS_FLAG))
            pdf.finishPage(page)
            val dir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: filesDir
            dir.mkdirs()
            val file = File(dir, "MD-Scan-${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { pdf.writeTo(it) }
            pdf.close()
            file
        } catch (e: Exception) {
            status.text = "PDF error: ${e.message}"
            null
        }
    }

    private fun savePdf() {
        val file = createPdf() ?: return
        status.text = "PDF saved: ${file.name}"
        Toast.makeText(this, "PDF saved", Toast.LENGTH_SHORT).show()
    }

    private fun printDocument() {
        val file = createPdf() ?: return
        val manager = getSystemService(PRINT_SERVICE) as PrintManager
        manager.print("MD Scan & Print", PdfPrintAdapter(file), PrintAttributes.Builder().build())
        status.text = "Choose your printer in Android's print screen."
    }
}
