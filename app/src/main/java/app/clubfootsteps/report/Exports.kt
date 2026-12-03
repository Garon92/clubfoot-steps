package app.clubfootsteps.report

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import app.clubfootsteps.R
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.data.Backup
import app.clubfootsteps.domain.BraceState
import app.clubfootsteps.domain.DayStats
import app.clubfootsteps.domain.HOUR_MS
import app.clubfootsteps.domain.Tracker
import app.clubfootsteps.util.Format
import java.io.File
import java.time.LocalDate

object AppLinks {
    const val SOURCE = "https://github.com/Garon92/clubfoot-steps"
    const val PRIVACY = "https://garon92.github.io/clubfoot-steps/privacy.html"

    fun open(context: Context, url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
        }
    }
}

/** Files for sharing: the PDF report for the doctor and the CSV table. */
object Exports {
    private fun exportDir(context: Context) = File(context.cacheDir, "exports").apply { mkdirs() }

    fun share(context: Context, file: File, mime: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND)
            .setType(mime)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun csv(context: Context, tracker: Tracker, now: Long): File {
        val file = File(exportDir(context), "clubfoot-steps-${LocalDate.now()}.csv")
        file.writeText(Backup.toCsv(tracker.history(now).filter { it.isTracked }))
        return file
    }

    /** A4 PDF: summary, then one row per day with a small timeline. */
    fun pdf(context: Context, tracker: Tracker, settings: AppSettings, dayCount: Int, now: Long): File {
        val days = tracker.history(now).take(dayCount).filter { it.isTracked }
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val rowHeight = 22f

        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10.5f }
        val bold = Paint(text).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val muted = Paint(text).apply { color = 0xFF6B615A.toInt() }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val colorOn = 0xFF3D7A5A.toInt()
        val colorOff = 0xFFD08A3E.toInt()
        val colorPaused = 0xFFCFC6BE.toInt()
        val colorTrack = 0xFFECE4DB.toInt()

        val columns = floatArrayOf(margin, margin + 105f, margin + 180f, margin + 245f, margin + 320f, margin + 375f, margin + 420f)
        val barWidth = pageWidth - margin - columns[6]

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin + 10f

        canvas.drawText(context.getString(R.string.report_title), margin, y + 10f, title)
        y += 34f
        if (settings.childName.isNotBlank()) {
            canvas.drawText(context.getString(R.string.report_child, settings.childName), margin, y, text)
            y += 16f
        }
        if (days.isNotEmpty()) {
            val from = Format.shortDate(context, days.last().date) + " " + days.last().date.year
            val to = Format.shortDate(context, days.first().date) + " " + days.first().date.year
            canvas.drawText(context.getString(R.string.report_period, from, to), margin, y, text)
            y += 16f
        }
        canvas.drawText(context.getString(R.string.report_generated, Format.longDate(context, LocalDate.now())), margin, y, muted)
        y += 24f

        val summary = Tracker.summarize(days.filter { it.isComplete })
        if (summary != null) {
            canvas.drawText(context.getString(R.string.report_average, Format.duration(context, summary.averageWornPerDayMs)), margin, y, bold)
            y += 16f
            canvas.drawText(
                context.resources.getQuantityString(R.plurals.report_met, summary.trackedDays, summary.metDays, summary.trackedDays),
                margin,
                y,
                bold,
            )
            y += 24f
        }
        if (days.isEmpty()) {
            canvas.drawText(context.getString(R.string.report_empty), margin, y, text)
        }

        fun header() {
            val labels = listOf(
                R.string.report_col_date, R.string.report_col_worn, R.string.report_col_off,
                R.string.report_col_untracked, R.string.report_col_goal, R.string.report_col_met,
            )
            labels.forEachIndexed { i, id -> canvas.drawText(context.getString(id), columns[i], y, bold) }
            y += 8f
            fill.color = colorTrack
            canvas.drawRect(margin, y, pageWidth - margin, y + 1f, fill)
            y += 14f
        }

        if (days.isNotEmpty()) header()
        for (day in days) {
            if (y + rowHeight > pageHeight - margin - 30f) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = margin + 10f
                header()
            }
            canvas.drawText(Format.dayWithWeekday(context, day.date), columns[0], y, text)
            canvas.drawText(Format.duration(context, day.wornMs), columns[1], y, text)
            canvas.drawText(Format.duration(context, day.offMs), columns[2], y, text)
            canvas.drawText(if (day.pausedMs >= 60_000) Format.duration(context, day.pausedMs) else "–", columns[3], y, text)
            canvas.drawText(Format.duration(context, day.adjustedGoalMs), columns[4], y, text)
            val met = when {
                !day.isComplete -> "…"
                day.goalMet -> context.getString(R.string.report_yes)
                else -> context.getString(R.string.report_no)
            }
            canvas.drawText(met, columns[5], y, if (day.goalMet) bold else text)
            drawBar(canvas, day, RectF(columns[6], y - 9f, columns[6] + barWidth, y + 1f), fill, colorTrack, colorOn, colorOff, colorPaused)
            y += rowHeight
        }

        canvas.drawText(context.getString(R.string.report_footer), margin, pageHeight - margin, muted)
        document.finishPage(page)

        val file = File(exportDir(context), "clubfoot-steps-report-${LocalDate.now()}.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun drawBar(
        canvas: android.graphics.Canvas,
        day: DayStats,
        rect: RectF,
        paint: Paint,
        track: Int,
        on: Int,
        off: Int,
        paused: Int,
    ) {
        val total = (day.end - day.start).toFloat().coerceAtLeast(HOUR_MS.toFloat())
        paint.color = track
        canvas.drawRect(rect, paint)
        for (segment in day.segments) {
            paint.color = when (segment.state) {
                BraceState.ON -> on
                BraceState.OFF -> off
                BraceState.PAUSED -> paused
            }
            val x0 = rect.left + (segment.start - day.start) / total * rect.width()
            val x1 = rect.left + (segment.end - day.start) / total * rect.width()
            canvas.drawRect(x0, rect.top, x1.coerceAtLeast(x0 + 0.5f), rect.bottom, paint)
        }
    }
}
