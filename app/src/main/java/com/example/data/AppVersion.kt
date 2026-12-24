package com.example.data

import com.example.BuildConfig

object AppVersion {
    val APP_VERSION: String = BuildConfig.APP_VERSION_NAME.ifBlank { "1.0.0" }
    val APP_BUILD: Int = BuildConfig.APP_BUILD_NUMBER
    const val GITHUB_OWNER = "jadidvau"
    const val GITHUB_REPO = "Bar-app"
    const val RELEASES_LATEST_API_URL =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    const val VERSION_JSON_FALLBACK_URL =
        "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/main/public/version.json"
    const val LATEST_APK_DOWNLOAD_URL =
        "https://github.com/$GITHUB_OWNER/$GITHUB_REPO/releases/latest/download/BD-Bar-Council-Prep.apk"
}
