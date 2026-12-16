// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.prauga.pvot.catalog.R

/** An app published on the Play Store. */
enum class PvotApp(
    val packageName: String,
    @param:StringRes val title: Int,
    @param:StringRes val tagline: Int,
    @param:DrawableRes val icon: Int,
    val colors: TileColors,
) {
    Messages(
        "org.prauga.messages",
        R.string.app_messages,
        R.string.app_messages_tagline,
        R.drawable.app_messages,
        TilePalette.Blue,
    ),
    Phone(
        "org.prauga.phone",
        R.string.app_phone,
        R.string.app_phone_tagline,
        R.drawable.app_phone,
        TilePalette.Green,
    ),
    Photos(
        "org.prauga.photos",
        R.string.app_photos,
        R.string.app_photos_tagline,
        R.drawable.app_photos,
        TilePalette.Blue,
    ),
    Weather(
        "org.prauga.weather",
        R.string.app_weather,
        R.string.app_weather_tagline,
        R.drawable.app_weather,
        TilePalette.Sky,
    ),
    Calendar(
        "org.prauga.calendar",
        R.string.app_calendar,
        R.string.app_calendar_tagline,
        R.drawable.app_calendar,
        TilePalette.Violet,
    ),
    Clock(
        "org.prauga.clock",
        R.string.app_clock,
        R.string.app_clock_tagline,
        R.drawable.app_clock,
        TilePalette.Blue,
    ),
    Keyboard(
        "org.prauga.keyboard",
        R.string.app_keyboard,
        R.string.app_keyboard_tagline,
        R.drawable.app_keyboard,
        TilePalette.Indigo,
    ),
    Files(
        "org.prauga.files",
        R.string.app_files,
        R.string.app_files_tagline,
        R.drawable.app_files,
        TilePalette.Violet,
    ),
    Notes(
        "org.prauga.notes",
        R.string.app_notes,
        R.string.app_notes_tagline,
        R.drawable.app_notes,
        TilePalette.Indigo,
    ),
    Calculator(
        "org.prauga.calculator",
        R.string.app_calculator,
        R.string.app_calculator_tagline,
        R.drawable.app_calculator,
        TilePalette.Ink,
    ),
    Documents(
        "org.prauga.documents",
        R.string.app_documents,
        R.string.app_documents_tagline,
        R.drawable.app_documents,
        TilePalette.Violet,
    ),
    Recorder(
        "org.prauga.recorder",
        R.string.app_recorder,
        R.string.app_recorder_tagline,
        R.drawable.app_recorder,
        TilePalette.Indigo,
    ),
    Feed(
        "org.prauga.feed",
        R.string.app_feed,
        R.string.app_feed_tagline,
        R.drawable.app_feed,
        TilePalette.Violet,
    ),
    Ledger(
        "org.prauga.expense",
        R.string.app_expense,
        R.string.app_expense_tagline,
        R.drawable.app_expense,
        TilePalette.Teal,
    ),
    Equalizer(
        "org.prauga.equalizer",
        R.string.app_equalizer,
        R.string.app_equalizer_tagline,
        R.drawable.app_equalizer,
        TilePalette.Indigo,
    ),
    Reminders(
        "org.prauga.reminders",
        R.string.app_reminders,
        R.string.app_reminders_tagline,
        R.drawable.app_reminders,
        TilePalette.Indigo,
    ),
    Journal(
        "org.prauga.journal",
        R.string.app_journal,
        R.string.app_journal_tagline,
        R.drawable.app_journal,
        TilePalette.Violet,
    ),
    Finder(
        "org.prauga.finder",
        R.string.app_finder,
        R.string.app_finder_tagline,
        R.drawable.app_finder,
        TilePalette.Sky,
    ),
    Measure(
        "org.prauga.measure",
        R.string.app_measure,
        R.string.app_measure_tagline,
        R.drawable.app_measure,
        TilePalette.Ink,
    ),
    Toolkit(
        "org.prauga.toolkit",
        R.string.app_toolkit,
        R.string.app_toolkit_tagline,
        R.drawable.app_toolkit,
        TilePalette.Indigo,
    ),
    CameraProbe(
        "org.prauga.cameraprobe",
        R.string.app_cameraprobe,
        R.string.app_cameraprobe_tagline,
        R.drawable.app_cameraprobe,
        TilePalette.Teal,
    );

    val storeUrl: String
        get() = "https://play.google.com/store/apps/details?id=$packageName"
}
