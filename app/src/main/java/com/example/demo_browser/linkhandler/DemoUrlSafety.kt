package com.example.demo_browser.linkhandler

/**
 * Demo-only heuristic: URLs whose string form contains any of these substrings
 * (case-insensitive) are treated as scam for UI demonstration.
 */
val DEMO_SCAM_KEYWORDS: List<String> = listOf(
    "scam",
    "bad",
)

fun findDemoScamMatches(urlString: String): List<String> {
    val lower = urlString.lowercase()
    return DEMO_SCAM_KEYWORDS.filter { keyword -> lower.contains(keyword) }
}
