package com.francisco.servidocpro

import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.generator.AiDocumentationAssistant
import com.francisco.servidocpro.data.generator.DocumentationGenerator
import com.francisco.servidocpro.data.model.CeaEscalation
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.ServiceType
import com.francisco.servidocpro.data.updater.AppUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ServiDocProTest {

    @Test
    fun noPowerMotherboard_matchesUserReferenceTemplateExactly() {
        val fault = FaultCatalog.findFaultById("no_power")
        val motherboard = FaultCatalog.componentsById.getValue("motherboard")
        val input = DocumentationInput(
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
    fun documentationGeneration_isStrictlyDeterministic() {
        val fault = FaultCatalog.findFaultById("usb_port_damaged")
        val comps = FaultCatalog.getDefaultComponentsFor(fault)
        val input = DocumentationInput(
            date = LocalDate.of(2026, 12, 2),
            technicianName = "Francisco Arrieta Parajeles",
            serviceType = ServiceType.BENCH,
            faultTemplate = fault,
            selectedComponents = comps
        )

        val first = DocumentationGenerator.generate(input)
        val second = DocumentationGenerator.generate(input)

        assertEquals(first, second)
        assertTrue(first.contains("• Tipo de reparación: Bench (en taller)"))
    }

    @Test
    fun multipleComponents_generateProperPluralProcedureAndList() {
        val fault = FaultCatalog.findFaultById("hinges_chassis_broken")
        val hinges = FaultCatalog.componentsById.getValue("hinges")
        val backCover = FaultCatalog.componentsById.getValue("lcd_back_cover")
        val display = FaultCatalog.componentsById.getValue("display")

        val input = DocumentationInput(
            date = LocalDate.of(2026, 12, 2),
            technicianName = "Francisco Arrieta Parajeles",
            serviceType = ServiceType.ONSITE,
            faultTemplate = fault,
            selectedComponents = listOf(hinges, backCover, display)
        )

        val output = DocumentationGenerator.generate(input)
        assertTrue(output.contains("   - Bisagras de pantalla"))
        assertTrue(output.contains("   - Tapa trasera de pantalla (Back Cover)"))
        assertTrue(output.contains("   - Pantalla LCD/LED"))
        assertTrue(output.contains("1. Se desmontaron los componentes defectuosos"))
        assertTrue(output.contains("2. Se instalaron los nuevos componentes"))
    }

    @Test
    fun ceaEscalation_includesCustomFieldsWhenApplicable() {
        val fault = FaultCatalog.findFaultById("no_post")
        val input = DocumentationInput(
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
    fun localAiAssistant_detectsFaultAndMultipleComponents() {
        val suggestion = AiDocumentationAssistant.analyzeLocally(
            "La laptop tenía la pantalla rota con líneas y además las bisagras quebradas"
        )
        assertEquals("screen_broken_lines", suggestion.matchedFault.id)
        val ids = suggestion.matchedComponents.map { it.id }
        assertTrue(ids.contains("display"))
        assertTrue(ids.contains("hinges"))
    }

    @Test
    fun appUpdater_comparesSemanticVersionsCorrectly() {
        assertTrue(AppUpdater.compareVersions("v1.0.1", "1.0.0") > 0)
        assertTrue(AppUpdater.compareVersions("v1.10.0", "1.2.0") > 0)
        assertEquals(0, AppUpdater.compareVersions("v1.0.0", "1.0.0"))
        assertTrue(AppUpdater.compareVersions("1.0.0", "1.1.0") < 0)
    }

    @Test
    fun quickInspectionText_containsAllRequiredCheckItems() {
        val text = DocumentationGenerator.QUICK_INSPECTION_TEXT
        assertTrue(text.startsWith("se valida numero de serial del equipo"))
        assertTrue(text.contains("Bezel: ok"))
        assertTrue(text.contains("Display: ok"))
        assertTrue(text.contains("Top cover: ok"))
        assertTrue(text.contains("Touchpad: ok"))
        assertTrue(text.contains("Base enclousure: ok"))
        assertTrue(text.contains("Keyboard: ok"))
        assertTrue(text.contains("AC adapter: ok"))
        assertTrue(text.contains("Ports: ok"))
    }

    @Test
    fun cidLiquidDamage_usesSameTemplateStructureAndVoidsWarranty() {
        val suggestion = AiDocumentationAssistant.analyzeLocally(
            "CID por derrame de líquido en el equipo, no se cambia parte y se anula garantía"
        )
        assertEquals("cid_liquid_damage", suggestion.matchedFault.id)
        assertTrue(suggestion.matchedComponents.isEmpty())

        val input = DocumentationInput(
            date = LocalDate.of(2026, 12, 2),
            technicianName = "Francisco Arrieta Parajeles",
            serviceType = ServiceType.ONSITE,
            faultTemplate = suggestion.matchedFault,
            selectedComponents = suggestion.matchedComponents,
            customFaultDetail = suggestion.customFaultDetail,
            clientConfirmation = suggestion.customClientConfirmation
                ?: DocumentationInput.DEFAULT_CLIENT_CONFIRMATION
        )
        val doc = DocumentationGenerator.generate(input)
        assertTrue(doc.contains("• Reporte de falla:"))
        assertTrue(doc.contains("CID"))
        assertTrue(doc.contains("No aplica (parte no reemplazada por CID / anulación de garantía)"))
        assertTrue(doc.contains("anular la garantía"))
    }

    @Test
    fun openLocalAi_handlesExtendedWorkWhileKeepingTemplateStructure() {
        val suggestion = AiDocumentationAssistant.analyzeLocally(
            "Se cambió placa madre y teclado, además se realizó limpieza interna, aplicación de pasta térmica y actualización de BIOS y drivers"
        )
        val steps = suggestion.customProcedureSteps.orEmpty()
        assertTrue(steps.any { it.contains("limpieza interna", ignoreCase = true) })
        assertTrue(steps.any { it.contains("pasta térmica", ignoreCase = true) })
        assertTrue(steps.any { it.contains("BIOS", ignoreCase = true) })
        assertTrue(steps.any { it.contains("controladores", ignoreCase = true) })
    }
}
