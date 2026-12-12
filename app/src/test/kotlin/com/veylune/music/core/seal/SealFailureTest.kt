package com.veylune.music.core.seal

import com.veylune.engine.net.BrowserAgents
import com.veylune.engine.net.Clients
import com.veylune.music.AppGraph
import com.veylune.music.R
import com.veylune.music.feature.about.CrashAdminData
import com.veylune.music.feature.about.CrashHttp
import com.veylune.music.feature.about.CrashSender
import com.veylune.music.feature.account.veylune.AccountApi
import com.veylune.music.feature.account.veylune.AccountException
import com.veylune.music.feature.account.veylune.AccountMessages
import com.veylune.music.feature.account.veylune.AccountProblem
import com.veylune.music.feature.account.veylune.VeyluneLogin
import com.veylune.music.feature.live.LiveConnection
import com.veylune.music.feature.live.RoomCodes
import com.veylune.music.feature.social.Avatars
import com.veylune.music.feature.social.SocialClient
import com.veylune.music.feature.social.SocialErrors
import com.veylune.music.feature.social.SocialException
import com.veylune.music.feature.social.SocialProblem
import com.veylune.music.feature.temu.TemuCodes
import com.veylune.music.feature.update.CheckResult
import com.veylune.music.feature.update.UpdateApi
import com.veylune.music.feature.update.UpdateManifestParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.Call
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

/**
 * A copy of the app that is not recognised (docs/spec/SEAL.md): the APK was re-signed, so the key opens nothing. Every
 * component that uses the server must find that out by itself, send nothing, change nothing on the phone and not
 * crash or loop. The graph given to these calls is an object that was never built: any call that touches it fails the test.
 */
class SealFailureTest {
    private val code = "K7P2QX9M"

    @Before
    fun closed() = SealTestVault.closed()

    @After
    fun reset() {
        SealTestVault.reset()
        BrowserAgents.source = { null }
    }

    /** An [AppGraph] that was never constructed: its fields are null, so touching one throws. */
    private fun untouchedGraph(): AppGraph {
        val unsafe = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null)
        return unsafe.javaClass.getMethod("allocateInstance", Class::class.java).invoke(unsafe, AppGraph::class.java) as AppGraph
    }

    @Test
    fun `the social client sends nothing and wipes nothing`() {
        val graph = untouchedGraph()
        for (auth in listOf(true, false)) {
            val e =
                try {
                    runBlocking { SocialClient.call(graph, "GET", "/v1/users/me", auth = auth) }
                    null
                } catch (e: SocialException) {
                    e
                }
            assertNotNull("auth=$auth", e)
            assertEquals(SocialProblem.UNKNOWN_COPY, e!!.problem)
            assertEquals("no HTTP status: nothing was sent", 0, e.status)
        }
        // the same for a photo upload
        try {
            runBlocking { SocialClient.callBytes(graph, "PUT", "/v1/users/me/avatar", ByteArray(3), "image/jpeg") }
            fail("a closed vault sends nothing")
        } catch (e: SocialException) {
            assertEquals(SocialProblem.UNKNOWN_COPY, e.problem)
        }
        assertEquals("a calm one-line message", R.string.seal_short, SocialErrors.message(SocialProblem.UNKNOWN_COPY))
        assertEquals("no quiet period is started", 0L, SocialClient.quietUntilMs)
    }

    @Test
    fun `the account calls stop before the identity is read`() {
        try {
            runBlocking { AccountApi.me(untouchedGraph()) }
            fail("a closed vault sends nothing")
        } catch (e: AccountException) {
            assertEquals(AccountProblem.UNKNOWN_COPY, e.problem)
        }
        assertEquals(R.string.seal_short, AccountMessages.of(AccountProblem.UNKNOWN_COPY))
        assertEquals(R.string.seal_short, AccountMessages.signIn(AccountProblem.UNKNOWN_COPY))
        assertFalse("no sign-in button without the Google client id", VeyluneLogin.enabled)
    }

    @Test
    fun `the live socket stops once and does not try again`() {
        val graph = untouchedGraph()
        repeat(3) { LiveConnection.hold(graph, "seal-test-$it") }
        val stop = runBlocking { withTimeout(5_000) { LiveConnection.stopped.first { it != null } } }
        assertEquals(LiveConnection.Stop.UNKNOWN_COPY, stop)
        assertEquals("no connection attempt, no retry", LiveConnection.Status.OFF, LiveConnection.status.value)
        repeat(3) { LiveConnection.release("seal-test-$it") }
    }

    @Test
    fun `the update check asks nothing`() {
        val asked = ArrayList<String>()
        val client = Call.Factory { request -> asked += request.url.toString(); error("a closed vault must not reach the network") }
        val api = UpdateApi(client, "https://example.invalid", "com.veylune.music.preview", "agent")
        assertEquals(CheckResult.Unavailable, api.check())
        assertEquals(CheckResult.Unavailable, api.check("\"etag\""))
        assertNull(api.latestUrl())
        assertTrue(asked.isEmpty())
        assertNull(UpdateManifestParser.apkUrl("https://example.invalid", "com.veylune.music.preview", 549))
        assertNull("a manifest cannot be trusted without the route of its APK", UpdateManifestParser.parse("""{"code":549,"name":"x","size":10,"sha256":"${"a".repeat(64)}"}""", "https://example.invalid", "com.veylune.music.preview"))
    }

    @Test
    fun `the crash report has no address`() {
        assertNull(CrashHttp.transport())
        assertNull(CrashSender.url("https://example.invalid"))
        assertNull(CrashAdminData.listPath(null))
        assertNull(CrashAdminData.listPath(12L, 30))
        assertNull(CrashAdminData.deletePath(7L))
    }

    @Test
    fun `no profile photo is loaded from a server nobody can name`() {
        assertNull(Avatars.clean("/v1/avatars/u_1.jpg"))
        assertNull(Avatars.clean("https://veylune.invalid/v1/avatars/u_1.jpg?v=3"))
        assertNull(Avatars.clean(null))
    }

    @Test
    fun `invite links keep the app link and drop the server's`() {
        assertEquals("veylune://temu/$code", TemuCodes.link(code))
        assertEquals("veylune://room/$code", RoomCodes.link(code))
        assertEquals(code, TemuCodes.fromLink("veylune://temu/$code"))
        assertEquals(code, RoomCodes.fromLink("VEYLUNE://room/${code.lowercase()}"))
        assertNull(TemuCodes.fromLink("https://veylune.invalid/t/$code"))
        assertNull(RoomCodes.fromLink("https://veylune.invalid/r/$code"))
        assertEquals(code, TemuCodes.findIn("Gabung ke Titik Temu: veylune://temu/$code"))
        assertNull(TemuCodes.findIn("Gabung ke Titik Temu: https://veylune.invalid/t/$code"))
        assertEquals(code, RoomCodes.findIn("Dengar bersama: veylune://room/$code"))
        assertNull(RoomCodes.findIn("Dengar bersama: https://veylune.invalid/r/$code"))
        // the bare code still works: it needs no server to be read
        assertEquals(code, TemuCodes.parse(" k7p2-qx9m "))
    }

    @Test
    fun `the engine falls back to a plain browser prefix and keeps working`() {
        BrowserAgents.source = Sealed::get
        assertEquals(BrowserAgents.GENERIC, Clients.WEB_MUSIC.userAgent)
        assertEquals(BrowserAgents.GENERIC, Clients.WEB.userAgent)
        assertEquals(BrowserAgents.GENERIC, com.veylune.engine.spotify.SpotifyClient.DESKTOP_UA)
        // the playback clients carry their own user agents, which are not sealed
        assertTrue(Clients.IOS_PRODUCER.userAgent.startsWith("com.google.ios"))
        // and the open vault gives the real strings, read at the moment of the request
        SealTestVault.open()
        assertTrue(Clients.WEB_MUSIC.userAgent.contains("Chrome/140.0.0.0"))
        assertTrue(com.veylune.engine.spotify.SpotifyClient.DESKTOP_UA.contains("Chrome/142.0.0.0"))
    }

    @Test
    fun `every component together raise one notice`() {
        runBlocking { runCatching { SocialClient.call(untouchedGraph(), "GET", "/v1/users/me") } }
        assertTrue(SealNotice.visible.value)
        SealNotice.answer()
        runBlocking { runCatching { SocialClient.call(untouchedGraph(), "GET", "/v1/users/me") } }
        CrashHttp.transport()
        assertFalse("one alert per process", SealNotice.visible.value)
    }
}
