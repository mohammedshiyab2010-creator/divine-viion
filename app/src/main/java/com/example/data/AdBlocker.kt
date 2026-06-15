package com.example.data

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

object AdBlocker {
    // Ultra-optimized Ad-blocking and analytic-tracking domain lists
    private val adDomains = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleads.g.doubleclick.net",
        "adservice.google.com",
        "adnxs.com",
        "adcolony.com",
        "chartbeat.com",
        "scorecardresearch.com",
        "popads.net",
        "popcash.net",
        "outbrain.com",
        "taboola.com",
        "adsystem.com",
        "adthor.com",
        "adserver.com",
        "amazon-adsystem.com",
        "criteo.com",
        "pubmatic.com",
        "rubiconproject.com",
        "casalemedia.com",
        "openx.net",
        "advertising.com",
        // Additional high-overhead ad trackers
        "adsrvr.org",
        "adroll.com",
        "hotjar.com",
        "intercom.io",
        "mixpanel.com",
        "segment.com",
        "amplitude.com",
        "kissmetrics.com",
        "optimizely.com",
        "quantserve.com",
        "buysellads.com",
        "moatads.com",
        "yieldlab.net",
        "indexww.com",
        "smartadserver.com",
        "exponential.com"
    )

    // Keywords in URL paths that indicate heavy tracker script files
    private val adKeywords = listOf(
        "/ads/",
        "ads.",
        "showads",
        "adserver",
        "ad_type",
        "analytics",
        "track.js",
        "pixel.gif",
        "ad-delivery",
        "googletagmanager",
        "fbds.js",
        "gtm.js"
    )

    fun shouldBlock(uri: Uri): Boolean {
        val host = uri.host?.lowercase() ?: return false
        
        // High Speed O(1) Hash Suffix Checking:
        // Try exact match, then walk through each dot segment from right to left to find matching parent domains.
        if (adDomains.contains(host)) {
            return true
        }
        
        var nextDotIndex = host.indexOf('.')
        while (nextDotIndex != -1 && nextDotIndex < host.length - 1) {
            val subDomain = host.substring(nextDotIndex + 1)
            if (adDomains.contains(subDomain)) {
                return true
            }
            nextDotIndex = host.indexOf('.', nextDotIndex + 1)
        }
        
        // Speed-sensitive scan for ad scripts/pixel trackers inside the path parameters
        val uriString = uri.toString().lowercase()
        for (i in adKeywords.indices) {
            if (uriString.contains(adKeywords[i])) {
                return true
            }
        }
        return false
    }

    fun createEmptyResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "UTF-8",
            ByteArrayInputStream("".toByteArray())
        )
    }
}
