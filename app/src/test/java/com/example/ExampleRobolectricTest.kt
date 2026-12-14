package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.kali.AppLanguage
import com.example.kali.DisplaySettings
import com.example.kali.KaliAppType
import com.example.kali.KaliDesktopViewModel
import com.example.kali.KaliEnvironmentManager
import com.example.kali.KaliSetupStage
import com.example.kali.LinuxFileEntry
import com.example.kali.OrientationMode
import com.example.kali.SessionState
import com.example.kali.SystemTelemetryProvider
import com.example.kali.TerminalEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Pinned to 36 per Robolectric compatibility
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun app_name_matches_Kali_Mobile_Pro() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Kali Mobile Pro", context.getString(R.string.app_name))
    }

    @Test
    fun xfce_desktop_renders_fullscreen_panels_dock_and_terminal() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("xfce_start_menu_button").assertExists()
        composeRule.onNodeWithTag("taskbar_language_button").assertExists()
        composeRule.onNodeWithTag("taskbar_fullscreen_button").assertExists()
        composeRule.onNodeWithTag("taskbar_orientation_button").assertExists()
        composeRule.onNodeWithTag("taskbar_volume_button").assertExists()
        composeRule.onNodeWithTag("taskbar_battery_indicator").assertExists()
        composeRule.onNodeWithTag("bottom_dock_show_desktop").assertIsDisplayed()
        composeRule.onNodeWithTag("terminal_command_input").assertIsDisplayed()
    }

    @Test
    fun terminal_copy_paste_select_all_clear_with_real_clipboard_manager() {
        composeRule.waitForIdle()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        // Execute real echo command in Terminal UI
        composeRule.onNodeWithTag("terminal_command_input").performTextInput("echo KaliClipboardToken99")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("terminal_send_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("terminal_output_buffer", useUnmergedTree = true)
            .assertTextContains("KaliClipboardToken99", substring = true)

        // Select All + Copy via Terminal toolbar -> verifies real Android ClipboardManager
        composeRule.onNodeWithTag("terminal_select_all_button").performClick()
        composeRule.onNodeWithTag("terminal_copy_button").performClick()
        composeRule.waitForIdle()

        val clip = clipboard.primaryClip
        assertNotNull(clip)
        val copiedText = clip!!.getItemAt(0).coerceToText(context).toString()
        assertTrue("Expected copied buffer to include KaliClipboardToken99, was: $copiedText", copiedText.contains("KaliClipboardToken99"))

        // Clear terminal buffer
        composeRule.onNodeWithTag("terminal_clear_button").performClick()
        composeRule.waitForIdle()

        // Put a new command into real Android ClipboardManager and click Paste -> Send
        clipboard.setPrimaryClip(ClipData.newPlainText("kali_cmd", "echo PastedFromAndroidClip"))
        composeRule.onNodeWithTag("terminal_paste_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("terminal_send_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("terminal_output_buffer", useUnmergedTree = true)
            .assertTextContains("PastedFromAndroidClip", substring = true)
    }

    @Test
    fun multi_window_dock_firefox_tabs_and_show_desktop_flow() {
        composeRule.waitForIdle()
        // Launch Firefox ESR from bottom dock
        composeRule.onNodeWithTag("dock_app_firefox").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("firefox_url_input").assertIsDisplayed()
        composeRule.onNodeWithTag("firefox_new_tab_button").performClick()
        composeRule.waitForIdle()

        // Launch Thunar File Manager from bottom dock
        composeRule.onNodeWithTag("dock_app_file_manager").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fm_new_folder_button").assertIsDisplayed()

        // Click Show Desktop to minimize all open windows
        composeRule.onNodeWithTag("bottom_dock_show_desktop").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("fm_new_folder_button").fetchSemanticsNodes().size)

        // Click Show Desktop again to restore windows
        composeRule.onNodeWithTag("bottom_dock_show_desktop").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fm_new_folder_button").assertIsDisplayed()
    }

    @Test
    fun start_menu_opens_and_launches_software_center() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("xfce_start_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_menu_search_input").performTextInput("Software")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_menu_app_software_center").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("software_search_input").assertIsDisplayed()
    }

    @Test
    fun settings_optimization_and_orientation_toggles_persist() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("xfce_start_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_menu_search_input").performTextInput("Settings")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_menu_app_settings").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_immersive_toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("settings_touch_mode_toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("orientation_landscape_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val saved = KaliEnvironmentManager(context).savedSessionFlow.first()
            assertFalse(saved.displaySettings.isImmersiveFullscreen)
            assertFalse(saved.displaySettings.isTouchMode)
            assertEquals(OrientationMode.LANDSCAPE, saved.displaySettings.orientationMode)
        }
    }

    @Test
    fun terminal_executes_commands_export_neofetch_and_guards_destructive_actions() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val envManager = KaliEnvironmentManager(context)
            val stage = envManager.initializeWorkspace()
            assertTrue(stage is KaliSetupStage.BootstrapReady || stage is KaliSetupStage.FullRootfsReady)

            val telemetry = SystemTelemetryProvider(context).collect(
                SessionState.RUNNING,
                vncConnected = false,
                setupStage = stage,
                openWindowsCount = 1
            )
            assertTrue(telemetry.ramTotalMb > 0)
            assertTrue(telemetry.cpuCores >= 1)
            assertTrue(telemetry.batteryPercent in 0..100)

            val engine = TerminalEngine(envManager)

            val exportRes = engine.execute("export KALI_V3=active_shell", "/home/kali", setOf("bash"), telemetry)
            assertTrue(exportRes.outputLines.any { it.text.contains("KALI_V3=active_shell") })

            val echoEnvRes = engine.execute("echo \$KALI_V3", "/home/kali", setOf("bash"), telemetry)
            assertTrue(echoEnvRes.outputLines.any { it.text.contains("active_shell") })

            val neoRes = engine.execute("neofetch", "/home/kali", setOf("bash"), telemetry)
            assertTrue(neoRes.outputLines.any { it.text.contains("kali@mobile-pro") })

            val nanoRes = engine.execute("nano Projects/demo_v3.sh", "/home/kali", setOf("bash"), telemetry)
            assertEquals("/home/kali/Projects/demo_v3.sh", nanoRes.requestedEditFile)

            val mkdirRes = engine.execute("mkdir test_lab", "/home/kali", setOf("bash"), telemetry)
            assertEquals("/home/kali", mkdirRes.newVirtualCwd)
            val cdRes = engine.execute("cd test_lab", "/home/kali", setOf("bash"), telemetry)
            assertEquals("/home/kali/test_lab", cdRes.newVirtualCwd)

            engine.execute("touch probe.txt", "/home/kali/test_lab", setOf("bash"), telemetry)
            assertTrue(File(envManager.homeDir, "test_lab/probe.txt").exists())

            val guarded = engine.execute("rm -rf /home/kali/test_lab", "/home/kali", setOf("bash"), telemetry)
            assertNotNull(guarded.requiresConfirmation)
            assertTrue(File(envManager.homeDir, "test_lab/probe.txt").exists())

            engine.execute("rm -rf /home/kali/test_lab", "/home/kali", setOf("bash"), telemetry, confirmedAdministrative = true)
            assertTrue(!File(envManager.homeDir, "test_lab").exists())
        }
    }

    @Test
    fun thunar_file_manager_copy_rename_and_paste_work_on_real_files() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = KaliDesktopViewModel(context.applicationContext as android.app.Application)
        runBlocking {
            vm.envManager.initializeWorkspace()
            val src = File(vm.envManager.homeDir, "thunar_src.txt")
            src.writeText("kali-v3-file-content")

            val entry = LinuxFileEntry(
                name = "thunar_src.txt",
                path = "/home/kali/thunar_src.txt",
                isDirectory = false,
                sizeBytes = src.length(),
                lastModifiedMs = src.lastModified(),
                permissions = "-rw"
            )

            vm.copyFileToClipboard(entry)
            vm.refreshFileBrowser("/home/kali/Documents")
            kotlinx.coroutines.delay(200)
            vm.pasteClipboardToCurrentDir()
            kotlinx.coroutines.delay(250)

            val pasted = File(vm.envManager.homeDir, "Documents/thunar_src.txt")
            assertTrue("Expected copied file in Documents", pasted.exists())
            assertEquals("kali-v3-file-content", pasted.readText())

            vm.renameFileEntry(entry, "thunar_renamed.txt")
            kotlinx.coroutines.delay(250)
            assertTrue(File(vm.envManager.homeDir, "thunar_renamed.txt").exists())

            src.delete()
            File(vm.envManager.homeDir, "thunar_renamed.txt").delete()
            pasted.delete()
        }
    }

    @Test
    fun session_persistence_with_display_settings_and_backup_zip_roundtrip() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val envManager = KaliEnvironmentManager(context)
            envManager.initializeWorkspace()

            val customDisplay = DisplaySettings(
                isImmersiveFullscreen = true,
                isTouchMode = false,
                terminalFontSizeSp = 15.5f,
                desktopScale = 1.25f,
                desktopDpi = 200,
                orientationMode = OrientationMode.LANDSCAPE
            )
            envManager.saveSessionSnapshot(
                language = AppLanguage.EN,
                sessionRunning = true,
                currentWorkspace = 2,
                installedPackages = setOf("bash", "python3", "git"),
                openApps = listOf(KaliAppType.TERMINAL, KaliAppType.FILE_MANAGER),
                displaySettings = customDisplay
            )
            val restored = envManager.savedSessionFlow.first()
            assertEquals(AppLanguage.EN, restored.language)
            assertEquals(2, restored.currentWorkspace)
            assertTrue(restored.installedPackages.contains("python3"))
            assertTrue(restored.openApps.contains(KaliAppType.FILE_MANAGER))
            assertEquals(false, restored.displaySettings.isTouchMode)
            assertEquals(15.5f, restored.displaySettings.terminalFontSizeSp, 0.01f)
            assertEquals(1.25f, restored.displaySettings.desktopScale, 0.01f)
            assertEquals(200, restored.displaySettings.desktopDpi)
            assertEquals(OrientationMode.LANDSCAPE, restored.displaySettings.orientationMode)

            val marker = File(envManager.homeDir, "session_marker.txt")
            marker.writeText("kali-session-ok")

            val backupFile = File(context.cacheDir, "test_backup.zip")
            val exportResult = envManager.exportBackupToUri(Uri.fromFile(backupFile))
            assertTrue(exportResult.isSuccess)
            assertTrue(backupFile.length() > 0)

            marker.delete()
            assertTrue(!marker.exists())
            val restoreResult = envManager.importBackupFromUri(Uri.fromFile(backupFile))
            assertTrue(restoreResult.isSuccess)
            assertTrue(marker.exists())
            assertEquals("kali-session-ok", marker.readText())
            backupFile.delete()
        }
    }

    @Test
    fun language_toggle_switches_ui_cleanly() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("taskbar_language_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("taskbar_language_button").assertIsDisplayed()
    }
}
