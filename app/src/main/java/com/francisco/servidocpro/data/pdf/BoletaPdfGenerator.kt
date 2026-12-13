package com.francisco.servidocpro.data.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.francisco.servidocpro.R
import com.francisco.servidocpro.data.generator.DocumentationGenerator
import com.francisco.servidocpro.data.generator.ResolvedDocFields
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.BoletaData
import com.francisco.servidocpro.data.model.BoletaPartRow
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.PartReturnStatus
import com.francisco.servidocpro.data.model.PdfMode
import com.francisco.servidocpro.data.model.SignatureStroke
import com.francisco.servidocpro.data.model.RepairOutcome
import com.francisco.servidocpro.data.model.ServiceType
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter

data class GeneratedPdfResult(
    val fileName: String,
    val cacheFile: File,
    val downloadsUri: Uri?
)

/**
 * Genera el PDF vectorial bilingüe (ES/EN) réplica fiel de la Boleta NETSER
 * con logos oficiales reales (NETSER + HP/Lenovo) y firma táctil del cliente.
 * Para J&J dibuja la boleta Netser – HCL J&J LATAM (ver [JjBoletaPdfRenderer]).
 *
 * Modos: [PdfMode.FILLED] (llena con la documentación), [PdfMode.BLANK] (en blanco) y
 * [PdfMode.SIGNATURE_ONLY] (en blanco, solo con las firmas).
 */
object BoletaPdfGenerator {

    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN_L = 32f
    private const val MARGIN_R = 580f

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val fileDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    fun generateBoletaPdf(
        context: Context,
        docInput: DocumentationInput,
        boleta: BoletaData,
        fields: ResolvedDocFields,
        mode: PdfMode = PdfMode.FILLED
    ): GeneratedPdfResult {
        val pdfDocument = PdfDocument()

        if (boleta.brand == EquipmentBrand.JJ) {
            JjBoletaPdfRenderer.draw(context, pdfDocument, docInput, boleta, fields, mode)
        } else {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            drawBoletaPage(context, page.canvas, docInput, boleta, fields, mode)
            pdfDocument.finishPage(page)
            if (mode == PdfMode.FILLED && boleta.includeFullDocumentationPage) {
                drawDocumentationPages(context, pdfDocument, docInput, boleta, fields.fullText, startPage = 2)
            }
        }

        val isEn = docInput.language == AppLanguage.EN
        val dateStamp = docInput.date.format(fileDateFormatter)
        val caseRef = if (boleta.brand == EquipmentBrand.JJ) {
            boleta.jj.wo.ifBlank { boleta.jj.cso }
        } else {
            boleta.caseId.ifBlank { boleta.workOrder }
        }
        val safeCase = caseRef.ifBlank { "Service" }.replace(Regex("[^a-zA-Z0-9_-]"), "")
        val tag = boleta.brand.fileTag
        val fileName = when (mode) {
            PdfMode.BLANK -> "${if (isEn) "BlankServiceOrder" else "BoletaEnLimpio"}_$tag.pdf"
            PdfMode.SIGNATURE_ONLY -> "${if (isEn) "SignedBlankOrder" else "BoletaSoloFirma"}_${tag}_${safeCase}_$dateStamp.pdf"
            PdfMode.FILLED -> "${if (isEn) "ServiceOrder" else "Boleta"}_${tag}_${safeCase}_$dateStamp.pdf"
        }

        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val cacheFile = File(pdfDir, fileName)
        FileOutputStream(cacheFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        val downloadsUri = saveToDownloads(context, cacheFile, fileName)

        return GeneratedPdfResult(
            fileName = fileName,
            cacheFile = cacheFile,
            downloadsUri = downloadsUri
        )
    }

    /** Hoja(s) adicionales con la documentación técnica completa, idéntica a la que se copia. */
    private fun drawDocumentationPages(
        context: Context,
        pdf: PdfDocument,
        doc: DocumentationInput,
        b: BoletaData,
        text: String,
        startPage: Int
    ) {
        val isEn = doc.language == AppLanguage.EN
        val pBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(18, 35, 72)
            textSize = 8.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val pTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val pBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(218, 220, 224); style = Paint.Style.FILL }
        val pBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val lineH = 12f
        val bottom = PAGE_HEIGHT - 40f

        // Se divide cada línea respetando sangrías de listas
        val wrapped = mutableListOf<Pair<Float, String>>()
        text.lines().forEach { raw ->
            if (raw.isBlank()) {
                wrapped.add(0f to "")
            } else {
                val indent = raw.takeWhile { it == ' ' }.length * 3.2f
                val hanging = if (raw.trimStart().startsWith("•")) 8f else if (Regex("^\\s*(\\d+\\.|-)\\s").containsMatchIn(raw)) 12f else 0f
                wrapLine(raw.trim(), MARGIN_R - MARGIN_L - indent - hanging, pBody).forEachIndexed { i, line ->
                    wrapped.add((indent + if (i == 0) 0f else hanging) to line)
                }
            }
        }

        var pageNumber = startPage
        var index = 0
        while (index < wrapped.size) {
            val page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)
            drawNetserLogo(context, canvas, MARGIN_L, 24f)
            drawBrandLogoRight(context, canvas, b.brand, MARGIN_R, 22f)
            canvas.drawText(
                if (isEn) "TECHNICAL SERVICE DOCUMENTATION" else "DOCUMENTACIÓN TÉCNICA DEL SERVICIO",
                PAGE_WIDTH / 2f, 66f, pTitle
            )
            var y = 82f
            canvas.drawRect(MARGIN_L, y, MARGIN_R, y + 14f, pBar)
            val ref = listOf(
                if (b.caseId.isNotBlank()) "Case ID: ${b.caseId}" else "",
                if (b.workOrder.isNotBlank()) "WO: ${b.workOrder}" else "",
                if (b.serialNumber.isNotBlank()) "Serial: ${b.serialNumber}" else ""
            ).filter { it.isNotBlank() }.joinToString("   |   ")
            canvas.drawText(ref.ifBlank { b.brand.boletaTitle(doc.language) }, MARGIN_L + 4f, y + 10.5f, pBold)
            y += 30f
            while (index < wrapped.size && y < bottom) {
                val (dx, line) = wrapped[index]
                if (line.isNotEmpty()) canvas.drawText(line, MARGIN_L + dx, y, pBody)
                y += if (line.isEmpty()) lineH * 0.6f else lineH
                index++
            }
            pdf.finishPage(page)
            pageNumber++
        }
    }

    internal fun wrapLine(text: String, maxWidth: Float, paint: Paint): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth || current.isEmpty()) {
                current = candidate
            } else {
                lines.add(current)
                current = word
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return lines
    }

    /** Dibuja trazos de firma ajustados (centrados y escalados) dentro de [box]. */
    internal fun drawSignature(
        canvas: Canvas,
        strokes: List<SignatureStroke>,
        srcW: Float,
        srcH: Float,
        box: RectF
    ) {
        if (strokes.isEmpty() || srcW <= 0f || srcH <= 0f) return
        val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 32, 80)
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        // Se recorta al área realmente firmada para aprovechar el espacio
        val xs = strokes.flatMap { s -> s.points.map { it.first } }
        val ys = strokes.flatMap { s -> s.points.map { it.second } }
        val minX = (xs.minOrNull() ?: 0f).coerceAtLeast(0f)
        val maxX = (xs.maxOrNull() ?: srcW).coerceAtMost(srcW)
        val minY = (ys.minOrNull() ?: 0f).coerceAtLeast(0f)
        val maxY = (ys.maxOrNull() ?: srcH).coerceAtMost(srcH)
        val w = (maxX - minX).coerceAtLeast(1f)
        val h = (maxY - minY).coerceAtLeast(1f)
        val scale = minOf(box.width() / w, box.height() / h)
        val offsetX = box.left + (box.width() - w * scale) / 2f
        val offsetY = box.top + (box.height() - h * scale) / 2f
        strokes.forEach { stroke ->
            if (stroke.points.size >= 2) {
                val path = Path()
                val first = stroke.points.first()
                path.moveTo(offsetX + (first.first - minX) * scale, offsetY + (first.second - minY) * scale)
                for (idx in 1 until stroke.points.size) {
                    val pt = stroke.points[idx]
                    path.lineTo(offsetX + (pt.first - minX) * scale, offsetY + (pt.second - minY) * scale)
                }
                canvas.drawPath(path, sigPaint)
            }
        }
    }

    private fun saveToDownloads(context: Context, sourceFile: File, fileName: String): Uri? {
        return try {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ServiDocPro")
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { input -> input.copyTo(out) }
                }
            }
            uri
        } catch (_: Exception) {
            null
        }
    }

    private fun drawBoletaPage(
        context: Context,
        canvas: Canvas,
        doc: DocumentationInput,
        b: BoletaData,
        fields: ResolvedDocFields,
        mode: PdfMode
    ) {
        val blank = mode != PdfMode.FILLED
        val lang = doc.language
        val isEn = lang == AppLanguage.EN
        canvas.drawColor(Color.WHITE)

        val pText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val pBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val pSmall = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 7.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val pHand = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(18, 35, 72)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val pLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 45, 45)
            strokeWidth = 0.7f
            style = Paint.Style.STROKE
        }
        val pHeaderBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(218, 220, 224)
            style = Paint.Style.FILL
        }

        // ==================== ENCABEZADO ====================
        drawNetserLogo(context, canvas, MARGIN_L, 24f)
        drawBrandLogoRight(context, canvas, b.brand, MARGIN_R, 22f)

        val pTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(b.brand.boletaTitle(lang), PAGE_WIDTH / 2f, 66f, pTitle)

        // ==================== DATOS DE ORDEN ====================
        var y = 92f
        val formattedDate = doc.date.format(dateFormatter)
        canvas.drawText(if (isEn) "Date: " else "Fecha: ", MARGIN_L, y, pBold)
        if (!blank) canvas.drawText(formattedDate, MARGIN_L + 33f, y, pHand)

        canvas.drawText(if (isEn) "Assigned Tech: " else "Técnico Asignado: ", 180f, y, pBold)
        if (!blank) canvas.drawText(doc.technicianName.take(30), 263f, y, pHand)

        canvas.drawText(if (isEn) "Visit #: " else "N° de visita: ", 486f, y, pBold)
        if (!blank) canvas.drawText(b.visitNumber.ifBlank { "1" }, 543f, y, pHand)

        y += 17f
        canvas.drawText("Case ID: ", MARGIN_L, y, pBold)
        if (!blank) canvas.drawText(b.caseId, MARGIN_L + 40f, y, pHand)

        canvas.drawText("WO: ", 180f, y, pBold)
        if (!blank) canvas.drawText(b.workOrder, 202f, y, pHand)

        val onsiteMark = if (!blank && !b.isCsr && doc.serviceType == ServiceType.ONSITE) "X" else " "
        val benchMark = if (!blank && !b.isCsr && doc.serviceType == ServiceType.BENCH) "X" else " "
        val csrMark = if (!blank && b.isCsr) "X" else " "
        val svcPrefix = if (isEn) "Service Type:" else "Tipo de Servicio:"
        canvas.drawText(
            "$svcPrefix  ONSITE ( $onsiteMark )  BENCH ( $benchMark )  CSR ( $csrMark )",
            330f,
            y,
            pBold
        )

        y += 17f
        val companyLabel = if (isEn) "Company Name / Contact Person: " else "Nombre de la Empresa / Persona de Contacto: "
        canvas.drawText(companyLabel, MARGIN_L, y, pBold)
        if (!blank) canvas.drawText(b.companyAndContact.take(55), MARGIN_L + 205f, y, pHand)

        // ==================== SECCIÓN 1: INFORMACIÓN DEL EQUIPO | REVISIÓN FÍSICA ====================
        y += 10f
        canvas.drawRect(MARGIN_L, y, MARGIN_R, y + 14f, pHeaderBar)
        val pBarTitle = Paint(pBold).apply { textAlign = Paint.Align.CENTER; textSize = 8.4f }
        canvas.drawText(if (isEn) "EQUIPMENT INFORMATION" else "INFORMACION DEL EQUIPO", MARGIN_L + 145f, y + 10.5f, pBarTitle)
        canvas.drawText(if (isEn) "PHYSICAL INSPECTION" else "REVISIÓN FÍSICA", MARGIN_L + 425f, y + 10.5f, pBarTitle)

        y += 26f
        val leftStartY = y
        val faultReportText = fields.reportTitle

        canvas.drawText("Serial: ", MARGIN_L, y, pBold)
        if (!blank) canvas.drawText(b.serialNumber.take(24), MARGIN_L + 33f, y, pHand)

        canvas.drawText(if (isEn) "Reported Fault: " else "Falla Reportada: ", 160f, y, pBold)
        if (!blank) drawWrappedText(canvas, faultReportText, 234f, y, 128f, 11f, pHand, maxLines = 3)

        y += 17f
        canvas.drawText(if (isEn) "Product: " else "Producto: ", MARGIN_L, y, pBold)
        if (!blank) canvas.drawText(b.productNumber.take(22), MARGIN_L + 46f, y, pHand)

        y += 15f
        canvas.drawText(if (isEn) "Model: " else "Modelo: ", MARGIN_L, y, pBold)
        if (!blank) drawWrappedText(canvas, b.modelName, MARGIN_L + 38f, y, 185f, 11f, pHand, maxLines = 3)

        // Columna derecha: Revisión Física
        val revX = 374f
        var ry = leftStartY - 2f
        val phys = b.physicalReview
        val physItems = listOf(
            Triple(if (isEn) "Scratches" else "Rayas", !blank && phys.rayas, if (blank) "" else phys.rayasNote),
            Triple(if (isEn) "Dents / Hits" else "Golpes", !blank && phys.golpes, if (blank) "" else phys.golpesNote),
            Triple(if (isEn) "Dirt" else "Suciedad", !blank && phys.suciedad, if (blank) "" else phys.suciedadNote),
            Triple(if (isEn) "Loose / Broken" else "Flojo / Roto", !blank && phys.flojoRoto, if (blank) "" else phys.flojoRotoNote),
            Triple(if (isEn) "Wear" else "Desgaste", !blank && phys.desgaste, if (blank) "" else phys.desgasteNote),
            Triple(if (isEn) "Other" else "Otros", !blank && phys.otros, if (blank) "" else phys.otrosNote)
        )
        physItems.forEach { (label, checked, note) ->
            drawCheckbox(canvas, revX, ry - 7.5f, 8.5f, checked, pLine)
            canvas.drawText(label, revX + 13f, ry, pText)
            canvas.drawLine(revX + 76f, ry + 1.5f, MARGIN_R - 4f, ry + 1.5f, pLine)
            if (note.isNotBlank()) {
                canvas.drawText(note.take(26), revX + 78f, ry - 1f, pHand)
            }
            ry += 13.5f
        }

        // Cargador Original Disponible
        y = maxOf(leftStartY + 78f, ry + 4f)
        val chSi = if (!blank && b.originalChargerAvailable == true) "X" else " "
        val chNo = if (!blank && b.originalChargerAvailable == false) "X" else " "
        val chargerLabel = if (isEn) {
            "Original Charger Available  YES ( $chSi )  NO ( $chNo )   Serial / CT: "
        } else {
            "Cargador Original Disponible  SI ( $chSi )  NO ( $chNo )   Serial / CT: "
        }
        canvas.drawText(chargerLabel, MARGIN_L, y, pBold)
        if (!blank && b.originalChargerAvailable == true && b.chargerSerial.isNotBlank()) {
            canvas.drawText(b.chargerSerial.take(36), MARGIN_L + 266f, y - 1f, pHand)
        }
        canvas.drawLine(MARGIN_L + 262f, y + 2f, MARGIN_R - 4f, y + 2f, pLine)

        // ==================== SECCIÓN 2: VALIDACIÓN DE FALLA ====================
        y += 10f
        canvas.drawRect(MARGIN_L, y, MARGIN_R, y + 14f, pHeaderBar)
        canvas.drawText(if (isEn) "FAULT VALIDATION" else "VALIDACION DE FALLA", PAGE_WIDTH / 2f, y + 10.5f, pBarTitle)

        y += 25f
        drawLaptopIcon(canvas, MARGIN_L + 6f, y - 10f, pLine)
        canvas.drawText("Ver. BIOS:", MARGIN_L + 36f, y, pSmall)
        canvas.drawLine(MARGIN_L + 78f, y + 1.5f, MARGIN_L + 150f, y + 1.5f, pLine)
        if (!blank) canvas.drawText(b.biosVersion.take(14), MARGIN_L + 82f, y - 1f, pHand)

        canvas.drawText(if (isEn) "OS Ver.:" else "Ver. S.O:", MARGIN_L + 158f, y, pSmall)
        canvas.drawLine(MARGIN_L + 196f, y + 1.5f, MARGIN_L + 275f, y + 1.5f, pLine)
        if (!blank) canvas.drawText(b.osVersion.take(16), MARGIN_L + 200f, y - 1f, pHand)

        drawPrinterIcon(canvas, 320f, y - 10f, pLine)
        canvas.drawText("Ver. FW:", 350f, y, pSmall)
        canvas.drawLine(386f, y + 1.5f, 452f, y + 1.5f, pLine)
        if (!blank) canvas.drawText(b.fwVersion.take(12), 390f, y - 1f, pHand)

        canvas.drawText("Ver. Manual:", 458f, y, pSmall)
        canvas.drawLine(510f, y + 1.5f, MARGIN_R - 4f, y + 1.5f, pLine)
        if (!blank) canvas.drawText(b.manualVersion.take(12), 514f, y - 1f, pHand)

        y += 19f
        val testsText = b.testsPerformed.ifBlank { fields.diagnosis }
        canvas.drawText(if (isEn) "Tests Performed:" else "Pruebas Realizadas:", MARGIN_L, y, pBold)
        canvas.drawLine(MARGIN_L + 88f, y + 2f, 386f, y + 2f, pLine)
        canvas.drawLine(MARGIN_L, y + 18f, 386f, y + 18f, pLine)
        canvas.drawLine(MARGIN_L, y + 34f, 386f, y + 34f, pLine)
        if (!blank) {
            drawWrappedTextFirstLineOffset(
                canvas = canvas,
                text = testsText,
                firstLineX = MARGIN_L + 92f,
                nextLinesX = MARGIN_L + 2f,
                startY = y - 1f,
                maxRightX = 384f,
                lineHeight = 16f,
                paint = pHand,
                maxLines = 3
            )
        }

        val valCbX = 402f
        drawCheckbox(canvas, valCbX, y - 8f, 8.5f, !blank && b.faultConfirmed, pLine)
        canvas.drawText(if (isEn) "Reported Fault Confirmed" else "Falla Reportada Confirmada", valCbX + 14f, y, pText)

        drawCheckbox(canvas, valCbX, y + 9f, 8.5f, !blank && b.faultNotReplicated, pLine)
        canvas.drawText(if (isEn) "Reported Fault Not Replicated" else "Falla Reportada No replicada", valCbX + 14f, y + 17f, pText)

        drawCheckbox(canvas, valCbX, y + 26f, 8.5f, !blank && b.additionalFaultFound, pLine)
        canvas.drawText(if (isEn) "Additional Fault Found" else "Falla Adicional Encontrada", valCbX + 14f, y + 34f, pText)

        y += 50f
        canvas.drawText(if (isEn) "UEFI Results:" else "Resultados UEFI:", MARGIN_L, y, pBold)
        canvas.drawLine(MARGIN_L + 75f, y + 2f, MARGIN_R - 4f, y + 2f, pLine)
        val defaultUefi = if (doc.cid.enabled) "N/A (CID)" else if (isEn) "Passed" else "Superado"
        if (!blank) canvas.drawText(b.uefiResults.ifBlank { defaultUefi }, MARGIN_L + 80f, y - 1f, pHand)

        // ==================== SECCIÓN 3: PARTES RECOMENDADAS ====================
        y += 10f
        canvas.drawRect(MARGIN_L, y, MARGIN_R, y + 14f, pHeaderBar)
        canvas.drawText(if (isEn) "RECOMMENDED PARTS" else "PARTES RECOMENDADAS", PAGE_WIDTH / 2f, y + 10.5f, pBarTitle)

        y += 16f
        val col1 = MARGIN_L
        val col2 = MARGIN_L + 108f
        val col3 = MARGIN_L + 258f
        val colEnd = MARGIN_R
        val headerH = 15f

        val pBlackFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 20, 20)
            style = Paint.Style.FILL
        }
        val pWhiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawRect(col1, y, colEnd, y + headerH, pBlackFill)
        canvas.drawText(if (isEn) "Part Number" else "N° de Parte", (col1 + col2) / 2f, y + 10.5f, pWhiteBold)
        canvas.drawText(if (isEn) "Description" else "Descripción", (col2 + col3) / 2f, y + 10.5f, pWhiteBold)
        canvas.drawText(if (isEn) "Return Part Status" else "Estado de Parte a Retornar", (col3 + colEnd) / 2f, y + 10.5f, pWhiteBold)

        y += headerH
        val effectiveParts: List<BoletaPartRow> = when {
            blank -> emptyList()
            doc.cid.enabled -> emptyList()
            doc.waitingPart.enabled && !doc.waitingPart.somethingChanged && b.parts.all { it.partNumber.isBlank() } -> emptyList()
            b.parts.isNotEmpty() -> b.parts
            else -> doc.selectedComponents.map {
                BoletaPartRow(
                    partNumber = "",
                    description = it.defaultPartDescription,
                    status = PartReturnStatus.CONSUMIDA
                )
            }
        }
        val rowCount = maxOf(4, effectiveParts.size.coerceAtMost(5))
        val rowH = 15.5f

        for (i in 0 until rowCount) {
            val rowTop = y + i * rowH
            val rowBottom = rowTop + rowH
            canvas.drawRect(col1, rowTop, colEnd, rowBottom, pLine)
            canvas.drawLine(col2, rowTop, col2, rowBottom, pLine)
            canvas.drawLine(col3, rowTop, col3, rowBottom, pLine)

            val part = effectiveParts.getOrNull(i)
            val textY = rowTop + 11f
            if (part != null) {
                canvas.drawText(part.partNumber.take(18), col1 + 4f, textY, pHand)
                canvas.drawText(part.description.take(28), col2 + 4f, textY, pHand)
            }

            val statusStartX = col3 + 8f
            val statuses = listOf(
                Pair(PartReturnStatus.NUEVA, 0f),
                Pair(PartReturnStatus.DOA, 65f),
                Pair(PartReturnStatus.AXB, 124f),
                Pair(PartReturnStatus.CONSUMIDA, 188f)
            )
            statuses.forEach { (st, dx) ->
                val checked = part != null && part.status == st
                drawCheckbox(canvas, statusStartX + dx, rowTop + 3.5f, 8f, checked, pLine)
                canvas.drawText(st.label(lang), statusStartX + dx + 11.5f, textY, pSmall)
            }
        }

        y += rowCount * rowH + 6f

        // ==================== SECCIÓN 4: PROCEDIMIENTOS Y/O ACCIONES REALIZADAS ====================
        canvas.drawRect(MARGIN_L, y, MARGIN_R, y + 14f, pHeaderBar)
        canvas.drawText(
            if (isEn) "PROCEDURES AND/OR ACTIONS PERFORMED" else "PROCEDIMIENTOS Y/O ACCIONES REALIZADAS",
            PAGE_WIDTH / 2f,
            y + 10.5f,
            pBarTitle
        )

        y += 25f
        canvas.drawText(if (isEn) "Updates / Installations:" else "Actualizaciones / Instalaciones:", MARGIN_L, y, pBold)
        canvas.drawText("Drivers", 198f, y, pText)
        canvas.drawLine(229f, y + 1.5f, 274f, y + 1.5f, pLine)
        if (!blank) canvas.drawText(b.driversUpdated.take(8), 234f, y - 1f, pHand)

        canvas.drawText("BIOS", 282f, y, pText)
        canvas.drawLine(306f, y + 1.5f, 348f, y + 1.5f, pLine)
        if (!blank) canvas.drawText(b.biosUpdated.take(8), 311f, y - 1f, pHand)

        canvas.drawText(if (isEn) "OS" else "S.O", 356f, y, pText)
        canvas.drawLine(375f, y + 1.5f, 418f, y + 1.5f, pLine)
        if (!blank) canvas.drawText(b.osUpdated.take(8), 380f, y - 1f, pHand)

        val tatSi = if (!blank && b.tattooed == true) "X" else " "
        val tatNo = if (!blank && b.tattooed == false) "X" else " "
        val tatLabel = if (isEn) "Tattooed: Yes ( $tatSi ) No ( $tatNo )" else "Tatuado: Si ( $tatSi ) No ( $tatNo )"
        canvas.drawText(tatLabel, 432f, y, pText)

        y += 18f
        canvas.drawText(if (isEn) "Reports / Logs:" else "Informes / Comprobantes:", MARGIN_L, y, pBold)
        val mImg = if (!blank && b.reportImageDiags) "X" else " "
        val mPlot = if (!blank && b.reportServicePlot) "X" else " "
        val mLog = if (!blank && b.reportLogServicios) "X" else " "
        val mOtros = if (!blank && b.reportOtros) "X" else " "
        val logText = if (isEn) {
            "Image Diags ( $mImg )   Service Plot ( $mPlot )   Service Log ( $mLog )   Other ( $mOtros )"
        } else {
            "Image Diags ( $mImg )   Service Plot ( $mPlot )   Log de Servicios ( $mLog )   Otros ( $mOtros )"
        }
        canvas.drawText(logText, 198f, y, pText)

        // ==================== SECCIÓN 5: RESULTADOS ====================
        y += 9f
        canvas.drawRect(MARGIN_L, y, MARGIN_R, y + 14f, pHeaderBar)
        canvas.drawText(if (isEn) "RESULTS" else "RESULTADOS", PAGE_WIDTH / 2f, y + 10.5f, pBarTitle)

        y += 24f
        drawCheckbox(canvas, MARGIN_L, y - 8f, 8.5f, !blank && b.outcome == RepairOutcome.INCOMPLETA, pLine)
        canvas.drawText(if (isEn) "Incomplete Repair:" else "Reparación Incompleta:", MARGIN_L + 13f, y, pBold)
        val addMark = if (!blank && doc.waitingPart.enabled) "X" else " "
        canvas.drawText(
            if (isEn) "DOA ( )   AxB ( )   Additional Part ( $addMark )   SMC.bin ( )   Wrong Part ( )   Escalation ( )"
            else "DOA ( )   AxB ( )   Parte Adicional ( $addMark )   SMC.bin ( )   Parte Errada ( )   Elevación ( )",
            154f,
            y,
            pSmall
        )

        y += 17f
        drawCheckbox(canvas, MARGIN_L, y - 8f, 8.5f, !blank && b.outcome == RepairOutcome.CANCELADO, pLine)
        canvas.drawText(if (isEn) "Service Cancelled" else "Servicio Cancelado", MARGIN_L + 13f, y, pBold)

        canvas.drawText(if (isEn) "Observations:" else "Observaciones:", 154f, y, pBold)
        canvas.drawLine(224f, y + 2f, MARGIN_R - 4f, y + 2f, pLine)
        canvas.drawLine(154f, y + 18f, MARGIN_R - 4f, y + 18f, pLine)

        val obsText = b.observations.ifBlank {
            val auto = DocumentationGenerator.generateBoletaObservations(doc)
            // Si el técnico editó la documentación manualmente, se resume su procedimiento editado
            if (fields.fullText != DocumentationGenerator.generate(doc, b) && fields.steps.isNotEmpty() && !doc.cid.enabled && !doc.waitingPart.enabled) {
                fields.steps.take(3).joinToString("; ") { it.trimEnd('.') } + "."
            } else auto
        }
        if (!blank) {
            drawWrappedTextFirstLineOffset(
                canvas = canvas,
                text = obsText,
                firstLineX = 228f,
                nextLinesX = 156f,
                startY = y - 1f,
                maxRightX = MARGIN_R - 6f,
                lineHeight = 16f,
                paint = pHand,
                maxLines = 2
            )
        }

        y += 18f
        drawCheckbox(canvas, MARGIN_L, y - 8f, 8.5f, !blank && b.outcome == RepairOutcome.COMPLETA, pLine)
        canvas.drawText(if (isEn) "Repair Completed" else "Reparación Completa", MARGIN_L + 13f, y, pBold)

        y += 24f
        canvas.drawText(if (isEn) "Start Time:" else "Hora de Inicio:", MARGIN_L, y, pBold)
        canvas.drawLine(MARGIN_L + 66f, y + 2f, 194f, y + 2f, pLine)
        if (!blank) canvas.drawText(b.startTime, MARGIN_L + 72f, y - 1f, pHand)

        canvas.drawText(if (isEn) "End Time:" else "Hora de Finalización:", 212f, y, pBold)
        canvas.drawLine(308f, y + 2f, 412f, y + 2f, pLine)
        if (!blank) canvas.drawText(b.endTime, 314f, y - 1f, pHand)

        canvas.drawText(if (isEn) "Documented in Gitlab" else "Documentado en Gitlab", 436f, y, pBold)
        drawCheckbox(canvas, MARGIN_R - 14f, y - 8f, 8.5f, !blank && b.documentedInGitlab, pLine)

        // ==================== SECCIÓN 6: CLIENTE + FIRMA + CARITAS ====================
        y += 12f
        canvas.drawRect(MARGIN_L, y, MARGIN_R, y + 14f, pHeaderBar)
        canvas.drawText(if (isEn) "CLIENT" else "CLIENTE", PAGE_WIDTH / 2f, y + 10.5f, pBarTitle)

        y += 28f
        canvas.drawText(if (isEn) "Full Name:" else "Nombre y Apellido:", MARGIN_L, y, pBold)
        canvas.drawLine(MARGIN_L + 86f, y + 2f, 294f, y + 2f, pLine)
        if (!blank) canvas.drawText(b.clientFullName.take(32), MARGIN_L + 90f, y - 1f, pHand)

        val sigBox = RectF(MARGIN_L + 20f, y + 10f, 290f, y + 66f)
        if (mode != PdfMode.BLANK) {
            drawSignature(canvas, b.signatureStrokes, b.signatureCanvasWidth, b.signatureCanvasHeight, sigBox)
        }
        canvas.drawLine(MARGIN_L + 20f, y + 68f, 290f, y + 68f, pLine)
        val pSigLabel = Paint(pSmall).apply { textAlign = Paint.Align.CENTER; color = Color.DKGRAY }
        canvas.drawText(
            if (isEn) "Client Signature" else "Firma del Cliente",
            (MARGIN_L + 20f + 290f) / 2f,
            y + 78f,
            pSigLabel
        )

        val pollX = 326f
        if (isEn) {
            canvas.drawText("Help us improve our service by rating your", pollX, y - 4f, pSmall)
            canvas.drawText("experience with the attention received:", pollX, y + 6f, pSmall)
        } else {
            canvas.drawText("Ayúdenos a mejorar nuestro servicio calificando su", pollX, y - 4f, pSmall)
            canvas.drawText("experiencia con la atención recibida:", pollX, y + 6f, pSmall)
        }

        drawSatisfactionFaces(canvas, pollX + 8f, y + 28f, if (blank) -1 else b.satisfactionRating)
    }

    internal fun drawNetserLogo(
        context: Context,
        canvas: Canvas,
        leftX: Float,
        topY: Float,
        maxW: Float = 138f,
        maxH: Float = 36f
    ) {
        val raw = BitmapFactory.decodeResource(context.resources, R.drawable.logo_netser) ?: return
        val trimmed = trimWhitespace(raw)
        val scale = minOf(maxW / trimmed.width.toFloat(), maxH / trimmed.height.toFloat())
        val drawW = trimmed.width * scale
        val drawH = trimmed.height * scale
        val offsetY = topY + (maxH - drawH) / 2f
        val dest = RectF(leftX, offsetY, leftX + drawW, offsetY + drawH)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(trimmed, null, dest, paint)
        if (trimmed !== raw) trimmed.recycle()
        raw.recycle()
    }

    private fun drawBrandLogoRight(
        context: Context,
        canvas: Canvas,
        brand: EquipmentBrand,
        rightEdgeX: Float,
        topY: Float
    ) {
        val resId = when (brand) {
            EquipmentBrand.HP -> R.drawable.logo_hp
            EquipmentBrand.LENOVO -> R.drawable.logo_lenovo
            EquipmentBrand.JJ -> return
        }
        val raw = BitmapFactory.decodeResource(context.resources, resId) ?: return
        val trimmed = trimWhitespace(raw)
        val (maxW, maxH) = when (brand) {
            EquipmentBrand.LENOVO -> 96f to 28f
            else -> 42f to 42f
        }
        val scale = minOf(maxW / trimmed.width.toFloat(), maxH / trimmed.height.toFloat())
        val drawW = trimmed.width * scale
        val drawH = trimmed.height * scale
        val boxTop = if (brand == EquipmentBrand.LENOVO) topY + 6f else topY
        val dest = RectF(rightEdgeX - drawW, boxTop, rightEdgeX, boxTop + drawH)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(trimmed, null, dest, paint)
        if (trimmed !== raw) trimmed.recycle()
        raw.recycle()
    }

    private fun trimWhitespace(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1

        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                val c = pixels[rowOffset + x]
                val a = Color.alpha(c)
                if (a > 20) {
                    val r = Color.red(c)
                    val g = Color.green(c)
                    val b = Color.blue(c)
                    val isNearWhite = r > 245 && g > 245 && b > 245
                    if (!isNearWhite) {
                        if (x < minX) minX = x
                        if (x > maxX) maxX = x
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                    }
                }
            }
        }

        if (maxX < minX || maxY < minY) return src
        val pad = 2
        val left = (minX - pad).coerceAtLeast(0)
        val top = (minY - pad).coerceAtLeast(0)
        val cropW = (maxX - minX + 1 + pad * 2).coerceAtMost(w - left)
        val cropH = (maxY - minY + 1 + pad * 2).coerceAtMost(h - top)
        return Bitmap.createBitmap(src, left, top, cropW, cropH)
    }

    internal fun drawCheckbox(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        checked: Boolean,
        strokePaint: Paint
    ) {
        canvas.drawRect(x, y, x + size, y + size, strokePaint)
        if (checked) {
            val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 35, 85)
                strokeWidth = 1.4f
                style = Paint.Style.STROKE
            }
            canvas.drawLine(x + 1.5f, y + 1.5f, x + size - 1.5f, y + size - 1.5f, checkPaint)
            canvas.drawLine(x + size - 1.5f, y + 1.5f, x + 1.5f, y + size - 1.5f, checkPaint)
        }
    }

    private fun drawLaptopIcon(canvas: Canvas, x: Float, y: Float, paint: Paint) {
        canvas.drawRect(x + 2f, y, x + 18f, y + 10f, paint)
        canvas.drawLine(x, y + 11.5f, x + 20f, y + 11.5f, paint)
    }

    private fun drawPrinterIcon(canvas: Canvas, x: Float, y: Float, paint: Paint) {
        canvas.drawRect(x + 4f, y, x + 16f, y + 4f, paint)
        canvas.drawRect(x + 1f, y + 4f, x + 19f, y + 11f, paint)
        canvas.drawRect(x + 4f, y + 8f, x + 16f, y + 13f, paint)
    }

    private fun drawSatisfactionFaces(canvas: Canvas, startX: Float, centerY: Float, selected: Int) {
        val spacing = 24f
        val radius = 7.2f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }
        val selectedRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0, 120, 212)
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
        }
        val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.FILL
        }
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 7.2f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        for (i in 1..10) {
            val cx = startX + (i - 1) * spacing
            if (i == selected) {
                canvas.drawCircle(cx, centerY, radius + 2.8f, selectedRing)
            }
            canvas.drawCircle(cx, centerY, radius, stroke)
            canvas.drawCircle(cx - 2.3f, centerY - 1.8f, 0.9f, eyePaint)
            canvas.drawCircle(cx + 2.3f, centerY - 1.8f, 0.9f, eyePaint)

            val mouth = Path()
            when {
                i <= 4 -> {
                    mouth.moveTo(cx - 3f, centerY + 3.2f)
                    mouth.quadTo(cx, centerY + 0.5f, cx + 3f, centerY + 3.2f)
                }
                i <= 6 -> {
                    mouth.moveTo(cx - 3f, centerY + 2.2f)
                    mouth.lineTo(cx + 3f, centerY + 2.2f)
                }
                else -> {
                    mouth.moveTo(cx - 3.2f, centerY + 1.2f)
                    mouth.quadTo(cx, centerY + 4.4f, cx + 3.2f, centerY + 1.2f)
                }
            }
            canvas.drawPath(mouth, stroke)
            canvas.drawText(i.toString(), cx, centerY + 17.5f, numPaint)
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        paint: Paint,
        maxLines: Int
    ) {
        val words = text.trim().split(Regex("\\s+"))
        var currentLine = ""
        var lineIdx = 0
        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
            } else {
                canvas.drawText(currentLine, x, startY + lineIdx * lineHeight, paint)
                lineIdx++
                if (lineIdx >= maxLines) return
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty() && lineIdx < maxLines) {
            canvas.drawText(currentLine, x, startY + lineIdx * lineHeight, paint)
        }
    }

    private fun drawWrappedTextFirstLineOffset(
        canvas: Canvas,
        text: String,
        firstLineX: Float,
        nextLinesX: Float,
        startY: Float,
        maxRightX: Float,
        lineHeight: Float,
        paint: Paint,
        maxLines: Int
    ) {
        val words = text.trim().split(Regex("\\s+"))
        var currentLine = ""
        var lineIdx = 0
        for (word in words) {
            val lineX = if (lineIdx == 0) firstLineX else nextLinesX
            val maxW = maxRightX - lineX
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxW) {
                currentLine = candidate
            } else {
                canvas.drawText(currentLine, lineX, startY + lineIdx * lineHeight, paint)
                lineIdx++
                if (lineIdx >= maxLines) return
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty() && lineIdx < maxLines) {
            val lineX = if (lineIdx == 0) firstLineX else nextLinesX
            canvas.drawText(currentLine, lineX, startY + lineIdx * lineHeight, paint)
        }
    }
}
