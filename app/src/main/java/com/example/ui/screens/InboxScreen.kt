package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampusLogic
import com.example.data.CampusState
import com.example.data.Message
import com.example.data.Section
import com.example.ui.components.CamBuzzAvatar
import com.example.ui.components.CampusDrawableImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneyBubble
import com.example.ui.theme.HoneySoft

@Composable
fun InboxScreen(
    campus: CampusState,
    activePeerId: String?,
    activeRoomId: String?,
    onOpenPeer: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onCloseChat: () -> Unit,
    onSendMessage: (peerId: String?, roomId: String?, body: String, imageUri: String?, replyToId: String?) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onStarMessage: (Message) -> Unit,
    onTogglePinChat: (String) -> Unit,
    onToggleArchiveChat: (String) -> Unit,
    onToggleRoomLock: (String) -> Unit,
    onPinSpotlight: (String, String?) -> Unit,
    onCreateGroup: () -> Unit,
    onOpenProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activePeerId != null || activeRoomId != null) {
        ActiveChatView(
            campus = campus,
            peerId = activePeerId,
            roomId = activeRoomId,
            onBack = onCloseChat,
            onSend = onSendMessage,
            onDelete = onDeleteMessage,
            onStar = onStarMessage,
            onTogglePin = { onTogglePinChat(activePeerId ?: activeRoomId!!) },
            onToggleArchive = { onToggleArchiveChat(activePeerId ?: activeRoomId!!) },
            onToggleLock = { if (activeRoomId != null) onToggleRoomLock(activeRoomId) },
            onPinSpotlight = { msgId -> if (activeRoomId != null) onPinSpotlight(activeRoomId, msgId) },
            onOpenProfile = onOpenProfile,
            modifier = modifier
        )
        return
    }

    var search by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }
    var showDirectory by remember { mutableStateOf(false) }

    val peopleMap = campus.people.associateBy { it.id }
    val pinned = campus.prefs.pinnedChats
    val archived = campus.prefs.archivedChats

    val myRooms = campus.posts.filter { post ->
        (post.kind == Section.Clubs || post.privateGroup) &&
            (post.owner == campus.me || campus.marks.any { it.post == post.id && it.uid == campus.me && it.kind == "join" })
    }.filter {
        (it.id in archived) == showArchived &&
            (search.isBlank() || it.title.contains(search, ignoreCase = true))
    }.sortedByDescending { it.id in pinned }

    val lastMessageFor = remember(campus.messages, campus.me) {
        val map = mutableMapOf<String, Message>()
        campus.messages.sortedBy { it.time }.forEach { m ->
            val key = m.club ?: if (m.sender == campus.me) m.recipient else m.sender
            if (!key.isNullOrBlank()) map[key] = m
        }
        map
    }

    val contacts = campus.people.filter { person ->
        person.id != campus.me &&
            (showDirectory || search.isNotBlank() || lastMessageFor.containsKey(person.id)) &&
            (search.isNotBlank() || showDirectory || (person.id in archived) == showArchived) &&
            (search.isBlank() || person.name.contains(search, ignoreCase = true) ||
                person.username.contains(search.removePrefix("@"), ignoreCase = true))
    }.sortedWith(
        compareByDescending<com.example.data.Person> { it.id in pinned }
            .thenByDescending { lastMessageFor[it.id]?.time ?: 0L }
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Messages", style = MaterialTheme.typography.headlineLarge)
                Surface(
                    color = HoneyBright,
                    shape = RoundedCornerShape(24.dp),
                    onClick = onCreateGroup,
                    modifier = Modifier.testTag("new_group_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Outlined.GroupAdd, contentDescription = "New group", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New group", style = MaterialTheme.typography.labelLarge, color = HiveInk)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search classmates or rooms") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showArchived && !showDirectory,
                    onClick = { showArchived = false; showDirectory = false },
                    label = { Text("Chats") }
                )
                FilterChip(
                    selected = showDirectory,
                    onClick = { showDirectory = !showDirectory; showArchived = false },
                    label = { Text("Directory") }
                )
                FilterChip(
                    selected = showArchived,
                    onClick = { showArchived = !showArchived; showDirectory = false },
                    label = { Text("Archived") }
                )
            }
        }

        if (myRooms.isNotEmpty() && !showDirectory) {
            item { Text("Rooms & clubs", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(myRooms, key = { "room_${it.id}" }) { room ->
                val lastMsg = lastMessageFor[room.id]
                ThreadCard(
                    title = room.title,
                    subtitle = lastMsg?.let { "${peopleMap[it.sender]?.name?.substringBefore(" ") ?: "Member"}: ${it.body}" }
                        ?: if (room.privateGroup) "Private group" else "Club chat",
                    timeLabel = lastMsg?.let { CampusLogic.formatShortTime(it.time) }.orEmpty(),
                    pinned = room.id in pinned,
                    avatar = null,
                    fallbackLabel = room.title.firstOrNull()?.toString() ?: "C",
                    onClick = { onOpenRoom(room.id) }
                )
            }
        }

        if (contacts.isNotEmpty()) {
            item { Text(if (showDirectory) "Campus directory" else "Direct messages", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(contacts, key = { "dm_${it.id}" }) { person ->
                val lastMsg = lastMessageFor[person.id]
                ThreadCard(
                    title = person.name,
                    subtitle = lastMsg?.body ?: if (person.username.isNotBlank()) "@${person.username}" else "Start conversation",
                    timeLabel = lastMsg?.let { CampusLogic.formatShortTime(it.time) }.orEmpty(),
                    pinned = person.id in pinned,
                    avatar = person,
                    fallbackLabel = person.name.firstOrNull()?.toString() ?: "S",
                    onClick = { onOpenPeer(person.id) }
                )
            }
        }

        if (contacts.isEmpty() && myRooms.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Archive,
                    title = "No conversations here",
                    subtitle = if (showArchived) "Archived chats will appear here." else "Switch to Directory to message a classmate."
                )
            }
        }
    }
}

@Composable
private fun ThreadCard(
    title: String,
    subtitle: String,
    timeLabel: String,
    pinned: Boolean,
    avatar: com.example.data.Person?,
    fallbackLabel: String,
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
            modifier = Modifier.padding(12.dp)
        ) {
            if (avatar != null) {
                CamBuzzAvatar(person = avatar, size = 44.dp)
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(HoneyBright)
                ) {
                    Text(fallbackLabel, fontWeight = FontWeight.Bold, color = HiveInk)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (pinned) {
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Outlined.PushPin, contentDescription = "Pinned", modifier = Modifier.size(14.dp), tint = HiveInk)
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (timeLabel.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ActiveChatView(
    campus: CampusState,
    peerId: String?,
    roomId: String?,
    onBack: () -> Unit,
    onSend: (String?, String?, String, String?, String?) -> Unit,
    onDelete: (String) -> Unit,
    onStar: (Message) -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleLock: () -> Unit,
    onPinSpotlight: (String?) -> Unit,
    onOpenProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val peopleMap = campus.people.associateBy { it.id }
    val room = roomId?.let { id -> campus.posts.firstOrNull { it.id == id } }
    val peer = peerId?.let { peopleMap[it] }
    val chatId = peerId ?: roomId.orEmpty()
    val isPinned = chatId in campus.prefs.pinnedChats
    val isLeader = room != null && (
        room.owner == campus.me ||
            campus.marks.any { it.post == room.id && it.uid == campus.me && it.role == "leader" }
        )
    val isLockedForMe = room?.locked == true && !isLeader

    val thread = remember(campus.messages, peerId, roomId, campus.me) {
        campus.messages.filter { m ->
            if (roomId != null) m.club == roomId
            else (m.sender == campus.me && m.recipient == peerId) || (m.sender == peerId && m.recipient == campus.me)
        }.sortedBy { it.time }
    }
    val spotlight = room?.spotlightMessageId?.let { sid -> thread.firstOrNull { it.id == sid } }

    var draft by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<Message?>(null) }
    var pickedImage by remember { mutableStateOf<String?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) pickedImage = uri.toString() }

    val listState = rememberLazyListState()
    LaunchedEffect(thread.size) {
        if (thread.isNotEmpty()) listState.animateScrollToItem(thread.lastIndex)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Chat top bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                if (peer != null) {
                    CamBuzzAvatar(person = peer, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { if (peer != null) onOpenProfile(peer.id) }
                ) {
                    Text(
                        text = peer?.name ?: room?.title ?: "Conversation",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            room?.locked == true -> "Admins only posting"
                            room != null -> if (room.privateGroup) "Private room" else "Club chat"
                            peer?.username?.isNotBlank() == true -> "@${peer.username}"
                            else -> "Direct message"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Outlined.PushPin, contentDescription = "Chat options")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (isPinned) "Unpin chat" else "Pin chat") },
                            onClick = { showMenu = false; onTogglePin() }
                        )
                        DropdownMenuItem(
                            text = { Text("Archive chat") },
                            onClick = { showMenu = false; onToggleArchive() }
                        )
                        if (isLeader) {
                            DropdownMenuItem(
                                text = { Text(if (room?.locked == true) "Allow all members" else "Admins only") },
                                leadingIcon = {
                                    Icon(
                                        if (room?.locked == true) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                        contentDescription = null
                                    )
                                },
                                onClick = { showMenu = false; onToggleLock() }
                            )
                        }
                    }
                }
            }
        }

        if (spotlight != null) {
            Surface(color = HoneySoft, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Outlined.PushPin, contentDescription = null, modifier = Modifier.size(16.dp), tint = HiveInk)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Pinned: ${spotlight.body}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = HiveInk,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLeader) {
                        Text(
                            "Clear",
                            style = MaterialTheme.typography.labelSmall,
                            color = HiveInk,
                            modifier = Modifier.clickable { onPinSpotlight(null) }.padding(8.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(thread, key = { it.id }) { msg ->
                val isMine = msg.sender == campus.me
                val senderName = peopleMap[msg.sender]?.name ?: "Student"
                val replyTarget = msg.replyToId?.let { rid -> thread.firstOrNull { it.id == rid } }

                Column(
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = if (isMine) HoneyBubble else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isMine) 18.dp else 4.dp,
                            bottomEnd = if (isMine) 4.dp else 18.dp
                        ),
                        border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!isMine && room != null) {
                                Text(senderName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!msg.announcement.isNullOrBlank()) {
                                Text("📢 ${msg.announcement}", style = MaterialTheme.typography.labelLarge, color = HiveInk)
                                Spacer(Modifier.height(2.dp))
                            }
                            if (replyTarget != null) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.06f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    Text(
                                        replyTarget.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (!msg.imageUri.isNullOrBlank()) {
                                CampusDrawableImage(
                                    drawableRes = R.drawable.img_5,
                                    imageUri = msg.imageUri,
                                    contentDescription = "Shared photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            if (msg.body.isNotBlank()) {
                                Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = HiveInk)
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    CampusLogic.formatShortTime(msg.time),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HiveInk.copy(alpha = 0.55f)
                                )
                                Icon(
                                    Icons.AutoMirrored.Outlined.Reply,
                                    contentDescription = "Reply",
                                    modifier = Modifier.size(15.dp).clickable { replyTo = msg },
                                    tint = HiveInk.copy(alpha = 0.65f)
                                )
                                Icon(
                                    Icons.Outlined.StarOutline,
                                    contentDescription = "Star to desk",
                                    modifier = Modifier.size(15.dp).clickable { onStar(msg) },
                                    tint = HiveInk.copy(alpha = 0.65f)
                                )
                                if (isLeader) {
                                    Icon(
                                        Icons.Outlined.PushPin,
                                        contentDescription = "Pin",
                                        modifier = Modifier.size(15.dp).clickable { onPinSpotlight(msg.id) },
                                        tint = HiveInk.copy(alpha = 0.65f)
                                    )
                                }
                                if (isMine || isLeader) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete",
                                        modifier = Modifier.size(15.dp).clickable { onDelete(msg.id) },
                                        tint = HiveInk.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (replyTo != null) {
            Surface(color = HoneySoft, modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Replying to: ${replyTo?.body}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text("Cancel", style = MaterialTheme.typography.labelSmall, modifier = Modifier.clickable { replyTo = null }.padding(8.dp))
                }
            }
        }

        if (isLockedForMe) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Only room admins can post right now.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    IconButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Icon(
                            Icons.Outlined.Image,
                            contentDescription = "Attach photo",
                            tint = if (pickedImage != null) Color(0xFFD4920B) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text(if (pickedImage != null) "Add a caption…" else "Message…") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.weight(1f).testTag("chat_message_input")
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            onSend(peerId, roomId, draft, pickedImage, replyTo?.id)
                            draft = ""
                            pickedImage = null
                            replyTo = null
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(HoneyBright)
                            .testTag("chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = HiveInk)
                    }
                }
            }
        }
    }
}
