package com.example.service

import android.app.Notification
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.data.local.AutoReplyLocalStore
import com.example.data.model.AutoReplyLogEntry
import com.example.data.model.PendingCapturedTicket
import com.example.data.model.TicketCategory
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class WhatsAppAutoReplyService : NotificationListenerService() {

    private lateinit var localStore: AutoReplyLocalStore
    // Single thread: Gemini needs the network, and replies must stay in order (cooldown check).
    private lateinit var worker: ExecutorService

    override fun onCreate() {
        super.onCreate()
        localStore = AutoReplyLocalStore(applicationContext)
        worker = Executors.newSingleThreadExecutor()
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg != PKG_WHATSAPP_BUSINESS && pkg != PKG_WHATSAPP_PERSONAL) return

        val notification = sbn.notification ?: return
        // Ignore group summaries and ongoing notifications (e.g., WhatsApp Web / backup progress)
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        val config = localStore.loadConfig()
        if (!config.autoReplyEnabled) return
        if (pkg == PKG_WHATSAPP_BUSINESS && !config.replyWhatsAppBusiness) return
        if (pkg == PKG_WHATSAPP_PERSONAL && !config.replyWhatsAppPersonal) return

        val content = extractWhatsAppNotificationContent(notification) ?: return
        val senderName = content.senderName
        val messageText = content.messageText
        if (isIgnoredSystemMessage(senderName, messageText)) return

        val replyAction = findReplyAction(notification) ?: return
        val remoteInputs = replyAction.remoteInputs
            ?.filter { it.allowFreeFormInput }
            ?.toTypedArray()
            ?: return
        if (remoteInputs.isEmpty()) return

        worker.execute {
            try {
                handleMessage(pkg, senderName, messageText, replyAction, remoteInputs, config)
            } catch (e: Exception) {
                Log.e(TAG, "Auto reply failed", e)
            }
        }
    }

    private fun handleMessage(
        pkg: String,
        senderName: String,
        messageText: String,
        replyAction: Notification.Action,
        remoteInputs: Array<RemoteInput>,
        config: com.example.data.local.CachedAutoReplyConfig
    ) {
        val now = System.currentTimeMillis()
        val senderKey = "${pkg}_$senderName"
        if (!localStore.canReplyToSender(senderKey, now, config.cooldownSeconds)) {
            return
        }

        val ruleDecision = AutoReplyEngine.evaluateMessage(senderName, messageText, config)
        val aiReply = if (ruleDecision.useAiFallback) {
            GeminiReplyClient.generateReply(senderName, messageText, config)
        } else {
            null
        }
        val decision = if (aiReply != null) ruleDecision.copy(replyText = aiReply) else ruleDecision

        val sent = sendNotificationReply(replyAction, remoteInputs, decision.replyText)
        if (sent) {
            localStore.recordSenderReplyTime(senderKey, now)
            val appLabel = if (pkg == PKG_WHATSAPP_BUSINESS) "WhatsApp Business" else "WhatsApp"
            localStore.appendLog(
                AutoReplyLogEntry(
                    id = UUID.randomUUID().toString(),
                    senderName = senderName,
                    incomingMessage = messageText,
                    sentReply = decision.replyText,
                    sourceApp = appLabel,
                    timestampMillis = now
                )
            )
            if (decision.capturedTicketCategory != null && !decision.capturedSummary.isNullOrBlank()) {
                val phoneGuess = extractPhoneFromText("$senderName $messageText")
                localStore.enqueuePendingTicket(
                    PendingCapturedTicket(
                        id = UUID.randomUUID().toString(),
                        customerName = senderName.take(80),
                        customerPhone = phoneGuess,
                        area = "",
                        issueSummary = decision.capturedSummary.take(500),
                        category = decision.capturedTicketCategory.name,
                        timestampMillis = now
                    )
                )
            }
            if (decision.capturedFeedbackRating != null) {
                localStore.enqueuePendingTicket(
                    PendingCapturedTicket(
                        id = UUID.randomUUID().toString(),
                        customerName = senderName.take(80),
                        customerPhone = extractPhoneFromText("$senderName $messageText"),
                        area = "",
                        issueSummary = "কাস্টমার ফিডব্যাক রেটিং",
                        category = TicketCategory.ISSUE.name,
                        timestampMillis = now,
                        feedbackRating = decision.capturedFeedbackRating
                    )
                )
            }
            sendBroadcast(Intent(ACTION_LOG_UPDATED).setPackage(packageName))
        }
    }

    private fun findReplyAction(notification: Notification): Notification.Action? {
        val actions = notification.actions ?: return null
        return actions.firstOrNull { action ->
            action.remoteInputs?.any { it.allowFreeFormInput } == true &&
                action.actionIntent != null
        }
    }

    private fun sendNotificationReply(
        action: Notification.Action,
        remoteInputs: Array<RemoteInput>,
        replyText: String
    ): Boolean {
        return try {
            val intent = Intent()
            val bundle = Bundle()
            for (input in remoteInputs) {
                bundle.putCharSequence(input.resultKey, replyText)
            }
            RemoteInput.addResultsToIntent(remoteInputs, intent, bundle)
            action.actionIntent.send(this, 0, intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send WhatsApp notification reply", e)
            false
        }
    }

    private fun isIgnoredSystemMessage(sender: String, text: String): Boolean {
        val lowerText = text.lowercase()
        val lowerSender = sender.lowercase()
        return lowerSender == "whatsapp" ||
            lowerSender == "whatsapp business" ||
            lowerText.contains("new messages") ||
            lowerText.contains("checking for new messages") ||
            lowerText.contains("missed voice call") ||
            lowerText.contains("incoming voice call")
    }

    private fun extractPhoneFromText(text: String): String {
        val regex = Regex("""(\+?88)?01[3-9]\d{8}""")
        return regex.find(text)?.value ?: ""
    }

    companion object {
        private const val TAG = "WaAutoReplyService"
        const val PKG_WHATSAPP_BUSINESS = "com.whatsapp.w4b"
        const val PKG_WHATSAPP_PERSONAL = "com.whatsapp"
        const val ACTION_LOG_UPDATED = "com.example.ACTION_AUTO_REPLY_LOG_UPDATED"

        fun isNotificationAccessEnabled(context: Context): Boolean {
            val enabledListeners = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val componentName = ComponentName(context, WhatsAppAutoReplyService::class.java)
            return enabledListeners.contains(componentName.flattenToString()) ||
                enabledListeners.contains(componentName.flattenToShortString())
        }
    }
}

internal data class WhatsAppNotificationContent(
    val senderName: String,
    val messageText: String
)

internal fun extractWhatsAppNotificationContent(notification: Notification): WhatsAppNotificationContent? {
    val extras = notification.extras ?: return null
    val latestMessage = Notification.MessagingStyle.Message.getMessagesFromBundleArray(
        extras.getParcelableArray(Notification.EXTRA_MESSAGES)
    )?.lastOrNull()
    val senderName = extras.getCharSequence(Notification.EXTRA_TITLE)
        ?.toString()
        ?.trim()
        .orEmpty()
        .ifBlank { latestMessage?.sender?.toString()?.trim().orEmpty() }
    val messageText = latestMessage?.text
        ?.toString()
        ?.trim()
        .orEmpty()
        .ifBlank {
            extras.getCharSequence(Notification.EXTRA_TEXT)
                ?.toString()
                ?.trim()
                .orEmpty()
        }
    if (senderName.isBlank() || messageText.isBlank()) return null
    return WhatsAppNotificationContent(senderName, messageText)
}
