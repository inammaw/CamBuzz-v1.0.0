package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusState
import com.example.data.Post
import com.example.data.Section
import com.example.ui.AppPage
import com.example.ui.components.BeeHeroBanner
import com.example.ui.components.PostCard
import com.example.ui.components.SectionHeading
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneySoft

@Composable
fun HiveScreen(
    campus: CampusState,
    onNavigate: (AppPage) -> Unit,
    onOpenPost: (Post) -> Unit,
    onToggleMark: (Post, String) -> Unit,
    onCreatePost: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visiblePosts = campus.posts.filter { !it.hidden && !it.privateGroup }
    val peopleMap = campus.people.associateBy { it.id }
    val marksByPost = campus.marks.groupBy { it.post }

    val upcomingEvents = visiblePosts
        .filter { it.kind == Section.Events && it.start >= System.currentTimeMillis() - 3_600_000L }
        .sortedBy { it.start }
        .take(4)

    val feedPosts = visiblePosts
        .filter { it.kind == Section.Hive }
        .sortedWith(
            compareByDescending<Post> { p ->
                val author = peopleMap[p.owner]
                author?.official == true && p.info["pinned"] == "true"
            }.thenByDescending { it.created }
        )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            BeeHeroBanner(
                collegeName = campus.hive,
                headline = "Your campus, buzzing.",
                subtitle = "Events, clubs, student deals, and your study desk in one hive.",
                ctaText = "Create post",
                onCtaClick = onCreatePost,
                secondaryCta = "Campus desk",
                onSecondaryClick = { onNavigate(AppPage.Desk) }
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    QuickHubChip(
                        icon = Icons.Outlined.Dashboard,
                        label = "Campus desk",
                        onClick = { onNavigate(AppPage.Desk) },
                        testTag = "quick_desk_chip"
                    )
                }
                item {
                    QuickHubChip(
                        icon = Icons.Outlined.BookmarkBorder,
                        label = "Saved",
                        onClick = { onNavigate(AppPage.Saved) },
                        testTag = "quick_saved_chip"
                    )
                }
                item {
                    QuickHubChip(
                        icon = Icons.Outlined.Forum,
                        label = "Messages",
                        onClick = { onNavigate(AppPage.Inbox) },
                        testTag = "quick_messages_chip"
                    )
                }
                if (campus.admin) {
                    item {
                        QuickHubChip(
                            icon = Icons.Outlined.Shield,
                            label = "Campus admin",
                            onClick = { onNavigate(AppPage.Admin) },
                            testTag = "quick_admin_chip"
                        )
                    }
                }
                if (campus.platformOwner) {
                    item {
                        QuickHubChip(
                            icon = Icons.Outlined.AdminPanelSettings,
                            label = "Main admin",
                            onClick = { onNavigate(AppPage.Platform) },
                            testTag = "quick_platform_chip"
                        )
                    }
                }
            }
        }

        if (upcomingEvents.isNotEmpty()) {
            item {
                SectionHeading(
                    title = "Coming up",
                    accent = "✦",
                    actionLabel = "All events →",
                    onAction = { onNavigate(AppPage.Events) }
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(upcomingEvents, key = { it.id }) { event ->
                        PostCard(
                            post = event,
                            uid = campus.me,
                            author = peopleMap[event.owner],
                            marks = marksByPost[event.id].orEmpty(),
                            onOpen = onOpenPost,
                            onToggleMark = onToggleMark,
                            modifier = Modifier.width(292.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionHeading(
                title = "Campus feed",
                accent = "●",
                actionLabel = "Boards →",
                onAction = { onNavigate(AppPage.Desk) }
            )
        }

        items(feedPosts, key = { it.id }) { post ->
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

@Composable
private fun QuickHubChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        onClick = onClick,
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(horizontal = 14.dp)
        ) {
            Surface(
                color = HoneySoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = HiveInk,
                    modifier = Modifier.padding(5.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
