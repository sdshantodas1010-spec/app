package com.example.util

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.example.data.model.AppReleaseInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class InstalledAppVersion(
    val versionCode: Long = 1L,
    val versionName: String = "1.0"
)

object AppUpdateChecker {
    private const val GITHUB_LATEST_API =
        "https://api.github.com/repos/sdshantodas1010-spec/app/releases/latest"
    const val DEFAULT_APK_URL =
        "https://github.com/sdshantodas1010-spec/app/releases/download/v1.0-latest/GENESIS-22.apk"

    fun getInstalledVersion(context: Context): InstalledAppVersion {
        return try {
            val pm = context.packageManager
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            InstalledAppVersion(
                versionCode = PackageInfoCompat.getLongVersionCode(pkgInfo),
                versionName = pkgInfo.versionName?.trim().orEmpty().ifBlank { "1.0" }
            )
        } catch (_: Exception) {
            InstalledAppVersion()
        }
    }

    suspend fun fetchLatestGitHubRelease(): Result<AppReleaseInfo> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(GITHUB_LATEST_API)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9_000
                readTimeout = 9_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "GENESIS-22-Android")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("GitHub release check returned HTTP $code")
                )
            }
            val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(bodyText)

            val tagName = json.optString("tag_name", "").trim()
            val releaseTitle = json.optString("name", "").trim()
            val releaseBody = json.optString("body", "").trim()
            val htmlUrl = json.optString("html_url", "").trim()

            var apkDownloadUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name", "")
                    val urlStr = asset.optString("browser_download_url", "")
                    if (assetName.endsWith(".apk", ignoreCase = true) && urlStr.isNotBlank()) {
                        apkDownloadUrl = urlStr
                        break
                    }
                }
            }
            val resolvedUrl = apkDownloadUrl.ifBlank { htmlUrl }.ifBlank { DEFAULT_APK_URL }

            val combined = "$releaseTitle\n$releaseBody\n$tagName"
            val parsedCode = Regex("""(?i)\b(?:build|versionCode)[:=\s]+(\d+)""")
                .find(combined)?.groupValues?.getOrNull(1)?.toLongOrNull()
                ?: 1L

            val parsedVersionName = Regex("""(?i)\bv?(\d+\.\d+(?:\.\d+)?)\b""")
                .find("$releaseTitle $tagName")?.groupValues?.getOrNull(1)
                ?: tagName.removePrefix("v").ifBlank { "1.0" }

            Result.success(
                AppReleaseInfo(
                    latestVersionCode = parsedCode,
                    latestVersionName = parsedVersionName,
                    releaseNotes = releaseBody.ifBlank {
                        "Latest APK build from GENESIS 22 GitHub Releases."
                    },
                    downloadUrl = resolvedUrl,
                    mandatory = false,
                    source = "github"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    fun isUpdateAvailable(
        installedCode: Long,
        installedName: String,
        candidate: AppReleaseInfo?
    ): Boolean {
        if (candidate == null) return false
        if (candidate.latestVersionCode > installedCode) return true
        return compareSemver(candidate.latestVersionName, installedName) > 0
    }

    fun pickNewerRelease(cloud: AppReleaseInfo?, github: AppReleaseInfo?): AppReleaseInfo? {
        if (cloud == null) return github
        if (github == null) return cloud
        if (github.latestVersionCode > cloud.latestVersionCode) return github
        if (cloud.latestVersionCode > github.latestVersionCode) return cloud
        return if (compareSemver(github.latestVersionName, cloud.latestVersionName) > 0) github else cloud
    }

    private fun compareSemver(a: String, b: String): Int {
        val partsA = a.removePrefix("v").substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
        val partsB = b.removePrefix("v").substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
        val max = maxOf(partsA.size, partsB.size)
        for (i in 0 until max) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}
