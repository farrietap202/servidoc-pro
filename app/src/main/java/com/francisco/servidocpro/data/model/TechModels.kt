package com.francisco.servidocpro.data.model

import java.time.LocalDate

enum class ServiceType(val displayText: String, val shortLabel: String) {
    ONSITE("Onsite (en el lugar)", "Onsite"),
    BENCH("Bench (en taller)", "Bench")
}

enum class EquipmentBrand(val displayName: String, val boletaTitle: String) {
    HP("HP", "ORDEN DE SERVICIO – HP COMERCIAL"),
    LENOVO("Lenovo", "ORDEN DE SERVICIO – LENOVO COMERCIAL")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Automático (Sistema)"),
    LIGHT("Modo Claro"),
    DARK("Modo Oscuro")
}

enum class FaultCategory(val displayName: String) {
    POWER("Energía y Encendido"),
    MOTHERBOARD_PORTS("Placa Madre y Puertos"),
    DISPLAY("Pantalla y Video"),
    INPUT("Teclado y Touchpad"),
    STORAGE_MEMORY("Almacenamiento y RAM"),
    THERMAL_CHASSIS("Térmico, Bisagras y Chasis"),
    CONNECTIVITY_MEDIA("Wi-Fi, Audio y Cámara"),
    SOFTWARE_FIRMWARE("BIOS y Sistema Operativo"),
    CID("CID / Daño Inducido")
}

enum class GrammaticalGender {
    FEMININE_SINGULAR,   // la placa madre defectuosa / una nueva placa madre
    MASCULINE_SINGULAR,  // el teclado defectuoso / un nuevo teclado
    FEMININE_PLURAL,     // las bisagras defectuosas / nuevas bisagras
    MASCULINE_PLURAL     // los altavoces defectuosos / nuevos altavoces
}

data class LaptopComponent(
    val id: String,
    val name: String,
    val shortName: String,
    val gender: GrammaticalGender,
    val defaultPartDescription: String = name,
    val keywords: List<String> = emptyList()
) {
    fun removedPhrase(): String = when (gender) {
        GrammaticalGender.FEMININE_SINGULAR -> "la ${name.lowercase()} defectuosa"
        GrammaticalGender.MASCULINE_SINGULAR -> "el ${name.lowercase()} defectuoso"
        GrammaticalGender.FEMININE_PLURAL -> "las ${name.lowercase()} defectuosas"
        GrammaticalGender.MASCULINE_PLURAL -> "los ${name.lowercase()} defectuosos"
    }

    fun installedPhrase(): String = when (gender) {
        GrammaticalGender.FEMININE_SINGULAR -> "una nueva ${name.lowercase()}"
        GrammaticalGender.MASCULINE_SINGULAR -> "un nuevo ${name.lowercase()}"
        GrammaticalGender.FEMININE_PLURAL -> "nuevas ${name.lowercase()}"
        GrammaticalGender.MASCULINE_PLURAL -> "nuevos ${name.lowercase()}"
    }
}

data class FaultTemplate(
    val id: String,
    val title: String,
    val category: FaultCategory,
    val reportTitle: String,
    val faultDetail: String,
    val diagnosis: String,
    val verificationStep: String,
    val defaultComponentIds: List<String>,
    val customProcedureSteps: List<String>? = null,
    val noComponentsText: String? = null,
    val defaultClientConfirmation: String? = null,
    val keywords: List<String> = emptyList()
)

data class CeaEscalation(
    val applicable: Boolean = false,
    val detail: String = "No aplicable",
    val actionPlan: String = "No aplicable",
    val resolution: String = "No aplicable",
    val agentName: String = "No aplicable"
)

data class DocumentationInput(
    val date: LocalDate = LocalDate.now(),
    val technicianName: String = "Francisco Arrieta Parajeles",
    val serviceType: ServiceType = ServiceType.ONSITE,
    val faultTemplate: FaultTemplate,
    val selectedComponents: List<LaptopComponent>,
    val customReportTitle: String? = null,
    val customFaultDetail: String? = null,
    val customDiagnosis: String? = null,
    val customProcedureSteps: List<String>? = null,
    val clientConfirmation: String = DEFAULT_CLIENT_CONFIRMATION,
    val cea: CeaEscalation = CeaEscalation()
) {
    companion object {
        const val DEFAULT_CLIENT_CONFIRMATION =
            "El cliente manifiesta su satisfacción con el servicio proporcionado y verifica personalmente el correcto funcionamiento del equipo."
    }
}

enum class PartReturnStatus(val label: String) {
    NUEVA("Nueva"),
    DOA("DOA"),
    AXB("A x B"),
    CONSUMIDA("Consumida")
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
    val uefiResults: String = "Superado",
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
    val satisfactionRating: Int = 10, // 1..10
    val signatureStrokes: List<SignatureStroke> = emptyList(),
    val signatureCanvasWidth: Float = 1f,
    val signatureCanvasHeight: Float = 1f
)
