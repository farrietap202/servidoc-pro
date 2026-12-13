package com.francisco.servidocpro.data.model

import java.time.LocalDate

enum class AppLanguage(val code: String, val label: String) {
    ES("ES", "Español"),
    EN("EN", "English")
}

enum class ServiceType(
    val displayTextEs: String,
    val displayTextEn: String,
    val shortLabel: String
) {
    ONSITE("Onsite (en el lugar)", "Onsite (on-site)", "Onsite"),
    BENCH("Bench (en taller)", "Bench (in-shop)", "Bench");

    fun displayText(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) displayTextEn else displayTextEs
}

enum class EquipmentBrand(
    val displayName: String,
    val boletaTitleEs: String,
    val boletaTitleEn: String
) {
    HP("HP", "ORDEN DE SERVICIO – HP COMERCIAL", "SERVICE ORDER – HP COMMERCIAL"),
    LENOVO("Lenovo", "ORDEN DE SERVICIO – LENOVO COMERCIAL", "SERVICE ORDER – LENOVO COMMERCIAL"),
    JJ("J&J", "MANOS REMOTAS – HCL J&J LATAM", "REMOTE HANDS – HCL J&J LATAM");

    fun boletaTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) boletaTitleEn else boletaTitleEs

    /** HP y Lenovo son soporte técnico de equipos; J&J es un servicio de manos remotas (FSO). */
    val isRemoteHands: Boolean get() = this == JJ

    /** Solo HP incluye la sección de escalada al Centro de Expertos Autorizado (CEA). */
    val includesCea: Boolean get() = this == HP

    /** Nombre seguro para archivos (sin el símbolo &). */
    val fileTag: String get() = if (this == JJ) "JJ" else displayName
}

/** Modo de descarga de la boleta PDF. */
enum class PdfMode(val labelEs: String, val labelEn: String) {
    FILLED("Llena", "Filled"),
    BLANK("En blanco", "Blank"),
    SIGNATURE_ONLY("Solo firma", "Signature only");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelEs
}

/** ¿Las partes que llevó el técnico serán necesarias en la siguiente visita? */
enum class CarriedPartsNextVisit(val labelEs: String, val labelEn: String) {
    NEEDED("Sí, serán necesarias", "Yes, they will be needed"),
    NOT_NEEDED("No serán necesarias", "No, they will not be needed"),
    NONE_CARRIED("No llevé partes", "No parts carried");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelEs
}

/** Estado "Esperando parte": la reparación queda incompleta a la espera de una parte. */
data class WaitingPartState(
    val enabled: Boolean = false,
    val requiredPart: String = "",
    val requiredPartNumber: String = "",
    val somethingChanged: Boolean = false,
    val changedDetail: String = "",
    val carriedParts: CarriedPartsNextVisit = CarriedPartsNextVisit.NONE_CARRIED,
    val carriedPartsDetail: String = ""
) {
    val requiredPartLabel: String
        get() = buildString {
            append(requiredPart.trim())
            if (requiredPartNumber.isNotBlank()) {
                if (isNotEmpty()) append(" ")
                append("(P/N ${requiredPartNumber.trim()})")
            }
        }
}

/** Contenido de la documentación de manos remotas J&J (estructurado como la boleta J&J). */
data class RemoteHandsWork(
    val diagnostic: String? = null,
    val actions: List<String>? = null,
    val solution: String? = null,
    val result: String? = null,
    val notes: String? = null
)

enum class ThemeMode(val label: String) {
    SYSTEM("Automático (Sistema)"),
    LIGHT("Modo Claro"),
    DARK("Modo Oscuro")
}

enum class FaultCategory(val displayNameEs: String, val displayNameEn: String) {
    POWER("Energía y Encendido", "Power & Boot"),
    MOTHERBOARD_PORTS("Placa Madre y Puertos", "Motherboard & Ports"),
    DISPLAY("Pantalla y Video", "Display & Video"),
    INPUT("Teclado y Touchpad", "Keyboard & Touchpad"),
    STORAGE_MEMORY("Almacenamiento y RAM", "Storage & RAM"),
    THERMAL_CHASSIS("Térmico, Bisagras y Chasis", "Thermal, Hinges & Chassis"),
    CONNECTIVITY_MEDIA("Wi-Fi, Audio y Cámara", "Wi-Fi, Audio & Camera"),
    SOFTWARE_FIRMWARE("BIOS y Sistema Operativo", "BIOS & Operating System");

    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) displayNameEn else displayNameEs
}

enum class CidCause(
    val labelEs: String,
    val labelEn: String,
    val findingEs: String,
    val findingEn: String
) {
    LIQUID_SPILL(
        labelEs = "Derrame de líquido",
        labelEn = "Liquid spill",
        findingEs = "derrame de líquido / corrosión / sulfatación en componentes internos",
        findingEn = "liquid spill / corrosion / oxidation on internal components"
    ),
    IMPACT_PHYSICAL(
        labelEs = "Golpe / Fractura física",
        labelEn = "Impact / Physical damage",
        findingEs = "golpe, caída o fractura física evidente en la estructura o componentes del equipo",
        findingEn = "evident impact, drop, or physical fracture on the device structure or components"
    ),
    BIOLOGICAL_CONTAMINATION(
        labelEs = "Contaminación biológica",
        labelEn = "Biological contamination",
        findingEs = "contaminación biológica (presencia de insectos, plagas o residuos orgánicos) en el interior del equipo",
        findingEn = "biological contamination (presence of insects, pests, or organic residue) inside the device"
    ),
    TAMPERING_UNAUTHORIZED(
        labelEs = "Manipulación indebida",
        labelEn = "Unauthorized tampering",
        findingEs = "manipulación indebida o intervención técnica no autorizada en componentes internos",
        findingEn = "improper handling or unauthorized internal tampering with components"
    ),
    ELECTRICAL_OVERLOAD(
        labelEs = "Sobrecarga / Quemadura",
        labelEn = "Electrical surge / Burn",
        findingEs = "daño por sobrecarga eléctrica externa o quemadura evidente en circuitos",
        findingEn = "external electrical surge or visible burn damage on internal circuits"
    );

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelEs
    fun finding(lang: AppLanguage): String = if (lang == AppLanguage.EN) findingEn else findingEs
}

data class CidState(
    val enabled: Boolean = false,
    val cause: CidCause = CidCause.LIQUID_SPILL
)

enum class GrammaticalGender {
    FEMININE_SINGULAR,
    MASCULINE_SINGULAR,
    FEMININE_PLURAL,
    MASCULINE_PLURAL
}

data class LaptopComponent(
    val id: String,
    val name: String,
    val nameEn: String,
    val shortName: String,
    val shortNameEn: String,
    val gender: GrammaticalGender,
    val defaultPartDescription: String = name,
    val keywords: List<String> = emptyList()
) {
    fun localizedName(lang: AppLanguage): String = if (lang == AppLanguage.EN) nameEn else name
    fun localizedShortName(lang: AppLanguage): String = if (lang == AppLanguage.EN) shortNameEn else shortName

    fun removedPhrase(lang: AppLanguage = AppLanguage.ES): String {
        if (lang == AppLanguage.EN) return "the faulty ${nameEn.lowercase()}"
        return when (gender) {
            GrammaticalGender.FEMININE_SINGULAR -> "la ${name.lowercase()} defectuosa"
            GrammaticalGender.MASCULINE_SINGULAR -> "el ${name.lowercase()} defectuoso"
            GrammaticalGender.FEMININE_PLURAL -> "las ${name.lowercase()} defectuosas"
            GrammaticalGender.MASCULINE_PLURAL -> "los ${name.lowercase()} defectuosos"
        }
    }

    fun installedPhrase(lang: AppLanguage = AppLanguage.ES): String {
        if (lang == AppLanguage.EN) return "a new ${nameEn.lowercase()}"
        return when (gender) {
            GrammaticalGender.FEMININE_SINGULAR -> "una nueva ${name.lowercase()}"
            GrammaticalGender.MASCULINE_SINGULAR -> "un nuevo ${name.lowercase()}"
            GrammaticalGender.FEMININE_PLURAL -> "nuevas ${name.lowercase()}"
            GrammaticalGender.MASCULINE_PLURAL -> "nuevos ${name.lowercase()}"
        }
    }
}

data class FaultTemplate(
    val id: String,
    val title: String,
    val titleEn: String,
    val category: FaultCategory,
    val reportTitle: String,
    val reportTitleEn: String,
    val faultDetail: String,
    val faultDetailEn: String,
    val diagnosis: String,
    val diagnosisEn: String,
    val verificationStep: String,
    val verificationStepEn: String,
    val defaultComponentIds: List<String>,
    val customProcedureSteps: List<String>? = null,
    val customProcedureStepsEn: List<String>? = null,
    val keywords: List<String> = emptyList()
) {
    fun localizedTitle(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else title
    fun localizedReportTitle(lang: AppLanguage): String = if (lang == AppLanguage.EN) reportTitleEn else reportTitle
    fun localizedFaultDetail(lang: AppLanguage): String = if (lang == AppLanguage.EN) faultDetailEn else faultDetail
    fun localizedDiagnosis(lang: AppLanguage): String = if (lang == AppLanguage.EN) diagnosisEn else diagnosis
    fun localizedVerificationStep(lang: AppLanguage): String = if (lang == AppLanguage.EN) verificationStepEn else verificationStep
    fun localizedCustomSteps(lang: AppLanguage): List<String>? =
        if (lang == AppLanguage.EN) customProcedureStepsEn else customProcedureSteps
}

data class CeaEscalation(
    val applicable: Boolean = false,
    val detail: String = "",
    val actionPlan: String = "",
    val resolution: String = "",
    val agentName: String = ""
)

data class DocumentationInput(
    val language: AppLanguage = AppLanguage.ES,
    val date: LocalDate = LocalDate.now(),
    val technicianName: String = "Francisco Arrieta Parajeles",
    val serviceType: ServiceType = ServiceType.ONSITE,
    val faultTemplate: FaultTemplate,
    val selectedComponents: List<LaptopComponent>,
    val cid: CidState = CidState(),
    val customReportTitle: String? = null,
    val customFaultDetail: String? = null,
    val customDiagnosis: String? = null,
    val customProcedureSteps: List<String>? = null,
    val clientConfirmation: String? = null,
    val cea: CeaEscalation = CeaEscalation(),
    val brand: EquipmentBrand = EquipmentBrand.HP,
    val waitingPart: WaitingPartState = WaitingPartState(),
    val remoteHands: RemoteHandsWork = RemoteHandsWork()
) {
    companion object {
        const val DEFAULT_CLIENT_CONFIRMATION_ES =
            "El cliente manifiesta su satisfacción con el servicio proporcionado y verifica personalmente el correcto funcionamiento del equipo."
        const val DEFAULT_CLIENT_CONFIRMATION_EN =
            "The customer expresses satisfaction with the service provided and personally verifies the proper operation of the device."

        const val CID_CLIENT_CONFIRMATION_ES =
            "Se informa al cliente sobre el hallazgo de daño inducido (CID) y la anulación de garantía correspondiente; el cliente verifica la entrega del equipo en las condiciones recibidas."
        const val CID_CLIENT_CONFIRMATION_EN =
            "The customer is informed of the Customer Induced Damage (CID) finding and the corresponding warranty void; the customer verifies delivery of the device in the condition received."
    }
}

enum class PartReturnStatus(val labelEs: String, val labelEn: String) {
    NUEVA("Nueva", "New"),
    DOA("DOA", "DOA"),
    AXB("A x B", "A x B"),
    CONSUMIDA("Consumida", "Consumed");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelEs
}

data class BoletaPartRow(
    val partNumber: String = "",
    val description: String = "",
    val status: PartReturnStatus = PartReturnStatus.CONSUMIDA
)

data class PhysicalReview(
    val rayas: Boolean = false,
    val rayasNote: String = "",
    val golpes: Boolean = false,
    val golpesNote: String = "",
    val suciedad: Boolean = false,
    val suciedadNote: String = "",
    val flojoRoto: Boolean = false,
    val flojoRotoNote: String = "",
    val desgaste: Boolean = false,
    val desgasteNote: String = "",
    val otros: Boolean = false,
    val otrosNote: String = ""
)

/** Resultado marcado en la boleta J&J (sección 3). */
enum class JjResult(val labelEn: String, val labelEs: String) {
    REPAIR_PART_USED("Repair (Part Used)", "Reparación (con parte)"),
    REPAIR_PART_NOT_USED("Repair (Part No Used)", "Reparación (sin parte)"),
    INCOMPLETE_REPAIR("Incomplete Repair", "Reparación incompleta"),
    REJECTED_WARRANTY("Rejected Warranty", "Garantía rechazada"),
    ADMIN_ESCALATION("Admin Escalation", "Escalamiento administrativo"),
    TECHNICAL_ESCALATION("Technical Escalation", "Escalamiento técnico");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelEs
}

enum class JjUsageStatus(val labelEn: String) {
    NO_USE("No Use"),
    USED_PART("Used Part"),
    DOA("DOA")
}

data class JjUsagePart(
    val part: String = "",
    val code: String = "",
    val status: JjUsageStatus = JjUsageStatus.NO_USE
) {
    val isEmpty: Boolean get() = part.isBlank() && code.isBlank()
}

/** Datos propios de la boleta J&J (Netser – HCL J&J LATAM). */
data class JjBoletaData(
    val itw: Boolean = false,
    val premium: Boolean = false,
    val repeatRepair: Boolean = false,
    val serviceType: String = "Onsite",
    val wo: String = "",
    val cso: String = "",
    val reqType: String = "",
    val customerName: String = "HCL J&J LATAM",
    val contactPerson: String = "",
    val companyName: String = "",
    val phone: String = "",
    val address: String = "",
    val email: String = "",
    val sku: String = "",
    val description: String = "",
    val serialNumber: String = "",
    val receptionDate: String = "",
    val receptionVia: String = "",
    val chargerCt: String = "",
    val reportedIssue: String = "",
    val eta: String = "",
    val reportedInfoConfirm: Boolean = true,
    val additionalIssue: Boolean = false,
    val noTroubleFound: Boolean = false,
    val cid: Boolean = false,
    val result: JjResult = JjResult.REPAIR_PART_NOT_USED,
    val usageParts: List<JjUsagePart> = List(6) { JjUsagePart() },
    val startService: String = "",
    val endService: String = ""
) {
    val ritm: String get() = Regex("RITM\\d{6,}").find(reportedIssue)?.value.orEmpty()
    val task: String get() = Regex("TASK\\d{6,}").find(reportedIssue)?.value.orEmpty()
}

enum class RepairOutcome {
    COMPLETA,
    INCOMPLETA,
    CANCELADO
}

data class SignatureStroke(
    val points: List<Pair<Float, Float>>
)

data class BoletaData(
    val brand: EquipmentBrand = EquipmentBrand.HP,
    val visitNumber: String = "1",
    val caseId: String = "",
    val workOrder: String = "",
    val isCsr: Boolean = false,
    val companyAndContact: String = "",
    val serialNumber: String = "",
    val productNumber: String = "",
    val modelName: String = "",
    val originalChargerAvailable: Boolean? = null,
    val chargerSerial: String = "",
    val physicalReview: PhysicalReview = PhysicalReview(),
    val biosVersion: String = "NA",
    val osVersion: String = "NA",
    val fwVersion: String = "NA",
    val manualVersion: String = "NA",
    val testsPerformed: String = "",
    val uefiResults: String = "",
    val faultConfirmed: Boolean = true,
    val faultNotReplicated: Boolean = false,
    val additionalFaultFound: Boolean = false,
    val parts: List<BoletaPartRow> = emptyList(),
    val driversUpdated: String = "NA",
    val biosUpdated: String = "NA",
    val osUpdated: String = "NA",
    val tattooed: Boolean? = false,
    val reportImageDiags: Boolean = false,
    val reportServicePlot: Boolean = false,
    val reportLogServicios: Boolean = false,
    val reportOtros: Boolean = false,
    val outcome: RepairOutcome = RepairOutcome.COMPLETA,
    val incompleteReason: String = "",
    val observations: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val documentedInGitlab: Boolean = false,
    val clientFullName: String = "",
    val satisfactionRating: Int = 10,
    val signatureStrokes: List<SignatureStroke> = emptyList(),
    val signatureCanvasWidth: Float = 1f,
    val signatureCanvasHeight: Float = 1f,
    val techSignatureStrokes: List<SignatureStroke> = emptyList(),
    val techSignatureCanvasWidth: Float = 1f,
    val techSignatureCanvasHeight: Float = 1f,
    val includeFullDocumentationPage: Boolean = true,
    val jj: JjBoletaData = JjBoletaData()
)
