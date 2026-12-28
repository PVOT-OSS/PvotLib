// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Test

class PvotAboutIssuesUrlTest {

    @Test
    fun issuesSitUnderTheRepositoryWithOrWithoutATrailingSlash() {
        val issues = "https://github.com/PVOT-OSS/PvotLib/issues"
        assertEquals(
            issues,
            PvotAboutScreenDefaults.issuesUrl("https://github.com/PVOT-OSS/PvotLib"),
        )
        assertEquals(
            issues,
            PvotAboutScreenDefaults.issuesUrl("https://github.com/PVOT-OSS/PvotLib/"),
        )
    }
}
