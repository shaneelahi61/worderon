package com.royalchain.myapplication.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.itextpdf.text.Document
import com.itextpdf.text.Paragraph
import com.itextpdf.text.pdf.PdfWriter
import java.io.File
import java.io.FileOutputStream

class PDFExporter(private val context: Context) {
    
    fun exportToPDF(title: String, content: String, onComplete: (Uri?) -> Unit) {
        try {
            val fileName = "${title.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
            val file = File(context.cacheDir, fileName)
            
            val document = Document()
            val pdfWriter = PdfWriter.getInstance(document, FileOutputStream(file))
            
            document.open()
            
            // Add title
            val titleParagraph = Paragraph(title)
            titleParagraph.alignment = com.itextpdf.text.Element.ALIGN_CENTER
            document.add(titleParagraph)
            
            // Add some space
            document.add(Paragraph(" "))
            
            // Add content
            val contentParagraph = Paragraph(content)
            contentParagraph.alignment = com.itextpdf.text.Element.ALIGN_LEFT
            document.add(contentParagraph)
            
            document.close()
            
            val uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".fileprovider",
                file
            )
            onComplete(uri)
            
        } catch (e: Exception) {
            e.printStackTrace()
            onComplete(null)
        }
    }
}
