package com.example

import android.content.Context
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.kali.AppLanguage
import com.example.kali.KaliAppType
import com.example.kali.KaliEnvironmentManager
import com.example.kali.KaliSetupStage
import com.example.kali.SessionState
import com.example.kali.SystemTelemetryProvider
import com.example.kali.TerminalEngine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
    fun xfce_desktop_renders_taskbar_start_menu_and_terminal() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("xfce_start_menu_button").assertIsDisplayed()
        composeRule.onNodeWithTag("taskbar_language_button").assertIsDisplayed()
        composeRule.onNodeWithTag("terminal_command_input").assertIsDisplayed()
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
    fun terminal_executes_commands_and_guards_destructive_actions() {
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

            val engine = TerminalEngine(envManager)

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
    fun session_persistence_and_backup_zip_roundtrip() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val envManager = KaliEnvironmentManager(context)
            envManager.initializeWorkspace()

            envManager.saveSessionSnapshot(
                language = AppLanguage.EN,
                sessionRunning = true,
                currentWorkspace = 2,
                installedPackages = setOf("bash", "python3", "git"),
                openApps = listOf(KaliAppType.TERMINAL, KaliAppType.FILE_MANAGER)
            )
            val restored = envManager.savedSessionFlow.first()
            assertEquals(AppLanguage.EN, restored.language)
            assertEquals(2, restored.currentWorkspace)
            assertTrue(restored.installedPackages.contains("python3"))
            assertTrue(restored.openApps.contains(KaliAppType.FILE_MANAGER))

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
        composeRule.onNodeWithTag("taskbar_language_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("taskbar_language_button").assertIsDisplayed()
    }
}
