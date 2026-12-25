package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import com.example.data.CampusConstants
import com.example.data.CampusLogic
import com.example.data.CampusState
import com.example.data.Post
import com.example.data.Section
import com.example.ui.AppPage
import com.example.ui.components.CamBuzzAvatar
import com.example.ui.components.PostCard
import com.example.ui.theme.AccentDanger
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneySoft
import com.example.ui.theme.TagPurpleBg
import com.example.ui.theme.TagPurpleFg
import com.example.ui.theme.TagSkyFg

@Composable
fun ProfileScreen(
    campus: CampusState,
    profileId: String,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShareProfile: () -> Unit,
    onMessageUser: (String) -> Unit,
    onOpenPost: (Post) -> Unit,
    onToggleMark: (Post, String) -> Unit,
    onNavigate: (AppPage) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val person = campus.people.firstOrNull { it.id == profileId } ?: campus.people.firstOrNull() ?: return
    val isMe = person.id == campus.me
    var activeTab by remember { mutableStateOf("Posts") }
    val tabs = listOf("Posts", "Listings", "Clubs", "My events")

    val peopleMap = campus.people.associateBy { it.id }
    val marksByPost = campus.marks.groupBy { it.post }

    val tabPosts = remember(campus.posts, campus.marks, person.id, activeTab) {
        when (activeTab) {
            "My events" -> campus.posts.filter {
                !it.hidden && it.kind == Section.Events &&
                    (it.owner == person.id || campus.marks.any { m -> m.post == it.id && m.uid == person.id && m.kind == "going" })
            }.sortedBy { it.start }
            "Clubs" -> campus.posts.filter {
                !it.hidden && it.kind == Section.Clubs && !it.privateGroup &&
                    (it.owner == person.id || campus.marks.any { m -> m.post == it.id && m.uid == person.id && m.kind == "join" })
            }
            "Listings" -> campus.posts.filter { !it.hidden && it.owner == person.id && it.kind == Section.Market }
            else -> campus.posts.filter { !it.hidden && it.owner == person.id && (it.kind == Section.Hive || it.kind == Section.Events) }
        }
    }

    val completion = CampusLogic.profileCompletionPercent(person, if (isMe) campus.privateFields else emptyMap())
    val interests = person.details["interests"]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(HoneyBright)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Text(
                            campus.hive,
                            style = MaterialTheme.typography.labelLarge,
                            color = HiveInk,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                        if (person.alumniYear != null) {
                            Surface(color = HiveInk, shape = RoundedCornerShape(20.dp), modifier = Modifier.align(Alignment.TopEnd)) {
                                Text(
                                    "Class of ${person.alumniYear}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CamBuzzAvatar(person = person, size = 76.dp, borderColor = Color.White)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(person.name, style = MaterialTheme.typography.headlineMedium)
                                    if (person.studentVerified || person.official) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = "Verified",
                                            tint = if (person.official) Color(0xFFD4920B) else TagSkyFg,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (person.username.isNotBlank()) {
                                    Text("@${person.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                val academic = listOfNotNull(
                                    person.details["department"],
                                    person.details["year"]?.let { "Year $it" },
                                    person.details["semester"]?.let { "Sem $it" }
                                ).joinToString(" · ")
                                if (academic.isNotBlank()) {
                                    Text(academic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        val bio = person.details["bio"].orEmpty()
                        if (bio.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(bio, style = MaterialTheme.typography.bodyMedium)
                        }

                        if (interests.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(interests) { tag ->
                                    Surface(color = TagPurpleBg, shape = RoundedCornerShape(20.dp)) {
                                        Text(tag, color = TagPurpleFg, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                    }
                                }
                            }
                        }

                        val socialItems = CampusConstants.socialNetworks.mapNotNull { net ->
                            person.details[net.key]?.takeIf { it.isNotBlank() }?.let { net.label to it }
                        }
                        if (socialItems.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(socialItems) { (label, _) ->
                                    Surface(color = HoneySoft, shape = RoundedCornerShape(14.dp)) {
                                        Text(label, style = MaterialTheme.typography.labelSmall, color = HiveInk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                    }
                                }
                            }
                        }

                        if (isMe && completion < 100) {
                            Spacer(Modifier.height(12.dp))
                            Text("Profile completeness: $completion%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { completion / 100f },
                                color = HiveInk,
                                trackColor = HoneySoft,
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (isMe) {
                                Button(
                                    onClick = onEditProfile,
                                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Edit profile")
                                }
                                OutlinedButton(onClick = onOpenShareProfile, shape = RoundedCornerShape(24.dp)) {
                                    Icon(Icons.Outlined.QrCode2, contentDescription = "Share profile QR", modifier = Modifier.size(18.dp))
                                }
                                OutlinedButton(onClick = onOpenSettings, shape = RoundedCornerShape(24.dp)) {
                                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", modifier = Modifier.size(18.dp))
                                }
                            } else {
                                Button(
                                    onClick = { onMessageUser(person.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.Message, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Message")
                                }
                            }
                        }

                        if (isMe) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (campus.admin) {
                                    Surface(
                                        color = HoneySoft,
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = { onNavigate(AppPage.Admin) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(vertical = 12.dp)
                                        ) {
                                            Icon(Icons.Outlined.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Campus admin", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                                if (campus.platformOwner) {
                                    Surface(
                                        color = HoneySoft,
                                        shape = RoundedCornerShape(14.dp),
                                        onClick = { onNavigate(AppPage.Platform) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(vertical = 12.dp)
                                        ) {
                                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Main admin", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(14.dp),
                                onClick = onSignOut,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = AccentDanger, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Sign out / Switch campus", color = AccentDanger, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            TabRow(
                selectedTabIndex = tabs.indexOf(activeTab).coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = HiveInk
            ) {
                tabs.forEach { t ->
                    Tab(
                        selected = activeTab == t,
                        onClick = { activeTab = t },
                        text = { Text(t, fontWeight = if (activeTab == t) FontWeight.Bold else FontWeight.Medium) }
                    )
                }
            }
        }

        if (tabPosts.isEmpty()) {
            item {
                Text(
                    "Nothing in $activeTab yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(tabPosts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    uid = campus.me,
                    author = peopleMap[post.owner],
                    marks = marksByPost[post.id].orEmpty(),
                    onOpen = onOpenPost,
                    onToggleMark = onToggleMark
                )
            }
        }
    }
}
