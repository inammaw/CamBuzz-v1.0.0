package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Section
import com.example.ui.components.BrandWordmark
import com.example.ui.components.CamBuzzAvatar
import com.example.ui.screens.AlertsSheet
import com.example.ui.screens.CampusAdminScreen
import com.example.ui.screens.ClubsScreen
import com.example.ui.screens.CollegeRequestSheet
import com.example.ui.screens.ComposePostSheet
import com.example.ui.screens.DeskScreen
import com.example.ui.screens.EditProfileSheet
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.HiveScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.PlatformAdminScreen
import com.example.ui.screens.PostDetailSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.SavedPostsScreen
import com.example.ui.screens.SettingsSheet
import com.example.ui.screens.ShareProfileSheet
import com.example.ui.screens.SimpleTextPromptSheet
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright

private data class NavTab(
    val page: AppPage,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    NavTab(AppPage.Hive, "Hive", Icons.Filled.Home, Icons.Outlined.Home),
    NavTab(AppPage.Events, "Events", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavTab(AppPage.Clubs, "Clubs", Icons.Filled.Group, Icons.Outlined.Group),
    NavTab(AppPage.Market, "Market", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    NavTab(AppPage.Inbox, "Inbox", Icons.Filled.Forum, Icons.Outlined.Forum)
)

@Composable
fun CamBuzzApp(vm: CamBuzzViewModel = viewModel()) {
    val ui by vm.ui.collectAsState()
    val campus = ui.campus
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(ui.notice) {
        val msg = ui.notice
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearNotice()
        }
    }

    BackHandler(enabled = ui.modal.type.isNotEmpty() || ui.showRegistration || ui.page != AppPage.Hive || ui.activeClubId != null || ui.activeChatPeerId != null || ui.activeChatRoomId != null || ui.deskTab.isNotEmpty()) {
        vm.navigateBack()
    }

    if (ui.showRegistration) {
        RegistrationScreen(
            colleges = campus.colleges,
            onBack = { vm.closeRegistrationFlow() },
            onSubmit = { col, name, user, roll, dept, y, s, inv ->
                vm.submitStudentRegistration(col, name, user, roll, dept, y, s, inv)
            },
            onRequestCollege = { vm.openModal("collegeRequest") }
        )
    } else if (!campus.signedIn) {
        WelcomeScreen(
            onEnterDemo = { vm.enterDemoCampus() },
            onSignInEmail = { vm.signInWithEmail(it) },
            onOpenRegistration = { vm.openRegistrationFlow() },
            onOpenCollegeRequest = { vm.openModal("collegeRequest") }
        )
    } else {
        val me = campus.people.firstOrNull { it.id == campus.me }
        val inActiveChat = ui.page == AppPage.Inbox && (ui.activeChatPeerId != null || ui.activeChatRoomId != null)
        val hasUnread = campus.posts.any { it.created > campus.seenAlertsAt }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && !inActiveChat) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        Spacer(Modifier.size(12.dp))
                        primaryTabs.forEach { tab ->
                            val selected = ui.page == tab.page
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.navigate(tab.page) },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (!inActiveChat) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .statusBarsPadding()
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    BrandWordmark(
                                        compact = true,
                                        modifier = Modifier.clickable { vm.navigate(AppPage.Hive) }
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { vm.navigate(AppPage.Desk) },
                                            modifier = Modifier.testTag("topbar_desk_button")
                                        ) {
                                            Icon(Icons.Outlined.Search, contentDescription = "Campus desk search")
                                        }
                                        IconButton(
                                            onClick = {
                                                vm.markAlertsSeen()
                                                vm.openModal("alerts")
                                            },
                                            modifier = Modifier.testTag("topbar_alerts_button")
                                        ) {
                                            Box {
                                                Icon(Icons.Outlined.Notifications, contentDescription = "Alerts")
                                                if (hasUnread && campus.prefs.showBadges) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(9.dp)
                                                            .clip(CircleShape)
                                                            .background(AccentOrange)
                                                            .align(Alignment.TopEnd)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .clickable { vm.openProfile(campus.me) }
                                                .testTag("topbar_profile_button")
                                        ) {
                                            CamBuzzAvatar(person = me, size = 34.dp)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    bottomBar = {
                        if (!useRail && !inActiveChat) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                primaryTabs.forEach { tab ->
                                    val selected = ui.page == tab.page
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.navigate(tab.page) },
                                        icon = {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = HoneyBright,
                                            selectedIconColor = HiveInk,
                                            selectedTextColor = HiveInk
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.page.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        if (ui.page in setOf(AppPage.Hive, AppPage.Events, AppPage.Clubs, AppPage.Market)) {
                            val section = when (ui.page) {
                                AppPage.Events -> Section.Events
                                AppPage.Clubs -> Section.Clubs
                                AppPage.Market -> Section.Market
                                else -> Section.Hive
                            }
                            FloatingActionButton(
                                onClick = { vm.openComposer(section = section) },
                                containerColor = HiveInk,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.testTag("fab_create_button")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Create")
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        ) {
                            when (ui.page) {
                                AppPage.Hive -> HiveScreen(
                                    campus = campus,
                                    onNavigate = { vm.navigate(it) },
                                    onOpenPost = { vm.openPost(it) },
                                    onToggleMark = { p, k -> vm.toggleMark(p, k) },
                                    onCreatePost = { vm.openComposer(Section.Hive) }
                                )
                                AppPage.Events -> EventsScreen(
                                    campus = campus,
                                    onOpenPost = { vm.openPost(it) },
                                    onToggleMark = { p, k -> vm.toggleMark(p, k) },
                                    onCreateEvent = { vm.openComposer(Section.Events) }
                                )
                                AppPage.Clubs -> ClubsScreen(
                                    campus = campus,
                                    activeClubId = ui.activeClubId,
                                    onOpenClub = { vm.openClub(it) },
                                    onBackFromClub = { vm.navigateBack() },
                                    onToggleMark = { p, k -> vm.toggleMark(p, k) },
                                    onOpenClubChat = { vm.openRoomChat(it) },
                                    onPostAnnouncement = { id, h, b -> vm.postClubAnnouncement(id, h, b) },
                                    onManageMember = { cid, uid, role -> vm.manageClubMember(cid, uid, role) },
                                    onTransferOwnership = { cid, uid -> vm.transferOwnership(cid, uid) },
                                    onOpenProfile = { vm.openProfile(it) },
                                    onStartClub = { vm.openComposer(Section.Clubs) }
                                )
                                AppPage.Market -> MarketScreen(
                                    campus = campus,
                                    onOpenPost = { vm.openPost(it) },
                                    onToggleMark = { p, k -> vm.toggleMark(p, k) },
                                    onCreateListing = { vm.openComposer(Section.Market) },
                                    onUpdateRequestStatus = { id, s -> vm.updateMarketRequestStatus(id, s) },
                                    onCompleteExchange = { pid, rid -> vm.completeMarketExchange(pid, rid) },
                                    onRateExchange = { rid, stars -> vm.rateMarketExchange(rid, stars) }
                                )
                                AppPage.Inbox -> InboxScreen(
                                    campus = campus,
                                    activePeerId = ui.activeChatPeerId,
                                    activeRoomId = ui.activeChatRoomId,
                                    onOpenPeer = { vm.openDirectChat(it) },
                                    onOpenRoom = { vm.openRoomChat(it) },
                                    onCloseChat = { vm.closeActiveChat() },
                                    onSendMessage = { peer, room, body, img, reply -> vm.sendMessage(peer, room, body, img, null, reply) },
                                    onDeleteMessage = { vm.deleteMessage(it) },
                                    onStarMessage = { vm.starMessageToDesk(it) },
                                    onTogglePinChat = { vm.toggleChatPin(it) },
                                    onToggleArchiveChat = { vm.toggleChatArchive(it) },
                                    onToggleRoomLock = { vm.toggleRoomLock(it) },
                                    onPinSpotlight = { rid, mid -> vm.pinRoomSpotlight(rid, mid) },
                                    onCreateGroup = { vm.openModal("newGroup") },
                                    onOpenProfile = { vm.openProfile(it) }
                                )
                                AppPage.Desk -> DeskScreen(
                                    campus = campus,
                                    tab = ui.deskTab,
                                    onChangeTab = { vm.setDeskTab(it) },
                                    onOpenPost = { vm.openPost(it) },
                                    onOpenProfile = { vm.openProfile(it) },
                                    onCreateBoardPost = { board -> vm.openComposer(Section.Hive, board = board) },
                                    onSaveEntry = { vm.saveDeskEntry(it) },
                                    onDeleteEntry = { vm.deleteDeskEntry(it) }
                                )
                                AppPage.Saved -> SavedPostsScreen(
                                    campus = campus,
                                    onOpenPost = { vm.openPost(it) },
                                    onToggleMark = { p, k -> vm.toggleMark(p, k) }
                                )
                                AppPage.Profile -> ProfileScreen(
                                    campus = campus,
                                    profileId = ui.activeProfileId ?: campus.me,
                                    onEditProfile = { vm.openModal("editProfile") },
                                    onOpenSettings = { vm.openModal("settings") },
                                    onOpenShareProfile = { vm.openModal("shareProfile") },
                                    onMessageUser = { vm.openDirectChat(it) },
                                    onOpenPost = { vm.openPost(it) },
                                    onToggleMark = { p, k -> vm.toggleMark(p, k) },
                                    onNavigate = { vm.navigate(it) },
                                    onSignOut = { vm.signOut() }
                                )
                                AppPage.Admin -> CampusAdminScreen(
                                    campus = campus,
                                    onBack = { vm.navigateBack() },
                                    onResolveReport = { id, r, n -> vm.resolveReport(id, r, n) },
                                    onReviewApplication = { id, ok -> vm.reviewApplication(id, ok) },
                                    onGenerateInvite = { vm.generateInviteCode() },
                                    onToggleHidePost = { vm.togglePostHidden(it) },
                                    onToggleOfficial = { vm.toggleOfficialPublisher(it) },
                                    onToggleGraduate = { vm.toggleGraduationStatus(it) }
                                )
                                AppPage.Platform -> PlatformAdminScreen(
                                    campus = campus,
                                    onBack = { vm.navigateBack() },
                                    onAddCollege = { n, c, w, e -> vm.addCollege(n, c, w, e) },
                                    onReviewRequest = { id, ok -> vm.reviewCollegeRequest(id, ok) },
                                    onUpdateStatus = { id, st -> vm.updateCollegeStatus(id, st) },
                                    onRenewTerm = { vm.renewCollegeAdminTerm(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Active Modal Bottom Sheets
    when (ui.modal.type) {
        "postDetail" -> {
            val post = campus.posts.firstOrNull { it.id == ui.modal.postId }
            if (post != null) {
                PostDetailSheet(
                    post = post,
                    campus = campus,
                    onDismiss = { vm.dismissModal() },
                    onToggleMark = { p, k -> vm.toggleMark(p, k) },
                    onAddComment = { pid, body, parent -> vm.addComment(pid, body, parent) },
                    onOpenProfile = { vm.openProfile(it) },
                    onEditPost = { vm.openComposer(post.kind, post.info["board"].orEmpty(), editingPostId = post.id) },
                    onDeletePost = { vm.deletePost(post.id) },
                    onReport = { vm.openModal("report", postId = post.id, reportTargetUid = post.owner) },
                    onTogglePinOfficial = { vm.togglePinOfficial(post.id) },
                    onToggleEventCancel = { vm.toggleEventCancel(post.id) },
                    onTogglePollVote = { choice -> vm.togglePollVote(post.id, choice) },
                    onEnsurePass = { vm.ensureMyPass(post.id) },
                    onCheckInPass = { code -> vm.checkInPass(post.id, code) },
                    onCreateMarketRequest = { n, o, f, u -> vm.createMarketRequest(post.id, n, o, f, u) }
                )
            }
        }
        "compose" -> {
            val editing = ui.modal.editingPostId?.let { id -> campus.posts.firstOrNull { it.id == id } }
            ComposePostSheet(
                initialSection = ui.modal.composeSection,
                initialBoard = ui.modal.composeBoard,
                editingPost = editing,
                onDismiss = { vm.dismissModal() },
                onSave = { exId, k, t, b, tg, pl, st, pc, img, inf ->
                    vm.savePost(exId, k, t, b, tg, pl, st, pc, img, inf)
                }
            )
        }
        "editProfile" -> EditProfileSheet(
            campus = campus,
            onDismiss = { vm.dismissModal() },
            onSave = { n, u, r, av, det, priv -> vm.updateProfile(n, u, r, av, det, priv) }
        )
        "settings" -> SettingsSheet(
            prefs = campus.prefs,
            onDismiss = { vm.dismissModal() },
            onUpdatePrefs = { vm.updatePrefs(it) },
            onResetDemo = { vm.resetDemoData() }
        )
        "shareProfile" -> ShareProfileSheet(campus = campus, onDismiss = { vm.dismissModal() })
        "alerts" -> AlertsSheet(
            campus = campus,
            onDismiss = { vm.dismissModal() },
            onOpenPost = { vm.openPost(it) }
        )
        "newGroup" -> SimpleTextPromptSheet(
            title = "New private group",
            hint = "Group name",
            confirmLabel = "Create room",
            onDismiss = { vm.dismissModal() },
            onConfirm = { vm.createPrivateGroup(it) }
        )
        "report" -> SimpleTextPromptSheet(
            title = "Report to campus admin",
            hint = "Reason for report",
            confirmLabel = "Submit report",
            onDismiss = { vm.dismissModal() },
            onConfirm = { vm.submitReport(ui.modal.reportTargetUid, ui.modal.reportPostId, it) }
        )
        "collegeRequest" -> CollegeRequestSheet(
            onDismiss = { vm.dismissModal() },
            onSubmit = { n, c, w, e -> vm.submitCollegeRequest(n, c, w, e) }
        )
    }
}
