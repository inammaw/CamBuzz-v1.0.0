package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CampusLogic
import com.example.data.CampusState
import com.example.data.Post
import com.example.data.Section
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PostCard
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import java.util.Calendar

@Composable
fun EventsScreen(
    campus: CampusState,
    onOpenPost: (Post) -> Unit,
    onToggleMark: (Post, String) -> Unit,
    onCreateEvent: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var viewMode by remember { mutableStateOf("Upcoming") } // Upcoming, Going, Past, All
    var selectedTag by remember { mutableStateOf("All") }
    var showCalendar by remember { mutableStateOf(false) }

    val nowCal = remember { Calendar.getInstance() }
    var calYear by remember { mutableIntStateOf(nowCal.get(Calendar.YEAR)) }
    var calMonth by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH)) }
    var pickedDayKey by remember { mutableStateOf("") }

    val peopleMap = campus.people.associateBy { it.id }
    val marksByPost = campus.marks.groupBy { it.post }
    val allEvents = campus.posts.filter { !it.hidden && it.kind == Section.Events }
    val tags = remember(allEvents) { listOf("All") + allEvents.map { it.tag }.distinct() }

    val eventDayKeys = remember(allEvents) {
        allEvents.filter { it.start > 0L }.map { CampusLogic.dateKey(it.start) }.toSet()
    }

    val now = System.currentTimeMillis()
    val filtered = allEvents.filter { event ->
        val matchesQuery = query.isBlank() ||
            event.title.contains(query, ignoreCase = true) ||
            event.place.contains(query, ignoreCase = true) ||
            event.tag.contains(query, ignoreCase = true)
        val matchesTag = selectedTag == "All" || event.tag == selectedTag
        val matchesDay = pickedDayKey.isEmpty() || CampusLogic.dateKey(event.start) == pickedDayKey
        val status = CampusLogic.eventStatus(event, now)
        val isGoing = marksByPost[event.id]?.any { it.uid == campus.me && it.kind == "going" } == true
        val matchesView = when (viewMode) {
            "Upcoming" -> status == "Upcoming" || status == "Live now"
            "Going" -> isGoing
            "Past" -> status == "Past"
            else -> true
        }
        matchesQuery && matchesTag && matchesDay && matchesView
    }.sortedBy { it.start }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Events", style = MaterialTheme.typography.headlineLarge)
                Surface(
                    color = if (showCalendar) HoneyBright else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    onClick = { showCalendar = !showCalendar },
                    modifier = Modifier.testTag("toggle_event_calendar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = if (showCalendar) Icons.Outlined.ViewAgenda else Icons.Outlined.CalendarMonth,
                            contentDescription = "Toggle calendar",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(if (showCalendar) "List" else "Calendar", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search events or venues") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Upcoming", "Going", "Past", "All")) { tab ->
                    FilterChip(
                        selected = viewMode == tab,
                        onClick = { viewMode = tab },
                        label = { Text(tab) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HoneyBright,
                            selectedLabelColor = HiveInk
                        )
                    )
                }
                items(tags.filter { it != "All" }) { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = if (selectedTag == tag) "All" else tag },
                        label = { Text(tag) }
                    )
                }
            }
        }

        if (showCalendar) {
            item {
                MonthCalendarCard(
                    year = calYear,
                    monthZeroIndexed = calMonth,
                    eventDayKeys = eventDayKeys,
                    pickedDayKey = pickedDayKey,
                    onPrevMonth = {
                        if (calMonth == 0) {
                            calMonth = 11
                            calYear--
                        } else calMonth--
                    },
                    onNextMonth = {
                        if (calMonth == 11) {
                            calMonth = 0
                            calYear++
                        } else calMonth++
                    },
                    onPickDay = { key ->
                        pickedDayKey = if (pickedDayKey == key) "" else key
                    }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.EventBusy,
                    title = "No matching events",
                    subtitle = if (pickedDayKey.isNotEmpty()) {
                        "No events scheduled on $pickedDayKey."
                    } else {
                        "Try another filter or add a new campus event."
                    },
                    actionLabel = if (pickedDayKey.isNotEmpty()) "Clear date" else "Add event",
                    onAction = {
                        if (pickedDayKey.isNotEmpty()) pickedDayKey = "" else onCreateEvent()
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { event ->
                PostCard(
                    post = event,
                    uid = campus.me,
                    author = peopleMap[event.owner],
                    marks = marksByPost[event.id].orEmpty(),
                    onOpen = onOpenPost,
                    onToggleMark = onToggleMark
                )
            }
        }
    }
}

@Composable
private fun MonthCalendarCard(
    year: Int,
    monthZeroIndexed: Int,
    eventDayKeys: Set<String>,
    pickedDayKey: String,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPickDay: (String) -> Unit
) {
    val firstDayCal = remember(year, monthZeroIndexed) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val offset = firstDayCal.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = firstDayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val cells = buildList<Int?> {
        repeat(offset) { add(null) }
        for (d in 1..daysInMonth) add(d)
    }.chunked(7)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month")
                }
                Text(
                    text = CampusLogic.formatMonthYear(year, monthZeroIndexed),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month")
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                    )
                }
            }
            cells.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (i in 0 until 7) {
                        val day = week.getOrNull(i)
                        if (day == null) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val key = String.format("%04d-%02d-%02d", year, monthZeroIndexed + 1, day)
                            val hasEvent = key in eventDayKeys
                            val picked = key == pickedDayKey
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            picked -> HiveInk
                                            hasEvent -> HoneyBright
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onPickDay(key) }
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (hasEvent || picked) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (picked) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
