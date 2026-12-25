package com.example.data

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.floor

object CampusConstants {
    val boards = listOf(
        "Lost & Found",
        "Find a team",
        "Study library",
        "Study groups",
        "Opportunities",
        "Campus directory",
        "Mentorship",
        "Polls",
        "Sports",
        "Giveaways",
        "Projects",
        "Carpool",
        "Questions"
    )

    val academicTools = listOf(
        "Timetable" to "Weekly class schedule",
        "Tasks" to "Assignments and exams",
        "Attendance" to "Track your attendance",
        "Grades" to "SGPA and CGPA",
        "Searches" to "Saved campus searches",
        "Stars" to "Starred messages"
    )

    val marketCategories = listOf(
        "All", "Books", "Electronics", "Lab Gear", "Dorm", "Cycles", "Notes", "Scribes", "Other"
    )

    val daysOfWeek = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    val reminderOptions = listOf(
        10 to "10 min before",
        30 to "30 min before",
        60 to "1 hour before",
        1440 to "1 day before"
    )

    data class SocialNetwork(
        val key: String,
        val label: String,
        val domains: List<String>,
        val hint: String
    )

    val socialNetworks = listOf(
        SocialNetwork("instagram", "Instagram", listOf("instagram.com"), "@username or URL"),
        SocialNetwork("twitter", "X (Twitter)", listOf("x.com", "twitter.com"), "@username or URL"),
        SocialNetwork("github", "GitHub", listOf("github.com"), "Username or URL"),
        SocialNetwork("discord", "Discord", listOf("discord.com", "discord.gg"), "discord.com/users/…"),
        SocialNetwork("linkedin", "LinkedIn", listOf("linkedin.com"), "linkedin.com/in/yourname"),
        SocialNetwork("portfolio", "Portfolio", emptyList(), "yourwebsite.com")
    )
}

object CampusLogic {
    fun drawableForPic(pic: Int): Int = when (pic) {
        0 -> R.drawable.img_0
        1 -> R.drawable.img_1
        4 -> R.drawable.img_4
        5 -> R.drawable.img_5
        6 -> R.drawable.img_6
        7 -> R.drawable.img_7
        8 -> R.drawable.img_8
        9 -> R.drawable.img_9
        else -> R.drawable.img_5
    }

    fun attendanceSummary(attended: Int, total: Int, target: Int): String {
        if (total < 0 || attended < 0 || attended > total || target <= 0 || target > 100) {
            return "Check attendance figures."
        }
        val pct = if (total > 0) String.format(Locale.US, "%.1f%%", (attended * 100.0) / total) else "No classes yet"
        val need = target * total - 100 * attended
        val advice = when {
            total == 0 -> "Mark your first class"
            need <= 0 -> "${floor(-need.toDouble() / target).toInt()} classes can be missed"
            target == 100 -> "100% is no longer possible"
            else -> "Attend the next ${ceil(need.toDouble() / (100 - target)).toInt()} classes"
        }
        return "$pct · $advice"
    }

    fun calculateGpa(rows: List<DeskEntry>): String {
        val credits = rows.sumOf { it.data["credits"]?.toDoubleOrNull() ?: 0.0 }
        if (credits <= 0.0) return "—"
        val weighted = rows.sumOf {
            (it.data["credits"]?.toDoubleOrNull() ?: 0.0) *
                (it.data["points"]?.toDoubleOrNull() ?: 0.0)
        }
        return String.format(Locale.US, "%.2f", weighted / credits)
    }

    fun safeHttpsLink(raw: String?): String {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty() || value.contains(' ')) return ""
        return if (value.startsWith("https://", ignoreCase = true) && value.length > 10) {
            value
        } else ""
    }

    fun dateKey(timeMs: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date(timeMs))
    }

    fun isBoardEnded(info: Map<String, String>): Boolean {
        if (info["closed"].equals("true", ignoreCase = true) || info["closed"] == "on") return true
        val due = info["due"].orEmpty()
        return due.isNotEmpty() && due < dateKey()
    }

    fun finishTime(post: Post): Long {
        val endStr = post.info["end"]?.toLongOrNull()
        return endStr ?: (post.start + 3_600_000L)
    }

    fun eventStatus(post: Post, now: Long = System.currentTimeMillis()): String {
        if (post.info["status"] == "Cancelled") return "Cancelled"
        if (post.start > now) return "Upcoming"
        return if (finishTime(post) > now) "Live now" else "Past"
    }

    fun formatCampusDate(timeMs: Long): String {
        val fmt = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        return fmt.format(Date(timeMs))
    }

    fun formatShortDate(timeMs: Long): String {
        val fmt = SimpleDateFormat("d MMM", Locale.getDefault())
        return fmt.format(Date(timeMs))
    }

    fun formatMonthShort(timeMs: Long): String {
        val fmt = SimpleDateFormat("MMM", Locale.getDefault())
        return fmt.format(Date(timeMs)).uppercase(Locale.getDefault())
    }

    fun formatDayOfMonth(timeMs: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMs }
        return cal.get(Calendar.DAY_OF_MONTH).toString()
    }

    fun formatShortTime(timeMs: Long): String {
        val fmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        return fmt.format(Date(timeMs))
    }

    fun formatEventDateTime(timeMs: Long): String {
        val fmt = SimpleDateFormat("EEE, d MMM · h:mm a", Locale.getDefault())
        return fmt.format(Date(timeMs))
    }

    fun formatMonthYear(year: Int, monthZeroIndexed: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun academicTermValid(year: String, semester: String): Boolean {
        val y = year.toIntOrNull() ?: return false
        val s = semester.toIntOrNull() ?: return false
        if (y !in 1..4 || s !in 1..8) return false
        return ceil(s / 2.0).toInt() == y
    }

    fun profileCompletionPercent(person: Person, privateFields: Map<String, String>): Int {
        val fields = listOf(
            person.name,
            person.avatarUri ?: person.photo?.toString(),
            person.details["department"],
            person.details["semester"],
            person.details["bio"] ?: privateFields["bio"]
        )
        return fields.count { !it.isNullOrBlank() } * 20
    }

    fun buildIcsContent(post: Post): String {
        val utc = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val clean = { s: String ->
            s.replace("\r", " ").replace("\n", " ")
                .replace("\\", "\\\\").replace(",", "\\,").replace(";", "\\;")
        }
        val start = if (post.start > 0L) post.start else System.currentTimeMillis() + 3_600_000L
        val end = finishTime(post).takeIf { it > start } ?: (start + 3_600_000L)
        return buildString {
            appendLine("BEGIN:VCALENDAR")
            appendLine("VERSION:2.0")
            appendLine("PRODID:-//CamBuzz//Campus//EN")
            appendLine("BEGIN:VEVENT")
            appendLine("UID:${post.id}@cambuzz")
            appendLine("DTSTAMP:${utc.format(Date())}")
            appendLine("SUMMARY:${clean(post.title)}")
            appendLine("LOCATION:${clean(post.place)}")
            appendLine("DESCRIPTION:${clean(post.body)}")
            appendLine("DTSTART:${utc.format(Date(start))}")
            appendLine("DTEND:${utc.format(Date(end))}")
            appendLine("BEGIN:VALARM")
            appendLine("TRIGGER:-PT30M")
            appendLine("ACTION:DISPLAY")
            appendLine("DESCRIPTION:Campus event reminder")
            appendLine("END:VALARM")
            appendLine("END:VEVENT")
            appendLine("END:VCALENDAR")
        }
    }

    fun buildAttendanceCsv(rows: List<Pair<String, Boolean>>): String {
        val sb = StringBuilder("Student,Attendance\n")
        for ((name, present) in rows) {
            val safe = name.trimStart(' ', '=', '+', '@', '-').replace("\"", "\"\"")
            sb.append("\"$safe\",${if (present) "Present" else "Registered"}\n")
        }
        return sb.toString()
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): ImageBitmap? {
        if (content.isBlank()) return null
        return try {
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val pixels = IntArray(sizePx * sizePx)
            val dark = AndroidColor.parseColor("#1F1E1A")
            val light = AndroidColor.WHITE
            for (y in 0 until sizePx) {
                val offset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[offset + x] = if (matrix[x, y]) dark else light
                }
            }
            Bitmap.createBitmap(pixels, sizePx, sizePx, Bitmap.Config.ARGB_8888).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
