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
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.BoletaData
import com.francisco.servidocpro.data.model.BoletaPartRow
import com.francisco.servidocpro.data.model.CeaEscalation
import com.francisco.servidocpro.data.model.CidCause
import com.francisco.servidocpro.data.model.CidState
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.FaultTemplate
import com.francisco.servidocpro.data.model.LaptopComponent
import com.francisco.servidocpro.data.model.PartReturnStatus
import com.francisco.servidocpro.data.model.RepairOutcome
import com.francisco.servidocpro.data.model.ServiceType
import com.francisco.servidocpro.data.model.SignatureStroke
import com.francisco.servidocpro.data.model.ThemeMode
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
    val snackbarMessage: String? = null
)

class ServiDocViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private fun buildInitialState(): MainUiState {
        val lang = prefs.language
        val defaultFault = FaultCatalog.findFaultById("no_power")
        val defaultComponents = FaultCatalog.getDefaultComponentsFor(defaultFault)
        val initialDoc = DocumentationInput(
            language = lang,
            date = LocalDate.now(),
            technicianName = prefs.technicianName,
            serviceType = ServiceType.ONSITE,
            faultTemplate = defaultFault,
            selectedComponents = defaultComponents
        )
        val initialBoleta = BoletaData(
            brand = prefs.defaultBrand,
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
            generatedText = DocumentationGenerator.generate(initialDoc),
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
            state.copy(
                docInput = updated,
                generatedText = DocumentationGenerator.generate(updated),
                boleta = state.boleta.copy(parts = syncedParts)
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
                generatedText = DocumentationGenerator.generate(updatedDoc),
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
            val freshDoc = DocumentationInput(
                language = lang,
                date = LocalDate.now(),
                technicianName = prefs.technicianName,
                serviceType = ServiceType.ONSITE,
                faultTemplate = defaultFault,
                selectedComponents = defaultComps,
                cid = CidState(enabled = false)
            )
            state.copy(
                docInput = freshDoc,
                generatedText = DocumentationGenerator.generate(freshDoc),
                boleta = BoletaData(
                    brand = prefs.defaultBrand,
                    parts = defaultComps.map {
                        BoletaPartRow("", it.defaultPartDescription, PartReturnStatus.CONSUMIDA)
                    }
                ),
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
        val text = _uiState.value.generatedText
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Documentation", text)
        clipboard.setPrimaryClip(clip)
        showMessage(if (lang == AppLanguage.EN) "Documentation copied to clipboard" else "Documentación copiada al portapapeles")
        return true
    }

    fun copyBlankDocumentationToClipboard(): Boolean {
        val lang = _uiState.value.language
        val text = DocumentationGenerator.blankDocumentationTemplate(lang)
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
        val text = _uiState.value.generatedText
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

    fun runAiAssistant(notes: String) {
        val lang = _uiState.value.language
        if (notes.isBlank()) {
            showMessage(
                if (lang == AppLanguage.EN) "Briefly describe what happened on the device"
                else "Escribe brevemente qué ocurrió en el equipo"
            )
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true) }
            val suggestion = AiDocumentationAssistant.analyzeSmart(
                userNotes = notes,
                lang = lang,
                cloudAiEndpoint = _uiState.value.cloudAiEndpoint
            )
            updateDoc { current ->
                current.copy(
                    faultTemplate = suggestion.matchedFault,
                    selectedComponents = suggestion.matchedComponents,
                    cid = suggestion.cidState,
                    customReportTitle = suggestion.customReportTitle,
                    customFaultDetail = suggestion.customFaultDetail,
                    customDiagnosis = suggestion.customDiagnosis,
                    customProcedureSteps = suggestion.customProcedureSteps
                )
            }
            if (suggestion.cidState.enabled) {
                updateBoleta { it.copy(outcome = RepairOutcome.CANCELADO) }
            }
            _uiState.update {
                it.copy(
                    isAiLoading = false,
                    lastAiSuggestion = suggestion,
                    snackbarMessage = if (lang == AppLanguage.EN) {
                        "AI applied: ${suggestion.matchedFault.localizedTitle(lang)}"
                    } else {
                        "IA aplicada: ${suggestion.matchedFault.localizedTitle(lang)}"
                    }
                )
            }
        }
    }

    // ==================== BOLETA Y FIRMA ====================
    fun updateBoleta(transform: (BoletaData) -> BoletaData) {
        _uiState.update { it.copy(boleta = transform(it.boleta)) }
    }

    fun setBrand(brand: EquipmentBrand) {
        prefs.defaultBrand = brand
        updateBoleta { it.copy(brand = brand) }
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

    fun generateAndSavePdf() {
        val lang = _uiState.value.language
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                val state = _uiState.value
                val result = BoletaPdfGenerator.generateBoletaPdf(
                    context = getApplication(),
                    docInput = state.docInput,
                    boleta = state.boleta
                )
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        lastGeneratedPdf = result,
                        snackbarMessage = if (lang == AppLanguage.EN) {
                            "PDF saved to Downloads/ServiDocPro/${result.fileName}"
                        } else {
                            "PDF generado y guardado en Descargas/ServiDocPro/${result.fileName}"
                        }
                    )
                }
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

    fun generateAndSharePdf() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                val state = _uiState.value
                val result = BoletaPdfGenerator.generateBoletaPdf(
                    context = getApplication(),
                    docInput = state.docInput,
                    boleta = state.boleta
                )
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        lastGeneratedPdf = result
                    )
                }
                sharePdfFile(result)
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

    fun generateAndShareBlankPdf() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                val state = _uiState.value
                val result = BoletaPdfGenerator.generateBoletaPdf(
                    context = getApplication(),
                    docInput = state.docInput,
                    boleta = state.boleta,
                    blankTemplate = true
                )
                _uiState.update { it.copy(isGeneratingPdf = false) }
                sharePdfFile(result)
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

    fun checkForUpdates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUpdate = true, updateResult = null) }
            val result = AppUpdater.checkForUpdates(
                githubRepo = _uiState.value.githubRepo,
                currentVersion = BuildConfig.VERSION_NAME
            )
            _uiState.update { it.copy(isCheckingUpdate = false, updateResult = result) }
        }
    }

    fun downloadAndInstallUpdate(apkUrl: String) {
        val lang = _uiState.value.language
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
