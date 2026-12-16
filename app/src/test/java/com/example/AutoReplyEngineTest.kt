package com.example

import com.example.data.local.CachedAutoReplyConfig
import com.example.data.model.TicketCategory
import com.example.service.AutoReplyEngine
import com.example.util.ExternalIntents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoReplyEngineTest {

    private val defaultConfig = CachedAutoReplyConfig(
        businessName = "Skynet Broadband Network",
        whatsappNumber = "01712345678",
        paymentNumber = "01712345678 (bKash)",
        installationFee = 2000L
    )

    @Test
    fun firstGreetingReturnsFullMenuWithoutTicketCreation() {
        val decision = AutoReplyEngine.evaluateMessage("রাহিম", "Hi", defaultConfig)
        assertTrue(decision.replyText.contains("Skynet Broadband Network"))
        assertTrue(decision.replyText.contains("*1*"))
        assertTrue(decision.replyText.contains("*2*"))
        assertNull(decision.capturedTicketCategory)
    }

    @Test
    fun optionOneReturnsPackagesAndInstallationFee() {
        val decision = AutoReplyEngine.evaluateMessage("করিম", "1", defaultConfig)
        assertTrue(decision.replyText.contains("৫০০ টাকা"))
        assertTrue(decision.replyText.contains("৮০০ টাকা"))
        assertTrue(decision.replyText.contains("১০০০ টাকা"))
        assertTrue(decision.replyText.contains("2000 টাকা"))
    }

    @Test
    fun issueMessageCapturesSupportTicket() {
        val decision = AutoReplyEngine.evaluateMessage("রাহিম", "মিরপুর ১০ রাউটারে লাল বাতি জ্বলছে", defaultConfig)
        assertEquals(TicketCategory.ISSUE, decision.capturedTicketCategory)
        assertTrue(decision.replyText.contains("Skynet Broadband Network"))
    }

    @Test
    fun optionThreeCapturesNewConnectionLead() {
        val decision = AutoReplyEngine.evaluateMessage("সাকিব", "3", defaultConfig)
        assertEquals(TicketCategory.NEW_CONNECTION, decision.capturedTicketCategory)
        assertTrue(decision.replyText.contains("2000 টাকা"))
    }

    @Test
    fun optionFourIncludesPaymentNumberAndCapturesBillingTicket() {
        val decision = AutoReplyEngine.evaluateMessage("জামাল", "4", defaultConfig)
        assertEquals(TicketCategory.BILLING, decision.capturedTicketCategory)
        assertTrue(decision.replyText.contains("01712345678 (bKash)"))
    }

    @Test
    fun bangladeshWhatsAppNumberNormalizesCorrectly() {
        assertEquals("8801712345678", ExternalIntents.normalizeBdWhatsAppNumber("01712-345678"))
        assertEquals("8801712345678", ExternalIntents.normalizeBdWhatsAppNumber("+8801712345678"))
    }

    @Test
    fun closingMessageAsksForPoliteFeedbackRating() {
        val decision = AutoReplyEngine.evaluateMessage("সুমি", "সমস্যা ঠিক হয়েছে, ধন্যবাদ", defaultConfig)
        assertTrue(decision.replyText.contains("ধন্যবাদ"))
        assertTrue(decision.replyText.contains("১ থেকে ৫"))
        assertNull(decision.capturedTicketCategory)
    }

    @Test
    fun numericFeedbackIsCapturedAsRating() {
        val decision = AutoReplyEngine.evaluateMessage("সুমি", "5", defaultConfig)
        assertEquals(5, decision.capturedFeedbackRating)
        assertTrue(decision.replyText.contains("৫ স্টার"))
    }

    @Test
    fun longFreeTextUsesAiFallbackButKeywordAndGreetingDoNot() {
        assertTrue(AutoReplyEngine.evaluateMessage("রাহিম", "আমার বাসায় কি আপনাদের লাইন আছে জানতে চাই", defaultConfig).useAiFallback)
        assertEquals(false, AutoReplyEngine.evaluateMessage("রাহিম", "Hi", defaultConfig).useAiFallback)
        assertEquals(false, AutoReplyEngine.evaluateMessage("রাহিম", "1", defaultConfig).useAiFallback)
        assertEquals(false, AutoReplyEngine.evaluateMessage("রাহিম", "মিরপুর ১০ রাউটারে লাল বাতি জ্বলছে", defaultConfig).useAiFallback)
    }
}
