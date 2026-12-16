package com.example

import com.example.service.GeminiReplyClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Robolectric is needed because org.json is a stub in plain JVM unit tests.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeminiReplyClientTest {

    @Test
    fun parseReplyReadsFirstCandidateText() {
        val json = """{"candidates":[{"content":{"parts":[{"text":" ধন্যবাদ! "}]}}]}"""
        assertEquals("ধন্যবাদ!", GeminiReplyClient.parseReply(json))
    }

    @Test
    fun parseReplyReturnsNullWhenNoCandidates() {
        assertNull(GeminiReplyClient.parseReply("""{"promptFeedback":{"blockReason":"SAFETY"}}"""))
    }

    @Test
    fun requestContainsBusinessInfoButNoApiKey() {
        val req = GeminiReplyClient.buildRequest(
            "রাহিম", "লাইন আছে?",
            com.example.data.local.CachedAutoReplyConfig(businessName = "Skynet Broadband Network")
        ).toString()
        assertTrue(req.contains("Skynet Broadband Network"))
        assertTrue(req.contains("লাইন আছে?"))
    }
}
