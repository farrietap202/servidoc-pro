package com.francisco.servidocpro

import com.francisco.servidocpro.data.catalog.FaultCatalog
import com.francisco.servidocpro.data.generator.AiDocumentationAssistant
import com.francisco.servidocpro.data.generator.DocumentationGenerator
import com.francisco.servidocpro.data.generator.DocumentationResolver
import com.francisco.servidocpro.data.generator.JjTicketParser
import com.francisco.servidocpro.data.model.AppLanguage
import com.francisco.servidocpro.data.model.BoletaData
import com.francisco.servidocpro.data.model.CarriedPartsNextVisit
import com.francisco.servidocpro.data.model.DocumentationInput
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.JjBoletaData
import com.francisco.servidocpro.data.model.JjResult
import com.francisco.servidocpro.data.model.WaitingPartState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class NewFeaturesTest {

    private val ticket = """
        Field Service Requirements Details
        Change # / RITM # RITM000024507600
        TASK# TASK000028716264
        Site ID - Address/City/State "Site ID: 3024
        Address: Evolution Free Zone, National Route 1, 2.4km east from Fanal Tacares, Grecia, Alajuela, Costa Rica"
        Date and time Sunday, Dec 13 at 09:00 AM LT
        Support type (Onsite/Standby) Onsite
        SDL Name, email, Tel# "SERGIO BARRANTES MAYORGA (152301435)
        SBARRAN2@ITS.JNJ.com
        +50670801780"
        Request Requirements On site FSO
        Field Service Role / Responsibility Provided console access.
    """.trimIndent()

    private fun baseInput(brand: EquipmentBrand, lang: AppLanguage = AppLanguage.ES): DocumentationInput {
        val fault = FaultCatalog.findFaultById("no_power")
        return DocumentationInput(
            language = lang,
            date = LocalDate.of(2026, 12, 13),
            faultTemplate = fault,
            selectedComponents = FaultCatalog.getDefaultComponentsFor(fault),
            brand = brand
        )
    }

    @Test
    fun lenovo_doesNotIncludeCeaEscalation_hpDoes() {
        val hp = DocumentationGenerator.generate(baseInput(EquipmentBrand.HP))
        val lenovo = DocumentationGenerator.generate(baseInput(EquipmentBrand.LENOVO))
        assertTrue(hp.contains("Centro de Expertos Autorizado"))
        assertFalse(lenovo.contains("CEA"))
        assertTrue(lenovo.endsWith("verifica personalmente el correcto funcionamiento del equipo."))
        assertFalse(DocumentationGenerator.blankDocumentationTemplate(AppLanguage.ES, EquipmentBrand.LENOVO).contains("CEA"))
    }

    @Test
    fun jjTicketParser_extractsOrderData() {
        val t = JjTicketParser.parse(ticket)
        assertEquals("RITM000024507600", t.ritm)
        assertEquals("TASK000028716264", t.task)
        assertEquals("3024", t.siteId)
        assertEquals("SBARRAN2@ITS.JNJ.com", t.email)
        assertEquals("+50670801780", t.phone)
        assertEquals("SERGIO BARRANTES MAYORGA", t.sdlName)
        assertTrue(t.address.startsWith("Evolution Free Zone"))
        val jj = JjTicketParser.applyTo(JjBoletaData(), ticket)
        assertEquals("BARRANTES MAYORGA, SERGIO", jj.contactPerson)
    }

    @Test
    fun jjDocumentation_followsBoletaStructure() {
        val jj = JjTicketParser.applyTo(JjBoletaData(wo = "416736", startService = "09:00"), ticket)
        val doc = DocumentationGenerator.generate(baseInput(EquipmentBrand.JJ), BoletaData(brand = EquipmentBrand.JJ, jj = jj))
        assertTrue(doc.contains("• WO: 416736"))
        assertTrue(doc.contains("1.- Información del cliente"))
        assertTrue(doc.contains("2.- Estado de recepción del equipo"))
        assertTrue(doc.contains("3.- Información de diagnóstico y reparación"))
        assertTrue(doc.contains("RITM000024507600"))
        assertTrue(doc.contains("• Acciones:"))
        assertTrue(doc.contains("• Solución:"))
        assertTrue(doc.contains("acceso de consola"))
        assertFalse(doc.contains("CEA"))
    }

    @Test
    fun waitingPart_documentsRequiredPartAndCarriedParts() {
        val input = baseInput(EquipmentBrand.HP).copy(
            waitingPart = WaitingPartState(
                enabled = true,
                requiredPart = "teclado",
                somethingChanged = false,
                carriedParts = CarriedPartsNextVisit.NOT_NEEDED
            )
        )
        val doc = DocumentationGenerator.generate(input)
        assertTrue(doc.contains("No se realizó cambio de partes en esta visita"))
        assertTrue(doc.contains("se requiere teclado para completar la reparación"))
        assertTrue(doc.contains("no serán necesarias para la siguiente visita"))
        assertTrue(doc.contains("No aplica (no se cambiaron partes en esta visita – esperando parte)"))
        assertFalse(doc.contains("supera las pruebas UEFI"))
        val obs = DocumentationGenerator.generateBoletaObservations(input)
        assertTrue(obs.startsWith("En espera de parte: teclado"))
        assertEquals(JjResult.INCOMPLETE_REPAIR, DocumentationGenerator.effectiveJjResult(input, JjBoletaData()))
    }

    @Test
    fun ai_writesProfessionalStepsFromFirstPersonNotes() {
        val s = AiDocumentationAssistant.analyzeLocally(
            "el equipo no enciende, revisé y encontré la placa madre en corto, cambié la placa madre y quedó funcionando"
        )
        assertEquals("no_power", s.matchedFault.id)
        assertEquals(listOf("motherboard"), s.matchedComponents.map { it.id })
        val steps = s.customProcedureSteps.orEmpty()
        assertTrue(steps.contains("Se reemplazó la placa madre"))
        assertTrue(s.customDiagnosis!!.contains("se encontró la placa madre en corto"))
        assertEquals("El equipo no enciende", s.customFaultDetail)
    }

    @Test
    fun ai_detectsWaitingPartAndCarriedParts() {
        val s = AiDocumentationAssistant.analyzeLocally(
            "teclado no sirven algunas teclas, queda esperando parte teclado, no se cambió nada y la parte que llevé no será necesaria"
        )
        val wp = s.waitingPart!!
        assertTrue(wp.enabled)
        assertEquals("teclado", wp.requiredPart)
        assertFalse(wp.somethingChanged)
        assertEquals(CarriedPartsNextVisit.NOT_NEEDED, wp.carriedParts)
        assertFalse(s.customFaultDetail.orEmpty().contains("llevé"))
    }

    @Test
    fun ai_remoteHandsWritesActionsForJj() {
        val s = AiDocumentationAssistant.analyzeLocally(
            "di acceso de consola al switch, el ingeniero actualizó el IOS, reinicié el switch y quedó funcionando",
            brand = EquipmentBrand.JJ
        )
        val actions = s.remoteHands!!.actions.orEmpty()
        assertTrue(actions.contains("Se brindó acceso de consola al switch"))
        assertTrue(actions.contains("El ingeniero remoto actualizó el IOS"))
        assertTrue(actions.contains("Se reinició el switch"))
    }

    @Test
    fun ai_rewordVariantChangesWording() {
        val a = AiDocumentationAssistant.analyzeLocally("cambié la placa madre", variant = 0).customProcedureSteps!!.first()
        val b = AiDocumentationAssistant.analyzeLocally("cambié la placa madre", variant = 1).customProcedureSteps!!.first()
        assertTrue(a != b)
    }

    @Test
    fun resolver_usesManualEditsForPdfFields() {
        val input = baseInput(EquipmentBrand.HP)
        val boleta = BoletaData()
        val edited = DocumentationGenerator.generate(input, boleta)
            .replace("• Diagnóstico: Al intentar encender el equipo, no presenta actividad eléctrica ni enciende", "• Diagnóstico: Diagnóstico escrito a mano")
            .replace("   2. Se instaló una nueva placa madre", "   2. Paso editado por el técnico")
        val f = DocumentationResolver.resolve(input, boleta, edited)
        assertEquals("Diagnóstico escrito a mano", f.diagnosis)
        assertTrue(f.steps.contains("Paso editado por el técnico"))
        assertEquals("Falta de energía en el equipo", f.reportTitle)
        assertEquals(edited, f.fullText)

        val jjInput = baseInput(EquipmentBrand.JJ)
        val jjBoleta = BoletaData(brand = EquipmentBrand.JJ)
        val jjEdited = DocumentationGenerator.generate(jjInput, jjBoleta)
            .lines().joinToString("\n") { if (it.startsWith("• Solución:")) "• Solución: Solución manual" else it }
        assertEquals("Solución manual", DocumentationResolver.resolve(jjInput, jjBoleta, jjEdited).jjSolution)
    }
}
