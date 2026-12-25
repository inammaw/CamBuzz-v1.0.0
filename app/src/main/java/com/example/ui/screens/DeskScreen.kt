package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusConstants
import com.example.data.CampusLogic
import com.example.data.CampusState
import com.example.data.DeskEntry
import com.example.data.Post
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneySoft
import java.util.UUID

@Composable
fun DeskScreen(
    campus: CampusState,
    tab: String,
    onChangeTab: (String) -> Unit,
    onOpenPost: (Post) -> Unit,
    onOpenProfile: (String) -> Unit,
    onCreateBoardPost: (String) -> Unit,
    onSaveEntry: (DeskEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val toolNames = remember { CampusConstants.academicTools.map { it.first } }
    var search by remember { mutableStateOf("") }
    var includeClosed by remember { mutableStateOf(false) }

    val needle = search.trim().lowercase().removePrefix("@").removePrefix("#")

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        if (tab.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onChangeTab(""); search = "" }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Campus desk")
                    }
                    Text(tab, style = MaterialTheme.typography.headlineMedium)
                }
            }
        } else {
            item {
                Text("Campus desk", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Academic tools, campus boards, and unified search.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (tab !in toolNames) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = {
                        Text(if (tab.isNotEmpty()) "Search $tab" else "Search people, clubs, events, posts")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("desk_search_input")
                )
            }

            if (tab.isEmpty() && needle.isEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Book, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Academic hub", style = MaterialTheme.typography.titleLarge)
                    }
                }
                items(CampusConstants.academicTools, key = { it.first }) { (tool, subtitle) ->
                    DeskNavCard(title = tool, subtitle = subtitle, onClick = { onChangeTab(tool) })
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Explore, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Campus boards", style = MaterialTheme.typography.titleLarge)
                    }
                }
                items(CampusConstants.boards, key = { it }) { board ->
                    val openCount = campus.posts.count {
                        !it.hidden && it.info["board"] == board && !CampusLogic.isBoardEnded(it.info)
                    }
                    DeskNavCard(
                        title = board,
                        subtitle = "$openCount open",
                        onClick = { onChangeTab(board) }
                    )
                }
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (tab.isNotEmpty()) {
                            Button(
                                onClick = { onCreateBoardPost(tab) },
                                colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Post here")
                            }
                            FilterChip(
                                selected = includeClosed,
                                onClick = { includeClosed = !includeClosed },
                                label = { Text(if (includeClosed) "Include closed" else "Open only") }
                            )
                        } else if (search.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    onSaveEntry(
                                        DeskEntry(
                                            id = UUID.randomUUID().toString(),
                                            section = "Searches",
                                            label = search.trim()
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Text("Save search")
                            }
                        }
                    }
                }

                if (tab.isEmpty() && needle.isNotEmpty()) {
                    val matchedPeople = campus.people.filter {
                        listOf(it.name, it.username, it.details["department"], it.details["interests"], it.details["skills"])
                            .joinToString(" ").lowercase().contains(needle)
                    }
                    items(matchedPeople, key = { "p_${it.id}" }) { person ->
                        DeskNavCard(
                            title = person.name,
                            subtitle = if (person.username.isNotBlank()) "@${person.username}" else "Student",
                            onClick = { onOpenProfile(person.id) }
                        )
                    }
                }

                val matchedPosts = campus.posts.filter { p ->
                    !p.hidden && !p.privateGroup &&
                        (tab.isEmpty() || (p.info["board"] == tab && (includeClosed || !CampusLogic.isBoardEnded(p.info)))) &&
                        (needle.isEmpty() || listOf(p.title, p.body, p.place, p.tag, p.info["board"], p.info["subject"], p.info["location"], p.info["skills"])
                            .joinToString(" ").lowercase().contains(needle))
                }
                items(matchedPosts, key = { "bp_${it.id}" }) { p ->
                    val statusTag = if (p.info["board"] != null && CampusLogic.isBoardEnded(p.info)) " · Closed" else ""
                    DeskNavCard(
                        title = p.title,
                        subtitle = "${p.info["board"] ?: p.kind.label} · ${p.tag}$statusTag",
                        onClick = { onOpenPost(p) }
                    )
                }
            }
        } else {
            // Academic Hub Tool Content
            item {
                Text(
                    "Private to you · Saved locally on this device",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                AcademicToolPanel(
                    tab = tab,
                    entries = campus.deskEntries.filter { it.section == tab },
                    onSaveEntry = onSaveEntry,
                    onDeleteEntry = onDeleteEntry,
                    onRunSavedSearch = { q ->
                        onChangeTab("")
                        search = q
                    }
                )
            }
        }
    }
}

@Composable
private fun DeskNavCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AcademicToolPanel(
    tab: String,
    entries: List<DeskEntry>,
    onSaveEntry: (DeskEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onRunSavedSearch: (String) -> Unit
) {
    var selectedTerm by remember { mutableStateOf("5") }
    var label by remember { mutableStateOf("") }
    var fieldA by remember { mutableStateOf("") }
    var fieldB by remember { mutableStateOf("") }
    var fieldC by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (tab == "Grades") {
            val cgpa = CampusLogic.calculateGpa(entries)
            val sgpa = CampusLogic.calculateGpa(entries.filter { it.data["term"] == selectedTerm })
            Surface(color = HoneyBright, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("CGPA $cgpa · SGPA $sgpa", style = MaterialTheme.typography.headlineMedium, color = HiveInk)
                    Text("Credit-weighted 10-point scale", style = MaterialTheme.typography.bodySmall, color = HiveInk.copy(alpha = 0.75f))
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((1..8).map { it.toString() }) { s ->
                            FilterChip(
                                selected = selectedTerm == s,
                                onClick = { selectedTerm = s },
                                label = { Text("S$s") }
                            )
                        }
                    }
                }
            }
        }

        if (tab != "Stars" && tab != "Searches") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add $tab entry", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(if (tab == "Tasks") "Task name" else "Subject") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    when (tab) {
                        "Timetable" -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = fieldA,
                                    onValueChange = { fieldA = it },
                                    label = { Text("Start (e.g. 09:30)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fieldB,
                                    onValueChange = { fieldB = it },
                                    label = { Text("End (e.g. 10:30)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = fieldC,
                                onValueChange = { fieldC = it },
                                label = { Text("Day & Room (e.g. Monday · Lab 2)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "Tasks" -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = fieldA,
                                    onValueChange = { fieldA = it },
                                    label = { Text("Due (YYYY-MM-DD)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fieldB,
                                    onValueChange = { fieldB = it },
                                    label = { Text("Type (Exam/Task)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        "Attendance" -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = fieldA,
                                    onValueChange = { fieldA = it },
                                    label = { Text("Attended") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fieldB,
                                    onValueChange = { fieldB = it },
                                    label = { Text("Total") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fieldC,
                                    onValueChange = { fieldC = it },
                                    label = { Text("Target %") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        "Grades" -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = fieldA,
                                    onValueChange = { fieldA = it },
                                    label = { Text("Credits") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fieldB,
                                    onValueChange = { fieldB = it },
                                    label = { Text("Grade points (0-10)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    if (error.isNotEmpty()) {
                        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            error = ""
                            if (label.isBlank()) {
                                error = "Enter a name."
                                return@Button
                            }
                            val data = when (tab) {
                                "Timetable" -> mapOf("time" to fieldA.ifBlank { "09:00" }, "end" to fieldB.ifBlank { "10:00" }, "room" to fieldC, "day" to "1")
                                "Tasks" -> mapOf("date" to fieldA.ifBlank { CampusLogic.dateKey() }, "type" to fieldB.ifBlank { "Assignment" }, "done" to "")
                                "Attendance" -> {
                                    val att = fieldA.toIntOrNull() ?: 0
                                    val tot = fieldB.toIntOrNull() ?: 0
                                    if (att > tot) {
                                        error = "Attended cannot exceed total."
                                        return@Button
                                    }
                                    mapOf("attended" to att.toString(), "total" to tot.toString(), "target" to (fieldC.toIntOrNull() ?: 75).toString())
                                }
                                "Grades" -> mapOf("term" to selectedTerm, "credits" to (fieldA.toDoubleOrNull() ?: 3.0).toString(), "points" to (fieldB.toDoubleOrNull() ?: 8.0).coerceIn(0.0, 10.0).toString())
                                else -> emptyMap()
                            }
                            onSaveEntry(DeskEntry(id = UUID.randomUUID().toString(), section = tab, label = label.trim(), data = data))
                            label = ""; fieldA = ""; fieldB = ""; fieldC = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Add entry")
                    }
                }
            }
        }

        if (entries.isEmpty()) {
            Text(
                when (tab) {
                    "Stars" -> "Star a message from any conversation to keep it here."
                    "Searches" -> "Save a search from Campus desk to run it again."
                    else -> "No entries added yet."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            entries.forEach { entry ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.label, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                val detail = when (tab) {
                                    "Timetable" -> "${CampusConstants.daysOfWeek.getOrElse(entry.data["day"]?.toIntOrNull() ?: 1) { "Monday" }} · ${entry.data["time"]} – ${entry.data["end"]} · ${entry.data["room"].orEmpty()}"
                                    "Tasks" -> "${entry.data["type"] ?: "Task"} · Due ${entry.data["date"].orEmpty()}"
                                    "Attendance" -> {
                                        val a = entry.data["attended"]?.toIntOrNull() ?: 0
                                        val t = entry.data["total"]?.toIntOrNull() ?: 0
                                        val target = entry.data["target"]?.toIntOrNull() ?: 75
                                        "$a/$t · Target $target% · ${CampusLogic.attendanceSummary(a, t, target)}"
                                    }
                                    "Grades" -> "S${entry.data["term"]} · ${entry.data["credits"]} credits · ${entry.data["points"]} points"
                                    "Stars" -> entry.data["text"].orEmpty()
                                    else -> "Tap to search"
                                }
                                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete entry")
                            }
                        }

                        if (tab == "Attendance") {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = HoneySoft,
                                    shape = RoundedCornerShape(16.dp),
                                    onClick = {
                                        val a = (entry.data["attended"]?.toIntOrNull() ?: 0) + 1
                                        val t = (entry.data["total"]?.toIntOrNull() ?: 0) + 1
                                        onSaveEntry(entry.copy(data = entry.data + mapOf("attended" to a.toString(), "total" to t.toString())))
                                    }
                                ) {
                                    Text("Present", modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(16.dp),
                                    onClick = {
                                        val t = (entry.data["total"]?.toIntOrNull() ?: 0) + 1
                                        onSaveEntry(entry.copy(data = entry.data + mapOf("total" to t.toString())))
                                    }
                                ) {
                                    Text("Absent", modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        } else if (tab == "Tasks") {
                            val done = entry.data["done"] == "yes"
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = if (done) HoneyBright else HoneySoft,
                                shape = RoundedCornerShape(16.dp),
                                onClick = {
                                    onSaveEntry(entry.copy(data = entry.data + ("done" to if (done) "" else "yes")))
                                }
                            ) {
                                Text(
                                    if (done) "Completed ✓" else "Mark done",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        } else if (tab == "Searches") {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = HoneySoft,
                                shape = RoundedCornerShape(16.dp),
                                onClick = { onRunSavedSearch(entry.label) }
                            ) {
                                Text("Run search", modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
