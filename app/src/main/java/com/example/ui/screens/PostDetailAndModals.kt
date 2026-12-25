package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusConstants
import com.example.data.CampusLogic
import com.example.data.CampusState
import com.example.data.EventPass
import com.example.data.Post
import com.example.data.Section
import com.example.data.UserPrefs
import com.example.ui.components.CamBuzzAvatar
import com.example.ui.components.CampusDrawableImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PostCard
import com.example.ui.components.TagPill
import com.example.ui.theme.AccentDanger
import com.example.ui.theme.AccentRust
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneySoft
import java.util.Calendar

@Composable
fun SavedPostsScreen(
    campus: CampusState,
    onOpenPost: (Post) -> Unit,
    onToggleMark: (Post, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val savedIds = campus.marks.filter { it.uid == campus.me && it.kind == "save" }.map { it.post }.toSet()
    val savedPosts = campus.posts.filter { !it.hidden && it.id in savedIds }
    val peopleMap = campus.people.associateBy { it.id }
    val marksByPost = campus.marks.groupBy { it.post }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item { Text("Saved posts", style = MaterialTheme.typography.headlineLarge) }
        if (savedPosts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "Nothing saved yet",
                    subtitle = "Tap the bookmark icon on any post, event, club, or listing to keep it handy."
                )
            }
        } else {
            items(savedPosts, key = { it.id }) { post ->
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailSheet(
    post: Post,
    campus: CampusState,
    onDismiss: () -> Unit,
    onToggleMark: (Post, String) -> Unit,
    onAddComment: (String, String, String?) -> Unit,
    onOpenProfile: (String) -> Unit,
    onEditPost: () -> Unit,
    onDeletePost: () -> Unit,
    onReport: () -> Unit,
    onTogglePinOfficial: () -> Unit,
    onToggleEventCancel: () -> Unit,
    onTogglePollVote: (String) -> Unit,
    onEnsurePass: () -> EventPass,
    onCheckInPass: (String) -> String,
    onCreateMarketRequest: (note: String, offer: String, rentFrom: String, rentUntil: String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val author = campus.people.firstOrNull { it.id == post.owner }
    val me = campus.people.firstOrNull { it.id == campus.me }
    val marks = campus.marks.filter { it.post == post.id }
    val isOwner = post.owner == campus.me
    val liked = marks.any { it.uid == campus.me && it.kind == "like" }
    val saved = marks.any { it.uid == campus.me && it.kind == "save" }
    val going = marks.any { it.uid == campus.me && it.kind == "going" }
    val comments = campus.activity.filter { it.kind == "comment" && it.post == post.id }.sortedBy { it.createdAt }

    var commentDraft by remember { mutableStateOf("") }
    var showQrPass by remember { mutableStateOf(false) }
    var showRoster by remember { mutableStateOf(false) }
    var checkInCode by remember { mutableStateOf("") }
    var checkInStatus by remember { mutableStateOf("") }
    var requestNote by remember { mutableStateOf("") }
    var offerPrice by remember { mutableStateOf(post.info["price"].orEmpty()) }

    val sellerRatings = remember(campus.requests, campus.posts, post.owner) {
        val ownerPostIds = campus.posts.filter { it.owner == post.owner }.map { it.id }.toSet()
        campus.requests.filter { it.postId in ownerPostIds && it.rating != null }.mapNotNull { it.rating }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (post.kind != Section.Hive || !post.imageUri.isNullOrBlank()) {
                CampusDrawableImage(
                    drawableRes = CampusLogic.drawableForPic(post.pic),
                    imageUri = post.imageUri,
                    contentDescription = post.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.9f)
                        .clip(RoundedCornerShape(18.dp))
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                TagPill(text = post.info["board"] ?: post.tag, pic = post.pic)
                Row {
                    IconButton(onClick = { onToggleMark(post, "save") }) {
                        Icon(if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = "Save")
                    }
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, post.title)
                            putExtra(Intent.EXTRA_TEXT, "${post.title}\n${post.body}\n— Shared from CamBuzz (${campus.hive})")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share post"))
                    }) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share")
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close")
                    }
                }
            }

            Text(post.title, style = MaterialTheme.typography.headlineMedium)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenProfile(post.owner) }
            ) {
                CamBuzzAvatar(person = author, size = 34.dp)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(author?.name ?: "Student", style = MaterialTheme.typography.labelLarge)
                    Text(CampusLogic.formatCampusDate(post.created), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (post.body.isNotBlank()) {
                Text(post.body, style = MaterialTheme.typography.bodyLarge)
            }

            if (post.place.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(post.place, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Event controls + QR Pass + Attendance Roster
            if (post.kind == Section.Events) {
                Surface(color = HoneySoft, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "${CampusLogic.eventStatus(post)} · ${marks.count { it.kind == "going" }} going",
                            style = MaterialTheme.typography.labelLarge,
                            color = HiveInk
                        )
                        if (post.start > 0L) {
                            Text(CampusLogic.formatEventDateTime(post.start), style = MaterialTheme.typography.bodyMedium, color = HiveInk)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onToggleMark(post, "going") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (going) Color.White else HiveInk,
                                    contentColor = if (going) HiveInk else Color.White
                                ),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.testTag("event_rsvp_button")
                            ) {
                                Text(if (going) "Going ✓" else "RSVP")
                            }
                            OutlinedButton(
                                onClick = {
                                    val ics = CampusLogic.buildIcsContent(post)
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/calendar"
                                        putExtra(Intent.EXTRA_SUBJECT, "${post.title}.ics")
                                        putExtra(Intent.EXTRA_TEXT, ics)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Export calendar (.ics)"))
                                },
                                shape = RoundedCornerShape(24.dp)
                            ) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add .ics")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (going) {
                                OutlinedButton(onClick = { showQrPass = !showQrPass }, shape = RoundedCornerShape(20.dp)) {
                                    Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("My QR pass")
                                }
                            }
                            if (isOwner) {
                                OutlinedButton(onClick = { showRoster = !showRoster }, shape = RoundedCornerShape(20.dp)) {
                                    Text("Attendance sheet")
                                }
                            }
                        }
                    }
                }

                if (showQrPass && going) {
                    val pass = remember(post.id) { onEnsurePass() }
                    val qrBmp = remember(pass.code) { CampusLogic.generateQrBitmap(pass.code, 420) }
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Text("Private entry QR pass", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            if (qrBmp != null) {
                                Spacer(Modifier.height(8.dp))
                                Image(bitmap = qrBmp, contentDescription = "Event entry QR code", modifier = Modifier.size(180.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(pass.code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (pass.checkedIn) {
                                Text("Checked in ✓", color = Color(0xFF216444), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                if (showRoster && isOwner) {
                    val attendees = marks.filter { it.kind == "going" }.map { m ->
                        val name = campus.people.firstOrNull { it.id == m.uid }?.name ?: "Student"
                        val present = campus.eventPasses.any { it.postId == post.id && it.profileId == m.uid && it.checkedIn }
                        name to present
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Attendance check-in (${attendees.count { it.second }}/${attendees.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            OutlinedTextField(
                                value = checkInCode,
                                onValueChange = { checkInCode = it },
                                label = { Text("Paste pass code") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        checkInStatus = onCheckInPass(checkInCode)
                                        checkInCode = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                    shape = RoundedCornerShape(20.dp)
                                ) { Text("Check in") }
                                OutlinedButton(
                                    onClick = {
                                        val csv = CampusLogic.buildAttendanceCsv(attendees)
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/csv"
                                            putExtra(Intent.EXTRA_TEXT, csv)
                                        }
                                        context.startActivity(Intent.createChooser(share, "Export attendance CSV"))
                                    },
                                    shape = RoundedCornerShape(20.dp)
                                ) { Text("Export CSV") }
                            }
                            if (checkInStatus.isNotEmpty()) Text(checkInStatus, style = MaterialTheme.typography.bodySmall)
                            attendees.forEach { (name, present) ->
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(name, style = MaterialTheme.typography.bodyMedium)
                                    Text(if (present) "Present" else "Registered", style = MaterialTheme.typography.labelMedium, color = if (present) Color(0xFF216444) else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Marketplace request box
            if (post.kind == Section.Market) {
                Surface(color = HoneySoft, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val price = post.info["price"].orEmpty()
                        Text(
                            if (price.isNotBlank()) "₹$price" else "Contact for terms",
                            style = MaterialTheme.typography.headlineMedium,
                            color = HiveInk
                        )
                        Text(
                            "${post.info["listingType"] ?: "Selling"} · ${post.info["status"] ?: "Available"}${post.info["condition"]?.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = HiveInk.copy(alpha = 0.8f)
                        )
                        if (sellerRatings.isNotEmpty()) {
                            Text(
                                "Seller rating: ${"%.1f".format(sellerRatings.average())} ★ (${sellerRatings.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = HiveInk
                            )
                        }
                        if (!isOwner && (post.info["status"] ?: "Available") == "Available") {
                            OutlinedTextField(
                                value = requestNote,
                                onValueChange = { requestNote = it },
                                label = { Text("Note for owner (pickup time, etc.)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = offerPrice,
                                onValueChange = { offerPrice = it },
                                label = { Text("Offer price (optional, ₹)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onCreateMarketRequest(requestNote, offerPrice, "", "")
                                    requestNote = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (post.info["listingType"] == "Wanted") "Offer help" else "Send acquisition request")
                            }
                        }
                    }
                }
            }

            // Campus Poll Widget
            if (post.info["board"] == "Polls") {
                val options = post.info["options"].orEmpty().split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                val votes = campus.pollVotes.filter { it.postId == post.id }
                val totalVotes = votes.size.coerceAtLeast(1)
                val myChoice = votes.firstOrNull { it.studentId == campus.me }?.choice
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Campus poll · ${votes.size} votes", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        options.forEach { option ->
                            val count = votes.count { it.choice == option }
                            val selected = myChoice == option
                            Surface(
                                color = if (selected) HoneyBright else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) HiveInk else MaterialTheme.colorScheme.outline),
                                onClick = { onTogglePollVote(option) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(if (selected) "$option ✓" else option, style = MaterialTheme.typography.labelLarge)
                                        Text("$count", style = MaterialTheme.typography.labelLarge)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { if (votes.isEmpty()) 0f else count.toFloat() / totalVotes.toFloat() },
                                        color = HiveInk,
                                        trackColor = HoneySoft,
                                        modifier = Modifier.fillMaxWidth().height(6.dp)
                                    )
                                }
                            }
                        }
                        Text("Votes are visible to campus members.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Action bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (liked) HoneySoft else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(20.dp),
                    onClick = { onToggleMark(post, "like") }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Icon(if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Like", tint = if (liked) AccentRust else HiveInk, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${marks.count { it.kind == "like" }}", style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (isOwner) {
                    IconButton(onClick = onEditPost) { Icon(Icons.Outlined.Edit, contentDescription = "Edit") }
                    IconButton(onClick = onDeletePost) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = AccentDanger) }
                    if (post.kind == Section.Events) {
                        OutlinedButton(onClick = onToggleEventCancel, shape = RoundedCornerShape(20.dp)) {
                            Text(if (post.info["status"] == "Cancelled") "Restore" else "Cancel event")
                        }
                    }
                } else {
                    IconButton(onClick = onReport) { Icon(Icons.Outlined.Flag, contentDescription = "Report") }
                }
                if (me?.official == true && post.kind == Section.Hive) {
                    IconButton(onClick = onTogglePinOfficial) {
                        Icon(Icons.Outlined.PushPin, contentDescription = "Pin official announcement")
                    }
                }
            }

            HorizontalDivider()
            Text("Comments (${comments.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = { commentDraft = it },
                    placeholder = { Text("Write a comment…") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAddComment(post.id, commentDraft, null)
                        commentDraft = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                    shape = RoundedCornerShape(20.dp)
                ) { Text("Post") }
            }
            comments.forEach { c ->
                val commenter = campus.people.firstOrNull { it.id == c.actor }
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(commenter?.name ?: "Student", style = MaterialTheme.typography.labelLarge)
                        Text(c.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposePostSheet(
    initialSection: Section,
    initialBoard: String,
    editingPost: Post?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        kind: Section,
        title: String,
        body: String,
        tag: String,
        place: String,
        start: Long,
        pic: Int,
        imageUri: String?,
        info: Map<String, String>
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var kind by remember { mutableStateOf(editingPost?.kind ?: initialSection) }
    var title by remember { mutableStateOf(editingPost?.title.orEmpty()) }
    var body by remember { mutableStateOf(editingPost?.body.orEmpty()) }
    var tag by remember { mutableStateOf(editingPost?.tag.orEmpty()) }
    var place by remember { mutableStateOf(editingPost?.place.orEmpty()) }
    var board by remember { mutableStateOf(editingPost?.info?.get("board") ?: initialBoard) }
    var listingType by remember { mutableStateOf(editingPost?.info?.get("listingType") ?: "Selling") }
    var price by remember { mutableStateOf(editingPost?.info?.get("price").orEmpty()) }
    var condition by remember { mutableStateOf(editingPost?.info?.get("condition") ?: "Good") }
    var pollOptions by remember { mutableStateOf(editingPost?.info?.get("options") ?: "Option 1\nOption 2") }
    var pic by remember { mutableIntStateOf(editingPost?.pic ?: 5) }
    var imageUri by remember { mutableStateOf(editingPost?.imageUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) imageUri = uri.toString()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (editingPost != null) "Edit post" else "Create new", style = MaterialTheme.typography.headlineMedium)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Section.entries) { s ->
                    FilterChip(selected = kind == s, onClick = { kind = s }, label = { Text(s.label) })
                }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("compose_title_input"))
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Details") }, minLines = 3, modifier = Modifier.fillMaxWidth().testTag("compose_body_input"))
            OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("Tag (e.g. Community, Music, Books)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            if (kind != Section.Hive) {
                OutlinedTextField(value = place, onValueChange = { place = it }, label = { Text(if (kind == Section.Market) "Pickup location" else "Venue / Location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }

            if (kind == Section.Hive) {
                Text("Campus board (optional)", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(selected = board.isEmpty(), onClick = { board = "" }, label = { Text("General") })
                    }
                    items(CampusConstants.boards) { b ->
                        FilterChip(selected = board == b, onClick = { board = b }, label = { Text(b) })
                    }
                }
                if (board == "Polls") {
                    OutlinedTextField(value = pollOptions, onValueChange = { pollOptions = it }, label = { Text("Poll options (one per line)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            }

            if (kind == Section.Market) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Selling", "Renting", "Wanted").forEach { t ->
                        FilterChip(selected = listingType == t, onClick = { listingType = t }, label = { Text(t) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (₹)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = condition, onValueChange = { condition = it }, label = { Text("Condition") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, shape = RoundedCornerShape(20.dp)) {
                    Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (imageUri != null) "Change photo" else "Add photo")
                }
                Text("or cover style:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(0, 1, 4, 5, 8, 9)) { candidate ->
                    FilterChip(
                        selected = pic == candidate,
                        onClick = { pic = candidate },
                        label = {
                            Text(
                                when (candidate) {
                                    0 -> "Music"
                                    1 -> "Court"
                                    4 -> "Field"
                                    8 -> "Camera"
                                    9 -> "Tech"
                                    else -> "Study"
                                }
                            )
                        }
                    )
                }
            }

            Button(
                onClick = {
                    val info = mutableMapOf<String, String>()
                    if (kind == Section.Hive && board.isNotBlank()) {
                        info["board"] = board
                        if (board == "Polls") info["options"] = pollOptions.trim()
                    }
                    if (kind == Section.Market) {
                        info["listingType"] = listingType
                        info["status"] = editingPost?.info?.get("status") ?: "Available"
                        if (price.isNotBlank()) info["price"] = price.trim()
                        if (condition.isNotBlank()) info["condition"] = condition.trim()
                    }
                    val startTime = editingPost?.start?.takeIf { it > 0L } ?: if (kind == Section.Events) {
                        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 2); set(Calendar.HOUR_OF_DAY, 17); set(Calendar.MINUTE, 0) }.timeInMillis
                    } else 0L
                    onSave(editingPost?.id, kind, title, body, tag, place, startTime, pic, imageUri, info)
                },
                colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("compose_submit_button")
            ) {
                Text(if (editingPost != null) "Save changes" else "Publish")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    campus: CampusState,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, Map<String, String>, Set<String>) -> Unit
) {
    val me = campus.people.firstOrNull { it.id == campus.me } ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(me.name) }
    var username by remember { mutableStateOf(me.username) }
    var roll by remember { mutableStateOf(campus.privateFields["roll"].orEmpty()) }
    var dept by remember { mutableStateOf(me.details["department"].orEmpty()) }
    var year by remember { mutableStateOf(me.details["year"] ?: "3") }
    var semester by remember { mutableStateOf(me.details["semester"] ?: "5") }
    var bio by remember { mutableStateOf(me.details["bio"].orEmpty()) }
    var interests by remember { mutableStateOf(me.details["interests"].orEmpty()) }
    var skills by remember { mutableStateOf(me.details["skills"].orEmpty()) }
    var github by remember { mutableStateOf(me.details["github"].orEmpty()) }
    var linkedin by remember { mutableStateOf(me.details["linkedin"].orEmpty()) }
    var avatarUri by remember { mutableStateOf(me.avatarUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) avatarUri = uri.toString()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Edit profile", style = MaterialTheme.typography.headlineMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CamBuzzAvatar(person = me.copy(avatarUri = avatarUri), size = 60.dp)
                OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, shape = RoundedCornerShape(20.dp)) {
                    Text("Change photo")
                }
            }
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll number (private)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Year (1-4)") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = semester, onValueChange = { semester = it }, label = { Text("Semester (1-8)") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = interests, onValueChange = { interests = it }, label = { Text("Interests (comma-separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Skills") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = github, onValueChange = { github = it }, label = { Text("GitHub URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = linkedin, onValueChange = { linkedin = it }, label = { Text("LinkedIn URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val details = me.details.toMutableMap().apply {
                        put("department", dept.trim())
                        put("year", year.trim())
                        put("semester", semester.trim())
                        put("bio", bio.trim())
                        put("interests", interests.trim())
                        put("skills", skills.trim())
                        put("github", github.trim())
                        put("linkedin", linkedin.trim())
                    }
                    onSave(name, username, roll, avatarUri, details, campus.prefs.privateProfileFields)
                },
                colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save profile") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    prefs: UserPrefs,
    onDismiss: () -> Unit,
    onUpdatePrefs: ((UserPrefs) -> UserPrefs) -> Unit,
    onResetDemo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineMedium)
            PrefSwitch("Campus feed updates", prefs.campusUpdates) { v -> onUpdatePrefs { it.copy(campusUpdates = v) } }
            PrefSwitch("Club announcements", prefs.clubUpdates) { v -> onUpdatePrefs { it.copy(clubUpdates = v) } }
            PrefSwitch("Marketplace alerts", prefs.marketUpdates) { v -> onUpdatePrefs { it.copy(marketUpdates = v) } }
            PrefSwitch("DM push alerts (quiet 22:00–07:00)", prefs.pushEnabled) { v -> onUpdatePrefs { it.copy(pushEnabled = v) } }
            PrefSwitch("Message previews", prefs.showPreviews) { v -> onUpdatePrefs { it.copy(showPreviews = v) } }
            PrefSwitch("Unread badges", prefs.showBadges) { v -> onUpdatePrefs { it.copy(showBadges = v) } }

            Text("Event reminder lead time", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CampusConstants.reminderOptions) { (mins, label) ->
                    FilterChip(
                        selected = prefs.reminderLeadMinutes == mins,
                        onClick = { onUpdatePrefs { it.copy(reminderLeadMinutes = mins) } },
                        label = { Text(label) }
                    )
                }
            }

            HorizontalDivider()
            OutlinedButton(
                onClick = { onResetDemo(); onDismiss() },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Reset Riverdale College sample data", color = AccentDanger) }
        }
    }
}

@Composable
private fun PrefSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareProfileSheet(
    campus: CampusState,
    onDismiss: () -> Unit
) {
    val me = campus.people.firstOrNull { it.id == campus.me } ?: return
    val payload = "cambuzz://profile/${me.username.ifBlank { me.id }}"
    val qr = remember(payload) { CampusLogic.generateQrBitmap(payload, 440) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Share profile", style = MaterialTheme.typography.headlineMedium)
            CamBuzzAvatar(person = me, size = 60.dp)
            Text(me.name, style = MaterialTheme.typography.titleLarge)
            Text("@${me.username.ifBlank { me.id }} · ${campus.hive}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (qr != null) {
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                    Image(bitmap = qr, contentDescription = "Profile QR code", modifier = Modifier.size(200.dp).padding(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsSheet(
    campus: CampusState,
    onDismiss: () -> Unit,
    onOpenPost: (Post) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val recentPosts = campus.posts.filter { !it.hidden }.sortedByDescending { it.created }.take(6)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Campus alerts", style = MaterialTheme.typography.headlineMedium)
            recentPosts.forEach { p ->
                Surface(
                    color = HoneySoft,
                    shape = RoundedCornerShape(14.dp),
                    onClick = { onDismiss(); onOpenPost(p) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(p.kind.label, style = MaterialTheme.typography.labelSmall, color = HiveInk.copy(alpha = 0.7f))
                        Text(p.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = HiveInk)
                        Text(CampusLogic.formatCampusDate(p.created), style = MaterialTheme.typography.bodySmall, color = HiveInk.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTextPromptSheet(
    title: String,
    hint: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(hint) }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { onConfirm(text) },
                colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text(confirmLabel) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollegeRequestSheet(
    onDismiss: () -> Unit,
    onSubmit: (name: String, city: String, website: String, contact: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Request a college", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Institution name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Official website (https://)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Your contact email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { if (name.isNotBlank() && contact.isNotBlank()) onSubmit(name, city, website, contact) },
                colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Submit request") }
        }
    }
}
