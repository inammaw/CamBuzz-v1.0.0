package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class Section(val label: String) {
    Hive("My Hive"),
    Events("Events"),
    Clubs("Clubs"),
    Market("Marketplace")
}

@Serializable
data class Person(
    val id: String,
    val name: String,
    val username: String = "",
    val photo: Int? = null,
    val avatarUri: String? = null,
    val official: Boolean = false,
    val studentVerified: Boolean = false,
    val alumniYear: Int? = null,
    val details: Map<String, String> = emptyMap()
)

@Serializable
data class Post(
    val id: String,
    val owner: String,
    val kind: Section,
    val title: String,
    val body: String,
    val tag: String,
    val place: String = "",
    val start: Long = 0L,
    val created: Long = System.currentTimeMillis(),
    val pic: Int = 5,
    val imageUri: String? = null,
    val galleryUris: List<String> = emptyList(),
    val privateGroup: Boolean = false,
    val locked: Boolean = false,
    val hidden: Boolean = false,
    val spotlightMessageId: String? = null,
    val info: Map<String, String> = emptyMap()
)

@Serializable
data class Message(
    val id: String,
    val sender: String,
    val recipient: String? = null,
    val club: String? = null,
    val announcement: String? = null,
    val body: String,
    val time: Long = System.currentTimeMillis(),
    val seen: Boolean = false,
    val imageUri: String? = null,
    val documentName: String? = null,
    val replyToId: String? = null
)

@Serializable
data class Mark(
    val uid: String,
    val post: String,
    val kind: String, // "like", "save", "going", "join", "pending"
    val role: String? = null, // "leader", "member"
    val time: Long = System.currentTimeMillis()
)

@Serializable
data class ActivityItem(
    val id: String,
    val actor: String,
    val kind: String, // "comment", "report", "block"
    val target: String? = null,
    val post: String? = null,
    val parent: String? = null,
    val body: String,
    val resolved: Boolean = false,
    val resolutionNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class MarketRequest(
    val id: String,
    val postId: String,
    val requesterId: String,
    val note: String = "",
    val status: String = "Pending", // "Pending", "Accepted", "Declined"
    val offerPrice: String = "",
    val rentFrom: String = "",
    val rentUntil: String = "",
    val completedAt: Long? = null,
    val rating: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class DeskEntry(
    val id: String,
    val section: String, // "Timetable", "Tasks", "Attendance", "Grades", "Searches", "Stars"
    val label: String,
    val data: Map<String, String> = emptyMap()
)

@Serializable
data class PollVote(
    val postId: String,
    val studentId: String,
    val choice: String
)

@Serializable
data class EventPass(
    val postId: String,
    val profileId: String,
    val code: String,
    val checkedIn: Boolean = false
)

@Serializable
data class StudentApplication(
    val id: String,
    val name: String,
    val username: String,
    val roll: String,
    val department: String,
    val year: Int,
    val semester: Int,
    val invited: Boolean = false,
    val submittedAt: Long = System.currentTimeMillis()
)

@Serializable
data class AdminAuditEntry(
    val id: String,
    val actor: String,
    val action: String,
    val subject: String = "",
    val loggedAt: Long = System.currentTimeMillis()
)

@Serializable
data class College(
    val id: String,
    val name: String,
    val city: String,
    val website: String = "",
    val students: Int = 0,
    val pending: Int = 0,
    val status: String = "Open", // "Open", "Paused", "Suspended"
    val adminName: String = "",
    val adminEmail: String = "",
    val termUntil: Long = System.currentTimeMillis() + 365L * 86_400_000L,
    val reservedEmail: String = ""
)

@Serializable
data class CollegeRequestRow(
    val id: String,
    val name: String,
    val city: String,
    val website: String = "",
    val contact: String,
    val submittedAt: Long = System.currentTimeMillis()
)

@Serializable
data class UserPrefs(
    val enterToSend: Boolean = true,
    val showPreviews: Boolean = true,
    val showBadges: Boolean = true,
    val compactThreads: Boolean = false,
    val campusUpdates: Boolean = true,
    val clubUpdates: Boolean = true,
    val marketUpdates: Boolean = true,
    val pushEnabled: Boolean = false,
    val reminderLeadMinutes: Int = 30,
    val readAlerts: Set<String> = emptySet(),
    val pinnedChats: Set<String> = emptySet(),
    val archivedChats: Set<String> = emptySet(),
    val privateProfileFields: Set<String> = emptySet()
)

@Serializable
data class CampusState(
    val signedIn: Boolean = true,
    val registrationStatus: String = "approved", // "approved", "none", "pending", "rejected", "suspended"
    val me: String = "1",
    val hive: String = "Riverdale College",
    val admin: Boolean = true,
    val platformOwner: Boolean = true,
    val seenAlertsAt: Long = 0L,
    val privateFields: Map<String, String> = mapOf("roll" to "CS24-041"),
    val people: List<Person> = emptyList(),
    val posts: List<Post> = emptyList(),
    val messages: List<Message> = emptyList(),
    val marks: List<Mark> = emptyList(),
    val activity: List<ActivityItem> = emptyList(),
    val requests: List<MarketRequest> = emptyList(),
    val deskEntries: List<DeskEntry> = emptyList(),
    val pollVotes: List<PollVote> = emptyList(),
    val eventPasses: List<EventPass> = emptyList(),
    val applications: List<StudentApplication> = emptyList(),
    val invites: List<String> = emptyList(),
    val auditLog: List<AdminAuditEntry> = emptyList(),
    val colleges: List<College> = emptyList(),
    val collegeRequests: List<CollegeRequestRow> = emptyList(),
    val prefs: UserPrefs = UserPrefs()
)
