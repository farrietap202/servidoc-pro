package com.francisco.servidocpro.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.francisco.servidocpro.BuildConfig
import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.generator.AiDocumentationAssistant
import com.francisco.servidocpro.data.generator.AiSuggestion
import com.francisco.servidocpro.data.generator.DocumentationGenerator
import com.francisco.servidocpro.data.generator.DocumentationResolver
import com.francisco.servidocpro.data.generator.JjTicketParser
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.BoletaData
import com.francisco.servidocpro.data.model.BoletaPartRow
import com.francisco.servidocpro.data.model.CeaEscalation
import com.francisco.servidocpro.data.model.CidCause
import com.francisco.servidocpro.data.model.CidState
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.FaultTemplate
import com.francisco.servidocpro.data.model.JjBoletaData
import com.francisco.servidocpro.data.model.JjResult
import com.francisco.servidocpro.data.model.JjUsagePart
import com.francisco.servidocpro.data.model.JjUsageStatus
import com.francisco.servidocpro.data.model.LaptopComponent
import com.francisco.servidocpro.data.model.PartReturnStatus
import com.francisco.servidocpro.data.model.PdfMode
import com.francisco.servidocpro.data.model.RemoteHandsWork
import com.francisco.servidocpro.data.model.RepairOutcome
import com.francisco.servidocpro.data.model.ServiceType
import com.francisco.servidocpro.data.model.SignatureStroke
import com.francisco.servidocpro.data.model.ThemeMode
import com.francisco.servidocpro.data.model.WaitingPartState
import com.francisco.servidocpro.data.pdf.BoletaPdfGenerator
import com.francisco.servidocpro.data.pdf.GeneratedPdfResult
import com.francisco.servidocpro.data.prefs.AppPreferences
import com.francisco.servidocpro.data.updater.AppUpdater
import com.francisco.servidocpro.data.updater.UpdateCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class AppScreen {
    HOME,
    BOLETA_SIGNATURE,
    SETTINGS
}

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val language: AppLanguage = AppLanguage.ES,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val docInput: DocumentationInput = DocumentationInput(
        language = AppLanguage.ES,
        date = LocalDate.now(),
        technicianName = AppPreferences.DEFAULT_TECHNICIAN,
        serviceType = ServiceType.ONSITE,
        faultTemplate = FaultCatalog.findFaultById("no_power"),
        selectedComponents = FaultCatalog.getDefaultComponentsFor(FaultCatalog.findFaultById("no_power"))
    ),
    val generatedText: String = "",
    val boleta: BoletaData = BoletaData(),
    val githubRepo: String = AppPreferences.DEFAULT_GITHUB_REPO,
    val cloudAiEndpoint: String = "",
    val isAiLoading: Boolean = false,
    val lastAiSuggestion: AiSuggestion? = null,
    val isGeneratingPdf: Boolean = false,
    val lastGeneratedPdf: GeneratedPdfResult? = null,
    val isCheckingUpdate: Boolean = false,
    val updateResult: UpdateCheckResult? = null,
    val updateDownloadProgress: Int? = null,
    val snackbarMessage: String? = null,
    /** Documentación editada manualmente por el técnico (una por formato HP / Lenovo / J&J). */
    val manualDocTexts: Map<EquipmentBrand, String> = emptyMap(),
    val aiNotes: String = "",
    val aiVariant: Int = 0,
    val pdfMode: PdfMode = PdfMode.FILLED
) {
    val brand: EquipmentBrand get() = docInput.brand
    val isManuallyEdited: Boolean get() = manualDocTexts.containsKey(docInput.brand)

    /** Texto que se muestra, copia, comparte y se refleja en la boleta PDF. */
    val displayedText: String get() = manualDocTexts[docInput.brand] ?: generatedText
}

class ServiDocViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private fun buildInitialState(): MainUiState {
        val lang = prefs.language
        val defaultFault = FaultCatalog.findFaultById("no_power")
        val defaultComponents = FaultCatalog.getDefaultComponentsFor(defaultFault)
        val brand = prefs.defaultBrand
        val initialDoc = DocumentationInput(
            language = lang,
            date = LocalDate.now(),
            technicianName = prefs.technicianName,
            serviceType = ServiceType.ONSITE,
            faultTemplate = defaultFault,
            selectedComponents = defaultComponents,
            brand = brand
        )
        val (techStrokes, techW, techH) = prefs.techSignature
        val initialBoleta = BoletaData(
            brand = brand,
            techSignatureStrokes = techStrokes,
            techSignatureCanvasWidth = techW,
            techSignatureCanvasHeight = techH,
            parts = defaultComponents.map {
                BoletaPartRow(
                    partNumber = "",
                    description = it.defaultPartDescription,
                    status = PartReturnStatus.CONSUMIDA
                )
            }
        )
        return MainUiState(
            language = lang,
            themeMode = prefs.themeMode,
            docInput = initialDoc,
            generatedText = DocumentationGenerator.generate(initialDoc, initialBoleta),
            boleta = initialBoleta,
            githubRepo = prefs.githubRepo,
            cloudAiEndpoint = prefs.cloudAiEndpoint
        )
    }

    private fun updateDoc(transform: (DocumentationInput) -> DocumentationInput) {
        _uiState.update { state ->
            val updated = transform(state.docInput)
            val syncedParts = if (updated.selectedComponents != state.docInput.selectedComponents) {
                updated.selectedComponents.map { comp ->
                    val existing = state.boleta.parts.firstOrNull {
                        it.description.equals(comp.defaultPartDescription, ignoreCase = true) ||
                            it.description.equals(comp.name, ignoreCase = true)
                    }
                    existing ?: BoletaPartRow(
                        partNumber = "",
                        description = comp.defaultPartDescription,
                        status = PartReturnStatus.CONSUMIDA
                    )
                }
            } else {
                state.boleta.parts
            }
            val newBoleta = state.boleta.copy(parts = syncedParts)
            state.copy(
                docInput = updated,
                generatedText = DocumentationGenerator.generate(updated, newBoleta),
                boleta = newBoleta
            )
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.ES) AppLanguage.EN else AppLanguage.ES
        prefs.language = next
        _uiState.update { state ->
            val updatedDoc = state.docInput.copy(language = next)
            state.copy(
                language = next,
                docInput = updatedDoc,
                generatedText = DocumentationGenerator.generate(updatedDoc, state.boleta),
                snackbarMessage = if (next == AppLanguage.EN) "Language switched to English" else "Idioma cambiado a Español"
            )
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun setDate(date: LocalDate) {
        updateDoc { it.copy(date = date) }
    }

    fun setServiceType(type: ServiceType) {
        updateDoc { it.copy(serviceType = type) }
    }

    fun selectFault(fault: FaultTemplate) {
        val currentCid = _uiState.value.docInput.cid
        val defaultComps = if (currentCid.enabled) emptyList() else FaultCatalog.getDefaultComponentsFor(fault)
        updateDoc {
            it.copy(
                faultTemplate = fault,
                selectedComponents = defaultComps,
                customReportTitle = null,
                customFaultDetail = null,
                customDiagnosis = null,
                customProcedureSteps = null
            )
        }
    }

    fun toggleCidMode() {
        val isEn = _uiState.value.language == AppLanguage.EN
        val currentlyEnabled = _uiState.value.docInput.cid.enabled
        val newEnabled = !currentlyEnabled
        updateDoc { cur ->
            cur.copy(
                cid = cur.cid.copy(enabled = newEnabled),
                waitingPart = if (newEnabled) WaitingPartState() else cur.waitingPart,
                selectedComponents = if (newEnabled) emptyList() else FaultCatalog.getDefaultComponentsFor(cur.faultTemplate),
                customDiagnosis = null,
                customProcedureSteps = null
            )
        }
        updateBoleta {
            it.copy(outcome = if (newEnabled) RepairOutcome.CANCELADO else RepairOutcome.COMPLETA)
        }
        showMessage(
            when {
                newEnabled && isEn -> "CID Mode enabled: select CID cause & verify reported fault"
                newEnabled -> "Modo CID activado: selecciona la causa y valida la falla reportada"
                isEn -> "CID Mode disabled (Standard repair)"
                else -> "Modo CID desactivado (Reparación estándar)"
            }
        )
    }

    fun setCidCause(cause: CidCause) {
        updateDoc { cur ->
            cur.copy(
                cid = cur.cid.copy(enabled = true, cause = cause),
                customDiagnosis = null,
                customProcedureSteps = null
            )
        }
        updateBoleta { it.copy(outcome = RepairOutcome.CANCELADO) }
    }

    fun updateCustomReportTitle(value: String) {
        updateDoc { it.copy(customReportTitle = value.ifBlank { null }) }
    }

    fun updateCustomFaultDetail(value: String) {
        updateDoc { it.copy(customFaultDetail = value.ifBlank { null }) }
    }

    fun updateCustomDiagnosis(value: String) {
        updateDoc { it.copy(customDiagnosis = value.ifBlank { null }) }
    }

    fun toggleComponent(component: LaptopComponent) {
        updateDoc { current ->
            val exists = current.selectedComponents.any { it.id == component.id }
            val updatedList = if (exists) {
                current.selectedComponents.filterNot { it.id == component.id }
            } else {
                current.selectedComponents + component
            }
            current.copy(
                selectedComponents = updatedList,
                customProcedureSteps = null
            )
        }
    }

    fun updateCea(cea: CeaEscalation) {
        updateDoc { it.copy(cea = cea) }
    }

    fun resetToTodayAndClearCustom() {
        val lang = _uiState.value.language
        val defaultFault = FaultCatalog.findFaultById("no_power")
        val defaultComps = FaultCatalog.getDefaultComponentsFor(defaultFault)
        _uiState.update { state ->
            val brand = state.docInput.brand
            val freshDoc = DocumentationInput(
                language = lang,
                date = LocalDate.now(),
                technicianName = prefs.technicianName,
                serviceType = ServiceType.ONSITE,
                faultTemplate = defaultFault,
                selectedComponents = defaultComps,
                cid = CidState(enabled = false),
                brand = brand
            )
            val freshBoleta = BoletaData(
                brand = brand,
                parts = defaultComps.map {
                    BoletaPartRow("", it.defaultPartDescription, PartReturnStatus.CONSUMIDA)
                },
                techSignatureStrokes = state.boleta.techSignatureStrokes,
                techSignatureCanvasWidth = state.boleta.techSignatureCanvasWidth,
                techSignatureCanvasHeight = state.boleta.techSignatureCanvasHeight
            )
            state.copy(
                docInput = freshDoc,
                generatedText = DocumentationGenerator.generate(freshDoc, freshBoleta),
                boleta = freshBoleta,
                manualDocTexts = emptyMap(),
                aiNotes = "",
                aiVariant = 0,
                lastAiSuggestion = null,
                lastGeneratedPdf = null,
                snackbarMessage = if (lang == AppLanguage.EN) {
                    "Both screens cleared for a new service"
                } else {
                    "Ambas pantallas limpiadas para empezar desde 0"
                }
            )
        }
    }

    fun copyDocumentationToClipboard(): Boolean {
        val lang = _uiState.value.language
        val text = _uiState.value.displayedText
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Documentation", text)
        clipboard.setPrimaryClip(clip)
        showMessage(if (lang == AppLanguage.EN) "Documentation copied to clipboard" else "Documentación copiada al portapapeles")
        return true
    }

    fun copyBlankDocumentationToClipboard(): Boolean {
        val lang = _uiState.value.language
        val text = DocumentationGenerator.blankDocumentationTemplate(lang, _uiState.value.brand)
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Blank Documentation", text)
        clipboard.setPrimaryClip(clip)
        showMessage(
            if (lang == AppLanguage.EN) "Blank template copied to clipboard"
            else "Documentación limpia copiada al portapapeles"
        )
        return true
    }

    fun copyInspectionToClipboard(): Boolean {
        val lang = _uiState.value.language
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Inspection", DocumentationGenerator.quickInspectionText(lang))
        clipboard.setPrimaryClip(clip)
        showMessage(if (lang == AppLanguage.EN) "Inspection copied to clipboard" else "Inspección copiada al portapapeles")
        return true
    }

    fun copyPrinterInspectionToClipboard(): Boolean {
        val lang = _uiState.value.language
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Printer Inspection", DocumentationGenerator.quickPrinterInspectionText(lang))
        clipboard.setPrimaryClip(clip)
        showMessage(
            if (lang == AppLanguage.EN) "Printer inspection copied to clipboard"
            else "Inspección de impresión copiada al portapapeles"
        )
        return true
    }

    fun shareDocumentationText() {
        val lang = _uiState.value.language
        val text = _uiState.value.displayedText
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                if (lang == AppLanguage.EN) "Technical Documentation" else "Documentación Técnica"
            )
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        getApplication<Application>().startActivity(
            Intent.createChooser(
                intent,
                if (lang == AppLanguage.EN) "Share documentation" else "Compartir documentación"
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun updateAiNotes(notes: String) {
        _uiState.update { it.copy(aiNotes = notes) }
    }

    /** La IA vuelve a redactar las mismas notas con otras palabras. */
    fun rewriteWithAiAgain() {
        val state = _uiState.value
        runAiAssistant(state.aiNotes, state.aiVariant + 1)
    }

    fun runAiAssistant(notes: String, variant: Int = 0) {
        val lang = _uiState.value.language
        val brand = _uiState.value.brand
        if (notes.isBlank() && brand != EquipmentBrand.JJ) {
            showMessage(
                if (lang == AppLanguage.EN) "Briefly describe what happened on the device"
                else "Escribe brevemente qué ocurrió en el equipo"
            )
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true, aiNotes = notes, aiVariant = variant) }
            val suggestion = AiDocumentationAssistant.analyzeSmart(
                userNotes = notes,
                lang = lang,
                cloudAiEndpoint = _uiState.value.cloudAiEndpoint,
                brand = brand,
                variant = variant
            )
            if (brand == EquipmentBrand.JJ) {
                updateDoc { current ->
                    current.copy(
                        remoteHands = suggestion.remoteHands ?: RemoteHandsWork(),
                        waitingPart = suggestion.waitingPart ?: WaitingPartState()
                    )
                }
                updateBoleta { b ->
                    val wp = suggestion.waitingPart
                    b.copy(
                        jj = b.jj.copy(
                            result = if (wp != null) JjResult.INCOMPLETE_REPAIR
                            else if (b.jj.result == JjResult.INCOMPLETE_REPAIR) JjResult.REPAIR_PART_NOT_USED
                            else b.jj.result
                        )
                    )
                }
            } else {
                updateDoc { current ->
                    current.copy(
                        faultTemplate = suggestion.matchedFault,
                        selectedComponents = suggestion.matchedComponents,
                        cid = suggestion.cidState,
                        waitingPart = suggestion.waitingPart ?: WaitingPartState(),
                        customReportTitle = suggestion.customReportTitle,
                        customFaultDetail = suggestion.customFaultDetail,
                        customDiagnosis = suggestion.customDiagnosis,
                        customProcedureSteps = suggestion.customProcedureSteps
                    )
                }
                updateBoleta {
                    it.copy(
                        outcome = when {
                            suggestion.cidState.enabled -> RepairOutcome.CANCELADO
                            suggestion.waitingPart != null -> RepairOutcome.INCOMPLETA
                            else -> RepairOutcome.COMPLETA
                        }
                    )
                }
            }
            _uiState.update {
                it.copy(
                    isAiLoading = false,
                    lastAiSuggestion = suggestion,
                    // La nueva redacción de la IA reemplaza la edición manual de este formato
                    manualDocTexts = it.manualDocTexts - brand,
                    snackbarMessage = if (lang == AppLanguage.EN) {
                        "AI wrote the documentation (${brand.displayName})"
                    } else {
                        "La IA redactó la documentación (${brand.displayName})"
                    }
                )
            }
        }
    }

    // ==================== EDICIÓN MANUAL DE LA DOCUMENTACIÓN ====================
    fun saveManualDocumentation(text: String) {
        val lang = _uiState.value.language
        _uiState.update { state ->
            val brand = state.brand
            val newMap = if (text.isBlank() || text == state.generatedText) state.manualDocTexts - brand
            else state.manualDocTexts + (brand to text)
            state.copy(
                manualDocTexts = newMap,
                snackbarMessage = if (lang == AppLanguage.EN) "Documentation updated (also used on the PDF)"
                else "Documentación actualizada (también se usa en la boleta PDF)"
            )
        }
    }

    fun restoreAutomaticDocumentation() {
        val lang = _uiState.value.language
        _uiState.update {
            it.copy(
                manualDocTexts = it.manualDocTexts - it.brand,
                snackbarMessage = if (lang == AppLanguage.EN) "Automatic documentation restored" else "Documentación automática restaurada"
            )
        }
    }

    // ==================== ESPERANDO PARTE ====================
    fun setWaitingPart(wp: WaitingPartState) {
        val lang = _uiState.value.language
        val enabled = wp.enabled
        updateDoc { cur ->
            cur.copy(
                waitingPart = wp,
                cid = if (enabled) cur.cid.copy(enabled = false) else cur.cid
            )
        }
        updateBoleta { b ->
            b.copy(
                outcome = if (enabled) RepairOutcome.INCOMPLETA
                else if (b.outcome == RepairOutcome.INCOMPLETA) RepairOutcome.COMPLETA else b.outcome,
                jj = b.jj.copy(
                    result = if (enabled) JjResult.INCOMPLETE_REPAIR
                    else if (b.jj.result == JjResult.INCOMPLETE_REPAIR) JjResult.REPAIR_PART_NOT_USED else b.jj.result
                )
            )
        }
        showMessage(
            when {
                enabled && lang == AppLanguage.EN -> "Waiting for part: ${wp.requiredPartLabel}"
                enabled -> "Esperando parte: ${wp.requiredPartLabel}"
                lang == AppLanguage.EN -> "Waiting for part removed"
                else -> "Se quitó \"Esperando parte\""
            }
        )
    }

    fun clearWaitingPart() = setWaitingPart(WaitingPartState(enabled = false))

    // ==================== FORMATO / MARCA (HP / LENOVO / J&J) ====================
    fun setBrand(brand: EquipmentBrand) {
        prefs.defaultBrand = brand
        _uiState.update { state ->
            val doc = state.docInput.copy(brand = brand)
            val b = state.boleta.copy(brand = brand)
            state.copy(
                docInput = doc,
                boleta = b,
                generatedText = DocumentationGenerator.generate(doc, b),
                lastAiSuggestion = null,
                lastGeneratedPdf = null
            )
        }
    }

    // ==================== J&J ====================
    fun updateJj(transform: (JjBoletaData) -> JjBoletaData) {
        updateBoleta { it.copy(jj = transform(it.jj)) }
    }

    /** Pega el texto de la orden J&J y completa automáticamente contacto, email, teléfono y dirección. */
    fun applyJjTicket(raw: String) {
        val lang = _uiState.value.language
        updateJj { JjTicketParser.applyTo(it, raw) }
        val t = JjTicketParser.parse(raw)
        if (!t.isEmpty) {
            showMessage(
                if (lang == AppLanguage.EN) "Order read: ${listOf(t.ritm, t.task).filter { it.isNotBlank() }.joinToString(" / ")}"
                else "Orden leída: ${listOf(t.ritm, t.task).filter { it.isNotBlank() }.joinToString(" / ")}"
            )
        }
    }

    fun updateJjUsagePart(index: Int, part: JjUsagePart) {
        updateJj { jj ->
            val list = jj.usageParts.toMutableList()
            while (list.size <= index) list.add(JjUsagePart())
            list[index] = part
            val anyUsed = list.any { !it.isEmpty && it.status == JjUsageStatus.USED_PART }
            jj.copy(
                usageParts = list,
                result = when {
                    jj.result == JjResult.INCOMPLETE_REPAIR -> jj.result
                    anyUsed -> JjResult.REPAIR_PART_USED
                    jj.result == JjResult.REPAIR_PART_USED -> JjResult.REPAIR_PART_NOT_USED
                    else -> jj.result
                }
            )
        }
    }

    // ==================== BOLETA Y FIRMA ====================
    fun updateBoleta(transform: (BoletaData) -> BoletaData) {
        _uiState.update { state ->
            val b = transform(state.boleta)
            state.copy(
                boleta = b,
                generatedText = if (state.docInput.brand == EquipmentBrand.JJ) {
                    DocumentationGenerator.generate(state.docInput, b)
                } else state.generatedText
            )
        }
    }

    fun setPdfMode(mode: PdfMode) {
        _uiState.update { it.copy(pdfMode = mode) }
    }

    fun addTechSignatureStroke(stroke: SignatureStroke, canvasW: Float, canvasH: Float) {
        updateBoleta {
            it.copy(
                techSignatureStrokes = it.techSignatureStrokes + stroke,
                techSignatureCanvasWidth = canvasW,
                techSignatureCanvasHeight = canvasH
            )
        }
        val b = _uiState.value.boleta
        prefs.techSignature = Triple(b.techSignatureStrokes, b.techSignatureCanvasWidth, b.techSignatureCanvasHeight)
    }

    fun clearTechSignature() {
        updateBoleta { it.copy(techSignatureStrokes = emptyList()) }
        prefs.techSignature = Triple(emptyList(), 1f, 1f)
    }

    fun addSignatureStroke(stroke: SignatureStroke, canvasW: Float, canvasH: Float) {
        updateBoleta {
            it.copy(
                signatureStrokes = it.signatureStrokes + stroke,
                signatureCanvasWidth = canvasW,
                signatureCanvasHeight = canvasH
            )
        }
    }

    fun clearSignature() {
        updateBoleta { it.copy(signatureStrokes = emptyList()) }
    }

    /**
     * Genera la boleta PDF en el modo seleccionado (llena / en blanco / solo firma), la guarda en
     * Descargas/ServiDocPro y opcionalmente la comparte. Usa exactamente la documentación mostrada
     * (incluida la edición manual), así el PDF refleja lo mismo que se copia.
     */
    fun generatePdf(mode: PdfMode = _uiState.value.pdfMode, share: Boolean = false) {
        val lang = _uiState.value.language
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                val state = _uiState.value
                val fields = DocumentationResolver.resolve(
                    state.docInput,
                    state.boleta,
                    state.manualDocTexts[state.brand]
                )
                val result = BoletaPdfGenerator.generateBoletaPdf(
                    context = getApplication(),
                    docInput = state.docInput,
                    boleta = state.boleta,
                    fields = fields,
                    mode = mode
                )
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        lastGeneratedPdf = result,
                        snackbarMessage = if (share) null else if (lang == AppLanguage.EN) {
                            "PDF saved to Downloads/ServiDocPro/${result.fileName}"
                        } else {
                            "PDF guardado en Descargas/ServiDocPro/${result.fileName}"
                        }
                    )
                }
                if (share) sharePdfFile(result)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        snackbarMessage = "Error PDF: ${e.localizedMessage ?: "retry"}"
                    )
                }
            }
        }
    }

    fun generateAndSavePdf() = generatePdf(share = false)

    fun generateAndSharePdf() = generatePdf(share = true)

    fun generateAndShareBlankPdf() = generatePdf(mode = PdfMode.BLANK, share = true)

    fun shareLastPdf() {
        val pdf = _uiState.value.lastGeneratedPdf ?: return
        sharePdfFile(pdf)
    }

    private fun sharePdfFile(pdf: GeneratedPdfResult) {
        val lang = _uiState.value.language
        val app = getApplication<Application>()
        val uri = FileProvider.getUriForFile(
            app,
            "${app.packageName}.fileprovider",
            pdf.cacheFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, pdf.fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        app.startActivity(
            Intent.createChooser(
                intent,
                if (lang == AppLanguage.EN) "Share PDF Service Order" else "Compartir Boleta PDF"
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun openLastPdf() {
        val pdf = _uiState.value.lastGeneratedPdf ?: return
        val app = getApplication<Application>()
        val uri = FileProvider.getUriForFile(
            app,
            "${app.packageName}.fileprovider",
            pdf.cacheFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            app.startActivity(intent)
        } catch (_: Exception) {
            shareLastPdf()
        }
    }

    // ==================== AJUSTES Y ACTUALIZACIONES ====================
    fun setThemeMode(mode: ThemeMode) {
        prefs.themeMode = mode
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun toggleLightDark(currentlyDark: Boolean) {
        setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    fun updateTechnicianName(name: String) {
        prefs.technicianName = name
        updateDoc { it.copy(technicianName = prefs.technicianName) }
    }

    fun updateGithubRepo(repo: String) {
        prefs.githubRepo = repo
        _uiState.update { it.copy(githubRepo = prefs.githubRepo) }
    }

    fun updateCloudAiEndpoint(url: String) {
        prefs.cloudAiEndpoint = url
        _uiState.update { it.copy(cloudAiEndpoint = prefs.cloudAiEndpoint) }
    }

    /**
     * Busca una versión nueva del mismo canal (estable o beta). Con [autoInstall] la descarga e
     * instala en el mismo paso: un solo toque en "Buscar y actualizar".
     */
    fun checkForUpdates(autoInstall: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUpdate = true, updateResult = null) }
            val result = AppUpdater.checkForUpdates(
                githubRepo = _uiState.value.githubRepo,
                currentVersion = BuildConfig.VERSION_NAME,
                channel = BuildConfig.UPDATE_CHANNEL
            )
            _uiState.update { it.copy(isCheckingUpdate = false, updateResult = result) }
            val url = (result as? UpdateCheckResult.Available)?.release?.apkDownloadUrl
            if (autoInstall && !url.isNullOrBlank()) {
                downloadAndInstallUpdate(url)
            }
        }
    }

    /**
     * Android pide permiso para instalar apps desde esta app la primera vez. Si falta, abre la
     * pantalla del sistema para activarlo y devuelve false.
     */
    private fun ensureInstallPermission(): Boolean {
        val app = getApplication<Application>()
        if (app.packageManager.canRequestPackageInstalls()) return true
        val lang = _uiState.value.language
        runCatching {
            val intent = android.content.Intent(
                android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                android.net.Uri.parse("package:${app.packageName}")
            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(intent)
        }
        _uiState.update {
            it.copy(
                snackbarMessage = if (lang == AppLanguage.EN) {
                    "Allow \"Install unknown apps\" for ServiDoc Pro, then tap Update again."
                } else {
                    "Activa \"Permitir desde esta fuente\" para ServiDoc Pro y vuelve a tocar Actualizar."
                }
            )
        }
        return false
    }

    fun downloadAndInstallUpdate(apkUrl: String) {
        val lang = _uiState.value.language
        if (_uiState.value.updateDownloadProgress != null) return
        if (!ensureInstallPermission()) return
        viewModelScope.launch {
            _uiState.update { it.copy(updateDownloadProgress = 0) }
            val result = AppUpdater.downloadAndInstallApk(
                context = getApplication(),
                downloadUrl = apkUrl,
                onProgress = { pct ->
                    _uiState.update { it.copy(updateDownloadProgress = pct) }
                }
            )
            _uiState.update {
                it.copy(
                    updateDownloadProgress = null,
                    snackbarMessage = if (result.isSuccess) {
                        if (lang == AppLanguage.EN) "Download complete. Confirm installation on screen."
                        else "Descarga completa. Confirma la instalación en pantalla."
                    } else {
                        "Error: ${result.exceptionOrNull()?.localizedMessage}"
                    }
                )
            }
        }
    }
}
