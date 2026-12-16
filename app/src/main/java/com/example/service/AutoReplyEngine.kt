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
                replyText = formatTemplate(config.feedbackReplyMessage, mapOf(
                    "rating" to feedbackRating.toString(),
                    "sender" to senderName,
                    "business" to config.businessName
                )),
                capturedFeedbackRating = feedbackRating
            )

            closingKeywords.any { normalized.contains(it) } -> {
                AutoReplyDecision(
                    replyText = formatTemplate(config.closingReplyMessage, mapOf(
                        "sender" to senderName,
                        "business" to config.businessName
                    ))
                )
            }

            normalized == "1" || packageKeywords.any { normalized.contains(it) } -> {
                val pkgText = config.packageSummaryLines.joinToString("\n")
                AutoReplyDecision(
                    replyText = formatTemplate(config.packageReplyMessage, mapOf(
                        "business" to config.businessName,
                        "packages" to pkgText,
                        "installationFee" to config.installationFee.toString()
                    ))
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
                    replyText = formatTemplate(config.newConnectionReplyMessage, mapOf(
                        "installationFee" to config.installationFee.toString(),
                        "packages" to pkgText
                    )),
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
                    replyText = formatTemplate(config.billingReplyMessage, mapOf(
                        "business" to config.businessName,
                        "paymentInfo" to payInfo
                    )),
                    capturedTicketCategory = TicketCategory.BILLING,
                    capturedSummary = text
                )
            }

            normalized == "0" || callbackKeywords.any { normalized.contains(it) } -> {
                AutoReplyDecision(
                    replyText = formatTemplate(config.callbackReplyMessage, mapOf(
                        "sender" to senderName,
                        "business" to config.businessName
                    )),
                    capturedTicketCategory = TicketCategory.CALLBACK,
                    capturedSummary = text
                )
            }

            issueTriggerKeywords.any { normalized.contains(it) } -> {
                AutoReplyDecision(
                    replyText = formatTemplate(config.issueReplyMessage, mapOf(
                        "sender" to senderName,
                        "business" to config.businessName
                    )),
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

    private fun formatTemplate(template: String, values: Map<String, String>): String {
        var formatted = template
        values.forEach { (key, value) ->
            formatted = formatted.replace("{$key}", value)
        }
        return formatted.trim()
    }

    private fun isSimpleGreeting(normalized: String): Boolean {
        val greetings = listOf(
            "hi", "hello", "hey", "salam", "assalamu alaikum", "assalamualaikum",
            "হাই", "হ্যালো", "সালাম", "আসসালামু আলাইকুম", "কেমন আছেন", "ভাই", "menu", "help"
        )
        return greetings.any { normalized == it || normalized.startsWith("$it ") }
    }
}
