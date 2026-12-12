package com.rooted.app.feature.faith

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.FigtreeFontFamily
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.FirstChapterInfo
import com.rooted.app.domain.model.PassageVerse
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingKind
import com.rooted.app.domain.model.ReadingSegment
import com.rooted.app.domain.model.ReadingsDateRange
import com.rooted.app.domain.model.VerseOfTheDayText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DailyReadingsScreen(
    viewModel: DailyReadingsViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onOpenChapterReader: (bookId: Long, chapter: Int, startVerse: Int, endVerse: Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }

    DailyReadingsContent(
        uiState = uiState,
        modifier = modifier,
        onBack = onBack,
        onPreviousDay = viewModel::previousDay,
        onNextDay = viewModel::nextDay,
        onChooseDateClick = { showDatePicker = true },
        onOpenChapterReader = onOpenChapterReader
    )

    if (showDatePicker) {
        ReadingsDatePickerDialog(
            selectedDate = uiState.selectedDate,
            dateRange = uiState.dateRange,
            onDateSelected = viewModel::selectDate,
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
fun DailyReadingsContent(
    uiState: DailyReadingsUiState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onChooseDateClick: () -> Unit,
    onOpenChapterReader: (bookId: Long, chapter: Int, startVerse: Int, endVerse: Int) -> Unit
) {
    val overlineDate = remember(uiState.selectedDate) {
        uiState.selectedDate
            .format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
            .uppercase()
    }

    val dayReadings = uiState.dayReadings

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = overlineDate,
            title = dayReadings?.title ?: "Daily Readings",
            leading = {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DayNavTextAction(
                label = "Previous day",
                onClick = onPreviousDay
            )
            DayNavTextAction(
                label = "Choose date",
                onClick = onChooseDateClick
            )
            DayNavTextAction(
                label = "Next day",
                onClick = onNextDay
            )
        }

        Spacer(modifier = Modifier.height(RootedSpacing.md))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        if (dayReadings != null && uiState.readingItems.isNotEmpty()) {
            uiState.readingItems.forEachIndexed { index, item ->
                ReadingSection(
                    item = item,
                    onReferenceClick = { first ->
                        onOpenChapterReader(
                            first.bookId,
                            first.chapter,
                            first.startVerse,
                            first.endVerse
                        )
                    }
                )
                if (index < uiState.readingItems.lastIndex) {
                    Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
                    Hairline()
                    Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
                }
            }

            Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
            Hairline()
            Spacer(modifier = Modifier.height(RootedSpacing.lg))

            Text(
                text = "Text: World English Bible. Verse numbers follow the lectionary; wording may differ from what is read at Mass.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (dayReadings.hasAlternates) {
                Spacer(modifier = Modifier.height(RootedSpacing.sm))
                Text(
                    text = "This day has more than one Mass; showing the main one.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (!uiState.isLoading) {
            Text(
                text = "Readings for this day are not in the app yet.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(RootedSpacing.md))
            Text(
                text = "Try another date, or spend a quiet moment with today's verse.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val vod = uiState.verseOfTheDay
            Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
            if (vod != null) {
                val refLabel = "${vod.bookName} ${vod.chapter}:${vod.verseStart}${if (vod.verseStart != vod.verseEnd) "-${vod.verseEnd}" else ""}"
                ContentRow(
                    title = "Read the verse of the day",
                    supporting = refLabel,
                    onClick = {
                        onOpenChapterReader(
                            vod.bookId,
                            vod.chapter,
                            vod.verseStart,
                            vod.verseEnd
                        )
                    },
                    showChevron = true
                )
            } else {
                ContentRow(
                    title = "Back to Faith",
                    onClick = onBack,
                    showChevron = true
                )
            }
        }

        Spacer(modifier = Modifier.height(RootedSpacing.xxxl))
    }
}

@Composable
private fun DayNavTextAction(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(horizontal = RootedSpacing.xs),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = RootedTheme.type.button,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ReadingSection(
    item: ReadingDisplayItem,
    onReferenceClick: (FirstChapterInfo) -> Unit
) {
    val reading = item.reading
    val firstChapter = item.firstChapter

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = reading.kind.displayOverline(),
            style = RootedTheme.type.label,
            color = RootedTheme.colors.accentText
        )
        Spacer(modifier = Modifier.height(RootedSpacing.xs))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .then(
                    if (firstChapter != null) {
                        Modifier.clickable(
                            onClickLabel = "Open ${reading.displayReference} in Bible reader",
                            onClick = { onReferenceClick(firstChapter) }
                        )
                    } else {
                        Modifier
                    }
                )
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = reading.displayReference,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            if (firstChapter != null) {
                Spacer(modifier = Modifier.width(RootedSpacing.sm))
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(RootedSpacing.md))

        if (reading.resolved && item.verses.isNotEmpty()) {
            val superscriptSize = MaterialTheme.typography.labelSmall.fontSize
            val verseColor = MaterialTheme.colorScheme.onSurfaceVariant
            val passageAnnotated = remember(item.verses, verseColor, superscriptSize) {
                buildAnnotatedString {
                    var lastChapter: Int? = null
                    item.verses.forEach { verse ->
                        val showChapter = lastChapter != null && verse.chapter != lastChapter
                        lastChapter = verse.chapter
                        val marker = if (showChapter) "${verse.chapter}:${verse.verse} " else "${verse.verse} "
                        withStyle(
                            SpanStyle(
                                fontFamily = FigtreeFontFamily,
                                fontSize = superscriptSize,
                                baselineShift = BaselineShift.Superscript,
                                color = verseColor
                            )
                        ) {
                            append(marker)
                        }
                        append("${verse.text} ")
                    }
                }
            }

            Text(
                text = passageAnnotated,
                style = RootedTheme.type.scripture,
                color = MaterialTheme.colorScheme.onSurface
            )
        } else {
            Text(
                text = "Passage text is not available in this translation.",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun ReadingKind.displayOverline(): String = when (this) {
    ReadingKind.FIRST_READING -> "FIRST READING"
    ReadingKind.PSALM -> "RESPONSORIAL PSALM"
    ReadingKind.SECOND_READING -> "SECOND READING"
    ReadingKind.GOSPEL -> "GOSPEL"
}

fun ReadingKind.displayLabel(): String = when (this) {
    ReadingKind.FIRST_READING -> "First reading"
    ReadingKind.PSALM -> "Responsorial psalm"
    ReadingKind.SECOND_READING -> "Second reading"
    ReadingKind.GOSPEL -> "Gospel"
}

@Composable
fun ReadingsDatePickerDialog(
    selectedDate: LocalDate,
    dateRange: ReadingsDateRange?,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val clampedInitial = remember(selectedDate, dateRange) {
        if (dateRange == null) {
            selectedDate
        } else when {
            selectedDate.isBefore(dateRange.minDate) -> dateRange.minDate
            selectedDate.isAfter(dateRange.maxDate) -> dateRange.maxDate
            else -> selectedDate
        }
    }

    val initialMillis = clampedInitial
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                if (dateRange == null) return true
                val date = Instant.ofEpochMilli(utcTimeMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate()
                return !date.isBefore(dateRange.minDate) && !date.isAfter(dateRange.maxDate)
            }

            override fun isSelectableYear(year: Int): Boolean {
                if (dateRange == null) return true
                return year in dateRange.minDate.year..dateRange.maxDate.year
            }
        }
    )

    val pickerColors = DatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        headlineContentColor = MaterialTheme.colorScheme.primary,
        weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        subheadContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        navigationContentColor = MaterialTheme.colorScheme.onSurface,
        yearContentColor = MaterialTheme.colorScheme.onSurface,
        currentYearContentColor = MaterialTheme.colorScheme.primary,
        selectedYearContentColor = MaterialTheme.colorScheme.onPrimary,
        selectedYearContainerColor = MaterialTheme.colorScheme.primary,
        dayContentColor = MaterialTheme.colorScheme.onSurface,
        disabledDayContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
        selectedDayContainerColor = MaterialTheme.colorScheme.primary,
        todayContentColor = MaterialTheme.colorScheme.primary,
        todayDateBorderColor = MaterialTheme.colorScheme.primary,
        dividerColor = MaterialTheme.colorScheme.outline
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.medium,
        colors = pickerColors,
        confirmButton = {
            TextButton(
                enabled = datePickerState.selectedDateMillis != null,
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val localDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onDateSelected(localDate)
                    }
                    onDismiss()
                }
            ) {
                Text("Confirm", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            colors = pickerColors
        )
    }
}

private fun previewReadingsUiState(): DailyReadingsUiState {
    val date = LocalDate.of(2026, 12, 12)
    val first = Reading(
        kind = ReadingKind.FIRST_READING,
        displayReference = "Zechariah 2:14-17",
        segments = emptyList(),
        resolved = false
    )
    val psalm = Reading(
        kind = ReadingKind.PSALM,
        displayReference = "Judith 13:18bcde, 19",
        segments = listOf(ReadingSegment("JDT", 13, 18, 13, 19)),
        resolved = true
    )
    val gospel = Reading(
        kind = ReadingKind.GOSPEL,
        displayReference = "Luke 1:26-38",
        segments = listOf(ReadingSegment("LUK", 1, 26, 1, 38)),
        resolved = true
    )
    return DailyReadingsUiState(
        selectedDate = date,
        dayReadings = DayReadings(
            date = date,
            title = "Feast of Our Lady of Guadalupe",
            season = "ADVENT",
            readings = listOf(first, psalm, gospel),
            hasAlternates = false
        ),
        readingItems = listOf(
            ReadingDisplayItem(first, emptyList(), null),
            ReadingDisplayItem(
                psalm,
                listOf(
                    PassageVerse("Judith", 13, 18, "Blessed are you, daughter, by the Most High God, above all the women on the earth.", 1L),
                    PassageVerse("Judith", 13, 19, "For your hope will not depart from the hearts of men who remember the strength of God forever.", 1L)
                ),
                FirstChapterInfo(1L, 13, 18, 19)
            ),
            ReadingDisplayItem(
                gospel,
                listOf(
                    PassageVerse("Luke", 1, 26, "Now in the sixth month, the angel Gabriel was sent from God to a city of Galilee named Nazareth,", 42L),
                    PassageVerse("Luke", 1, 27, "to a virgin pledged to be married to a man whose name was Joseph, of David's house.", 42L)
                ),
                FirstChapterInfo(42L, 1, 26, 38)
            )
        ),
        dateRange = ReadingsDateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2028, 5, 16)),
        isLoading = false
    )
}

@Preview(showBackground = true)
@Composable
fun DailyReadingsScreenLightPreview() {
    RootedTheme(darkTheme = false) {
        DailyReadingsContent(
            uiState = previewReadingsUiState(),
            onBack = {},
            onPreviousDay = {},
            onNextDay = {},
            onChooseDateClick = {},
            onOpenChapterReader = { _, _, _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DailyReadingsScreenDarkPreview() {
    RootedTheme(darkTheme = true) {
        DailyReadingsContent(
            uiState = previewReadingsUiState(),
            onBack = {},
            onPreviousDay = {},
            onNextDay = {},
            onChooseDateClick = {},
            onOpenChapterReader = { _, _, _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DailyReadingsEmptyPreview() {
    RootedTheme(darkTheme = false) {
        DailyReadingsContent(
            uiState = DailyReadingsUiState(
                selectedDate = LocalDate.of(2029, 1, 1),
                dayReadings = null,
                readingItems = emptyList(),
                verseOfTheDay = VerseOfTheDayText(
                    bookName = "Psalms",
                    bookCode = "PSA",
                    chapter = 23,
                    verseStart = 1,
                    verseEnd = 3,
                    text = "Yahweh is my shepherd; I shall lack nothing.",
                    bookId = 23L
                ),
                isLoading = false
            ),
            onBack = {},
            onPreviousDay = {},
            onNextDay = {},
            onChooseDateClick = {},
            onOpenChapterReader = { _, _, _, _ -> }
        )
    }
}
