package com.mdarshad.scanprint

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private lateinit var scannerLauncher: ActivityResultLauncher<IntentSenderRequest>
    private lateinit var saveLauncher: ActivityResultLauncher<String>
    private var scannedPdfUri: Uri? = null
    private var scannedPageCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        scannerLauncher = registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val scan = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
                val pdf = scan?.pdf
                if (pdf != null) {
                    scannedPdfUri = pdf.uri
                    scannedPageCount = pdf.pageCount
                    showFirstPage(scan)
                    status.text = "Scan complete: $scannedPageCount page(s). Save or print your PDF."
                } else {
                    status.text = "No PDF was returned. Please scan again."
                }
            } else if (result.resultCode == Activity.RESULT_CANCELED) {
                status.text = "Scan cancelled."
            } else {
                status.text = "Scanner could not complete. Check Google Play services and try again."
            }
        }

        saveLauncher = registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { destination ->
            val source = scannedPdfUri
            if (destination != null && source != null) {
                try {
                    contentResolver.openInputStream(source)?.use { input ->
                        contentResolver.openOutputStream(destination)?.use { output ->
                            input.copyTo(output)
                        } ?: error("Could not open destination file")
                    } ?: error("Could not read scanned PDF")
                    status.text = "PDF saved successfully."
                    Toast.makeText(this, "PDF saved", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    status.text = "Could not save PDF: ${e.localizedMessage}"
                }
            }
        }

        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(246, 248, 252))
        }

        root.addView(TextView(this).apply {
            text = "MD Scan & Print"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(20, 35, 70))
        }, matchWrap())

        root.addView(TextView(this).apply {
            text = "Smart document scanner • PDF • Printer"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            setPadding(0, 8, 0, 18)
        }, matchWrap())

        preview = ImageView(this).apply {
            setBackgroundColor(Color.WHITE)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "First scanned page preview"
        }
        root.addView(preview, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        status = TextView(this).apply {
            text = "Scan a paper or import an image. The scanner can crop and clean pages."
            textSize = 14f
            setTextColor(Color.DKGRAY)
            setPadding(0, 14, 0, 12)
        }
        root.addView(status, matchWrap())
        root.addView(makeButton("Scan Document") { startScanner() }, matchWrap())
        root.addView(makeButton("Save PDF") { savePdf() }, matchWrap())
        root.addView(makeButton("Print Document") { printPdf() }, matchWrap())

        root.addView(TextView(this).apply {
            text = "Print requires a compatible printer service set up on your Android phone."
            textSize = 12f
            setTextColor(Color.GRAY)
            setPadding(2, 8, 2, 0)
        }, matchWrap())

        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 10 }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 16f
        setOnClickListener { action() }
    }

    private fun startScanner() {
        status.text = "Opening document scanner..."
        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(50)
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG,
                GmsDocumentScannerOptions.RESULT_FORMAT_PDF
            )
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()

        GmsDocumentScanning.getClient(options)
            .getStartScanIntent(this)
            .addOnSuccessListener { sender ->
                scannerLauncher.launch(IntentSenderRequest.Builder(sender).build())
            }
            .addOnFailureListener { error ->
                status.text = "Could not start scanner: ${error.localizedMessage}. Update Google Play services and retry."
            }
    }

    private fun showFirstPage(scan: GmsDocumentScanningResult) {
        val firstPage = scan.pages?.firstOrNull() ?: return
        try {
            contentResolver.openInputStream(firstPage.imageUri)?.use { stream ->
                preview.setImageBitmap(BitmapFactory.decodeStream(stream))
            }
        } catch (_: Exception) {
            status.text = "PDF ready. Preview could not be loaded."
        }
    }

    private fun savePdf() {
        if (scannedPdfUri == null) {
            status.text = "Scan a document first."
            return
        }
        saveLauncher.launch("MD-Scan-${System.currentTimeMillis()}.pdf")
    }

    private fun printPdf() {
        val source = scannedPdfUri
        if (source == null) {
            status.text = "Scan a document first."
            return
        }
        try {
            val localPdf = File(cacheDir, "md-scan-print.pdf")
            contentResolver.openInputStream(source)?.use { input ->
                FileOutputStream(localPdf).use { output -> input.copyTo(output) }
            } ?: error("Could not read scanned PDF")

            val manager = getSystemService(PRINT_SERVICE) as PrintManager
            manager.print(
                "MD Scan & Print",
                PdfPrintAdapter(localPdf, scannedPageCount),
                PrintAttributes.Builder().build()
            )
            status.text = "Choose your printer in the Android print screen."
        } catch (e: Exception) {
            status.text = "Could not prepare print: ${e.localizedMessage}"
        }
    }
}
