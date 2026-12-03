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
    LENOVO("Lenovo", "ORDEN DE SERVICIO – LENOVO COMERCIAL", "SERVICE ORDER – LENOVO COMMERCIAL");

    fun boletaTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) boletaTitleEn else boletaTitleEs
}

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
    val cea: CeaEscalation = CeaEscalation()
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
    val signatureCanvasHeight: Float = 1f
)
