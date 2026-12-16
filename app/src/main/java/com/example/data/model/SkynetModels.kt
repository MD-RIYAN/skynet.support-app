package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class TeamWorkspace(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val ownerEmail: String = "",
    val memberEmails: List<String> = emptyList(),
    val businessName: String = DEFAULT_BUSINESS_NAME,
    val whatsappNumber: String = "",
    val paymentNumber: String = "",
    val facebookPageUrl: String = "",
    val welcomeMessage: String = DEFAULT_WELCOME_MESSAGE,
    val packageReplyMessage: String = DEFAULT_PACKAGE_REPLY,
    val issueReplyMessage: String = DEFAULT_ISSUE_REPLY,
    val newConnectionReplyMessage: String = DEFAULT_NEW_CONNECTION_REPLY,
    val billingReplyMessage: String = DEFAULT_BILLING_REPLY,
    val callbackReplyMessage: String = DEFAULT_CALLBACK_REPLY,
    val closingReplyMessage: String = DEFAULT_CLOSING_REPLY,
    val feedbackReplyMessage: String = DEFAULT_FEEDBACK_REPLY,
    val autoReplyEnabled: Boolean = true,
    val replyWhatsAppBusiness: Boolean = true,
    val replyWhatsAppPersonal: Boolean = false,
    val cooldownSeconds: Long = 30L,
    val installationFee: Long = 2000L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_BUSINESS_NAME = "Skynet Broadband Network"
        const val DEFAULT_WELCOME_MESSAGE =
            "আসসালামু আলাইকুম! Skynet Broadband Network-এ স্বাগতম। এই মুহূর্তে ফোনে ব্যস্ত থাকায় কল রিসিভ করতে পারছি না। আপনার সুবিধার্থে নিচের নম্বর লিখুন বা সমস্যা সরাসরি লিখে পাঠান:"
        const val DEFAULT_PACKAGE_REPLY = "*{business} — ইন্টারনেট প্যাকেজ তালিকা*\n{packages}\n• নতুন সংযোগ ফি: {installationFee} টাকা (এককালীন)\n\nনতুন সংযোগ নিতে *3* লিখুন অথবা আপনার নাম ও ঠিকানা লিখে পাঠান।"
        const val DEFAULT_ISSUE_REPLY = "ধন্যবাদ {sender}! আপনার ইন্টারনেট সমস্যার তথ্য *{business}* সাপোর্ট সিস্টেমে রেকর্ড করা হয়েছে।\nযদি এলাকা বা ঠিকানা না লিখে থাকেন, অনুগ্রহ করে লিখে দিন। টেকনিশিয়ান দ্রুত আপনার লাইন চেক করে যোগাযোগ করবেন।"
        const val DEFAULT_NEW_CONNECTION_REPLY = "*নতুন ফাইবার সংযোগের তথ্য*\nনতুন সংযোগ চার্জ: {installationFee} টাকা\nমাসিক প্যাকেজসমূহ:\n{packages}\n\nসংযোগ নিতে আপনার *নাম, মোবাইল নম্বর, ঠিকানা এবং পছন্দের প্যাকেজ* লিখে পাঠান। আমরা দ্রুত যোগাযোগ করব।"
        const val DEFAULT_BILLING_REPLY = "*{business} — বিল পেমেন্ট তথ্য*\n{paymentInfo}\n\nবিল পরিশোধের পর অনুগ্রহ করে আপনার নাম/মোবাইল নম্বর এবং ট্রানজেকশন আইডি লিখে পাঠান।"
        const val DEFAULT_CALLBACK_REPLY = "আপনার *জরুরি কলব্যাক অনুরোধ* গ্রহণ করা হয়েছে ({sender})।\n{business}-এর টেকনিশিয়ান ব্যস্ততা শেষ হওয়া মাত্রই আপনাকে কল ব্যাক করবেন।"
        const val DEFAULT_CLOSING_REPLY = "ধন্যবাদ {sender}! আমাদের সেবা আপনার সন্তুষ্টি। 🌟\nঅনুগ্রহ করে আপনার সাম্প্রতিক সাপোর্ট অভিজ্ঞতা ১ থেকে ৫ সংখ্যায় জানান।\n*৫* = চমৎকার | *৪* = ভালো | *৩* = মোটামুটি | *২* = অসন্তুষ্ট | *১* = খুবই অসন্তুষ্ট\nআবারও প্রয়োজন হলে যোগাযোগ করুন—{business} সবসময় পাশে আছে।"
        const val DEFAULT_FEEDBACK_REPLY = "আপনার {rating} স্টার রেটিং পেয়েছে। ধন্যবাদ {sender}!\nআপনার মতামত {business}-এর সাপোর্টকে আরও ভালো করতে সাহায্য করবে।"
    }
}

enum class MemberRole(val labelBn: String) {
    ADMIN("এডমিন"),
    TECHNICIAN("টেকনিশিয়ান");

    companion object {
        fun fromRaw(raw: String): MemberRole =
            entries.firstOrNull { it.name == raw } ?: TECHNICIAN
    }
}

@Keep
@IgnoreExtraProperties
data class TeamMember(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerUid: String = "",
    val memberEmails: List<String> = emptyList(),
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val loginEmail: String = "",
    val photoUrl: String = "",
    val whatsappNumber: String = "",
    val facebookPageUrl: String = "",
    val ratingAverage: Double = 0.0,
    val ratingCount: Long = 0L,
    val ratingTotal: Long = 0L,
    val designation: String = "টেকনিশিয়ান",
    val salary: Long = 0L,
    val promotionStatus: String = "সমীক্ষাধীন",
    val promotionNote: String = "",
    val area: String = "",
    val role: String = MemberRole.TECHNICIAN.name,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class IspPackage(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerUid: String = "",
    val memberEmails: List<String> = emptyList(),
    val name: String = "",
    val speedMbps: Long = 20L,
    val priceBdt: Long = 500L,
    val description: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class TicketCategory(val labelBn: String) {
    ISSUE("ইন্টারনেট সমস্যা"),
    NEW_CONNECTION("নতুন সংযোগ"),
    CALLBACK("কলব্যাক অনুরোধ"),
    BILLING("বিল সংক্রান্ত");

    companion object {
        fun fromRaw(raw: String): TicketCategory =
            entries.firstOrNull { it.name == raw } ?: ISSUE
    }
}

enum class TicketStatus(val labelBn: String) {
    OPEN("নতুন"),
    IN_PROGRESS("কাজ চলছে"),
    RESOLVED("সমাধান হয়েছে");

    companion object {
        fun fromRaw(raw: String): TicketStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class TicketSource(val labelBn: String) {
    WHATSAPP_AUTO("WhatsApp অটো"),
    MANUAL("ম্যানুয়াল");

    companion object {
        fun fromRaw(raw: String): TicketSource =
            entries.firstOrNull { it.name == raw } ?: MANUAL
    }
}

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerUid: String = "",
    val memberEmails: List<String> = emptyList(),
    val customerName: String = "",
    val customerPhone: String = "",
    val area: String = "",
    val issueSummary: String = "",
    val category: String = TicketCategory.ISSUE.name,
    val status: String = TicketStatus.OPEN.name,
    val source: String = TicketSource.MANUAL.name,
    val assignedMemberId: String = "",
    val assignedMemberName: String = "",
    val assignedMemberEmail: String = "",
    val helperMemberIds: List<String> = emptyList(),
    val helperMemberNames: List<String> = emptyList(),
    val helperMemberEmails: List<String> = emptyList(),
    val resolvedMemberIds: List<String> = emptyList(),
    val resolvedMemberNames: List<String> = emptyList(),
    val customerRating: Long = 0L,
    val customerFeedback: String = "",
    @ServerTimestamp val feedbackAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class BillStatus(val labelBn: String) {
    DUE("বকেয়া"),
    PAID("পরিশোধিত");

    companion object {
        fun fromRaw(raw: String): BillStatus =
            entries.firstOrNull { it.name == raw } ?: DUE
    }
}

@Keep
@IgnoreExtraProperties
data class CustomerSubscriber(
    @DocumentId val id: String = "",
    val workspaceId: String = "",
    val ownerUid: String = "",
    val memberEmails: List<String> = emptyList(),
    val name: String = "",
    val phone: String = "",
    val area: String = "",
    val packageName: String = "",
    val monthlyFeeBdt: Long = 500L,
    val billingDay: Long = 5L,
    val billStatus: String = BillStatus.DUE.name,
    val lastRemindedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class PendingCapturedTicket(
    val id: String,
    val customerName: String,
    val customerPhone: String,
    val area: String,
    val issueSummary: String,
    val category: String,
    val timestampMillis: Long,
    val feedbackRating: Int = 0
)

data class AutoReplyLogEntry(
    val id: String,
    val senderName: String,
    val incomingMessage: String,
    val sentReply: String,
    val sourceApp: String,
    val timestampMillis: Long
)
