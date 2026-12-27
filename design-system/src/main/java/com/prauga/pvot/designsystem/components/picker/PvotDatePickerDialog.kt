// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.designsystem.components.picker

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.R
import com.prauga.pvot.designsystem.components.PvotDialog
import com.prauga.pvot.designsystem.components.PvotDialogAction
import com.prauga.pvot.designsystem.components.PvotDialogActionStyle
import com.prauga.pvot.designsystem.components.button.PvotIconButton
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

/** Sizes for [PvotDatePickerDialog]. */
public object PvotDatePickerDefaults {
    /** The shortest a day cell may be, so each day stays a full touch target. */
    public val DayMinHeight: Dp = 48.dp

    /** The ring around today when it isn't the picked day. */
    public val TodayRingWidth: Dp = 1.dp
}

/**
 * A date picked from a month grid in a [PvotDialog], with OK and Cancel. The grid opens on the
 * month of [initial], starts weeks on the locale's first day, rings today and fills the picked day.
 * Each day reads its full date and whether it is selected to TalkBack.
 *
 * @param visible Whether the dialog is shown
 * @param initial The date picked when the dialog opens
 * @param onDismiss Called on Cancel, back or a tap outside
 * @param onConfirm Called with the picked date on OK
 * @param modifier Modifier for the dialog's card
 * @param title The dialog's title, or null for none
 * @param today The date to ring as today
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
public fun PvotDatePickerDialog(
    visible: Boolean,
    initial: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    today: LocalDate = LocalDate.now(),
) {
    var picked by remember(visible, initial) { mutableStateOf(initial) }
    var month by rememberSaveable(visible, initial) { mutableStateOf(YearMonth.from(initial)) }
    PvotDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = title,
        modifier = modifier,
        content = {
            PvotMonthGrid(
                month = month,
                picked = picked,
                today = today,
                onMonthChange = { month = it },
                onPick = { picked = it },
            )
        },
        actions = {
            PvotDialogAction(
                label = stringResource(android.R.string.ok),
                onClick = { onConfirm(picked) },
                style = PvotDialogActionStyle.Primary,
            )
            PvotDialogAction(label = stringResource(android.R.string.cancel), onClick = onDismiss)
        },
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun PvotMonthGrid(
    month: YearMonth,
    picked: LocalDate,
    today: LocalDate,
    onMonthChange: (YearMonth) -> Unit,
    onPick: (LocalDate) -> Unit,
) {
    val locale: Locale = LocalConfiguration.current.locales[0]
    val firstDay = WeekFields.of(locale).firstDayOfWeek
    val days = remember(month, firstDay) { monthCells(month, firstDay) }
    val dayFormat =
        remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale) }
    val monthFormat = remember(locale) { DateTimeFormatter.ofPattern("LLLL yyyy", locale) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = month.format(monthFormat),
                style = MaterialTheme.typography.titleMedium,
                modifier =
                    Modifier.weight(1f).padding(start = PvotSpacing.S).semantics { heading() },
            )
            PvotIconButton(
                icon = painterResource(R.drawable.pvot_ic_chevron_left),
                contentDescription = stringResource(R.string.pvot_date_previous_month),
                onClick = { onMonthChange(month.minusMonths(1)) },
            )
            PvotIconButton(
                icon = painterResource(R.drawable.pvot_ic_chevron_right),
                contentDescription = stringResource(R.string.pvot_date_next_month),
                onClick = { onMonthChange(month.plusMonths(1)) },
            )
        }
        Row(modifier = Modifier.fillMaxWidth().clearAndSetSemantics {}) {
            for (offset in 0 until DAYS_IN_WEEK) {
                Text(
                    text = firstDay.plus(offset.toLong()).getDisplayName(TextStyle.NARROW, locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(vertical = PvotSpacing.XS),
                )
            }
        }
        days.chunked(DAYS_IN_WEEK).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(
                        modifier =
                            Modifier.weight(1f).heightIn(min = PvotDatePickerDefaults.DayMinHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day != null) {
                            DayCell(
                                day = day,
                                selected = day == picked,
                                today = day == today,
                                description = day.format(dayFormat),
                                onClick = { onPick(day) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun DayCell(
    day: LocalDate,
    selected: Boolean,
    today: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .aspectRatio(1f)
                .padding(PvotSpacing.XS / 2)
                .clip(CircleShape)
                .then(if (selected) Modifier.background(colors.primary) else Modifier)
                .then(
                    if (today && !selected) {
                        Modifier.border(
                            PvotDatePickerDefaults.TodayRingWidth,
                            colors.primary,
                            CircleShape,
                        )
                    } else {
                        Modifier
                    },
                )
                .clickable(onClick = onClick)
                .clearAndSetSemantics {
                    contentDescription = description
                    this.selected = selected
                    role = Role.Button
                },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) colors.onPrimary else colors.onSurface,
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
internal fun monthCells(month: YearMonth, firstDay: DayOfWeek): List<LocalDate?> {
    val first = month.atDay(1)
    val leading = (first.dayOfWeek.value - firstDay.value + DAYS_IN_WEEK) % DAYS_IN_WEEK
    val cells = List(leading) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    val trailing = (DAYS_IN_WEEK - cells.size % DAYS_IN_WEEK) % DAYS_IN_WEEK
    return cells + List(trailing) { null }
}

private const val DAYS_IN_WEEK = 7
