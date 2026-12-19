package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.compose.ui.graphics.asAndroidBitmap
import java.io.FileOutputStream

private fun loadPortraitBitmap(context: Context, profile: PortfolioProfile): Bitmap? {
  return try {
    profile.avatarBitmap?.asAndroidBitmap()
      ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_darshan_photo)
  } catch (_: Exception) {
    null
  }
}

private fun drawTopCroppedPortrait(
  canvas: android.graphics.Canvas,
  bitmap: Bitmap,
  dest: RectF,
) {
  val bw = bitmap.width
  val bh = bitmap.height
  val side = minOf(bw, bh)
  val sx = (bw - side) / 2
  val sy = ((bh - side) * 0.15f).toInt().coerceAtLeast(0)
  val src = android.graphics.Rect(sx, sy, sx + side, sy + side)
  canvas.drawBitmap(bitmap, src, dest, Paint(Paint.FILTER_BITMAP_FLAG))
}

fun printA4ResumePdf(context: Context, profile: PortfolioProfile) {
  val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
  val adapter =
    object : PrintDocumentAdapter() {
      override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?,
      ) {
        if (cancellationSignal?.isCanceled == true) {
          callback.onLayoutCancelled()
          return
        }
        val info =
          PrintDocumentInfo.Builder("Darshan_Rajiv_Hulihalli_Resume.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
        callback.onLayoutFinished(info, true)
      }

      override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback,
      ) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
          color = Color.parseColor("#0F172A")
          textSize = 21f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionPaint = Paint().apply {
          color = Color.parseColor("#1D4ED8")
          textSize = 12f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
          color = Color.parseColor("#334155")
          textSize = 10.2f
        }
        val linePaint = Paint().apply {
          color = Color.parseColor("#CBD5E1")
          strokeWidth = 1.2f
        }

        val portrait = loadPortraitBitmap(context, profile)
        if (portrait != null) {
          val dest = RectF(476f, 34f, 553f, 111f)
          drawTopCroppedPortrait(canvas, portrait, dest)
          val border = Paint().apply {
            color = Color.parseColor("#2563EB")
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
          }
          canvas.drawRect(dest, border)
        }

        var y = 52f
        val left = 42f
        canvas.drawText(profile.displayName(), left, y, titlePaint)
        y += 18f
        canvas.drawText("${profile.displayBranch()} • ${profile.displaySemester()}", left, y, bodyPaint)
        y += 15f
        canvas.drawText("${profile.displayCollege()} • USN: ${profile.displayUsn()}", left, y, bodyPaint)
        y += 15f
        canvas.drawText("Email: ${profile.displayEmail()} | Phone: ${profile.displayPhone()}", left, y, bodyPaint)
        y += 22f
        canvas.drawLine(left, y, 553f, y, linePaint)

        fun drawSection(header: String, lines: List<String>) {
          y += 18f
          canvas.drawText(header.uppercase(), left, y, sectionPaint)
          y += 5f
          canvas.drawLine(left, y, 553f, y, linePaint)
          for (l in lines) {
            y += 14f
            canvas.drawText(l, left, y, bodyPaint)
          }
        }

        drawSection(
          "Career Objective",
          listOf(
            "Dedicated 5th-semester Computer Science and Engineering student seeking opportunities",
            "to apply programming, web technology, SQL, and problem-solving skills.",
          ),
        )
        drawSection(
          "Educational Qualification",
          listOf(
            "• B.E. in ${profile.displayBranch()} — ${profile.displayCollege()} (${profile.displaySemester()}, ${profile.displayCgpa()} CGPA)",
            "• PUC (Class XII) — Ananth PU College, Arsikere (2024) • 92.6%",
            "• SSLC (Class X) — Govt. High School, Ranebennur (2022) • 93.96%",
          ),
        )
        drawSection(
          "Programming Languages & Technical Skills",
          listOf(
            "• Languages: C Programming, Python, SQL, JavaScript",
            "• Web & Tools: HTML, CSS, jQuery, MS Excel",
            "• Soft Skills: Communication, Problem Solving, Teamwork",
          ),
        )
        drawSection(
          "Academic & Personal Projects (8)",
          listOf(
            "• AI Software Bug Explainer and Fix Verification System",
            "• Hybrid Cryptography using AES and RSA",
            "• 3D Student Portfolio & Bio-Data Website (9-page HTML5, CSS3, JS, jQuery)",
            "• Online Registration System",
            "• Smart Library Management System (Python, SQL, Web)",
            "• Solar System & Space Mission Explorer (Canvas, JS)",
            "• Student Expense & Budget Analytics Dashboard (MS Excel, SQL, Python)",
            "• Attendance & CGPA Calculator Suite (C, JS, jQuery)",
          ),
        )
        drawSection(
          "Academic Highlights & Interests",
          listOf(
            "• 93.96% in SSLC (2022) | 92.6% in PUC (2024) | 8.2 CGPA in B.E. CSE",
            "• Hobbies: ${profile.displayHobbies()} | Interest: ${profile.displayInterests()}",
            "• Languages Known: ${profile.displayLanguages()}",
            "• Address: ${profile.displayAddress()}",
          ),
        )

        doc.finishPage(page)
        try {
          FileOutputStream(destination.fileDescriptor).use { out ->
            doc.writeTo(out)
          }
          callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
          callback.onWriteFailed(e.message)
        } finally {
          doc.close()
        }
      }
    }

  val attrs = PrintAttributes.Builder()
    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
    .build()
  printManager.print("Darshan_Rajiv_Hulihalli_Resume", adapter, attrs)
}

fun printA4BioDataPdf(context: Context, profile: PortfolioProfile) {
  val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
  val adapter =
    object : PrintDocumentAdapter() {
      override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?,
      ) {
        if (cancellationSignal?.isCanceled == true) {
          callback.onLayoutCancelled()
          return
        }
        val info =
          PrintDocumentInfo.Builder("Darshan_Rajiv_Hulihalli_BioData.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()
        callback.onLayoutFinished(info, true)
      }

      override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback,
      ) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerBg = Paint().apply { color = Color.parseColor("#0F172A") }
        canvas.drawRect(0f, 0f, 595f, 118f, headerBg)

        val titlePaint = Paint().apply {
          color = Color.parseColor("#F8FAFC")
          textSize = 22f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
          color = Color.parseColor("#93C5FD")
          textSize = 11f
        }
        val sectionPaint = Paint().apply {
          color = Color.parseColor("#1D4ED8")
          textSize = 11.5f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = Paint().apply {
          color = Color.parseColor("#334155")
          textSize = 9.8f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint().apply {
          color = Color.parseColor("#0F172A")
          textSize = 9.8f
        }
        val linePaint = Paint().apply {
          color = Color.parseColor("#CBD5E1")
          strokeWidth = 0.8f
        }
        val zebraPaint = Paint().apply { color = Color.parseColor("#F1F5F9") }

        val left = 40f
        val right = 555f
        canvas.drawText("BIO-DATA", left, 46f, titlePaint)
        canvas.drawText(profile.displayName(), left, 70f, subPaint)
        canvas.drawText("${profile.displayBranch()} • ${profile.displaySemester()}", left, 88f, subPaint)
        canvas.drawText(profile.displayCollege(), left, 104f, subPaint)

        val portrait = loadPortraitBitmap(context, profile)
        if (portrait != null) {
          val dest = RectF(476f, 20f, 555f, 99f)
          drawTopCroppedPortrait(canvas, portrait, dest)
          val border = Paint().apply {
            color = Color.parseColor("#2DD4BF")
            style = Paint.Style.STROKE
            strokeWidth = 2f
          }
          canvas.drawRect(dest, border)
        }

        var y = 140f
        fun drawTable(title: String, rows: List<Pair<String, String>>) {
          canvas.drawText(title.uppercase(), left, y, sectionPaint)
          y += 6f
          canvas.drawLine(left, y, right, y, Paint().apply {
            color = Color.parseColor("#0D9488")
            strokeWidth = 1.4f
          })
          y += 4f
          rows.forEachIndexed { index, (label, value) ->
            val rowTop = y
            val rowBottom = y + 20f
            if (index % 2 == 0) {
              canvas.drawRect(left, rowTop, right, rowBottom, zebraPaint)
            }
            canvas.drawText(label, left + 8f, rowTop + 13.5f, labelPaint)
            canvas.drawText(value.take(58), left + 178f, rowTop + 13.5f, valuePaint)
            canvas.drawLine(left, rowBottom, right, rowBottom, linePaint)
            y = rowBottom
          }
          y += 18f
        }

        val personalPdfRows = buildList {
          add("Full Name" to profile.displayName())
          add("Father's Name" to profile.displayFathersName())
          add("Mother's Name" to profile.displayMothersName())
          add("Date of Birth" to profile.displayDob())
          if (profile.gender.isNotBlank()) add("Gender" to profile.gender)
          add("Blood Group" to profile.displayBloodGroup())
          add("Nationality" to profile.displayNationality())
          add("Marital Status" to profile.displayMaritalStatus())
          add("Languages Known" to profile.displayLanguages())
          if (profile.religionOrCategory.isNotBlank()) add("Religion / Category" to profile.religionOrCategory)
        }
        drawTable("Personal Particulars", personalPdfRows)

        drawTable(
          "Academic & Contact Details",
          listOf(
            "College / Institution" to profile.displayCollege(),
            "Department / Branch" to profile.displayBranch(),
            "Semester & CGPA" to "${profile.displaySemester()} (${profile.displayCgpa()} CGPA)",
            "USN" to profile.displayUsn(),
            "PUC (2024)" to "Ananth PU College, Arsikere • 92.6%",
            "SSLC (2022)" to "Govt. High School, Ranebennur • 93.96%",
            "Email Address" to profile.displayEmail(),
            "Mobile Number" to profile.displayPhone(),
            "Permanent Address" to profile.displayAddress(),
            "Technical Skills" to "C, Python, SQL, HTML, CSS, JavaScript, jQuery, MS Excel",
            "Hobbies & Interest" to "${profile.displayHobbies()} • ${profile.displayInterests()}",
            "Strengths" to "Communication, Problem Solving, Teamwork",
          ),
        )

        canvas.drawText("DECLARATION", left, y, sectionPaint)
        y += 6f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 16f
        canvas.drawText(
          "I hereby declare that the information furnished above is true, complete, and correct",
          left,
          y,
          valuePaint,
        )
        y += 14f
        canvas.drawText("to the best of my knowledge and belief.", left, y, valuePaint)

        y += 38f
        canvas.drawText("Place: Ranebennur, Haveri", left, y, valuePaint)
        canvas.drawText("Signature: ______________________", 355f, y, valuePaint)
        y += 18f
        canvas.drawText("Date: [Add Date]", left, y, valuePaint)
        canvas.drawText("(${profile.displayName()})", 385f, y, labelPaint)

        doc.finishPage(page)
        try {
          FileOutputStream(destination.fileDescriptor).use { out ->
            doc.writeTo(out)
          }
          callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
          callback.onWriteFailed(e.message)
        } finally {
          doc.close()
        }
      }
    }

  val attrs = PrintAttributes.Builder()
    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
    .build()
  printManager.print("Darshan_Rajiv_Hulihalli_BioData", adapter, attrs)
}
