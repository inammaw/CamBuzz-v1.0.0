package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityItem
import com.example.data.AdminAuditEntry
import com.example.data.B2Config
import com.example.data.B2MediaClient
import com.example.data.CampusState
import com.example.data.CampusStore
import com.example.data.College
import com.example.data.CollegeRequestRow
import com.example.data.DeskEntry
import com.example.data.EventPass
import com.example.data.Mark
import com.example.data.MarketRequest
import com.example.data.Message
import com.example.data.Person
import com.example.data.PollVote
import com.example.data.Post
import com.example.data.Section
import com.example.data.StudentApplication
import com.example.data.UserPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppPage(val label: String) {
    Hive("My Hive"),
    Events("Events"),
    Clubs("Clubs"),
    Market("Marketplace"),
    Inbox("Messages"),
    Desk("Campus desk"),
    Saved("Saved posts"),
    Profile("Profile"),
    Admin("Campus admin"),
    Platform("Main admin")
}

data class ActiveModal(
    val type: String = "", // "", "postDetail", "compose", "editProfile", "settings", "report", "newGroup", "manageRoom", "shareProfile", "alerts", "auth", "collegeRequest"
    val postId: String? = null,
    val composeSection: Section = Section.Hive,
    val composeBoard: String = "",
    val editingPostId: String? = null,
    val reportTargetUid: String? = null,
    val reportPostId: String? = null
)

data class UiState(
    val campus: CampusState,
    val page: AppPage = AppPage.Hive,
    val backStack: List<AppPage> = emptyList(),
    val activeClubId: String? = null,
    val activeProfileId: String? = null,
    val activeChatPeerId: String? = null,
    val activeChatRoomId: String? = null,
    val deskTab: String = "",
    val modal: ActiveModal = ActiveModal(),
    val notice: String? = null,
    val showRegistration: Boolean = false
)

class CamBuzzViewModel(application: Application) : AndroidViewModel(application) {
    private val store = CampusStore(application.applicationContext)
    private val _ui = MutableStateFlow(UiState(campus = store.load()))
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    private fun updateCampus(transform: (CampusState) -> CampusState) {
        _ui.update { current ->
            val updated = transform(current.campus)
            store.save(updated)
            current.copy(campus = updated)
        }
    }

    fun showNotice(message: String) {
        _ui.update { it.copy(notice = message) }
    }

    fun clearNotice() {
        _ui.update { it.copy(notice = null) }
    }

    fun navigate(page: AppPage, addToBackStack: Boolean = true) {
        _ui.update { current ->
            val stack = if (addToBackStack && current.page != page) {
                (current.backStack + current.page).takeLast(12)
            } else current.backStack
            current.copy(
                page = page,
                backStack = stack,
                activeClubId = if (page == AppPage.Clubs) null else current.activeClubId,
                activeChatPeerId = if (page == AppPage.Inbox) current.activeChatPeerId else null,
                activeChatRoomId = if (page == AppPage.Inbox) current.activeChatRoomId else null,
                activeProfileId = if (page == AppPage.Profile) current.campus.me else current.activeProfileId
            )
        }
    }

    fun navigateBack(): Boolean {
        val current = _ui.value
        if (current.modal.type.isNotEmpty()) {
            dismissModal()
            return true
        }
        if (current.showRegistration) {
            _ui.update { it.copy(showRegistration = false) }
            return true
        }
        if (current.page == AppPage.Clubs && current.activeClubId != null) {
            _ui.update { it.copy(activeClubId = null) }
            return true
        }
        if (current.page == AppPage.Inbox && (current.activeChatPeerId != null || current.activeChatRoomId != null)) {
            _ui.update { it.copy(activeChatPeerId = null, activeChatRoomId = null) }
            return true
        }
        if (current.page == AppPage.Desk && current.deskTab.isNotEmpty()) {
            _ui.update { it.copy(deskTab = "") }
            return true
        }
        if (current.backStack.isNotEmpty()) {
            val prev = current.backStack.last()
            _ui.update { it.copy(page = prev, backStack = it.backStack.dropLast(1)) }
            return true
        }
        if (current.page != AppPage.Hive) {
            _ui.update { it.copy(page = AppPage.Hive) }
            return true
        }
        return false
    }

    fun openClub(clubId: String) {
        _ui.update {
            it.copy(
                backStack = (it.backStack + it.page).takeLast(12),
                page = AppPage.Clubs,
                activeClubId = clubId,
                modal = ActiveModal()
            )
        }
    }

    fun openProfile(personId: String) {
        _ui.update {
            it.copy(
                backStack = (it.backStack + it.page).takeLast(12),
                page = AppPage.Profile,
                activeProfileId = personId,
                modal = ActiveModal()
            )
        }
    }

    fun openDirectChat(peerId: String) {
        _ui.update {
            it.copy(
                backStack = (it.backStack + it.page).takeLast(12),
                page = AppPage.Inbox,
                activeChatPeerId = peerId,
                activeChatRoomId = null,
                modal = ActiveModal()
            )
        }
    }

    fun openRoomChat(roomId: String) {
        _ui.update {
            it.copy(
                backStack = (it.backStack + it.page).takeLast(12),
                page = AppPage.Inbox,
                activeChatPeerId = null,
                activeChatRoomId = roomId,
                modal = ActiveModal()
            )
        }
    }

    fun closeActiveChat() {
        _ui.update { it.copy(activeChatPeerId = null, activeChatRoomId = null) }
    }

    fun setDeskTab(tab: String) {
        _ui.update { it.copy(deskTab = tab) }
    }

    fun openPost(post: Post) {
        when {
            post.privateGroup -> openRoomChat(post.id)
            post.kind == Section.Clubs -> openClub(post.id)
            else -> _ui.update { it.copy(modal = ActiveModal(type = "postDetail", postId = post.id)) }
        }
    }

    fun openComposer(section: Section = Section.Hive, board: String = "", editingPostId: String? = null) {
        _ui.update {
            it.copy(
                modal = ActiveModal(
                    type = "compose",
                    composeSection = section,
                    composeBoard = board,
                    editingPostId = editingPostId
                )
            )
        }
    }

    fun openModal(type: String, postId: String? = null, reportTargetUid: String? = null) {
        _ui.update {
            it.copy(
                modal = ActiveModal(
                    type = type,
                    postId = postId,
                    reportTargetUid = reportTargetUid,
                    reportPostId = postId
                )
            )
        }
    }

    fun dismissModal() {
        _ui.update { it.copy(modal = ActiveModal()) }
    }

    // Auth / Demo / Registration
    fun signOut() {
        updateCampus { it.copy(signedIn = false) }
        dismissModal()
    }

    fun enterDemoCampus() {
        updateCampus { it.copy(signedIn = true, registrationStatus = "approved") }
        _ui.update { it.copy(page = AppPage.Hive, showRegistration = false, modal = ActiveModal()) }
    }

    fun signInWithEmail(email: String) {
        val clean = email.trim()
        if (clean.isEmpty()) {
            showNotice("Enter your campus email address.")
            return
        }
        updateCampus { it.copy(signedIn = true) }
        _ui.update { it.copy(page = AppPage.Hive, modal = ActiveModal()) }
        showNotice("Signed in as Maya Thomas ($clean)")
    }

    fun openRegistrationFlow() {
        _ui.update { it.copy(showRegistration = true, modal = ActiveModal()) }
    }

    fun closeRegistrationFlow() {
        _ui.update { it.copy(showRegistration = false) }
    }

    fun submitStudentRegistration(
        collegeName: String,
        fullName: String,
        username: String,
        roll: String,
        department: String,
        year: Int,
        semester: Int,
        inviteCode: String
    ) {
        val app = StudentApplication(
            id = UUID.randomUUID().toString(),
            name = fullName.trim(),
            username = username.trim().lowercase(),
            roll = roll.trim(),
            department = department.trim(),
            year = year,
            semester = semester,
            invited = inviteCode.isNotBlank()
        )
        updateCampus {
            it.copy(
                applications = listOf(app) + it.applications,
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = it.me,
                        action = "Application submitted",
                        subject = "${app.name} ($collegeName)"
                    )
                ) + it.auditLog
            )
        }
        _ui.update { it.copy(showRegistration = false) }
        showNotice("Application sent to $collegeName admin queue.")
    }

    fun submitCollegeRequest(name: String, city: String, website: String, contact: String) {
        val req = CollegeRequestRow(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            city = city.trim(),
            website = website.trim(),
            contact = contact.trim()
        )
        updateCampus { it.copy(collegeRequests = listOf(req) + it.collegeRequests) }
        dismissModal()
        showNotice("College request submitted for main admin review.")
    }

    // Marks (like, save, going, join, pending)
    fun toggleMark(post: Post, kind: String) {
        val uid = _ui.value.campus.me
        updateCampus { state ->
            val existing = state.marks.firstOrNull { it.post == post.id && it.uid == uid && it.kind == kind }
            val newMarks = if (existing != null) {
                state.marks.filterNot { it == existing }
            } else {
                state.marks + Mark(uid = uid, post = post.id, kind = kind, role = if (kind == "join") "member" else null)
            }
            // Auto-create / remove event pass when toggling RSVP ("going")
            val newPasses = if (kind == "going") {
                if (existing != null) {
                    state.eventPasses.filterNot { it.postId == post.id && it.profileId == uid }
                } else {
                    if (state.eventPasses.none { it.postId == post.id && it.profileId == uid }) {
                        state.eventPasses + EventPass(
                            postId = post.id,
                            profileId = uid,
                            code = UUID.randomUUID().toString(),
                            checkedIn = false
                        )
                    } else state.eventPasses
                }
            } else state.eventPasses
            state.copy(marks = newMarks, eventPasses = newPasses)
        }
    }

    fun manageClubMember(clubId: String, memberId: String, role: String?) {
        updateCampus { state ->
            val filtered = state.marks.filterNot {
                it.post == clubId && it.uid == memberId && (it.kind == "join" || it.kind == "pending")
            }
            val next = if (!role.isNullOrBlank()) {
                filtered + Mark(uid = memberId, post = clubId, kind = "join", role = role)
            } else filtered
            state.copy(marks = next)
        }
        showNotice(if (role.isNullOrBlank()) "Member updated." else "Role set to $role.")
    }

    fun transferOwnership(clubId: String, newOwnerId: String) {
        updateCampus { state ->
            val oldOwner = state.posts.firstOrNull { it.id == clubId }?.owner ?: return@updateCampus state
            val updatedPosts = state.posts.map {
                if (it.id == clubId) it.copy(owner = newOwnerId) else it
            }
            val cleanedMarks = state.marks.filterNot { it.post == clubId && it.uid == newOwnerId && it.kind == "join" }
                .filterNot { it.post == clubId && it.uid == oldOwner && it.kind == "join" } +
                Mark(uid = oldOwner, post = clubId, kind = "join", role = "leader")
            state.copy(posts = updatedPosts, marks = cleanedMarks)
        }
        showNotice("Ownership transferred. You remain an admin.")
    }

    // Posts CRUD
    fun savePost(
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
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            showNotice("Enter a title.")
            return
        }
        val targetId = existingId ?: UUID.randomUUID().toString()
        updateCampus { state ->
            if (existingId != null) {
                state.copy(
                    posts = state.posts.map { p ->
                        if (p.id == existingId) p.copy(
                            kind = kind,
                            title = cleanTitle,
                            body = body.trim(),
                            tag = tag.trim().ifEmpty { kind.name },
                            place = place.trim(),
                            start = start,
                            pic = pic,
                            imageUri = imageUri ?: p.imageUri,
                            info = info
                        ) else p
                    }
                )
            } else {
                val created = Post(
                    id = targetId,
                    owner = state.me,
                    kind = kind,
                    title = cleanTitle,
                    body = body.trim(),
                    tag = tag.trim().ifEmpty { info["board"] ?: kind.name },
                    place = place.trim(),
                    start = start,
                    pic = pic,
                    imageUri = imageUri,
                    info = info
                )
                state.copy(posts = listOf(created) + state.posts)
            }
        }
        dismissModal()
        showNotice(if (existingId != null) "Post updated." else "Published to ${kind.label}!")
        uploadToB2IfLocal(imageUri, "posts") { remoteUrl ->
            updateCampus { state ->
                state.copy(
                    posts = state.posts.map { p -> if (p.id == targetId) p.copy(imageUri = remoteUrl) else p }
                )
            }
        }
    }

    private fun uploadToB2IfLocal(uriString: String?, folder: String, onUploaded: (String) -> Unit) {
        if (uriString.isNullOrBlank() || uriString.startsWith("http", ignoreCase = true) || !B2Config.isConfigured) {
            return
        }
        viewModelScope.launch {
            B2MediaClient.uploadImageUri(getApplication(), uriString, folder)
                .onSuccess { result ->
                    onUploaded(result.downloadUrl)
                    showNotice("Uploaded photo to Backblaze B2.")
                }
                .onFailure { err ->
                    showNotice("Saved locally (B2 upload failed: ${err.message?.take(60)})")
                }
        }
    }

    fun deletePost(postId: String) {
        updateCampus { state ->
            state.copy(
                posts = state.posts.filterNot { it.id == postId },
                marks = state.marks.filterNot { it.post == postId },
                requests = state.requests.filterNot { it.postId == postId }
            )
        }
        _ui.update { it.copy(activeClubId = if (it.activeClubId == postId) null else it.activeClubId, modal = ActiveModal()) }
        showNotice("Post removed.")
    }

    fun togglePinOfficial(postId: String) {
        updateCampus { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) {
                        val nextInfo = p.info.toMutableMap()
                        if (nextInfo["pinned"] == "true") nextInfo.remove("pinned") else nextInfo["pinned"] = "true"
                        p.copy(info = nextInfo)
                    } else p
                }
            )
        }
    }

    fun toggleEventCancel(postId: String) {
        updateCampus { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == postId) {
                        val next = p.info.toMutableMap()
                        if (next["status"] == "Cancelled") next.remove("status") else next["status"] = "Cancelled"
                        p.copy(info = next)
                    } else p
                }
            )
        }
    }

    // Comments & Reports
    fun addComment(postId: String, body: String, parentId: String? = null) {
        val text = body.trim()
        if (text.isEmpty()) return
        updateCampus { state ->
            val item = ActivityItem(
                id = UUID.randomUUID().toString(),
                actor = state.me,
                kind = "comment",
                post = postId,
                parent = parentId,
                body = text
            )
            state.copy(activity = listOf(item) + state.activity)
        }
    }

    fun submitReport(targetUid: String?, postId: String?, reason: String) {
        val text = reason.trim()
        if (text.isEmpty()) {
            showNotice("Describe why you are reporting this.")
            return
        }
        updateCampus { state ->
            val report = ActivityItem(
                id = UUID.randomUUID().toString(),
                actor = state.me,
                kind = "report",
                target = targetUid,
                post = postId,
                body = text
            )
            state.copy(activity = listOf(report) + state.activity)
        }
        dismissModal()
        showNotice("Report submitted for campus admin review.")
    }

    fun toggleBlockUser(targetUid: String) {
        updateCampus { state ->
            val existing = state.activity.firstOrNull {
                it.kind == "block" && it.actor == state.me && it.target == targetUid
            }
            val next = if (existing != null) {
                state.activity.filterNot { it.id == existing.id }
            } else {
                listOf(
                    ActivityItem(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        kind = "block",
                        target = targetUid,
                        body = "Blocked direct messages"
                    )
                ) + state.activity
            }
            state.copy(activity = next)
        }
        showNotice("Direct message preference updated.")
    }

    // Polls
    fun togglePollVote(postId: String, choice: String) {
        val uid = _ui.value.campus.me
        updateCampus { state ->
            val own = state.pollVotes.firstOrNull { it.postId == postId && it.studentId == uid }
            val next = when {
                own?.choice == choice -> state.pollVotes.filterNot { it == own }
                own != null -> state.pollVotes.map { if (it == own) it.copy(choice = choice) else it }
                else -> state.pollVotes + PollVote(postId = postId, studentId = uid, choice = choice)
            }
            state.copy(pollVotes = next)
        }
    }

    // Event QR Pass Check-in
    fun ensureMyPass(postId: String): EventPass {
        val state = _ui.value.campus
        val existing = state.eventPasses.firstOrNull { it.postId == postId && it.profileId == state.me }
        if (existing != null) return existing
        val created = EventPass(
            postId = postId,
            profileId = state.me,
            code = UUID.randomUUID().toString(),
            checkedIn = false
        )
        updateCampus { it.copy(eventPasses = it.eventPasses + created) }
        return created
    }

    fun checkInPass(postId: String, code: String): String {
        val clean = code.trim()
        val state = _ui.value.campus
        val match = state.eventPasses.firstOrNull { it.postId == postId && it.code.equals(clean, ignoreCase = true) }
            ?: return "Invalid pass code."
        if (match.checkedIn) return "This pass was already checked in."
        updateCampus { s ->
            s.copy(
                eventPasses = s.eventPasses.map {
                    if (it.postId == postId && it.code == match.code) it.copy(checkedIn = true) else it
                }
            )
        }
        val studentName = state.people.firstOrNull { it.id == match.profileId }?.name ?: "Student"
        return "Checked in · $studentName"
    }

    // Marketplace Exchange Requests
    fun createMarketRequest(postId: String, note: String, offerPrice: String, rentFrom: String, rentUntil: String) {
        updateCampus { state ->
            val req = MarketRequest(
                id = UUID.randomUUID().toString(),
                postId = postId,
                requesterId = state.me,
                note = note.trim(),
                offerPrice = offerPrice.trim(),
                rentFrom = rentFrom.trim(),
                rentUntil = rentUntil.trim(),
                status = "Pending"
            )
            state.copy(requests = listOf(req) + state.requests)
        }
        showNotice("Request sent to the listing owner.")
    }

    fun updateMarketRequestStatus(requestId: String, status: String) {
        updateCampus { state ->
            state.copy(
                requests = state.requests.map {
                    if (it.id == requestId) it.copy(status = status) else it
                }
            )
        }
        showNotice("Request $status.")
    }

    fun completeMarketExchange(postId: String, requestId: String) {
        updateCampus { state ->
            state.copy(
                requests = state.requests.map {
                    if (it.id == requestId) it.copy(completedAt = System.currentTimeMillis()) else it
                },
                posts = state.posts.map { p ->
                    if (p.id == postId) p.copy(info = p.info + ("status" to "Sold")) else p
                }
            )
        }
        showNotice("Exchange marked complete. Requester can now rate.")
    }

    fun rateMarketExchange(requestId: String, stars: Int) {
        updateCampus { state ->
            state.copy(
                requests = state.requests.map {
                    if (it.id == requestId) it.copy(rating = stars.coerceIn(1, 5)) else it
                }
            )
        }
        showNotice("Thanks for rating ($stars/5)!")
    }

    // Messages, Clubs, Rooms
    fun postClubAnnouncement(clubId: String, headline: String, body: String) {
        if (headline.isBlank() || body.isBlank()) {
            showNotice("Enter a headline and message.")
            return
        }
        val msg = Message(
            id = UUID.randomUUID().toString(),
            sender = _ui.value.campus.me,
            club = clubId,
            announcement = headline.trim(),
            body = body.trim()
        )
        updateCampus { it.copy(messages = it.messages + msg) }
        showNotice("Announcement posted to club.")
    }

    fun sendMessage(
        peerId: String?,
        roomId: String?,
        body: String,
        imageUri: String? = null,
        documentName: String? = null,
        replyToId: String? = null
    ) {
        if (body.isBlank() && imageUri.isNullOrBlank() && documentName.isNullOrBlank()) return
        val msgId = UUID.randomUUID().toString()
        val msg = Message(
            id = msgId,
            sender = _ui.value.campus.me,
            recipient = peerId,
            club = roomId,
            body = body.trim(),
            imageUri = imageUri,
            documentName = documentName,
            replyToId = replyToId
        )
        updateCampus { it.copy(messages = it.messages + msg) }
        uploadToB2IfLocal(imageUri, "chat") { remoteUrl ->
            updateCampus { state ->
                state.copy(
                    messages = state.messages.map { m -> if (m.id == msgId) m.copy(imageUri = remoteUrl) else m }
                )
            }
        }
    }

    fun deleteMessage(messageId: String) {
        updateCampus { it.copy(messages = it.messages.filterNot { m -> m.id == messageId }) }
    }

    fun pinRoomSpotlight(roomId: String, messageId: String?) {
        updateCampus { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == roomId) p.copy(spotlightMessageId = messageId) else p
                }
            )
        }
    }

    fun toggleRoomLock(roomId: String) {
        updateCampus { state ->
            state.copy(
                posts = state.posts.map { p ->
                    if (p.id == roomId) p.copy(locked = !p.locked) else p
                }
            )
        }
    }

    fun createPrivateGroup(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) {
            showNotice("Enter a group name.")
            return
        }
        val roomId = UUID.randomUUID().toString()
        val room = Post(
            id = roomId,
            owner = _ui.value.campus.me,
            kind = Section.Clubs,
            title = clean,
            tag = "Private group",
            body = "Members only room",
            pic = 9,
            privateGroup = true
        )
        updateCampus { it.copy(posts = listOf(room) + it.posts) }
        dismissModal()
        openRoomChat(roomId)
    }

    fun starMessageToDesk(message: Message) {
        val entry = DeskEntry(
            id = UUID.randomUUID().toString(),
            section = "Stars",
            label = "Starred message",
            data = mapOf("text" to message.body.ifBlank { message.documentName ?: "Attachment" })
        )
        updateCampus { it.copy(deskEntries = listOf(entry) + it.deskEntries) }
        showNotice("Saved to Campus desk → Stars.")
    }

    // Campus Desk Entries
    fun saveDeskEntry(entry: DeskEntry) {
        updateCampus { state ->
            val exists = state.deskEntries.any { it.id == entry.id }
            val next = if (exists) {
                state.deskEntries.map { if (it.id == entry.id) entry else it }
            } else {
                listOf(entry) + state.deskEntries
            }
            state.copy(deskEntries = next)
        }
    }

    fun deleteDeskEntry(entryId: String) {
        updateCampus { state ->
            state.copy(deskEntries = state.deskEntries.filterNot { it.id == entryId })
        }
    }

    // Profile & Prefs
    fun updateProfile(
        name: String,
        username: String,
        roll: String,
        avatarUri: String?,
        details: Map<String, String>,
        privateSet: Set<String>
    ) {
        if (name.isBlank()) {
            showNotice("Enter your name.")
            return
        }
        val meId = _ui.value.campus.me
        updateCampus { state ->
            val nextPeople = state.people.map { p ->
                if (p.id == state.me) p.copy(
                    name = name.trim(),
                    username = username.trim().lowercase().ifEmpty { p.username },
                    avatarUri = avatarUri ?: p.avatarUri,
                    details = details
                ) else p
            }
            state.copy(
                people = nextPeople,
                privateFields = state.privateFields + ("roll" to roll.trim()),
                prefs = state.prefs.copy(privateProfileFields = privateSet)
            )
        }
        dismissModal()
        showNotice("Profile updated.")
        uploadToB2IfLocal(avatarUri, "avatars") { remoteUrl ->
            updateCampus { state ->
                state.copy(
                    people = state.people.map { p -> if (p.id == meId) p.copy(avatarUri = remoteUrl) else p }
                )
            }
        }
    }

    fun updatePrefs(transform: (UserPrefs) -> UserPrefs) {
        updateCampus { it.copy(prefs = transform(it.prefs)) }
    }

    fun toggleChatPin(chatId: String) {
        updatePrefs { p ->
            val next = if (chatId in p.pinnedChats) p.pinnedChats - chatId else p.pinnedChats + chatId
            p.copy(pinnedChats = next)
        }
    }

    fun toggleChatArchive(chatId: String) {
        updatePrefs { p ->
            val next = if (chatId in p.archivedChats) p.archivedChats - chatId else p.archivedChats + chatId
            p.copy(archivedChats = next)
        }
        closeActiveChat()
    }

    fun markAlertsSeen() {
        updateCampus { it.copy(seenAlertsAt = System.currentTimeMillis()) }
    }

    // Campus Admin actions
    fun reviewApplication(appId: String, approve: Boolean) {
        updateCampus { state ->
            val app = state.applications.firstOrNull { it.id == appId } ?: return@updateCampus state
            val nextPeople = if (approve) {
                state.people + Person(
                    id = UUID.randomUUID().toString(),
                    name = app.name,
                    username = app.username,
                    studentVerified = true,
                    details = mapOf(
                        "department" to app.department,
                        "year" to app.year.toString(),
                        "semester" to app.semester.toString()
                    )
                )
            } else state.people
            state.copy(
                people = nextPeople,
                applications = state.applications.filterNot { it.id == appId },
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        action = if (approve) "Approved student" else "Rejected student",
                        subject = app.name
                    )
                ) + state.auditLog
            )
        }
        showNotice(if (approve) "Student approved & added to campus." else "Application rejected.")
    }

    fun generateInviteCode() {
        val token = "RV-" + UUID.randomUUID().toString().take(8).uppercase()
        updateCampus { state ->
            state.copy(
                invites = listOf(token) + state.invites,
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        action = "Created invite code",
                        subject = token
                    )
                ) + state.auditLog
            )
        }
        showNotice("Invite created: $token")
    }

    fun resolveReport(reportId: String, resolved: Boolean, note: String) {
        updateCampus { state ->
            state.copy(
                activity = state.activity.map {
                    if (it.id == reportId) it.copy(resolved = resolved, resolutionNote = note.trim()) else it
                },
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        action = if (resolved) "Resolved report" else "Reopened report",
                        subject = note.ifBlank { reportId.take(6) }
                    )
                ) + state.auditLog
            )
        }
    }

    fun togglePostHidden(postId: String) {
        updateCampus { state ->
            val target = state.posts.firstOrNull { it.id == postId }
            state.copy(
                posts = state.posts.map { if (it.id == postId) it.copy(hidden = !it.hidden) else it },
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        action = if (target?.hidden == true) "Restored post" else "Hidden post",
                        subject = target?.title.orEmpty()
                    )
                ) + state.auditLog
            )
        }
    }

    fun toggleOfficialPublisher(personId: String) {
        updateCampus { state ->
            val target = state.people.firstOrNull { it.id == personId }
            state.copy(
                people = state.people.map { if (it.id == personId) it.copy(official = !it.official) else it },
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        action = if (target?.official == true) "Removed official publisher" else "Verified official publisher",
                        subject = target?.name.orEmpty()
                    )
                ) + state.auditLog
            )
        }
    }

    fun toggleGraduationStatus(personId: String) {
        updateCampus { state ->
            val target = state.people.firstOrNull { it.id == personId }
            val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            state.copy(
                people = state.people.map {
                    if (it.id == personId) it.copy(alumniYear = if (it.alumniYear == null) currentYear else null) else it
                },
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        action = if (target?.alumniYear == null) "Confirmed graduation" else "Restored student status",
                        subject = target?.name.orEmpty()
                    )
                ) + state.auditLog
            )
        }
    }

    // Main Admin (Platform) actions
    fun addCollege(name: String, city: String, website: String, adminEmail: String) {
        if (name.isBlank() || city.isBlank()) {
            showNotice("Enter college name and city.")
            return
        }
        val college = College(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            city = city.trim(),
            website = website.trim(),
            adminEmail = adminEmail.trim(),
            reservedEmail = adminEmail.trim(),
            status = "Open"
        )
        updateCampus { state ->
            state.copy(
                colleges = listOf(college) + state.colleges,
                auditLog = listOf(
                    AdminAuditEntry(
                        id = UUID.randomUUID().toString(),
                        actor = state.me,
                        action = "Added college",
                        subject = college.name
                    )
                ) + state.auditLog
            )
        }
        showNotice("College added: ${college.name}")
    }

    fun reviewCollegeRequest(reqId: String, approve: Boolean) {
        updateCampus { state ->
            val req = state.collegeRequests.firstOrNull { it.id == reqId } ?: return@updateCampus state
            val nextColleges = if (approve) {
                listOf(
                    College(
                        id = UUID.randomUUID().toString(),
                        name = req.name,
                        city = req.city,
                        website = req.website,
                        status = "Paused"
                    )
                ) + state.colleges
            } else state.colleges
            state.copy(
                colleges = nextColleges,
                collegeRequests = state.collegeRequests.filterNot { it.id == reqId }
            )
        }
        showNotice(if (approve) "College created (admissions paused until staffed)." else "Request declined.")
    }

    fun updateCollegeStatus(collegeId: String, newStatus: String) {
        updateCampus { state ->
            state.copy(
                colleges = state.colleges.map { if (it.id == collegeId) it.copy(status = newStatus) else it }
            )
        }
    }

    fun renewCollegeAdminTerm(collegeId: String) {
        updateCampus { state ->
            state.copy(
                colleges = state.colleges.map {
                    if (it.id == collegeId) it.copy(termUntil = System.currentTimeMillis() + 365L * 86_400_000L) else it
                }
            )
        }
        showNotice("Admin term renewed for 1 year.")
    }

    fun resetDemoData() {
        _ui.update {
            UiState(campus = store.reset(), notice = "Campus sample data restored.")
        }
    }
}
