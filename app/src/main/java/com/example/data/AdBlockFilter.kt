package com.example.data

import java.net.URI
import kotlin.math.abs
import kotlin.math.roundToLong

data class SslCertInfo(
    val isSecure: Boolean,
    val host: String,
    val issuedTo: String,
    val issuedBy: String,
    val validFrom: String,
    val validUntil: String,
)

data class PasswordHealthSummary(
    val totalCount: Int,
    val weakCount: Int,
    val reusedCount: Int,
    val strongCount: Int,
)

data class TabGroupColorOption(
    val name: String,
    val colorHex: Long?,
)

val TabGroupPalette = listOf(
    TabGroupColorOption("None", null),
    TabGroupColorOption("Work", 0xFF0F62FE),
    TabGroupColorOption("Study", 0xFF008B8B),
    TabGroupColorOption("News", 0xFFD97706),
    TabGroupColorOption("Social", 0xFFE11D48),
    TabGroupColorOption("Tools", 0xFF7C3AED),
)

/**
 * Lightweight, privacy-safe ad & tracker host filter checked inside WebViewClient.shouldInterceptRequest.
 * Matches exact host or subdomain suffixes only, so legitimate websites, OAuth logins, and govt portals
 * continue to load cleanly.
 */
object AdBlockFilter {
    private val blockedHostSuffixes = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "adsense.google.com",
        "taboola.com",
        "outbrain.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "mgid.com",
        "adnxs.com",
        "rubiconproject.com",
        "pubmatic.com",
        "criteo.com",
        "criteo.net",
        "scorecardresearch.com",
        "quantserve.com",
        "zedo.com",
        "exoclick.com",
        "revcontent.com",
        "moatads.com",
        "adsrvr.org",
        "openx.net",
        "casalemedia.com",
        "advertising.com",
        "adform.net",
        "bidswitch.net",
        "smartadserver.com",
        "serving-sys.com",
        "adroll.com",
        "media.net",
        "amazon-adsystem.com",
        "clickadu.com",
        "hilltopads.net",
        "adsterra.com",
        "highperformanceformat.com",
        "statcounter.com",
        "hotjar.com",
        "mouseflow.com",
        "crazyegg.com",
        "mixpanel.com",
        "clarity.ms",
        "chartbeat.net",
        "imrworldwide.com",
        "bluekai.com",
        "demdex.net",
        "krxd.net",
        "sharethrough.com",
        "triplelift.com",
        "indexww.com",
        "3lift.com",
        "inmobi.com",
        "unityads.unity3d.com",
        "applovin.com",
        "vungle.com",
    )

    fun shouldBlockUrl(url: String): Boolean {
        if (url.isBlank()) return false
        val lower = url.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
        val host = try {
            URI(lower).host?.removePrefix("www.") ?: return false
        } catch (_: Exception) {
            return false
        }
        return blockedHostSuffixes.any { suffix ->
            host == suffix || host.endsWith(".$suffix")
        }
    }
}

/**
 * Pure-Kotlin arithmetic evaluator for Omnibox instant calculations (e.g. "45*12", "(120+80)/4").
 * Uses no eval/JavaScript and returns null for non-math queries or single numbers.
 */
fun evaluateInlineMath(rawInput: String): String? {
    val normalized = rawInput
        .trim()
        .replace('×', '*')
        .replace('÷', '/')
        .replace('−', '-')
        .replace(",", "")
        .replace(" ", "")
    if (normalized.length < 3 || normalized.length > 64) return null
    if (!normalized.any { it == '+' || it == '-' || it == '*' || it == '/' }) return null
    if (!normalized.all { it.isDigit() || it in "+-*/()." }) return null
    // Avoid matching phone-like strings starting with '+' or hyphenated words without digits
    if (normalized.startsWith("+") || normalized.endsWith("+") ||
        normalized.endsWith("-") || normalized.endsWith("*") || normalized.endsWith("/")
    ) {
        return null
    }
    val value = try {
        ArithmeticParser(normalized).parse()
    } catch (_: Exception) {
        return null
    }
    if (!value.isFinite()) return null
    return if (abs(value - value.roundToLong()) < 1e-9 && abs(value) < 1e15) {
        value.roundToLong().toString()
    } else {
        String.format(java.util.Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
    }
}

private class ArithmeticParser(private val input: String) {
    private var pos = 0

    fun parse(): Double {
        val result = parseExpression()
        if (pos != input.length) throw IllegalArgumentException("Unexpected trailing token")
        return result
    }

    private fun parseExpression(): Double {
        var x = parseTerm()
        while (pos < input.length) {
            when (input[pos]) {
                '+' -> { pos++; x += parseTerm() }
                '-' -> { pos++; x -= parseTerm() }
                else -> return x
            }
        }
        return x
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (pos < input.length) {
            when (input[pos]) {
                '*' -> { pos++; x *= parseFactor() }
                '/' -> {
                    pos++
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Division by zero")
                    x /= divisor
                }
                else -> return x
            }
        }
        return x
    }

    private fun parseFactor(): Double {
        if (pos >= input.length) throw IllegalArgumentException("Unexpected end")
        if (input[pos] == '+') { pos++; return parseFactor() }
        if (input[pos] == '-') { pos++; return -parseFactor() }
        if (input[pos] == '(') {
            pos++
            val x = parseExpression()
            if (pos >= input.length || input[pos] != ')') {
                throw IllegalArgumentException("Missing closing parenthesis")
            }
            pos++
            return x
        }
        val start = pos
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
        if (start == pos) throw IllegalArgumentException("Expected number")
        return input.substring(start, pos).toDouble()
    }
}
