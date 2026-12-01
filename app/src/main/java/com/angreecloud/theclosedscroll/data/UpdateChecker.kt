package com.angreecloud.theclosedscroll.data

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val version: String,
    val url: String,
    val prerelease: Boolean,
)

/**
 * Optional update check against the public GitHub Releases API.
 *
 * This is the only network request in the app. It runs only when the user turns on
 * "Check for updates" in Customise. No note content, identifiers, or analytics are sent.
 */
object UpdateChecker {
    private const val REPO = "AngreeCloud/GrapheneNotes"

    fun latest(includePrerelease: Boolean): ReleaseInfo? = runCatching {
        val endpoint = if (includePrerelease) {
            "https://api.github.com/repos/$REPO/releases?per_page=10"
        } else {
            "https://api.github.com/repos/$REPO/releases/latest"
        }

        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "GrapheneNotes")
            connectTimeout = 5000
            readTimeout = 5000
        }

        try {
            if (connection.responseCode !in 200..299) return null
            val body = connection.inputStream.bufferedReader().readText()

            if (includePrerelease) {
                val releases = JSONArray(body)
                val release = (0 until releases.length())
                    .map { releases.getJSONObject(it) }
                    .firstOrNull { !it.optBoolean("draft", false) }
                    ?: return null
                ReleaseInfo(
                    version = release.getString("tag_name"),
                    url = release.getString("html_url"),
                    prerelease = release.optBoolean("prerelease", false),
                )
            } else {
                val release = JSONObject(body)
                ReleaseInfo(
                    version = release.getString("tag_name"),
                    url = release.getString("html_url"),
                    prerelease = release.optBoolean("prerelease", false),
                )
            }
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    fun isNewer(remoteTag: String, currentVersion: String): Boolean {
        val remote = parseVersion(remoteTag)
        val current = parseVersion(currentVersion)
        for (index in 0 until 3) {
            val remotePart = remote.getOrElse(index) { 0 }
            val currentPart = current.getOrElse(index) { 0 }
            if (remotePart != currentPart) return remotePart > currentPart
        }
        return false
    }

    private fun parseVersion(value: String): List<Int> {
        val core = value.trim()
            .removePrefix("v")
            .substringBefore('-')
            .substringBefore('+')
        return core.split('.').mapNotNull { it.toIntOrNull() }
    }
}
