// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.data.repository

import com.prauga.pvot.catalog.data.model.FeedEntry
import java.io.InputStream
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

internal fun parseFeed(input: InputStream): List<FeedEntry> {
    val parser =
        XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }.newPullParser()
    parser.setInput(input, null)
    return buildList {
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType == XmlPullParser.START_TAG && parser.name == "entry") {
                add(parser.readEntry())
            }
        }
    }
}

private fun XmlPullParser.readEntry(): FeedEntry {
    val fields = mutableMapOf<String, String>()
    val end = depth
    while (next() != XmlPullParser.END_TAG || depth > end) {
        if (eventType != XmlPullParser.START_TAG) continue
        when (val tag = name) {
            "link" -> getAttributeValue(null, "href")?.let { fields[tag] = it }
            "category" -> getAttributeValue(null, "term")?.let { fields[tag] = it }
            "title",
            "published",
            "summary",
            "author" -> fields[tag] = readText()
        }
    }
    return FeedEntry(
        title = fields["title"].orEmpty(),
        link = fields["link"].orEmpty(),
        published = fields["published"].orEmpty(),
        summary = fields["summary"].orEmpty(),
        category = fields["category"],
        author = fields["author"],
    )
}

private fun XmlPullParser.readText(): String {
    val found = StringBuilder()
    val end = depth
    while (next() != XmlPullParser.END_TAG || depth > end) {
        if (eventType == XmlPullParser.TEXT) found.append(text)
    }
    return found.toString().trim()
}
