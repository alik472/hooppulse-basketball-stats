package com.solosoft.hooppulse.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.solosoft.hooppulse.data.CourtGeometry
import com.solosoft.hooppulse.data.Game
import com.solosoft.hooppulse.data.ShotZone
import com.solosoft.hooppulse.data.StatsEngine
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GameExporter {

    private fun exportsDir(context: Context): File = File(context.cacheDir, "exports").apply { mkdirs() }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun buildCsvContent(game: Game): String {
        val summary = StatsEngine.summarizeGame(game)
        val sb = StringBuilder()
        sb.appendLine("Game,${escapeCsv(game.teamName)} vs ${escapeCsv(game.opponentName)},Score,${summary.homeScore}-${summary.oppScore}")
        sb.appendLine("Number,Player,Pos,PTS,REB,OREB,DREB,AST,STL,BLK,TO,PF,FGM,FGA,FG%,3PM,3PA,3P%,FTM,FTA,FT%,EFF")
        for (l in summary.playerLines) {
            sb.appendLine(
                "${escapeCsv(l.player.number)},${escapeCsv(l.player.name)},${escapeCsv(l.player.position)}," +
                    "${l.pts},${l.reb},${l.oreb},${l.dreb},${l.ast},${l.stl},${l.blk},${l.tov},${l.pf}," +
                    "${l.fgm},${l.fga},${l.fgPct}%,${l.tpm},${l.tpa},${l.tpPct}%,${l.ftm},${l.fta},${l.ftPct}%,${l.eff}"
            )
        }
        sb.appendLine(
            ",TEAM TOTALS,,${summary.homeScore},${summary.reb},,,${summary.ast},${summary.stl},${summary.blk},${summary.tov},${summary.pf}," +
                "${summary.fgm},${summary.fga},${summary.fgPct}%,${summary.tpm},${summary.tpa},${summary.tpPct}%,${summary.ftm},${summary.fta},${summary.ftPct}%,"
        )
        return sb.toString()
    }

    fun exportCsvAndShare(context: Context, game: Game): File {
        val safeName = slug("${game.teamName}_vs_${game.opponentName}")
        val file = File(exportsDir(context), "hooppulse_${safeName}.csv")
        file.writeText(buildCsvContent(game))
        shareFile(context, file, "text/csv", "Share Box Score CSV")
        return file
    }

    fun exportPdfAndShare(context: Context, game: Game): File {
        val summary = StatsEngine.summarizeGame(game)
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        val bg = Paint().apply { color = Color.WHITE }
        c.drawRect(0f, 0f, 612f, 792f, bg)

        // Header band
        val headerBg = Paint().apply { color = Color.parseColor("#0B0F17") }
        c.drawRect(0f, 0f, 612f, 108f, headerBg)
        val accentBar = Paint().apply { color = Color.parseColor("#FF6B1A") }
        c.drawRect(0f, 104f, 612f, 108f, accentBar)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFB800")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF6B1A")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(game.createdAtMs))
        c.drawText("HOOPPULSE COACH BOX SCORE REPORT", 32f, 34f, subPaint)
        c.drawText("${game.teamName} vs ${game.opponentName}", 32f, 68f, titlePaint)
        subPaint.color = Color.parseColor("#CBD5E1")
        c.drawText("$dateStr  ·  ${if (game.isFinished) "FINAL" else StatsEngine.periodLabel(game.currentPeriod)}", 32f, 90f, subPaint)
        c.drawText("${summary.homeScore} - ${summary.oppScore}", 580f, 74f, scorePaint)

        // Team summary row
        var y = 138f
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111827"); textSize = 11f }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boxBg = Paint().apply { color = Color.parseColor("#F1F5F9") }
        c.drawRoundRect(RectF(32f, y - 16f, 580f, y + 26f), 6f, 6f, boxBg)
        c.drawText(
            "TEAM SPLITS:   FG ${summary.fgm}/${summary.fga} (${summary.fgPct}%)   |   3PT ${summary.tpm}/${summary.tpa} (${summary.tpPct}%)   |   FT ${summary.ftm}/${summary.fta} (${summary.ftPct}%)   |   REB ${summary.reb}   AST ${summary.ast}   STL ${summary.stl}   BLK ${summary.blk}   TO ${summary.tov}",
            42f,
            y + 8f,
            boldPaint,
        )

        // Table Header
        y += 58f
        val cols = listOf(32f to "#", 58f to "PLAYER", 205f to "PTS", 242f to "REB", 280f to "AST", 318f to "STL", 355f to "BLK", 390f to "TO", 424f to "PF", 460f to "FG", 514f to "3PT", 554f to "EFF")
        val thBg = Paint().apply { color = Color.parseColor("#1E293B") }
        c.drawRect(32f, y - 14f, 580f, y + 8f, thBg)
        val thText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        for ((x, label) in cols) c.drawText(label, x + 2f, y + 1f, thText)

        y += 24f
        val rowStripe = Paint().apply { color = Color.parseColor("#F8FAFC") }
        summary.playerLines.forEachIndexed { idx, l ->
            if (y > 720f) return@forEachIndexed
            if (idx % 2 == 1) c.drawRect(32f, y - 13f, 580f, y + 7f, rowStripe)
            c.drawText(l.player.number, 34f, y, boldPaint)
            c.drawText(l.player.name.take(22), 60f, y, textPaint)
            c.drawText("${l.pts}", 207f, y, boldPaint)
            c.drawText("${l.reb}", 244f, y, textPaint)
            c.drawText("${l.ast}", 282f, y, textPaint)
            c.drawText("${l.stl}", 320f, y, textPaint)
            c.drawText("${l.blk}", 357f, y, textPaint)
            c.drawText("${l.tov}", 392f, y, textPaint)
            c.drawText("${l.pf}", 426f, y, textPaint)
            c.drawText("${l.fgm}-${l.fga}", 462f, y, textPaint)
            c.drawText("${l.tpm}-${l.tpa}", 516f, y, textPaint)
            c.drawText("${l.eff}", 556f, y, boldPaint)
            y += 22f
        }

        // Zone breakdown
        y += 18f
        val pZone = summary.zoneStats[ShotZone.PAINT]
        val mZone = summary.zoneStats[ShotZone.MID_RANGE]
        val tZone = summary.zoneStats[ShotZone.THREE_POINT]
        c.drawText(
            "SHOT ZONES:   Paint ${pZone?.made ?: 0}/${pZone?.attempts ?: 0} (${pZone?.pct ?: 0}%)   ·   Mid-Range ${mZone?.made ?: 0}/${mZone?.attempts ?: 0} (${mZone?.pct ?: 0}%)   ·   3-Point ${tZone?.made ?: 0}/${tZone?.attempts ?: 0} (${tZone?.pct ?: 0}%)",
            32f,
            y,
            boldPaint,
        )

        val footer = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B"); textSize = 9.5f }
        c.drawText("Generated offline by HoopPulse: Basketball Stats", 32f, 768f, footer)

        doc.finishPage(page)
        val safeName = slug("${game.teamName}_vs_${game.opponentName}")
        val file = File(exportsDir(context), "hooppulse_${safeName}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, file, "application/pdf", "Share Coach PDF Report")
        return file
    }

    fun exportShareCardPng(context: Context, game: Game): File {
        val summary = StatsEngine.summarizeGame(game)
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Background
        c.drawColor(Color.parseColor("#0B0F17"))
        val topBand = Paint().apply { color = Color.parseColor("#131B2A") }
        c.drawRect(0f, 0f, width.toFloat(), 360f, topBand)
        val orange = Paint().apply { color = Color.parseColor("#FF6B1A") }
        c.drawRect(0f, 0f, width.toFloat(), 14f, orange)

        val goldLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFB800")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        c.drawText(if (game.isFinished) "FINAL BOX SCORE" else "LIVE GAME UPDATE", 64f, 84f, goldLabel)

        val teamTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(game.teamName.uppercase().take(18), 64f, 165f, teamTitle)

        val oppTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText("vs ${game.opponentName.uppercase().take(22)}", 64f, 222f, oppTitle)

        val bigScore = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF6B1A")
            textSize = 112f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        c.drawText("${summary.homeScore} - ${summary.oppScore}", 1016f, 215f, bigScore)

        // Splits bar
        val splitCard = Paint().apply { color = Color.parseColor("#1B263B") }
        c.drawRoundRect(RectF(64f, 266f, 1016f, 336f), 16f, 16f, splitCard)
        val splitText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(
            "FG ${summary.fgPct}%   ·   3PT ${summary.tpPct}%   ·   FT ${summary.ftPct}%   ·   REB ${summary.reb}   ·   AST ${summary.ast}",
            540f,
            312f,
            splitText,
        )

        // MVP Spotlight
        summary.mvp?.let { mvp ->
            val mvpBg = Paint().apply { color = Color.parseColor("#162338") }
            val mvpBorder = Paint().apply {
                color = Color.parseColor("#FFB800")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val rect = RectF(64f, 388f, 1016f, 518f)
            c.drawRoundRect(rect, 20f, 20f, mvpBg)
            c.drawRoundRect(rect, 20f, 20f, mvpBorder)
            c.drawText("GAME MVP  ·  #${mvp.player.number} ${mvp.player.name.uppercase()}", 96f, 440f, goldLabel)
            val mvpStats = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 38f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            c.drawText("${mvp.pts} PTS  ·  ${mvp.reb} REB  ·  ${mvp.ast} AST  ·  ${mvp.fgm}/${mvp.fga} FG", 96f, 492f, mvpStats)
        }

        // Mini Shot Chart (left) + Top Scorers (right)
        val courtRect = RectF(64f, 556f, 504f, 948f)
        val courtBg = Paint().apply { color = Color.parseColor("#2B221B") }
        c.drawRoundRect(courtRect, 18f, 18f, courtBg)
        val courtLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D8BA94")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        c.drawRoundRect(courtRect, 18f, 18f, courtLine)
        val cw = courtRect.width()
        val ch = courtRect.height()
        // Key
        c.drawRect(
            courtRect.left + cw * CourtGeometry.PAINT_LEFT,
            courtRect.top,
            courtRect.left + cw * CourtGeometry.PAINT_RIGHT,
            courtRect.top + ch * CourtGeometry.PAINT_BOTTOM,
            courtLine,
        )
        // Rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FF6B1A")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        c.drawCircle(courtRect.left + cw * CourtGeometry.RIM_X, courtRect.top + ch * CourtGeometry.RIM_Y, 12f, rimPaint)
        // Shots
        val madePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#10B981") }
        val missPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EF4444")
            strokeWidth = 4f
            strokeCap = Paint.Cap.ROUND
        }
        for (ev in game.events) {
            val sx = courtRect.left + (ev.courtX ?: continue) * cw
            val sy = courtRect.top + (ev.courtY ?: continue) * ch
            if (ev.type.isMade) {
                c.drawCircle(sx, sy, 9f, madePaint)
            } else {
                c.drawLine(sx - 8f, sy - 8f, sx + 8f, sy + 8f, missPaint)
                c.drawLine(sx + 8f, sy - 8f, sx - 8f, sy + 8f, missPaint)
            }
        }

        // Top 5 Box Score panel on right
        val boxBg = Paint().apply { color = Color.parseColor("#131B2A") }
        c.drawRoundRect(RectF(532f, 556f, 1016f, 948f), 18f, 18f, boxBg)
        c.drawText("TOP SCORERS", 560f, 608f, goldLabel)
        val rowName = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowStat = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 24f
            textAlign = Paint.Align.RIGHT
        }
        var ry = 665f
        for (l in summary.playerLines.take(5)) {
            c.drawText("#${l.player.number} ${l.player.name.take(12)}", 560f, ry, rowName)
            c.drawText("${l.pts}P  ${l.reb}R  ${l.ast}A", 990f, ry, rowStat)
            ry += 58f
        }

        // Zone Efficiency Summary Strip
        val zRect = RectF(64f, 984f, 1016f, 1148f)
        c.drawRoundRect(zRect, 18f, 18f, boxBg)
        val pZ = summary.zoneStats[ShotZone.PAINT]
        val mZ = summary.zoneStats[ShotZone.MID_RANGE]
        val tZ = summary.zoneStats[ShotZone.THREE_POINT]
        val zHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val zVal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val zoneCols = listOf(
            Triple(222f, "PAINT", "${pZ?.pct ?: 0}% (${pZ?.made ?: 0}/${pZ?.attempts ?: 0})"),
            Triple(540f, "MID-RANGE", "${mZ?.pct ?: 0}% (${mZ?.made ?: 0}/${mZ?.attempts ?: 0})"),
            Triple(858f, "3-POINT", "${tZ?.pct ?: 0}% (${tZ?.made ?: 0}/${tZ?.attempts ?: 0})"),
        )
        for ((x, label, value) in zoneCols) {
            c.drawText(label, x, 1042f, zHeader)
            c.drawText(value, x, 1106f, zVal)
        }

        // Brand footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        c.drawText("TRACKED WITH HOOPPULSE  ·  BASKETBALL STATS", 540f, 1286f, footerPaint)

        val safeName = slug("${game.teamName}_vs_${game.opponentName}")
        val file = File(exportsDir(context), "hooppulse_card_${safeName}.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
        bmp.recycle()
        shareFile(context, file, "image/png", "Share Game Card")
        return file
    }

    private fun escapeCsv(s: String): String = if (s.contains(',') || s.contains('"')) "\"${s.replace("\"", "\"\"")}\"" else s
    private fun slug(s: String): String = s.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_").trim('_').take(40)
}
