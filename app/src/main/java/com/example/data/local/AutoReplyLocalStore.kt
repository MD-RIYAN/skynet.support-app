package com.example.data.local

import android.content.Context
import com.example.data.model.AutoReplyLogEntry
import com.example.data.model.IspPackage
import com.example.data.model.PendingCapturedTicket
import com.example.data.model.TeamWorkspace
import org.json.JSONArray
import org.json.JSONObject

data class CachedAutoReplyConfig(
    val businessName: String = TeamWorkspace.DEFAULT_BUSINESS_NAME,
    val whatsappNumber: String = "",
    val paymentNumber: String = "",
    val welcomeMessage: String = TeamWorkspace.DEFAULT_WELCOME_MESSAGE,
    val packageReplyMessage: String = TeamWorkspace.DEFAULT_PACKAGE_REPLY,
    val issueReplyMessage: String = TeamWorkspace.DEFAULT_ISSUE_REPLY,
    val newConnectionReplyMessage: String = TeamWorkspace.DEFAULT_NEW_CONNECTION_REPLY,
    val billingReplyMessage: String = TeamWorkspace.DEFAULT_BILLING_REPLY,
    val callbackReplyMessage: String = TeamWorkspace.DEFAULT_CALLBACK_REPLY,
    val closingReplyMessage: String = TeamWorkspace.DEFAULT_CLOSING_REPLY,
    val feedbackReplyMessage: String = TeamWorkspace.DEFAULT_FEEDBACK_REPLY,
    val autoReplyEnabled: Boolean = true,
    val replyWhatsAppBusiness: Boolean = true,
    val replyWhatsAppPersonal: Boolean = false,
    val cooldownSeconds: Long = 30L,
    val installationFee: Long = 2000L,
    val packageSummaryLines: List<String> = listOf(
        "• ২০ Mbps — ৫০০ টাকা/মাস",
        "• ৩০ Mbps — ৮০০ টাকা/মাস",
        "• ৫০ Mbps — ১০০০ টাকা/মাস"
    )
)

class AutoReplyLocalStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveConfig(workspace: TeamWorkspace, packages: List<IspPackage>) {
        val activePkgs = packages.filter { it.active }.sortedBy { it.priceBdt }
        val pkgLines = if (activePkgs.isEmpty()) {
            listOf(
                "• ২০ Mbps — ৫০০ টাকা/মাস",
                "• ৩০ Mbps — ৮০০ টাকা/মাস",
                "• ৫০ Mbps — ১০০০ টাকা/মাস"
            )
        } else {
            activePkgs.map { "• ${it.speedMbps} Mbps (${it.name}) — ${it.priceBdt} টাকা/মাস" }
        }
        val pkgJson = JSONArray(pkgLines).toString()
        prefs.edit()
            .putString(KEY_BUSINESS_NAME, workspace.businessName)
            .putString(KEY_WHATSAPP_NUMBER, workspace.whatsappNumber)
            .putString(KEY_PAYMENT_NUMBER, workspace.paymentNumber)
            .putString(KEY_WELCOME_MESSAGE, workspace.welcomeMessage)
            .putString(KEY_PACKAGE_REPLY, workspace.packageReplyMessage)
            .putString(KEY_ISSUE_REPLY, workspace.issueReplyMessage)
            .putString(KEY_NEW_CONNECTION_REPLY, workspace.newConnectionReplyMessage)
            .putString(KEY_BILLING_REPLY, workspace.billingReplyMessage)
            .putString(KEY_CALLBACK_REPLY, workspace.callbackReplyMessage)
            .putString(KEY_CLOSING_REPLY, workspace.closingReplyMessage)
            .putString(KEY_FEEDBACK_REPLY, workspace.feedbackReplyMessage)
            .putBoolean(KEY_AUTO_REPLY_ENABLED, workspace.autoReplyEnabled)
            .putBoolean(KEY_REPLY_WA_BUSINESS, workspace.replyWhatsAppBusiness)
            .putBoolean(KEY_REPLY_WA_PERSONAL, workspace.replyWhatsAppPersonal)
            .putLong(KEY_COOLDOWN_SECONDS, workspace.cooldownSeconds)
            .putLong(KEY_INSTALLATION_FEE, workspace.installationFee)
            .putString(KEY_PACKAGE_LINES, pkgJson)
            .apply()
    }

    fun loadConfig(): CachedAutoReplyConfig {
        val rawLines = prefs.getString(KEY_PACKAGE_LINES, null)
        val parsedLines = if (rawLines.isNullOrBlank()) {
            CachedAutoReplyConfig().packageSummaryLines
        } else {
            try {
                val arr = JSONArray(rawLines)
                (0 until arr.length()).map { arr.getString(it) }
            } catch (_: Exception) {
                CachedAutoReplyConfig().packageSummaryLines
            }
        }
        return CachedAutoReplyConfig(
            businessName = prefs.getString(KEY_BUSINESS_NAME, TeamWorkspace.DEFAULT_BUSINESS_NAME)
                ?: TeamWorkspace.DEFAULT_BUSINESS_NAME,
            whatsappNumber = prefs.getString(KEY_WHATSAPP_NUMBER, "") ?: "",
            paymentNumber = prefs.getString(KEY_PAYMENT_NUMBER, "") ?: "",
            welcomeMessage = prefs.getString(KEY_WELCOME_MESSAGE, TeamWorkspace.DEFAULT_WELCOME_MESSAGE)
                ?: TeamWorkspace.DEFAULT_WELCOME_MESSAGE,
            packageReplyMessage = prefs.getString(KEY_PACKAGE_REPLY, TeamWorkspace.DEFAULT_PACKAGE_REPLY)
                ?: TeamWorkspace.DEFAULT_PACKAGE_REPLY,
            issueReplyMessage = prefs.getString(KEY_ISSUE_REPLY, TeamWorkspace.DEFAULT_ISSUE_REPLY)
                ?: TeamWorkspace.DEFAULT_ISSUE_REPLY,
            newConnectionReplyMessage = prefs.getString(KEY_NEW_CONNECTION_REPLY, TeamWorkspace.DEFAULT_NEW_CONNECTION_REPLY)
                ?: TeamWorkspace.DEFAULT_NEW_CONNECTION_REPLY,
            billingReplyMessage = prefs.getString(KEY_BILLING_REPLY, TeamWorkspace.DEFAULT_BILLING_REPLY)
                ?: TeamWorkspace.DEFAULT_BILLING_REPLY,
            callbackReplyMessage = prefs.getString(KEY_CALLBACK_REPLY, TeamWorkspace.DEFAULT_CALLBACK_REPLY)
                ?: TeamWorkspace.DEFAULT_CALLBACK_REPLY,
            closingReplyMessage = prefs.getString(KEY_CLOSING_REPLY, TeamWorkspace.DEFAULT_CLOSING_REPLY)
                ?: TeamWorkspace.DEFAULT_CLOSING_REPLY,
            feedbackReplyMessage = prefs.getString(KEY_FEEDBACK_REPLY, TeamWorkspace.DEFAULT_FEEDBACK_REPLY)
                ?: TeamWorkspace.DEFAULT_FEEDBACK_REPLY,
            autoReplyEnabled = prefs.getBoolean(KEY_AUTO_REPLY_ENABLED, true),
            replyWhatsAppBusiness = prefs.getBoolean(KEY_REPLY_WA_BUSINESS, true),
            replyWhatsAppPersonal = prefs.getBoolean(KEY_REPLY_WA_PERSONAL, false),
            cooldownSeconds = prefs.getLong(KEY_COOLDOWN_SECONDS, 30L),
            installationFee = prefs.getLong(KEY_INSTALLATION_FEE, 2000L),
            packageSummaryLines = parsedLines
        )
    }

    @Synchronized
    fun canReplyToSender(senderKey: String, nowMillis: Long, cooldownSeconds: Long): Boolean {
        val mapJson = prefs.getString(KEY_COOLDOWNS, "{}") ?: "{}"
        return try {
            val obj = JSONObject(mapJson)
            val lastReply = obj.optLong(senderKey, 0L)
            (nowMillis - lastReply) >= cooldownSeconds * 1000L
        } catch (_: Exception) {
            true
        }
    }

    @Synchronized
    fun recordSenderReplyTime(senderKey: String, nowMillis: Long) {
        val mapJson = prefs.getString(KEY_COOLDOWNS, "{}") ?: "{}"
        val obj = try {
            JSONObject(mapJson)
        } catch (_: Exception) {
            JSONObject()
        }
        obj.put(senderKey, nowMillis)
        // Keep cooldown map bounded
        if (obj.length() > 100) {
            val keys = obj.keys()
            if (keys.hasNext()) obj.remove(keys.next())
        }
        prefs.edit().putString(KEY_COOLDOWNS, obj.toString()).apply()
    }

    @Synchronized
    fun appendLog(entry: AutoReplyLogEntry) {
        val current = getLogs().toMutableList()
        current.add(0, entry)
        val trimmed = current.take(40)
        val arr = JSONArray()
        trimmed.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("senderName", item.senderName)
                    put("incomingMessage", item.incomingMessage)
                    put("sentReply", item.sentReply)
                    put("sourceApp", item.sourceApp)
                    put("timestampMillis", item.timestampMillis)
                }
            )
        }
        prefs.edit()
            .putString(KEY_LOGS, arr.toString())
            .putLong(KEY_TOTAL_REPLIES, prefs.getLong(KEY_TOTAL_REPLIES, 0L) + 1L)
            .apply()
    }

    fun getLogs(): List<AutoReplyLogEntry> {
        val raw = prefs.getString(KEY_LOGS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                AutoReplyLogEntry(
                    id = obj.optString("id"),
                    senderName = obj.optString("senderName"),
                    incomingMessage = obj.optString("incomingMessage"),
                    sentReply = obj.optString("sentReply"),
                    sourceApp = obj.optString("sourceApp"),
                    timestampMillis = obj.optLong("timestampMillis")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getTotalReplyCount(): Long = prefs.getLong(KEY_TOTAL_REPLIES, 0L)

    @Synchronized
    fun clearLogs() {
        prefs.edit()
            .putString(KEY_LOGS, "[]")
            .putLong(KEY_TOTAL_REPLIES, 0L)
            .apply()
    }

    @Synchronized
    fun enqueuePendingTicket(ticket: PendingCapturedTicket) {
        val current = getPendingTickets().toMutableList()
        current.add(ticket)
        savePendingTickets(current)
    }

    @Synchronized
    fun getPendingTickets(): List<PendingCapturedTicket> {
        val raw = prefs.getString(KEY_PENDING_TICKETS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                PendingCapturedTicket(
                    id = obj.optString("id"),
                    customerName = obj.optString("customerName"),
                    customerPhone = obj.optString("customerPhone"),
                    area = obj.optString("area"),
                    issueSummary = obj.optString("issueSummary"),
                    category = obj.optString("category"),
                    timestampMillis = obj.optLong("timestampMillis"),
                    feedbackRating = obj.optInt("feedbackRating", 0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun removePendingTickets(ids: Set<String>) {
        val remaining = getPendingTickets().filterNot { it.id in ids }
        savePendingTickets(remaining)
    }

    private fun savePendingTickets(list: List<PendingCapturedTicket>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("customerName", item.customerName)
                    put("customerPhone", item.customerPhone)
                    put("area", item.area)
                    put("issueSummary", item.issueSummary)
                    put("category", item.category)
                    put("timestampMillis", item.timestampMillis)
                    put("feedbackRating", item.feedbackRating)
                }
            )
        }
        prefs.edit().putString(KEY_PENDING_TICKETS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "skynet_autoreply_store"
        private const val KEY_BUSINESS_NAME = "business_name"
        private const val KEY_WHATSAPP_NUMBER = "whatsapp_number"
        private const val KEY_PAYMENT_NUMBER = "payment_number"
        private const val KEY_WELCOME_MESSAGE = "welcome_message"
        private const val KEY_PACKAGE_REPLY = "package_reply_message"
        private const val KEY_ISSUE_REPLY = "issue_reply_message"
        private const val KEY_NEW_CONNECTION_REPLY = "new_connection_reply_message"
        private const val KEY_BILLING_REPLY = "billing_reply_message"
        private const val KEY_CALLBACK_REPLY = "callback_reply_message"
        private const val KEY_CLOSING_REPLY = "closing_reply_message"
        private const val KEY_FEEDBACK_REPLY = "feedback_reply_message"
        private const val KEY_AUTO_REPLY_ENABLED = "auto_reply_enabled"
        private const val KEY_REPLY_WA_BUSINESS = "reply_wa_business"
        private const val KEY_REPLY_WA_PERSONAL = "reply_wa_personal"
        private const val KEY_COOLDOWN_SECONDS = "cooldown_seconds"
        private const val KEY_INSTALLATION_FEE = "installation_fee"
        private const val KEY_PACKAGE_LINES = "package_lines"
        private const val KEY_COOLDOWNS = "cooldowns_json"
        private const val KEY_LOGS = "reply_logs_json"
        private const val KEY_TOTAL_REPLIES = "total_replies"
        private const val KEY_PENDING_TICKETS = "pending_tickets_json"
    }
}
