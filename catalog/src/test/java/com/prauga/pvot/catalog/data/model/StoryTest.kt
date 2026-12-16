// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StoryTest {

    private fun entry(title: String, link: String = "https://example.org/$title") =
        FeedEntry(title, link, "2026-10-21T00:00:00Z", "", null, null)

    @Test
    fun partsOfASeriesBecomeOneStoryInReadingOrder() {
        val stories =
            listOf(
                    entry("Windows on a Phone (3a) - Part 2: Going Green"),
                    entry("Inside libGoogleFeed, and Writing My Own -1 Screen"),
                    entry("Windows on a Phone (3a) - Part 1: The Theory"),
                )
                .toStories()
        assertEquals(listOf("Windows on a Phone (3a)", null), stories.map { it.series })
        assertEquals(listOf("The Theory", "Going Green"), stories.first().parts.map { it.title })
    }

    @Test
    fun aPostAloneKeepsItsTitle() {
        val part = listOf(entry("Part of the plan")).toStories().single().parts.single()
        assertNull(part.number)
        assertEquals("Part of the plan", part.title)
    }

    @Test
    fun aPostWithoutAWebLinkIsLeftOut() {
        assertEquals(emptyList<Story>(), listOf(entry("Odd", "intent://odd")).toStories())
    }
}
