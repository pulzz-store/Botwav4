package id.pulzzstore.asistenjp.core

import java.security.MessageDigest
import java.util.Locale

object ProductMatcher {

    // Raw triple-quoted Kotlin regex strings: zero illegal escape risk
    private val whitespaceRegex = Regex("""\s+""")
    private val nonDigitRegex = Regex("""\D+""")
    private val zeroWidthRegex = Regex("[\u200B-\u200D\uFEFF]")
    private val punctuationCleanRegex = Regex("""[^\p{L}\p{N}\s:/._-]""")

    private val jasunHints = listOf(
        "suntik sosmed",
        "jasa suntik",
        "suntik ig",
        "saluran wa",
        "followers",
        "pengikut saluran",
        "mulai dari 5k",
        "1.000 likes",
        "1.000 views"
    )

    private val serba3kHints = listOf(
        "serba 3k",
        "apk jasun",
        "apk nokos",
        "apk qr",
        "kamera ip",
        "pixleb",
        "music no iklan",
        "jasa logo",
        "logo jb",
        "nonton film"
    )

    fun normalizeChatKey(name: String): String {
        return name
            .replace(zeroWidthRegex, "")
            .replace("…", "")
            .replace("...", "")
            .lowercase(Locale.ROOT)
            .replace(whitespaceRegex, " ")
            .trim()
    }

    fun chatNamesMatch(expectedName: String, candidateName: String): Boolean {
        val exp = normalizeChatKey(expectedName)
        val cand = normalizeChatKey(candidateName)
        if (exp.isBlank() || cand.isBlank()) return false
        if (exp == cand) return true
        // Support WhatsApp ellipsis truncation on long names (e.g. "SEN17 STORE KEBELET F...")
        val expTrimmed = exp.take(18).trim()
        val candTrimmed = cand.take(18).trim()
        return (exp.length >= 6 && cand.startsWith(exp)) ||
            (cand.length >= 6 && exp.startsWith(cand)) ||
            (expTrimmed.length >= 10 && candTrimmed == expTrimmed)
    }

    fun normalizePhoneVariants(phones: List<String>): List<String> {
        val variants = mutableSetOf<String>()
        for (raw in phones) {
            val digits = raw.replace(nonDigitRegex, "")
            if (digits.length < 8) continue
            variants.add(digits)
            if (digits.startsWith("0") && digits.length >= 9) {
                variants.add(digits.substring(1))
                variants.add("62" + digits.substring(1))
            } else if (digits.startsWith("62") && digits.length >= 10) {
                val tail = digits.substring(2)
                variants.add(tail)
                variants.add("0$tail")
            }
        }
        return variants.toList()
    }

    fun normalizeText(raw: String): String {
        return raw
            .replace(zeroWidthRegex, "")
            .lowercase(Locale.ROOT)
            .replace(punctuationCleanRegex, " ")
            .replace(whitespaceRegex, " ")
            .trim()
    }

    fun evaluate(
        rawText: String,
        sellerPhones: List<String>,
        formatMarkers: List<String>,
        hardBlockedKeywords: List<String>
    ): MatchResult {
        val clean = normalizeText(rawText)
        if (clean.length < 20) {
            return MatchResult(
                matched = false,
                productKey = "-",
                matchedPhone = "",
                matchedMarkers = emptyList(),
                contentHash = "",
                reason = "Teks terlalu pendek"
            )
        }

        // 1. Cek hard-blocked phrases (TIDAK memblokir kata 'rekber', 'jual', 'akun', 'buyer')
        for (blocked in hardBlockedKeywords) {
            val b = blocked.trim().lowercase(Locale.ROOT)
            if (b.isBlank()) continue
            val hit = if (b.contains(" ")) {
                clean.contains(b)
            } else {
                Regex("""\b""" + Regex.escape(b) + """\b""").containsMatchIn(clean)
            }
            if (hit) {
                return MatchResult(
                    matched = false,
                    productKey = "-",
                    matchedPhone = "",
                    matchedMarkers = emptyList(),
                    contentHash = "",
                    reason = "Ditolak (blokir keras: $b)"
                )
            }
        }

        // 2. Wajib mengandung salah satu nomor penjual kamu (087869293876 / 0878-6929-3876 / +62...)
        val digitsOnly = rawText.replace(nonDigitRegex, "")
        val phoneVariants = normalizePhoneVariants(sellerPhones)
        val matchedPhone = phoneVariants.firstOrNull { variant ->
            digitsOnly.contains(variant)
        }
        if (matchedPhone == null) {
            return MatchResult(
                matched = false,
                productKey = "-",
                matchedPhone = "",
                matchedMarkers = emptyList(),
                contentHash = "",
                reason = "Tidak ada nomor penjual"
            )
        }

        // 3. Wajib mengandung minimal 1 penanda format admin JP
        val matchedMarkers = mutableListOf<String>()
        for (markerRaw in formatMarkers) {
            val marker = normalizeText(markerRaw)
            if (marker.isBlank()) continue
            // Match exact normalized substring (covers "mc :", "mc / rekber", "nomer:", "bukan stok", etc.)
            val markerCompact = marker.replace(whitespaceRegex, "")
            val cleanCompact = clean.replace(whitespaceRegex, "")
            if (clean.contains(marker) || (marker.contains(":") && cleanCompact.contains(markerCompact))) {
                matchedMarkers.add(markerRaw.trim())
            }
        }

        if (matchedMarkers.isEmpty()) {
            return MatchResult(
                matched = false,
                productKey = "-",
                matchedPhone = matchedPhone,
                matchedMarkers = emptyList(),
                contentHash = "",
                reason = "Ada nomor, tapi bukan format JP admin"
            )
        }

        // 4. Klasifikasi kunci produk agar multi-produk (Jasun, Serba 3K, atau produk baru) tidak saling menimpa
        val productKey = classifyProductKey(clean)
        val contentHash = sha256Short("$productKey|${clean.take(180)}")

        return MatchResult(
            matched = true,
            productKey = productKey,
            matchedPhone = matchedPhone,
            matchedMarkers = matchedMarkers.take(4),
            contentHash = contentHash,
            reason = "COCOK [$productKey] · penanda: ${matchedMarkers.take(3).joinToString(", ")}"
        )
    }

    private fun classifyProductKey(clean: String): String {
        val serbaHits = serba3kHints.count { clean.contains(it) }
        val jasunHits = jasunHints.count { clean.contains(it) }
        return when {
            serbaHits >= 2 && serbaHits >= jasunHits -> "SERBA_3K"
            jasunHits >= 1 && jasunHits >= serbaHits -> "JASUN"
            serbaHits >= 1 -> "SERBA_3K"
            else -> {
                // Fallback stabil untuk produk baru apa pun milik user di masa depan
                val sig = clean
                    .split(" ")
                    .filter { it.length >= 4 }
                    .take(6)
                    .joinToString("-")
                "JP_${sha256Short(sig).take(6).uppercase(Locale.ROOT)}"
            }
        }
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
        return digest.take(8).joinToString("") { "%02x".format(it) }
    }
}
