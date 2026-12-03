package com.sirdeku.mikasa.braincore

import com.sirdeku.mikasa.braincore.model.AppMode
import com.sirdeku.mikasa.braincore.model.IntentType
import com.sirdeku.mikasa.braincore.model.ToolPermission
import com.sirdeku.mikasa.braincore.model.ToolResult
import com.sirdeku.mikasa.braincore.model.ToolStatus
import com.sirdeku.mikasa.braincore.tools.MikasaTool
import com.sirdeku.mikasa.braincore.tools.ToolRegistry
import com.sirdeku.mikasa.data.prefs.MikasaSettings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReasoningEngineTest {

    private val engine = ReasoningEngine()

    @Test
    fun detectsHindiNoteCommand() {
        assertEquals(IntentType.NOTE, engine.detectIntent("नोट: कल का प्लान लिखो"))
    }

    @Test
    fun detectsTaskCommand() {
        assertEquals(IntentType.TASK, engine.detectIntent("task: report bhejna hai"))
    }

    @Test
    fun detectsPreferenceStatement() {
        assertEquals(IntentType.MEMORY, engine.detectIntent("remember that mujhe pizza pasand nahi"))
    }

    @Test
    fun detectsTimeQuery() {
        assertEquals(IntentType.TIME, engine.detectIntent("samay kya hua"))
    }

    @Test
    fun unknownTextIsNotGuessed() {
        assertEquals(IntentType.UNKNOWN, engine.detectIntent("write me an essay about the ocean"))
    }

    @Test
    fun payloadStripsCommandPrefix() {
        assertEquals("कल का प्लान लिखो", engine.payload(IntentType.NOTE, "नोट: कल का प्लान लिखो"))
    }

    @Test
    fun unknownModeAnswerAdmitsNoModel() {
        val reply = engine.respond(IntentType.UNKNOWN, emptyList(), emptyList(), "en", false)
        assertTrue(reply.contains("No local model"))
    }
}

class ModelRouterTest {

    private val router = ModelRouter()

    @Test
    fun defaultsToOffline() {
        assertEquals(AppMode.OFFLINE, router.route(MikasaSettings(), localModelInstalled = false))
    }

    @Test
    fun localModelWinsWhenInstalled() {
        assertEquals(AppMode.LOCAL_AI, router.route(MikasaSettings(), localModelInstalled = true))
    }

    @Test
    fun cloudRequiresProviderAndKey() {
        val settings = MikasaSettings(cloudEnabled = true, cloudProvider = "example", cloudKeyConfigured = false)
        assertEquals(AppMode.OFFLINE, router.route(settings, localModelInstalled = false))
    }

    @Test
    fun cloudIsUsedOnlyWhenFullyConfigured() {
        val settings = MikasaSettings(cloudEnabled = true, cloudProvider = "example", cloudKeyConfigured = true)
        assertEquals(AppMode.CLOUD_AI, router.route(settings, localModelInstalled = true))
    }
}

class VerificationEngineTest {

    private val verification = VerificationEngine()

    @Test
    fun blankSuccessIsDowngraded() {
        val result = verification.verify(ToolResult(ToolStatus.SUCCESS, ""))
        assertEquals(ToolStatus.FAILED, result.status)
    }

    @Test
    fun evidenceKeepsSuccess() {
        val result = verification.verify(ToolResult(ToolStatus.SUCCESS, "Note saved"))
        assertEquals(ToolStatus.SUCCESS, result.status)
    }
}

class PrivacyEngineTest {

    private val privacy = PrivacyEngine()

    @Test
    fun cloudDeniedWhenDisabled() {
        assertFalse(privacy.mayUseCloud(MikasaSettings(), carriesPrivateMemory = false))
    }

    @Test
    fun memoryBlockedFromCloudWithoutConsent() {
        val settings = MikasaSettings(cloudEnabled = true, cloudProvider = "p", cloudKeyConfigured = true)
        assertFalse(privacy.mayUseCloud(settings, carriesPrivateMemory = true))
    }
}

class ToolRegistryTest {

    private class FakeTool(private val result: ToolResult) : MikasaTool {
        override val name = "fake.action"
        override val description = "Fake tool for tests"
        override val inputSchema = mapOf("text" to "string")
        override val permission = ToolPermission.USER_CONFIRMATION
        override suspend fun execute(args: Map<String, String>) = result
    }

    @Test
    fun confirmationIsRequiredBeforeExecution() = runBlocking {
        val audits = mutableListOf<String>()
        val registry = ToolRegistry { _, _, outcome, _ -> audits.add(outcome) }
        registry.register(FakeTool(ToolResult(ToolStatus.SUCCESS, "done")))

        val blocked = registry.execute("fake.action", mapOf("text" to "x"), userConfirmed = false)
        assertEquals(ToolStatus.NEEDS_PERMISSION, blocked.status)
        assertTrue(audits.contains("NEEDS_PERMISSION"))

        val allowed = registry.execute("fake.action", mapOf("text" to "x"), userConfirmed = true)
        assertEquals(ToolStatus.SUCCESS, allowed.status)
    }

    @Test
    fun missingInputIsRejectedBeforeHandlerRuns() = runBlocking {
        val registry = ToolRegistry { _, _, _, _ -> }
        registry.register(FakeTool(ToolResult(ToolStatus.SUCCESS, "done")))
        val result = registry.execute("fake.action", emptyMap(), userConfirmed = true)
        assertEquals(ToolStatus.FAILED, result.status)
    }

    @Test
    fun unknownToolFails() = runBlocking {
        val registry = ToolRegistry { _, _, _, _ -> }
        val result = registry.execute("missing.tool", emptyMap(), userConfirmed = true)
        assertEquals(ToolStatus.FAILED, result.status)
    }
}
