package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusLogic
import com.example.data.CampusState
import com.example.data.Post
import com.example.data.Section
import com.example.ui.components.CamBuzzAvatar
import com.example.ui.components.CampusDrawableImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PostCard
import com.example.ui.components.TagPill
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneySoft

@Composable
fun ClubsScreen(
    campus: CampusState,
    activeClubId: String?,
    onOpenClub: (String) -> Unit,
    onBackFromClub: () -> Unit,
    onToggleMark: (Post, String) -> Unit,
    onOpenClubChat: (String) -> Unit,
    onPostAnnouncement: (clubId: String, headline: String, body: String) -> Unit,
    onManageMember: (clubId: String, memberId: String, role: String?) -> Unit,
    onTransferOwnership: (clubId: String, newOwnerId: String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onStartClub: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeClubId != null) {
        val club = campus.posts.firstOrNull { it.id == activeClubId }
        if (club != null) {
            ClubDetailView(
                club = club,
                campus = campus,
                onBack = onBackFromClub,
                onToggleJoin = { onToggleMark(club, "join") },
                onOpenChat = { onOpenClubChat(club.id) },
                onPostAnnouncement = { h, b -> onPostAnnouncement(club.id, h, b) },
                onManageMember = { uid, role -> onManageMember(club.id, uid, role) },
                onTransferOwnership = { uid -> onTransferOwnership(club.id, uid) },
                onOpenProfile = onOpenProfile,
                modifier = modifier
            )
            return
        }
    }

    var query by remember { mutableStateOf("") }
    val peopleMap = campus.people.associateBy { it.id }
    val marksByPost = campus.marks.groupBy { it.post }
    val latestAnnouncements = remember(campus.messages) {
        campus.messages.filter { it.club != null && it.announcement != null }.associateBy { it.club!! }
    }

    val clubs = campus.posts.filter { !it.hidden && it.kind == Section.Clubs && !it.privateGroup }.filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true) || it.tag.contains(query, ignoreCase = true)
    }

    val joinedClubs = clubs.filter { club ->
        club.owner == campus.me || marksByPost[club.id]?.any { it.uid == campus.me && it.kind == "join" } == true
    }
    val discoverClubs = clubs.filterNot { it in joinedClubs }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text("Clubs", style = MaterialTheme.typography.headlineLarge)
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search clubs & societies") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (clubs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Group,
                    title = "No clubs found",
                    subtitle = "Start a new student club or try another search.",
                    actionLabel = "Start club",
                    onAction = onStartClub
                )
            }
        }

        if (joinedClubs.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Your clubs", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Surface(color = HoneyBright, shape = RoundedCornerShape(20.dp)) {
                        Text(
                            "${joinedClubs.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            items(joinedClubs, key = { it.id }) { club ->
                PostCard(
                    post = club,
                    uid = campus.me,
                    author = peopleMap[club.owner],
                    marks = marksByPost[club.id].orEmpty(),
                    latestClubUpdate = latestAnnouncements[club.id],
                    onOpen = { onOpenClub(club.id) },
                    onToggleMark = onToggleMark
                )
            }
        }

        if (discoverClubs.isNotEmpty()) {
            item {
                Text("Discover clubs", style = MaterialTheme.typography.titleLarge)
            }
            items(discoverClubs, key = { it.id }) { club ->
                PostCard(
                    post = club,
                    uid = campus.me,
                    author = peopleMap[club.owner],
                    marks = marksByPost[club.id].orEmpty(),
                    onOpen = { onOpenClub(club.id) },
                    onToggleMark = onToggleMark
                )
            }
        }
    }
}

@Composable
private fun ClubDetailView(
    club: Post,
    campus: CampusState,
    onBack: () -> Unit,
    onToggleJoin: () -> Unit,
    onOpenChat: () -> Unit,
    onPostAnnouncement: (String, String) -> Unit,
    onManageMember: (String, String?) -> Unit,
    onTransferOwnership: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val peopleMap = campus.people.associateBy { it.id }
    val memberMarks = campus.marks.filter { it.post == club.id && it.kind == "join" }
    val isOwner = club.owner == campus.me
    val isLeader = isOwner || memberMarks.any { it.uid == campus.me && it.role == "leader" }
    val isMember = isOwner || memberMarks.any { it.uid == campus.me }
    val announcements = campus.messages.filter { it.club == club.id && !it.announcement.isNullOrBlank() }
        .sortedByDescending { it.time }

    var headline by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            IconButton(onClick = onBack, modifier = Modifier.testTag("club_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to clubs")
            }
        }

        item {
            Surface(
                color = HoneyBright,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    CampusDrawableImage(
                        drawableRes = CampusLogic.drawableForPic(club.pic),
                        imageUri = club.imageUri,
                        contentDescription = club.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2.2f)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        TagPill(text = club.tag, pic = club.pic)
                        Spacer(Modifier.height(8.dp))
                        Text(club.title, style = MaterialTheme.typography.headlineLarge, color = HiveInk)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = HiveInk)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${club.place.ifBlank { "Campus" }} · ${1 + memberMarks.size} members · ${club.info["access"] ?: "Open"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = HiveInk.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isOwner) {
                                Button(
                                    onClick = onToggleJoin,
                                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.testTag("club_join_button")
                                ) {
                                    Text(if (isMember) "Leave club" else "Join club")
                                }
                            }
                            if (isMember) {
                                OutlinedButton(
                                    onClick = onOpenChat,
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.dp, HiveInk),
                                    modifier = Modifier.testTag("club_chat_button")
                                ) {
                                    Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(18.dp), tint = HiveInk)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Member chat", color = HiveInk)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("About", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(6.dp))
                    Text(club.body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (isLeader) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Campaign, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Post announcement", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        OutlinedTextField(
                            value = headline,
                            onValueChange = { headline = it },
                            label = { Text("Headline") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            label = { Text("Details for members") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onPostAnnouncement(headline, body)
                                headline = ""
                                body = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text("Publish announcement")
                        }
                    }
                }
            }
        }

        if (announcements.isNotEmpty()) {
            item {
                Text("Announcements", style = MaterialTheme.typography.titleLarge)
            }
            items(announcements, key = { it.id }) { ann ->
                Surface(
                    color = HoneySoft,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(ann.announcement.orEmpty(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = HiveInk)
                        Spacer(Modifier.height(4.dp))
                        Text(ann.body, style = MaterialTheme.typography.bodyMedium, color = HiveInk.copy(alpha = 0.85f))
                        Spacer(Modifier.height(4.dp))
                        Text(CampusLogic.formatCampusDate(ann.time), style = MaterialTheme.typography.bodySmall, color = HiveInk.copy(alpha = 0.65f))
                    }
                }
            }
        }

        item {
            Text("Members (${1 + memberMarks.size})", style = MaterialTheme.typography.titleLarge)
        }
        item {
            val owner = peopleMap[club.owner]
            MemberRow(
                personName = owner?.name ?: "Owner",
                roleLabel = "Owner",
                person = owner,
                showControls = false,
                onClick = { onOpenProfile(club.owner) },
                onToggleLeader = {},
                onRemove = {},
                onTransfer = {}
            )
        }
        items(memberMarks, key = { it.uid }) { m ->
            val p = peopleMap[m.uid]
            MemberRow(
                personName = p?.name ?: "Student",
                roleLabel = m.role ?: "member",
                person = p,
                showControls = isOwner && m.uid != campus.me,
                onClick = { onOpenProfile(m.uid) },
                onToggleLeader = {
                    val nextRole = if (m.role == "leader") "member" else "leader"
                    onManageMember(m.uid, nextRole)
                },
                onRemove = { onManageMember(m.uid, null) },
                onTransfer = { onTransferOwnership(m.uid) }
            )
        }
    }
}

@Composable
private fun MemberRow(
    personName: String,
    roleLabel: String,
    person: com.example.data.Person?,
    showControls: Boolean,
    onClick: () -> Unit,
    onToggleLeader: () -> Unit,
    onRemove: () -> Unit,
    onTransfer: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            CamBuzzAvatar(person = person, size = 38.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(personName, style = MaterialTheme.typography.labelLarge)
                Text(roleLabel.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (showControls) {
                Surface(
                    color = HoneySoft,
                    shape = RoundedCornerShape(16.dp),
                    onClick = onToggleLeader
                ) {
                    Text(
                        if (roleLabel == "leader") "Demote" else "Make leader",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                    )
                }
                IconButton(onClick = onTransfer) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = "Transfer ownership", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Outlined.PersonRemove, contentDescription = "Remove member", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
