package com.francisco.servidocpro.data.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.francisco.servidocpro.data.generator.DocumentationGenerator
import com.francisco.servidocpro.data.generator.ResolvedDocFields
import com.francisco.servidocpro.data.model.BoletaData
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.JjResult
import com.francisco.servidocpro.data.model.JjUsageStatus
import com.francisco.servidocpro.data.model.PdfMode
import java.time.format.DateTimeFormatter

/**
 * Réplica de la boleta Netser – HCL J&J LATAM (manos remotas), 2 páginas tamaño carta:
 *  Pág. 1: encabezado (ITW / Premium / Repeat Repair / Service Type / WO / CSO / Req. Type / Visit Number),
 *          1.- Customer Information, 2.- Equipment Receiving Status, Reported issue, ETA,
 *          3.- Diagnostic and repair Info (Diagnostic, Actions, Solution).
 *  Pág. 2: Solution, resultado, Result, Usage part / code (6), Notes, Start / End Service,
 *          Repair Tech y 4. Signatures (cliente, fecha, técnico).
 */
object JjBoletaPdfRenderer {

    private const val W = 612
    private const val H = 792
    private const val LEFT = 16f
    private const val RIGHT = 593f
    private const val FIELD_L = 100f
    private const val FIELD_L_END = 299.5f
    private const val FIELD_R = 393f

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    private val blue = Color.rgb(0, 112, 192)
    private val gray = Color.rgb(214, 214, 214)

    private val pLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 7f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    private val pLabelRight = Paint(pLabel).apply { textAlign = Paint.Align.RIGHT }
    private val pLabelBold = Paint(pLabel).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textSize = 7.4f
    }
    private val pValue = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 6.8f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    private val pValueBold = Paint(pValue).apply {
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textSize = 7.2f
        textAlign = Paint.Align.CENTER
    }
    private val pBarText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 8f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    private val pGrayFill = Paint().apply { color = gray; style = Paint.Style.FILL }
    private val pBlueFill = Paint().apply { color = blue; style = Paint.Style.FILL }
    private val pStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(40, 40, 40)
        style = Paint.Style.STROKE
        strokeWidth = 0.6f
    }
    private val pWhiteFill = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }

    fun draw(
        context: Context,
        pdf: PdfDocument,
        doc: DocumentationInput,
        b: BoletaData,
        fields: ResolvedDocFields,
        mode: PdfMode
    ) {
        val filled = mode == PdfMode.FILLED
        val page1 = pdf.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
        drawPage1(context, page1.canvas, doc, b, fields, filled)
        pdf.finishPage(page1)

        val page2 = pdf.startPage(PdfDocument.PageInfo.Builder(W, H, 2).create())
        drawPage2(context, page2.canvas, doc, b, fields, mode)
        pdf.finishPage(page2)
    }

    // ==================== ENCABEZADO COMÚN ====================

    private fun drawHeader(context: Context, canvas: Canvas, doc: DocumentationInput, b: BoletaData, filled: Boolean) {
        canvas.drawColor(Color.WHITE)
        BoletaPdfGenerator.drawNetserLogo(context, canvas, 29f, 14f, maxW = 130f, maxH = 34f)
        val jj = b.jj

        // Bloque izquierdo: ITW / Premium / Repeat Repair / Service Type
        canvas.drawRect(313f, 18f, 412f, 72f, pGrayFill)
        val labelsX = 310f
        val rows = listOf(26f, 39.5f, 53f, 66.5f)
        canvas.drawText("ITW", labelsX, rows[0], pLabelRight)
        canvas.drawText("Premium", labelsX, rows[1], pLabelRight)
        canvas.drawText("Repeat Repair", labelsX, rows[2], pLabelRight)
        canvas.drawText("Service Type", labelsX, rows[3], pLabelRight)
        checkbox(canvas, 315.5f, rows[0] - 7f, filled && jj.itw)
        checkbox(canvas, 315.5f, rows[1] - 7f, filled && jj.premium)
        checkbox(canvas, 315.5f, rows[2] - 7f, filled && jj.repeatRepair)
        if (filled) canvas.drawText(jj.serviceType, 330f, rows[3], pValue)

        // Bloque derecho: WO / CSO / Req. Type / Visit Number
        canvas.drawRect(471f, 18f, 593f, 72f, pGrayFill)
        val rLabelX = 468f
        canvas.drawText("WO", rLabelX, rows[0], pLabelRight)
        canvas.drawText("CSO", rLabelX, rows[1], pLabelRight)
        canvas.drawText("Req. Type", rLabelX, rows[2], pLabelRight)
        canvas.drawText("Visit Number", rLabelX, rows[3], pLabelRight)
        if (filled) {
            val cx = (471f + 593f) / 2f
            canvas.drawText(jj.wo, cx, rows[0], pValueBold)
            canvas.drawText(jj.cso.ifBlank { jj.wo }, cx, rows[1], pValueBold)
            canvas.drawText(jj.reqType, cx, rows[2], pValueBold)
            canvas.drawText(b.visitNumber, cx, rows[3], pValueBold)
        }
    }

    private fun bar(canvas: Canvas, top: Float, title: String, height: Float = 13.5f) {
        canvas.drawRect(LEFT, top, RIGHT, top + height, pBlueFill)
        if (title.isNotEmpty()) canvas.drawText(title, LEFT + 3f, top + height - 3.6f, pBarText)
    }

    private fun bottomBar(canvas: Canvas) {
        canvas.drawRect(LEFT, 771.5f, RIGHT, 777.3f, pBlueFill)
    }

    private fun field(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float, text: String?, maxLines: Int = 1) {
        canvas.drawRect(left, top, right, bottom, pGrayFill)
        canvas.drawRect(left, top, right, bottom, pStroke)
        if (text.isNullOrBlank()) return
        val lineH = 7.6f
        val lines = BoletaPdfGenerator.wrapLine(text.replace("\n", " "), right - left - 6f, pValue).take(maxLines)
        val blockH = lines.size * lineH
        var y = top + (bottom - top - blockH) / 2f + lineH - 1.8f
        lines.forEach { line ->
            canvas.drawText(line, left + 3f, y, pValue)
            y += lineH
        }
    }

    private fun textBox(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float, text: String?, white: Boolean = true) {
        canvas.drawRect(left, top, right, bottom, if (white) pWhiteFill else pGrayFill)
        canvas.drawRect(left, top, right, bottom, pStroke)
        if (text.isNullOrBlank()) return
        drawFittedText(canvas, text, RectF(left + 3f, top + 2.5f, right - 3f, bottom - 2f))
    }

    /** Dibuja texto multilínea reduciendo el tamaño de letra hasta que quepa en [box]. */
    private fun drawFittedText(canvas: Canvas, text: String, box: RectF, startSize: Float = 6.8f, minSize: Float = 4.6f) {
        var size = startSize
        var lines: List<String>
        val paint = Paint(pValue)
        while (true) {
            paint.textSize = size
            lines = text.lines().flatMap { raw ->
                if (raw.isBlank()) listOf("") else BoletaPdfGenerator.wrapLine(raw.trim(), box.width(), paint)
            }
            val lineH = size * 1.18f
            if (lines.size * lineH <= box.height() || size <= minSize) break
            size -= 0.2f
        }
        val lineH = size * 1.18f
        var y = box.top + size
        for (line in lines) {
            if (y > box.bottom + 1f) break
            canvas.drawText(line, box.left, y, paint)
            y += lineH
        }
    }

    private fun checkbox(canvas: Canvas, x: Float, y: Float, checked: Boolean, size: Float = 8f) {
        canvas.drawRect(x, y, x + size, y + size, pWhiteFill)
        BoletaPdfGenerator.drawCheckbox(canvas, x, y, size, checked, pStroke)
    }

    // ==================== PÁGINA 1 ====================

    private fun drawPage1(
        context: Context,
        canvas: Canvas,
        doc: DocumentationInput,
        b: BoletaData,
        fields: ResolvedDocFields,
        filled: Boolean
    ) {
        drawHeader(context, canvas, doc, b, filled)
        val jj = b.jj
        fun v(value: String) = if (filled) value else null

        // 1.- Customer Information
        bar(canvas, 80.5f, "1.- Customer Information")
        canvas.drawText("Custumer name", 20.6f, 107.5f, pLabel)
        field(canvas, FIELD_L, 98f, FIELD_L_END, 112f, v(jj.customerName))
        canvas.drawText("Contact Person", 20.6f, 121.5f, pLabel)
        field(canvas, FIELD_L, 113f, FIELD_L_END, 127f, v(jj.contactPerson))
        canvas.drawText("Company Name", 20.6f, 141.5f, pLabel)
        field(canvas, FIELD_L, 133f, FIELD_L_END, 147f, v(jj.companyName))

        canvas.drawText("Phone", 322f, 107.5f, pLabel)
        field(canvas, FIELD_R, 98f, RIGHT, 112f, v(jj.phone))
        canvas.drawText("Address", 322f, 123f, pLabel)
        field(canvas, FIELD_R, 113f, RIGHT, 131f, v(jj.address), maxLines = 2)
        canvas.drawText("Email", 322f, 141.5f, pLabel)
        field(canvas, FIELD_R, 133f, RIGHT, 147f, v(jj.email))

        // 2.- Equipment Receiving Status
        bar(canvas, 150.7f, "2.- Equipment Receiving Status")
        canvas.drawText("SKU", 20.6f, 179f, pLabel)
        field(canvas, FIELD_L, 169f, FIELD_L_END, 184f, v(jj.sku))
        canvas.drawText("Description", 20.6f, 195f, pLabel)
        field(canvas, FIELD_L, 185f, FIELD_L_END, 200f, v(jj.description))
        canvas.drawText("Serial Number", 20.6f, 211f, pLabel)
        field(canvas, FIELD_L, 201f, FIELD_L_END, 216f, v(jj.serialNumber))

        canvas.drawText("Reception Date", 322f, 179f, pLabel)
        field(canvas, FIELD_R, 169f, RIGHT, 184f, v(jj.receptionDate))
        canvas.drawText("Reception Via", 322f, 195f, pLabel)
        field(canvas, FIELD_R, 185f, RIGHT, 200f, v(jj.receptionVia))
        canvas.drawText("CT of the Charger", 322f, 211f, pLabel)
        field(canvas, FIELD_R, 201f, RIGHT, 216f, v(jj.chargerCt))

        // Reported issue (texto de la orden tal cual)
        canvas.drawText("Reported issue", 20.6f, 229f, pLabelBold)
        textBox(canvas, FIELD_L, 220f, RIGHT, 619.5f, if (filled) jj.reportedIssue else null)

        canvas.drawText("ETA", 20.6f, 634f, pLabel)
        field(canvas, FIELD_L, 623f, FIELD_L_END, 639.5f, v(jj.eta))

        // 3.- Diagnostic and repair Info
        bar(canvas, 646.5f, "3.- Diagnostic and repair Info")
        val cbY = 663.5f
        canvas.drawText("Reported Info Confirm", 20.6f, 670.5f, pLabel)
        checkbox(canvas, 116f, cbY, filled && jj.reportedInfoConfirm, 9f)
        canvas.drawText("Additional Issue", 182f, 670.5f, pLabel)
        checkbox(canvas, 260f, cbY, filled && jj.additionalIssue, 9f)
        canvas.drawText("No Trouble Found", 335f, 670.5f, pLabel)
        checkbox(canvas, 407.6f, cbY, filled && jj.noTroubleFound, 9f)
        canvas.drawText("CID", 490.7f, 670.5f, pLabel)
        checkbox(canvas, 530.6f, cbY, filled && jj.cid, 9f)

        canvas.drawText("Diagnostic", 20.6f, 686f, pLabelBold)
        textBox(canvas, FIELD_L, 678.8f, RIGHT, 711.6f, if (filled) fields.jjDiagnostic else null)
        canvas.drawText("Actions", 20.6f, 720f, pLabelBold)
        val actions = fields.jjActions.mapIndexed { i, a -> "${i + 1}. $a" }.joinToString("\n")
        textBox(canvas, FIELD_L, 713.5f, RIGHT, 747f, if (filled) actions else null)
        canvas.drawText("Solution", 20.6f, 757f, pLabelBold)

        bottomBar(canvas)
    }

    // ==================== PÁGINA 2 ====================

    private fun drawPage2(
        context: Context,
        canvas: Canvas,
        doc: DocumentationInput,
        b: BoletaData,
        fields: ResolvedDocFields,
        mode: PdfMode
    ) {
        val filled = mode == PdfMode.FILLED
        drawHeader(context, canvas, doc, b, filled)
        val jj = b.jj

        textBox(canvas, FIELD_L, 77f, RIGHT, 111.4f, if (filled) fields.jjSolution else null)

        val result = DocumentationGenerator.effectiveJjResult(doc, jj)
        fun resultRow(label: String, r: JjResult, x: Float, boxX: Float, y: Float) {
            canvas.drawText(label, x, y, pLabel)
            checkbox(canvas, boxX, y - 7f, filled && result == r)
        }
        resultRow("Repair (Part Used)", JjResult.REPAIR_PART_USED, 20.6f, 221f, 123f)
        resultRow("Incomplete Repair", JjResult.INCOMPLETE_REPAIR, 20.6f, 221f, 135f)
        resultRow("Admin Escalation", JjResult.ADMIN_ESCALATION, 20.6f, 221f, 147f)
        resultRow("Repair (Part No Used)", JjResult.REPAIR_PART_NOT_USED, 273.7f, 502f, 123f)
        resultRow("Rejected Warranty", JjResult.REJECTED_WARRANTY, 273.7f, 502f, 135f)
        resultRow("Technical Escalation", JjResult.TECHNICAL_ESCALATION, 273.7f, 502f, 147f)

        canvas.drawText("Result", 20.6f, 161f, pLabel)
        textBox(canvas, FIELD_L, 154f, RIGHT, 188f, if (filled) fields.jjResultText else null)

        // Usage part / code (2 filas x 3 columnas)
        val cols = listOf(100f to 250f, 282.7f to 432.8f, 463f to 592.5f)
        val blocks = listOf(190.6f, 264.7f)
        blocks.forEachIndexed { blockIdx, top ->
            canvas.drawText("Usage part", 20.6f, top + 11f, pLabel)
            canvas.drawText("Usage code", 20.6f, top + 27.5f, pLabel)
            cols.forEachIndexed { colIdx, (l, r) ->
                val part = jj.usageParts.getOrNull(blockIdx * 3 + colIdx)
                field(canvas, l, top, r, top + 16f, if (filled) part?.part else null)
                field(canvas, l, top + 16.5f, r, top + 32.5f, if (filled) part?.code else null)
                val statusTop = top + 33f
                canvas.drawRect(l, statusTop, r, statusTop + 37f, pGrayFill)
                val boxX = l + 79f
                listOf(JjUsageStatus.NO_USE, JjUsageStatus.USED_PART, JjUsageStatus.DOA).forEachIndexed { i, st ->
                    val y = statusTop + 10f + i * 9f
                    canvas.drawText(st.labelEn, l + 3f, y, pLabel)
                    val checked = filled && part != null && !part.isEmpty && part.status == st
                    checkbox(canvas, boxX, y - 7f, checked, 7.5f)
                }
            }
        }

        canvas.drawText("Notes", 20.6f, 345f, pLabelBold)
        textBox(canvas, FIELD_L, 335.5f, RIGHT, 369.7f, if (filled) fields.jjNotes else null)

        canvas.drawText("Start Service", 20.6f, 383f, pLabel)
        field(canvas, FIELD_L, 372f, 250f, 388f, if (filled) jj.startService else null)
        canvas.drawText("End of Service", 284.6f, 383f, pLabel)
        field(canvas, 463f, 373f, 592.5f, 389.6f, if (filled) jj.endService else null)
        canvas.drawText("Repair Tech", 20.6f, 399f, pLabel)
        field(canvas, FIELD_L, 389f, 250f, 405f, if (filled) doc.technicianName else null)

        bar(canvas, 408.3f, "4. Signatures", height = 14f)

        // Firmas
        val lineY = 453.4f
        canvas.drawLine(87.6f, lineY, 207.4f, lineY, pStroke)
        canvas.drawLine(255.7f, lineY, 374.8f, lineY, pStroke)
        canvas.drawLine(412f, lineY, 532f, lineY, pStroke)
        val pCenter = Paint(pLabel).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText("Customer Signature", (87.6f + 207.4f) / 2f, lineY + 6.5f, pCenter)
        canvas.drawText("Date", (255.7f + 374.8f) / 2f, lineY + 7.5f, pCenter)
        canvas.drawText("Technician Signature", (412f + 532f) / 2f, lineY + 7.5f, pCenter)

        if (mode != PdfMode.BLANK) {
            BoletaPdfGenerator.drawSignature(
                canvas, b.signatureStrokes, b.signatureCanvasWidth, b.signatureCanvasHeight,
                RectF(87.6f, 425f, 207.4f, lineY - 1.5f)
            )
            BoletaPdfGenerator.drawSignature(
                canvas, b.techSignatureStrokes, b.techSignatureCanvasWidth, b.techSignatureCanvasHeight,
                RectF(412f, 425f, 532f, lineY - 1.5f)
            )
        }
        if (filled) {
            val pDate = Paint(pValue).apply { textAlign = Paint.Align.CENTER; textSize = 8f }
            canvas.drawText(doc.date.format(dateFormatter), (255.7f + 374.8f) / 2f, lineY - 4f, pDate)
            if (b.clientFullName.isNotBlank()) {
                canvas.drawText(b.clientFullName, (87.6f + 207.4f) / 2f, lineY + 15f, Paint(pCenter).apply { textSize = 6.4f })
            }
        }

        bottomBar(canvas)
    }
}
