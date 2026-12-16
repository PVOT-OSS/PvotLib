// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.utils

object Constants {
    const val GITHUB_API_BASE_URL = "https://api.github.com"

    fun githubUserUrl(username: String) = "$GITHUB_API_BASE_URL/users/$username"

    const val GITHUB_REPO_URL = "https://github.com/PVOT-OSS/PvotLib"
    const val GITHUB_ORG_URL = "https://github.com/PVOT-OSS"
    const val WEBSITE_URL = "https://squadri.me"
    const val FEED_URL = "$WEBSITE_URL/feed.xml"
}
