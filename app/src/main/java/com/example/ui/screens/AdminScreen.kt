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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusLogic
import com.example.data.CampusState
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneySoft

@Composable
fun CampusAdminScreen(
    campus: CampusState,
    onBack: () -> Unit,
    onResolveReport: (String, Boolean, String) -> Unit,
    onReviewApplication: (String, Boolean) -> Unit,
    onGenerateInvite: () -> Unit,
    onToggleHidePost: (String) -> Unit,
    onToggleOfficial: (String) -> Unit,
    onToggleGraduate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Reports", "Applications", "Invites", "Content", "Students", "Audit")
    var tab by remember { mutableStateOf("Reports") }
    val reports = campus.activity.filter { it.kind == "report" }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Campus admin", style = MaterialTheme.typography.headlineMedium)
            }
        }
        item {
            ScrollableTabRow(
                selectedTabIndex = tabs.indexOf(tab).coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = HiveInk,
                edgePadding = 0.dp
            ) {
                tabs.forEach { t ->
                    Tab(selected = tab == t, onClick = { tab = t }, text = { Text(t) })
                }
            }
        }

        when (tab) {
            "Reports" -> {
                if (reports.isEmpty()) {
                    item { Text("No student reports waiting.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    items(reports, key = { it.id }) { rep ->
                        var note by remember(rep.id) { mutableStateOf(rep.resolutionNote) }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(rep.body, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    "${if (rep.resolved) "Resolved" else "Open"} · ${CampusLogic.formatCampusDate(rep.createdAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = note,
                                    onValueChange = { note = it },
                                    label = { Text("Moderation note") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onResolveReport(rep.id, !rep.resolved, note) },
                                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(if (rep.resolved) "Reopen" else "Resolve")
                                }
                            }
                        }
                    }
                }
            }
            "Applications" -> {
                if (campus.applications.isEmpty()) {
                    item { Text("No pending student applications.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    items(campus.applications, key = { it.id }) { app ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${app.name} (@${app.username})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("${app.department} · Year ${app.year}, Sem ${app.semester} · Roll: ${app.roll}", style = MaterialTheme.typography.bodySmall)
                                if (app.invited) {
                                    Surface(color = HoneySoft, shape = RoundedCornerShape(10.dp)) {
                                        Text("Used invite code", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onReviewApplication(app.id, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                        shape = RoundedCornerShape(20.dp)
                                    ) { Text("Approve") }
                                    OutlinedButton(onClick = { onReviewApplication(app.id, false) }, shape = RoundedCornerShape(20.dp)) {
                                        Text("Reject")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "Invites" -> {
                item {
                    Button(
                        onClick = onGenerateInvite,
                        colors = ButtonDefaults.buttonColors(containerColor = HoneyBright, contentColor = HiveInk),
                        shape = RoundedCornerShape(24.dp)
                    ) { Text("Create single-use invite") }
                }
                items(campus.invites, key = { it }) { code ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(code, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text("Expires in 7 days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            "Content" -> {
                items(campus.posts.filter { !it.privateGroup }, key = { it.id }) { p ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.title, style = MaterialTheme.typography.labelLarge)
                                Text("${p.kind.label} · ${if (p.hidden) "Hidden" else "Visible"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(onClick = { onToggleHidePost(p.id) }, shape = RoundedCornerShape(20.dp)) {
                                Text(if (p.hidden) "Restore" else "Hide")
                            }
                        }
                    }
                }
            }
            "Students" -> {
                items(campus.people, key = { it.id }) { person ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(person.name, style = MaterialTheme.typography.labelLarge)
                            Text(
                                "${if (person.official) "Official publisher" else "Student"}${person.alumniYear?.let { " · Alumni $it" }.orEmpty()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onToggleOfficial(person.id) }, shape = RoundedCornerShape(20.dp)) {
                                    Text(if (person.official) "Remove publisher" else "Verify publisher")
                                }
                                OutlinedButton(onClick = { onToggleGraduate(person.id) }, shape = RoundedCornerShape(20.dp)) {
                                    Text(if (person.alumniYear != null) "Restore student" else "Graduate")
                                }
                            }
                        }
                    }
                }
            }
            "Audit" -> {
                items(campus.auditLog, key = { it.id }) { log ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(log.action, style = MaterialTheme.typography.labelLarge)
                            Text("${log.subject} · ${CampusLogic.formatCampusDate(log.loggedAt)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlatformAdminScreen(
    campus: CampusState,
    onBack: () -> Unit,
    onAddCollege: (String, String, String, String) -> Unit,
    onReviewRequest: (String, Boolean) -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    onRenewTerm: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Colleges", "Requests", "Term review", "Add college")
    var tab by remember { mutableStateOf("Colleges") }
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var adminEmail by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Main admin", style = MaterialTheme.typography.headlineMedium)
            }
        }
        item {
            ScrollableTabRow(
                selectedTabIndex = tabs.indexOf(tab).coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = HiveInk,
                edgePadding = 0.dp
            ) {
                tabs.forEach { t -> Tab(selected = tab == t, onClick = { tab = t }, text = { Text(t) }) }
            }
        }

        when (tab) {
            "Colleges" -> {
                items(campus.colleges, key = { it.id }) { c ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${c.name} · ${c.city}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text("Status: ${c.status} · ${c.students} students · Term ends ${CampusLogic.formatCampusDate(c.termUntil)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onUpdateStatus(c.id, if (c.status == "Open") "Paused" else "Open") },
                                    shape = RoundedCornerShape(20.dp)
                                ) { Text(if (c.status == "Open") "Pause" else "Open") }
                                OutlinedButton(
                                    onClick = { onUpdateStatus(c.id, if (c.status == "Suspended") "Open" else "Suspended") },
                                    shape = RoundedCornerShape(20.dp)
                                ) { Text(if (c.status == "Suspended") "Reopen" else "Suspend") }
                            }
                        }
                    }
                }
            }
            "Requests" -> {
                if (campus.collegeRequests.isEmpty()) {
                    item { Text("No new college requests.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    items(campus.collegeRequests, key = { it.id }) { r ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${r.name} (${r.city})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("Contact: ${r.contact}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onReviewRequest(r.id, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                        shape = RoundedCornerShape(20.dp)
                                    ) { Text("Approve") }
                                    OutlinedButton(onClick = { onReviewRequest(r.id, false) }, shape = RoundedCornerShape(20.dp)) { Text("Decline") }
                                }
                            }
                        }
                    }
                }
            }
            "Term review" -> {
                items(campus.colleges, key = { "tr_${it.id}" }) { c ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, style = MaterialTheme.typography.labelLarge)
                                Text("Term ends ${CampusLogic.formatCampusDate(c.termUntil)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onRenewTerm(c.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = HoneyBright, contentColor = HiveInk),
                                shape = RoundedCornerShape(20.dp)
                            ) { Text("Renew 1y") }
                        }
                    }
                }
            }
            "Add college" -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("College name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website (https://)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = adminEmail, onValueChange = { adminEmail = it }, label = { Text("Reserve admin email (optional)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    onAddCollege(name, city, website, adminEmail)
                                    name = ""; city = ""; website = ""; adminEmail = ""
                                    tab = "Colleges"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Create college") }
                        }
                    }
                }
            }
        }
    }
}
