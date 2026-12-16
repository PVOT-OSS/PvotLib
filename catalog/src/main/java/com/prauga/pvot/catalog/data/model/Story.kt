// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.data.model

/** One part of a [Story]: its [number] in the series, or null for a post that stands alone. */
data class StoryPart(val number: Int?, val title: String, val entry: FeedEntry)

/** A post, or a series of them told in [parts], first part first. */
data class Story(val series: String?, val parts: List<StoryPart>)

private val SeriesTitle = Regex("""^(.+?)\s*[-–—:]\s*Part (\d+)\s*[:–—-]\s*(.+)$""")

/**
 * Gathers the parts of each series into one story, in the order of the newest part. Posts without a
 * web link are left out.
 */
fun List<FeedEntry>.toStories(): List<Story> = filter {
    it.link.startsWith("https://")
}
    .map { entry ->
        val match = SeriesTitle.find(entry.title)
        if (match == null) {
            null to StoryPart(null, entry.title, entry)
        } else {
            val (series, number, title) = match.destructured
            series to StoryPart(number.toIntOrNull(), title, entry)
        }
    }
    .groupBy({ (series, part) -> series ?: part.entry.link }) { it }
    .values
    .map { parts ->
        Story(parts.first().first, parts.map { it.second }.sortedBy { it.number ?: 0 })
    }
