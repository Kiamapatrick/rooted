package com.rooted.app.feature.faith

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rooted.app.R
import com.rooted.app.core.design.ContentRow
import com.rooted.app.core.design.FigtreeFontFamily
import com.rooted.app.core.design.Hairline
import com.rooted.app.core.design.LiterataFontFamily
import com.rooted.app.core.design.RootedSpacing
import com.rooted.app.core.design.RootedTheme
import com.rooted.app.core.design.ScreenHeader
import com.rooted.app.domain.model.BibleBook

@Composable
fun FaithScreen(
    viewModel: FaithViewModel,
    modifier: Modifier = Modifier,
    onDailyReadingsClick: () -> Unit = {},
    onReadBibleClick: () -> Unit,
    onRosaryClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "FAITH",
            title = "Faith & Scripture"
        )

        Box(
            modifier = Modifier
                .width(40.dp)
                .height(2.dp)
                .background(RootedTheme.colors.accent)
        )
        Spacer(modifier = Modifier.height(RootedSpacing.lg))

        Text(
            text = "Daily readings, prayers, and sacred scripture",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = LiterataFontFamily,
                fontStyle = FontStyle.Italic
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
        Hairline()
        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        ContentRow(
            title = "Pray the Rosary",
            supporting = "A guided, bead-by-bead prayer",
            onClick = onRosaryClick,
            showChevron = true
        )

        ContentRow(
            title = "Daily Mass Readings",
            supporting = "Today's readings and responsorial psalm",
            onClick = onDailyReadingsClick,
            showChevron = true
        )

        ContentRow(
            title = "Read the Bible",
            supporting = "World English Bible (Catholic Edition)",
            onClick = onReadBibleClick,
            showChevron = true
        )

        Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))

        Text(
            text = uiState.attribution,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(RootedSpacing.xl))
    }
}

@Composable
fun BibleBookListScreen(
    viewModel: FaithViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onBookClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val otBooks = uiState.books.filter { it.testament == "OT" }
    val deutBooks = uiState.books.filter { it.testament == "DEUTEROCANON" }
    val ntBooks = uiState.books.filter { it.testament == "NT" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "BIBLE",
            title = "Books of Scripture",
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

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if (otBooks.isNotEmpty()) {
                item {
                    Text(
                        text = "OLD TESTAMENT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = RootedSpacing.sm)
                    )
                }
                items(otBooks, key = { it.id }) { book ->
                    BibleBookRow(book = book, onClick = { onBookClick(book.id) })
                }
            }

            if (deutBooks.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(RootedSpacing.md))
                    Text(
                        text = "DEUTEROCANONICAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = RootedSpacing.sm)
                    )
                }
                items(deutBooks, key = { it.id }) { book ->
                    BibleBookRow(book = book, onClick = { onBookClick(book.id) })
                }
            }

            if (ntBooks.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(RootedSpacing.md))
                    Text(
                        text = "NEW TESTAMENT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = RootedSpacing.sm)
                    )
                }
                items(ntBooks, key = { it.id }) { book ->
                    BibleBookRow(book = book, onClick = { onBookClick(book.id) })
                }
            }
        }
    }
}

@Composable
fun BibleBookRow(
    book: BibleBook,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = RootedSpacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = book.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${book.chapterCount} chapters",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(RootedSpacing.sm))
        Hairline()
    }
}

@Composable
fun ChapterPickerScreen(
    bookId: Long,
    viewModel: FaithViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onChapterClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val book = uiState.books.find { it.id == bookId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        ScreenHeader(
            overline = "CHAPTERS",
            title = book?.name ?: "Select Chapter",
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

        val chapterCount = book?.chapterCount ?: 0
        val chapters = (1..chapterCount).toList()

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(RootedSpacing.md),
            verticalArrangement = Arrangement.spacedBy(RootedSpacing.md)
        ) {
            items(chapters) { ch ->
                Box(
                    modifier = Modifier
                        .clickable { onChapterClick(ch) }
                        .padding(RootedSpacing.md),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun ChapterReaderScreen(
    bookId: Long,
    chapter: Int,
    viewModel: ChapterReaderViewModel,
    modifier: Modifier = Modifier,
    startVerse: Int? = null,
    endVerse: Int? = null,
    onBack: () -> Unit,
    onNavigateChapter: (Long, Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val book = uiState.book
    val listState = rememberLazyListState()

    val validStartVerse = startVerse?.takeIf { it > 0 }
    val validEndVerse = if (validStartVerse != null) {
        endVerse?.takeIf { it >= validStartVerse } ?: validStartVerse
    } else {
        null
    }

    LaunchedEffect(uiState.verses, validStartVerse) {
        if (validStartVerse != null && uiState.verses.isNotEmpty()) {
            val verseIndex = uiState.verses.indexOfFirst { it.verse >= validStartVerse }
            if (verseIndex >= 0) {
                // +1 accounts for the ScreenHeader item at index 0
                listState.scrollToItem(verseIndex + 1)
            }
        }
    }

    val accentColor = RootedTheme.colors.accent
    val markedTint = accentColor.copy(alpha = 0.10f)
    val superscriptSize = MaterialTheme.typography.labelSmall.fontSize
    val verseNumberColor = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = RootedSpacing.screenHorizontal)
    ) {
        item(key = "header") {
            ScreenHeader(
                overline = book?.name ?: "",
                title = "Chapter $chapter",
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
        }

        items(uiState.verses, key = { "${it.chapter}:${it.verse}" }) { v ->
            val isMarked = validStartVerse != null && validEndVerse != null &&
                v.verse in validStartVerse..validEndVerse

            val verseAnnotated = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontFamily = FigtreeFontFamily,
                        fontSize = superscriptSize,
                        baselineShift = BaselineShift.Superscript,
                        color = verseNumberColor
                    )
                ) {
                    append("${v.verse} ")
                }
                append(v.text)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isMarked) {
                            Modifier
                                .background(markedTint)
                                .drawBehind {
                                    drawRect(
                                        color = accentColor,
                                        topLeft = Offset.Zero,
                                        size = Size(width = 3.dp.toPx(), height = size.height)
                                    )
                                }
                                .padding(start = RootedSpacing.md, end = RootedSpacing.sm, top = RootedSpacing.xs, bottom = RootedSpacing.xs)
                        } else {
                            Modifier.padding(vertical = RootedSpacing.xs)
                        }
                    )
            ) {
                Text(
                    text = verseAnnotated,
                    style = RootedTheme.type.scripture,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item(key = "footer") {
            Spacer(modifier = Modifier.height(RootedSpacing.sectionGap))
            Hairline()
            Spacer(modifier = Modifier.height(RootedSpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (chapter > 1) {
                    TextButton(onClick = { onNavigateChapter(bookId, chapter - 1) }) {
                        Text("Previous Chapter", color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (book != null && chapter < book.chapterCount) {
                    TextButton(onClick = { onNavigateChapter(bookId, chapter + 1) }) {
                        Text("Next Chapter", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(RootedSpacing.xl))
        }
    }
}
