package com.example.util

/**
 * Encodes and decodes real admin-submitted WhatsApp pairing codes inside the live `admin_note`
 * field of `tv_whatsapp_requests`, so codes sync immediately across the existing Supabase backend
 * without requiring any extra database migration. Never fabricates or generates codes.
 */
object WhatsAppCodeCodec {
    private val CODE_REGEX = Regex("^\\[\\[CODE:([A-Z0-9-]{3,24})\\]\\]\\s*(.*)$", RegexOption.DOT_MATCHES_ALL)

    fun normalizeCode(raw: String): String =
        raw.trim().uppercase().filter { it.isLetterOrDigit() || it == '-' }.take(20)

    fun encode(rawCode: String, note: String = ""): String {
        val code = normalizeCode(rawCode)
        val cleanNote = decode(note).second.trim()
        return when {
            code.isBlank() -> cleanNote
            cleanNote.isBlank() -> "[[CODE:$code]]"
            else -> "[[CODE:$code]] $cleanNote"
        }
    }

    /**
     * Returns `(pairingCode, cleanNote)`. If no admin code is attached, `pairingCode` is empty.
     */
    fun decode(rawAdminNote: String): Pair<String, String> {
        val trimmed = rawAdminNote.trim()
        val match = CODE_REGEX.matchEntire(trimmed)
        return if (match != null) {
            match.groupValues[1].trim() to match.groupValues[2].trim()
        } else {
            "" to trimmed
        }
    }

    fun formatMarkers(text: String): String =
        text.replace(Regex("\\[\\[CODE:([A-Z0-9-]{3,24})\\]\\]"), "Code: $1")
}
