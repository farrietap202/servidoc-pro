package com.francisco.servidocpro.screenshots

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.francisco.servidocpro.data.model.CarriedPartsNextVisit
import com.francisco.servidocpro.data.model.EquipmentBrand
import com.francisco.servidocpro.data.model.SignatureStroke
import com.francisco.servidocpro.data.model.ThemeMode
import com.francisco.servidocpro.data.model.WaitingPartState
import com.francisco.servidocpro.ui.screens.BoletaSignatureScreen
import com.francisco.servidocpro.ui.screens.EditDocumentationDialog
import com.francisco.servidocpro.ui.screens.HomeScreen
import com.francisco.servidocpro.ui.screens.SettingsScreen
import com.francisco.servidocpro.ui.screens.WaitingPartDialog
import com.francisco.servidocpro.ui.theme.ServiDocProTheme
import com.francisco.servidocpro.ui.viewmodel.AppScreen
import com.francisco.servidocpro.ui.viewmodel.ServiDocViewModel
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Capturas de pantalla para revisar el diseño (no son pruebas de lógica).
 * Se ejecutan solo con: gradle testStableDebugUnitTest -Pscreenshots
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h3200dp-xhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val out = "build/screenshots"

    private fun vm(): ServiDocViewModel =
        ServiDocViewModel(ApplicationProvider.getApplicationContext<Application>())

    @Composable
    private fun App(vm: ServiDocViewModel) {
        val state by vm.uiState.collectAsState()
        ServiDocProTheme(themeMode = state.themeMode) {
            when (state.currentScreen) {
                AppScreen.HOME -> HomeScreen(state, vm)
                AppScreen.BOLETA_SIGNATURE -> BoletaSignatureScreen(state, vm)
                AppScreen.SETTINGS -> SettingsScreen(state, vm)
            }
        }
    }

    private fun shoot(name: String, vm: ServiDocViewModel, aiNotes: String? = null) {
        compose.setContent { App(vm) }
        compose.waitForIdle()
        if (aiNotes != null) {
            compose.runOnIdle {
                vm.updateAiNotes(aiNotes)
                vm.runAiAssistant(aiNotes)
            }
            repeat(100) {
                if (vm.uiState.value.lastAiSuggestion == null || vm.uiState.value.isAiLoading) {
                    Thread.sleep(50)
                    org.robolectric.shadows.ShadowLooper.idleMainLooper()
                }
            }
            compose.waitForIdle()
        }
        compose.onRoot().captureRoboImage("$out/$name.png")
    }

    private val sig = SignatureStroke(listOf(30f to 120f, 80f to 60f, 140f to 130f, 200f to 50f, 260f to 120f, 330f to 70f))

    @Test fun home_hp_light() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT)
        shoot("01_home_hp_light", vm)
    }

    @Test fun home_hp_ai_dark() {
        val vm = vm(); vm.setThemeMode(ThemeMode.DARK)
        shoot("02_home_hp_ai_dark", vm, "No enciende, revisé y encontré la placa madre en corto, cambié la placa madre y quedó funcionando")
    }

    @Test fun home_lenovo_waiting_light() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT); vm.setBrand(EquipmentBrand.LENOVO)
        vm.setWaitingPart(WaitingPartState(enabled = true, requiredPart = "teclado", requiredPartNumber = "5CB0Z69123",
            somethingChanged = false, carriedParts = CarriedPartsNextVisit.NOT_NEEDED))
        shoot("03_home_lenovo_waiting_light", vm)
    }

    @Test fun home_hp_cid_light() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT)
        vm.toggleCidMode()
        shoot("03b_home_hp_cid_light", vm)
    }

    @Test fun home_jj_light() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT); vm.setBrand(EquipmentBrand.JJ)
        vm.applyJjTicket("RITM0123456 TASK0456789 Site ID: CR-SJO-01 Address: Edificio 5, Coyol Free Zone, Alajuela Contact: SERGIO BARRANTES MAYORGA sbarrant@its.jnj.com +506 8888 7777")
        shoot("04_home_jj_light", vm, "Di acceso de consola al switch, el ingeniero actualizó el IOS, reinicié el switch y quedó funcionando, tomé fotos")
    }

    @Test fun boleta_hp_light() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT)
        vm.updateBoleta { it.copy(caseId = "5123456789", workOrder = "WO-998877", clientFullName = "María Rodríguez") }
        vm.addSignatureStroke(sig, 360f, 180f)
        vm.navigateTo(AppScreen.BOLETA_SIGNATURE)
        shoot("05_boleta_hp_light", vm)
    }

    @Test fun boleta_jj_dark() {
        val vm = vm(); vm.setThemeMode(ThemeMode.DARK); vm.setBrand(EquipmentBrand.JJ)
        vm.navigateTo(AppScreen.BOLETA_SIGNATURE)
        shoot("06_boleta_jj_dark", vm)
    }

    @Test fun settings_light() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT)
        vm.navigateTo(AppScreen.SETTINGS)
        shoot("07_settings_light", vm)
    }

    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    @Test fun home_phone_fold() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT)
        shoot("08_home_phone_viewport", vm)
    }

    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    @Test fun boleta_phone_viewport() {
        val vm = vm(); vm.setThemeMode(ThemeMode.LIGHT)
        vm.navigateTo(AppScreen.BOLETA_SIGNATURE)
        shoot("11_boleta_phone_viewport", vm)
    }

    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    @Test fun waiting_dialog() {
        compose.setContent {
            ServiDocProTheme(ThemeMode.LIGHT) {
                WaitingPartDialog(
                    language = com.francisco.servidocpro.data.model.AppLanguage.ES,
                    initial = WaitingPartState(enabled = true, requiredPart = "teclado", somethingChanged = true,
                        changedDetail = "batería", carriedParts = CarriedPartsNextVisit.NEEDED),
                    suggestedChanged = "", onDismiss = {}, onSave = {}, onRemove = {}
                )
            }
        }
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(1_000)
        captureScreenRoboImage("$out/09_waiting_dialog.png")
    }

    @Config(qualifiers = "w360dp-h780dp-xhdpi")
    @Test fun edit_dialog() {
        compose.setContent {
            ServiDocProTheme(ThemeMode.LIGHT) {
                EditDocumentationDialog(
                    language = com.francisco.servidocpro.data.model.AppLanguage.ES,
                    initialText = "• Fecha: 13/12/2026\n• Diagnóstico: Se encontró la placa madre en corto.\n• Procedimiento:\n  1. Se reemplazó la placa madre.",
                    onDismiss = {}, onSave = {}
                )
            }
        }
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(1_000)
        captureScreenRoboImage("$out/10_edit_dialog.png")
    }
}
