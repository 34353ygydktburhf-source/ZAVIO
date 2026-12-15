package com.example.util

data class SensitiveInfoResult(
    val containsSensitiveInfo: Boolean,
    val reasonCode: String
)

/**
 * Automated trade-chat safety & anti-bypass moderation helper:
 * 1) Profanity / abusive language blocking (Arabic + English).
 * 2) Personal contact & external link detection (phone numbers, WhatsApp, emails, URLs, social handles)
 *    so unapproved contact sharing is held exclusively for Official Developer Mediator inspection.
 */
object ChatModerationHelper {

    private val PROFANITY_TERMS = listOf(
        "fuck", "shit", "bitch", "asshole", "bastard", "dick", "pussy", "whore", "slut", "motherfucker",
        "كس", "كسم", "كسمك", "شرموط", "شرموطة", "متناك", "منيك", "عرص", "خول", "قحبة", "ابن الكلب",
        "يلعن", "زبي", "طيز", "احا", "وسخ", "ابن القحبة", "متناكة", "كلب", "حمار"
    )

    private val PHONE_REGEX = Regex(
        "(?:\\+?\\d{1,3}[\\s.-]?)?(?:0?1[0125][\\s.-]?\\d{4}[\\s.-]?\\d{4}|(?:\\d[\\s.-]?){8,14})"
    )
    private val EMAIL_REGEX = Regex(
        "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
    )
    private val URL_REGEX = Regex(
        "(?i)(https?://\\S+|www\\.\\S+|wa\\.me/\\S+|t\\.me/\\S+|fb\\.com/\\S+|instagram\\.com/\\S+|bit\\.ly/\\S+)"
    )
    private val HANDLE_REGEX = Regex("(?<!\\w)@[A-Za-z0-9_.]{3,}")
    private val EXTERNAL_KEYWORDS_WITH_DIGITS = listOf(
        "واتس", "واتساب", "whatsapp", "wats", "فيس", "فيسبوك", "facebook",
        "تلي", "تليجرام", "telegram", "انستا", "instagram", "مكالمة", "كلمني", "رقمي", "رقم"
    )

    private val ARABIC_DIGITS_MAP = mapOf(
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9'
    )

    fun normalizeArabicDigits(input: String): String {
        return buildString(input.length) {
            input.forEach { ch -> append(ARABIC_DIGITS_MAP[ch] ?: ch) }
        }
    }

    fun containsProfanity(text: String): Boolean {
        val normalized = text.lowercase()
            .replace(Regex("[ـ\\u064B-\\u065F]"), "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
        val tokens = normalized.split(Regex("[\\s\\p{Punct}]+")).filter { it.isNotBlank() }
        return PROFANITY_TERMS.any { bad ->
            if (bad.contains(' ')) {
                normalized.contains(bad)
            } else {
                tokens.any { token -> token == bad || (bad.length >= 4 && token.contains(bad)) }
            }
        }
    }

    fun detectSensitiveInfo(rawText: String): SensitiveInfoResult {
        val normalized = normalizeArabicDigits(rawText)
        if (EMAIL_REGEX.containsMatchIn(normalized)) {
            return SensitiveInfoResult(true, "EMAIL")
        }
        if (URL_REGEX.containsMatchIn(normalized)) {
            return SensitiveInfoResult(true, "EXTERNAL_LINK")
        }
        val digitsOnly = normalized.filter { it.isDigit() }
        if (PHONE_REGEX.containsMatchIn(normalized) || digitsOnly.length >= 8) {
            return SensitiveInfoResult(true, "PHONE_NUMBER")
        }
        if (HANDLE_REGEX.containsMatchIn(normalized)) {
            return SensitiveInfoResult(true, "SOCIAL_HANDLE")
        }
        val lower = normalized.lowercase()
        if (digitsOnly.length >= 5 && EXTERNAL_KEYWORDS_WITH_DIGITS.any { lower.contains(it) }) {
            return SensitiveInfoResult(true, "EXTERNAL_CONTACT")
        }
        return SensitiveInfoResult(false, "NONE")
    }

    fun formatWhatsappUrl(rawPhone: String): String? {
        val normalized = normalizeArabicDigits(rawPhone)
        val trimmed = normalized.trim()
        if (trimmed.startsWith("https://wa.me/", ignoreCase = true) ||
            trimmed.startsWith("http://wa.me/", ignoreCase = true)
        ) {
            return trimmed
        }
        var digits = trimmed.filter { it.isDigit() }
        if (digits.length < 7) return null
        // Auto-prefix Egyptian local mobile numbers starting with 01...
        if (digits.startsWith("01") && digits.length == 11) {
            digits = "2$digits"
        } else if (digits.startsWith("00")) {
            digits = digits.drop(2)
        }
        return "https://wa.me/$digits"
    }
}
