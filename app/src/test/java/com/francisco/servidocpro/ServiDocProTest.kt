package com.francisco.servidocpro

import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.generator.AiDocumentationAssistant
import com.francisco.servidocpro.data.generator.DocumentationGenerator
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.CeaEscalation
import com.francisco.servidocpro.data.model.CidCause
import com.francisco.servidocpro.data.model.CidState
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.ServiceType
import com.francisco.servidocpro.data.updater.AppUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ServiDocProTest {

    @Test
    fun noPowerMotherboard_matchesUserReferenceTemplateExactly() {
        val fault = FaultCatalog.findFaultById("no_power")
        val motherboard = FaultCatalog.componentsById.getValue("motherboard")
        val input = DocumentationInput(
            language = AppLanguage.ES,
            date = LocalDate.of(2026, 12, 2),
            technicianName = "Francisco Arrieta Parajeles",
            serviceType = ServiceType.ONSITE,
            faultTemplate = fault,
            selectedComponents = listOf(motherboard)
        )

        val generated = DocumentationGenerator.generate(input)

        val expected = """
• Fecha: 02/12/2026
• Técnico: Francisco Arrieta Parajeles
• Tipo de reparación: Onsite (en el lugar)

• Reporte de falla: Falta de energía en el equipo
• Detalle de la falla: El equipo no enciende ni muestra señales de energía
• Diagnóstico: Al intentar encender el equipo, no presenta actividad eléctrica ni enciende

• Componentes utilizados:
   - Placa madre

• Procedimiento de reparación:
   1. Se desmontó la placa madre defectuosa
   2. Se instaló una nueva placa madre
   3. Se llevaron a cabo pruebas de funcionamiento
   4. El equipo enciende correctamente y supera las pruebas UEFI del sistema

• Confirmación del cliente: El cliente manifiesta su satisfacción con el servicio proporcionado y verifica personalmente el correcto funcionamiento del equipo.

• Escalada al Centro de Expertos Autorizado (CEA): No aplicable
• Plan de acción: No aplicable
• Resolución por parte del CEA: No aplicable
• Nombre y apellido del agente CEA: No aplicable
        """.trimIndent()

        assertEquals(expected, generated)
    }

    @Test
    fun englishLanguage_translatesFullDocumentationAutomatically() {
        val fault = FaultCatalog.findFaultById("no_power")
        val motherboard = FaultCatalog.componentsById.getValue("motherboard")
        val input = DocumentationInput(
            language = AppLanguage.EN,
            date = LocalDate.of(2026, 12, 2),
            technicianName = "Francisco Arrieta Parajeles",
            serviceType = ServiceType.ONSITE,
            faultTemplate = fault,
            selectedComponents = listOf(motherboard)
        )

        val doc = DocumentationGenerator.generate(input)
        assertTrue(doc.contains("• Date: 02/12/2026"))
        assertTrue(doc.contains("• Repair Type: Onsite (on-site)"))
        assertTrue(doc.contains("• Fault Report: No power on the device"))
        assertTrue(doc.contains("   - System board (Motherboard)"))
        assertTrue(doc.contains("1. Removed the faulty system board (motherboard)"))
        assertTrue(doc.contains("• Authorized Experts Center (CEA) Escalation: Not applicable"))
    }

    @Test
    fun cidPreservesCustomerReportedFaultAndAppliesSelectedCidCause() {
        val fault = FaultCatalog.findFaultById("no_power")
        val input = DocumentationInput(
            language = AppLanguage.ES,
            date = LocalDate.of(2026, 12, 2),
            technicianName = "Francisco Arrieta Parajeles",
            serviceType = ServiceType.ONSITE,
            faultTemplate = fault,
            selectedComponents = emptyList(),
            cid = CidState(enabled = true, cause = CidCause.BIOLOGICAL_CONTAMINATION)
        )

        val doc = DocumentationGenerator.generate(input)
        // El reporte de falla sigue siendo lo que reportó el cliente (no dice derrame ni bichos en el reporte!)
        assertTrue(doc.contains("• Reporte de falla: Falta de energía en el equipo"))
        assertFalse(doc.contains("• Reporte de falla: Daño inducido"))
        // El diagnóstico sí refleja el hallazgo CID por contaminación biológica
        assertTrue(doc.contains("contaminación biológica"))
        assertTrue(doc.contains("No aplica (parte no reemplazada por CID / anulación de garantía)"))
    }

    @Test
    fun aiAssistant_detectsBiologicalCidWhileKeepingReportedIssue() {
        val suggestion = AiDocumentationAssistant.analyzeLocally(
            "El equipo no enciende y al abrirlo tiene CID por contaminación biológica con bichos en la placa"
        )
        assertEquals("no_power", suggestion.matchedFault.id)
        assertTrue(suggestion.cidState.enabled)
        assertEquals(CidCause.BIOLOGICAL_CONTAMINATION, suggestion.cidState.cause)
    }

    @Test
    fun ceaEscalation_includesCustomFieldsWhenApplicable() {
        val fault = FaultCatalog.findFaultById("no_post")
        val input = DocumentationInput(
            language = AppLanguage.ES,
            date = LocalDate.of(2026, 12, 2),
            technicianName = "Francisco Arrieta Parajeles",
            serviceType = ServiceType.ONSITE,
            faultTemplate = fault,
            selectedComponents = FaultCatalog.getDefaultComponentsFor(fault),
            cea = CeaEscalation(
                applicable = true,
                detail = "Escalado por validación de número de parte",
                actionPlan = "Reemplazar placa madre y actualizar BIOS",
                resolution = "Autorizado reemplazo completo",
                agentName = "Carlos Méndez"
            )
        )

        val output = DocumentationGenerator.generate(input)
        assertTrue(output.contains("• Escalada al Centro de Expertos Autorizado (CEA): Escalado por validación de número de parte"))
        assertTrue(output.contains("• Nombre y apellido del agente CEA: Carlos Méndez"))
    }

    @Test
    fun appUpdater_comparesSemanticVersionsCorrectly() {
        assertTrue(AppUpdater.compareVersions("v1.0.7", "1.0.6") > 0)
        assertEquals(0, AppUpdater.compareVersions("v1.0.7", "1.0.7"))
        assertTrue(AppUpdater.compareVersions("v1.0.8-beta.2", "1.0.8-beta.1") > 0)
        assertTrue(AppUpdater.compareVersions("v1.0.9-beta.1", "1.0.8-beta.5") > 0)
        assertTrue(AppUpdater.compareVersions("v1.0.8", "1.0.8-beta.3") > 0)
        assertEquals(0, AppUpdater.compareVersions("v1.0.8-beta.1", "1.0.8-beta.1-debug"))
    }

    @Test
    fun printerInspectionAndBlankTemplate_generateExpectedStructure() {
        val printerEs = DocumentationGenerator.quickPrinterInspectionText(AppLanguage.ES)
        assertTrue(printerEs.contains("Bandejas de papel: ok"))
        assertTrue(printerEs.contains("Tóner / Cartuchos: ok"))

        val printerEn = DocumentationGenerator.quickPrinterInspectionText(AppLanguage.EN)
        assertTrue(printerEn.contains("Paper trays: ok"))
        assertTrue(printerEn.contains("Toner / Cartridges: ok"))

        val blankEs = DocumentationGenerator.blankDocumentationTemplate(AppLanguage.ES)
        assertTrue(blankEs.contains("• Fecha: "))
        assertTrue(blankEs.contains("• Reporte de falla: "))
        assertTrue(blankEs.contains("   1. "))
        assertFalse(blankEs.contains("Francisco"))

        val blankEn = DocumentationGenerator.blankDocumentationTemplate(AppLanguage.EN)
        assertTrue(blankEn.contains("• Date: "))
        assertTrue(blankEn.contains("• Fault Report: "))
    }
}
