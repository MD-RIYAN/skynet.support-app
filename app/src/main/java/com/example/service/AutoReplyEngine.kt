package com.example.service

import com.example.data.local.CachedAutoReplyConfig
import com.example.data.model.TicketCategory

data class AutoReplyDecision(
    val replyText: String,
    val capturedTicketCategory: TicketCategory? = null,
    val capturedSummary: String? = null,
    val capturedFeedbackRating: Int? = null,
    /** True when no keyword matched and the message is free text that Gemini may answer. */
    val useAiFallback: Boolean = false
)

object AutoReplyEngine {

    private val packageKeywords = listOf(
        "package", "price", "mbps", "rate", "speed", "plan",
        "প্যাকেজ", "দাম", "টাকা", "রেট", "স্পিড", "কত"
    )
    private val issueTriggerKeywords = listOf(
        "problem", "issue", "complain", "red", "los", "slow", "disconnect", "no net", "router", "onu",
        "সমস্যা", "অভিযোগ", "লাল", "লাইন", "নেট নেই", "স্লো", "বন্ধ", "রাউটার", "ডিসকানেক্ট", "কাটা"
    )
    private val newConnectionKeywords = listOf(
        "new", "connection", "connect", "install", "setup", "নতুন", "সংযোগ", "লাইন নিব", "সংযোগ নিতে"
    )
    private val billingKeywords = listOf(
        "bill", "pay", "payment", "bkash", "nagad", "rocket", "বিল", "পেমেন্ট", "বিকাশ", "নগদ", "রকেট"
    )
    private val callbackKeywords = listOf(
        "call", "urgent", "phone", "কল", "জরুরি", "ফোন"
    )
    private val closingKeywords = listOf(
        "thank", "thanks", "ধন্যবাদ", "খুব ভালো", "problem solved", "solved", "resolved",
        "fixed", "সমাধান", "ঠিক হয়েছে", "ঠিক হয়ে গেছে", "কাজ করে"
    )

    fun evaluateMessage(
        senderName: String,
        incomingText: String,
        config: CachedAutoReplyConfig
    ): AutoReplyDecision {
        val text = incomingText.trim()
        val normalized = text.lowercase()
        val feedbackRating = normalized
            .trim()
            .filter(Char::isDigit)
            .takeIf { it.length == 1 }
            ?.toIntOrNull()
            ?.takeIf { it in 1..5 }

        return when {
            feedbackRating != null -> AutoReplyDecision(
                replyText = """
                    আপনার $feedbackRating স্টার রেটিং পেয়েছে। ধন্যবাদ $senderName!
                    আপনার মতামত ${config.businessName}-এর সাপোর্টকে আরও ভালো করতে সাহায্য করবে।
                """.trimIndent(),
                capturedFeedbackRating = feedbackRating
            )

            closingKeywords.any { normalized.contains(it) } -> {
                AutoReplyDecision(
                    replyText = """
                        ধন্যবাদ $senderName! আমাদের সেবা আপনার সন্তুষ্টি। 🌟
                        অনুগ্রহ করে আপনার সাম্প্রতিক সাপোর্ট অভিজ্ঞতা ১ থেকে ৫ সংখ্যায় জানান।
                        *৫* = চমৎকার | *৪* = ভালো | *৩* = মোটামুটি | *২* = অসন্তুষ্ট | *১* = খুবই অসন্তুষ্ট
                        আবারও প্রয়োজন হলে যোগাযোগ করুন—${config.businessName} সবসময় পাশে আছে।
                    """.trimIndent()
                )
            }

            normalized == "1" || packageKeywords.any { normalized.contains(it) } -> {
                val pkgText = config.packageSummaryLines.joinToString("\n")
                AutoReplyDecision(
                    replyText = """
                        *${config.businessName} — ইন্টারনেট প্যাকেজ তালিকা*
                        $pkgText
                        • নতুন সংযোগ ফি: ${config.installationFee} টাকা (এককালীন)

                        নতুন সংযোগ নিতে *3* লিখুন অথবা আপনার নাম ও ঠিকানা লিখে পাঠান।
                    """.trimIndent()
                )
            }

            normalized == "2" -> {
                AutoReplyDecision(
                    replyText = """
                        *ইন্টারনেট সমস্যা রিপোর্ট করুন*
                        অনুগ্রহ করে নিচের তথ্যগুলো একসাথে লিখে পাঠান:
                        ১. আপনার নাম ও এলাকা/ঠিকানা
                        ২. সমস্যার বিবরণ (যেমন: নেট নেই, রাউটারে লাল বাতি, স্পিড কম)

                        আপনার মেসেজ পাঠানোর সাথে সাথে আমাদের টেকনিশিয়ান সাপোর্ট টিকেট তৈরি হয়ে যাবে।
                    """.trimIndent()
                )
            }

            normalized == "3" || newConnectionKeywords.any { normalized.contains(it) } -> {
                val pkgText = config.packageSummaryLines.joinToString("\n")
                AutoReplyDecision(
                    replyText = """
                        *নতুন ফাইবার সংযোগের তথ্য*
                        নতুন সংযোগ চার্জ: ${config.installationFee} টাকা
                        মাসিক প্যাকেজসমূহ:
                        $pkgText

                        সংযোগ নিতে আপনার *নাম, মোবাইল নম্বর, ঠিকানা এবং পছন্দের প্যাকেজ* লিখে পাঠান। আমরা দ্রুত যোগাযোগ করব।
                    """.trimIndent(),
                    capturedTicketCategory = TicketCategory.NEW_CONNECTION,
                    capturedSummary = text
                )
            }

            normalized == "4" || billingKeywords.any { normalized.contains(it) } -> {
                val payInfo = if (config.paymentNumber.isNotBlank()) {
                    "পেমেন্ট নম্বর: ${config.paymentNumber}"
                } else {
                    "পেমেন্ট নম্বরের জন্য টেকনিশিয়ান শীঘ্রই আপনাকে জানাবেন।"
                }
                AutoReplyDecision(
                    replyText = """
                        *${config.businessName} — বিল পেমেন্ট তথ্য*
                        $payInfo

                        বিল পরিশোধের পর অনুগ্রহ করে আপনার নাম/মোবাইল নম্বর এবং ট্রানজেকশন আইডি লিখে পাঠান।
                    """.trimIndent(),
                    capturedTicketCategory = TicketCategory.BILLING,
                    capturedSummary = text
                )
            }

            normalized == "0" || callbackKeywords.any { normalized.contains(it) } -> {
                AutoReplyDecision(
                    replyText = """
                        আপনার *জরুরি কলব্যাক অনুরোধ* গ্রহণ করা হয়েছে ($senderName)।
                        ${config.businessName}-এর টেকনিশিয়ান ব্যস্ততা শেষ হওয়া মাত্রই আপনাকে কল ব্যাক করবেন।
                    """.trimIndent(),
                    capturedTicketCategory = TicketCategory.CALLBACK,
                    capturedSummary = text
                )
            }

            issueTriggerKeywords.any { normalized.contains(it) } -> {
                AutoReplyDecision(
                    replyText = """
                        ধন্যবাদ $senderName! আপনার ইন্টারনেট সমস্যার তথ্য *${config.businessName}* সাপোর্ট সিস্টেমে রেকর্ড করা হয়েছে।
                        যদি এলাকা বা ঠিকানা না লিখে থাকেন, অনুগ্রহ করে লিখে দিন। টেকনিশিয়ান দ্রুত আপনার লাইন চেক করে যোগাযোগ করবেন।
                    """.trimIndent(),
                    capturedTicketCategory = TicketCategory.ISSUE,
                    capturedSummary = text
                )
            }

            else -> {
                val menu = """
                    ${config.welcomeMessage}

                    *1* — প্যাকেজ ও সংযোগ চার্জ (৫০০৳ ২০ Mbps থেকে)
                    *2* — ইন্টারনেট সমস্যা / অভিযোগ জানান
                    *3* — নতুন ফাইবার সংযোগ নিতে চাই (২০০০৳)
                    *4* — মাসিক বিল পেমেন্ট তথ্য
                    *0* — জরুরি কলব্যাক অনুরোধ

                    অথবা আপনার নাম, ঠিকানা ও সমস্যা সরাসরি লিখে পাঠান।
                """.trimIndent()
                val shouldCaptureFreeText = text.length >= 16 && !isSimpleGreeting(normalized)
                AutoReplyDecision(
                    replyText = menu,
                    capturedTicketCategory = if (shouldCaptureFreeText) TicketCategory.ISSUE else null,
                    capturedSummary = if (shouldCaptureFreeText) text else null,
                    useAiFallback = shouldCaptureFreeText
                )
            }
        }
    }

    private fun isSimpleGreeting(normalized: String): Boolean {
        val greetings = listOf(
            "hi", "hello", "hey", "salam", "assalamu alaikum", "assalamualaikum",
            "হাই", "হ্যালো", "সালাম", "আসসালামু আলাইকুম", "কেমন আছেন", "ভাই", "menu", "help"
        )
        return greetings.any { normalized == it || normalized.startsWith("$it ") }
    }
}
