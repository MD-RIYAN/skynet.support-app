package com.example

import android.app.Notification
import com.example.service.extractWhatsAppNotificationContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WhatsAppNotificationContentTest {

    @Test
    fun extractsLatestMessagingStyleTextAndConversationTitle() {
        val context = RuntimeEnvironment.getApplication()
        val notification = Notification.Builder(context, "test")
            .setContentTitle("Business customer")
            .setStyle(
                Notification.MessagingStyle("Business")
                    .addMessage(Notification.MessagingStyle.Message("latest message", 1L, "Sender"))
            )
            .build()

        val content = extractWhatsAppNotificationContent(notification)

        assertNotNull(content)
        assertEquals("Business customer", content?.senderName)
        assertEquals("latest message", content?.messageText)
    }

    @Test
    fun fallsBackToNotificationTitleAndText() {
        val context = RuntimeEnvironment.getApplication()
        val notification = Notification.Builder(context, "test")
            .setContentTitle("Business customer")
            .setContentText("Hello")
            .build()

        val content = extractWhatsAppNotificationContent(notification)

        assertNotNull(content)
        assertEquals("Business customer", content?.senderName)
        assertEquals("Hello", content?.messageText)
    }
}
