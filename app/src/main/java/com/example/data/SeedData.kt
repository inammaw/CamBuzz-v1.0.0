package com.example.data

import java.util.Calendar

object SeedData {
    fun initialCampusState(): CampusState {
        val now = System.currentTimeMillis()
        fun futureEvent(days: Int, hour: Int): Long {
            return Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, days)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val people = listOf(
            Person(
                id = "1",
                name = "Maya Thomas",
                username = "maya_t",
                photo = 7,
                official = false,
                studentVerified = true,
                details = mapOf(
                    "department" to "Computer Science",
                    "year" to "3",
                    "semester" to "5",
                    "bio" to "Building student projects, shooting film on weekends, and always down for campus coffee.",
                    "course" to "B.Tech CSE",
                    "interests" to "Photography, Hackathons, Indie Music, UI Design",
                    "skills" to "Kotlin, Compose, Figma, Python",
                    "github" to "https://github.com/maya-thomas",
                    "linkedin" to "https://linkedin.com/in/maya-thomas"
                )
            ),
            Person(
                id = "2",
                name = "Arjun Nair",
                username = "arjun_n",
                photo = 6,
                official = true,
                studentVerified = true,
                details = mapOf(
                    "department" to "Electronics & Comm",
                    "year" to "3",
                    "semester" to "6",
                    "bio" to "Music club coordinator & student council liaison.",
                    "course" to "B.Tech ECE",
                    "interests" to "Live Sound, Football, Embedded Systems"
                )
            ),
            Person(
                id = "3",
                name = "Diya Roy",
                username = "diya_r",
                photo = null,
                official = false,
                studentVerified = true,
                details = mapOf(
                    "department" to "Literature & Media",
                    "year" to "2",
                    "semester" to "4",
                    "bio" to "Editor at The Writers’ Room. Ask me about poetry nights.",
                    "course" to "B.A. English",
                    "interests" to "Fiction, Editing, Debates, Coffee"
                )
            )
        )

        val posts = listOf(
            Post(
                id = "1",
                owner = "2",
                kind = Section.Events,
                title = "Indie Night Live",
                tag = "Music",
                place = "Open Air Theatre",
                pic = 0,
                body = "Three student bands on one stage. Bring your college ID. Doors open 30 minutes before showtime.",
                start = futureEvent(1, 18),
                created = now - 86_400_000L * 2
            ),
            Post(
                id = "2",
                owner = "3",
                kind = Section.Events,
                title = "Inter-Dept Football Cup",
                tag = "Sports",
                place = "Main Ground",
                pic = 4,
                body = "Register your department team with the sports secretary before Friday evening.",
                start = futureEvent(3, 16),
                created = now - 86_400_000L
            ),
            Post(
                id = "3",
                owner = "2",
                kind = Section.Events,
                title = "Hack the Hive",
                tag = "Tech",
                place = "Innovation Lab",
                pic = 9,
                body = "Build a campus project with your classmates in 24 hours. Snacks, mentors, and prizes provided.",
                start = futureEvent(5, 10),
                created = now - 36_000_000L
            ),
            Post(
                id = "4",
                owner = "3",
                kind = Section.Events,
                title = "Basketball Tryouts",
                tag = "Sports",
                place = "Indoor Court",
                pic = 1,
                body = "All years welcome. Wear non-marking shoes and bring a water bottle.",
                start = futureEvent(7, 16),
                created = now - 20_000_000L
            ),
            Post(
                id = "5",
                owner = "1",
                kind = Section.Clubs,
                title = "Shutter Club",
                tag = "Photography",
                place = "Library steps",
                pic = 8,
                body = "Join our Sunday morning photo walks around campus and downtown. Phone or DSLR welcome.",
                created = now - 86_400_000L * 10,
                info = mapOf(
                    "access" to "Open",
                    "meeting" to futureEvent(4, 7).toString()
                )
            ),
            Post(
                id = "6",
                owner = "2",
                kind = Section.Clubs,
                title = "Code Collective",
                tag = "Tech",
                place = "Lab 2",
                pic = 9,
                body = "Weekly workshops, open-source sprints, and project nights for builders of all levels.",
                created = now - 86_400_000L * 14,
                info = mapOf(
                    "access" to "Open",
                    "meeting" to futureEvent(2, 17).toString()
                )
            ),
            Post(
                id = "7",
                owner = "3",
                kind = Section.Clubs,
                title = "The Writers’ Room",
                tag = "Writing",
                place = "Room 12",
                pic = 5,
                body = "Bring a draft or come to listen. We meet every Wednesday for feedback circles and zine planning.",
                created = now - 86_400_000L * 18,
                info = mapOf("access" to "Approval")
            ),
            Post(
                id = "8",
                owner = "2",
                kind = Section.Market,
                title = "Engineering Mathematics",
                tag = "Books",
                place = "Library",
                pic = 5,
                body = "Second edition with clean margins and no torn pages. Can hand over near the central library porch.",
                created = now - 7_200_000L,
                info = mapOf(
                    "listingType" to "Selling",
                    "status" to "Available",
                    "price" to "250",
                    "condition" to "Good"
                )
            ),
            Post(
                id = "9",
                owner = "3",
                kind = Section.Market,
                title = "Scribe needed for finals",
                tag = "Scribes",
                place = "Exam Block B",
                pic = 5,
                body = "Looking for a volunteer scribe for Thursday morning Economics paper (9 AM – 12 PM).",
                created = now - 14_400_000L,
                info = mapOf(
                    "listingType" to "Wanted",
                    "status" to "Available",
                    "price" to "",
                    "condition" to ""
                )
            ),
            Post(
                id = "10",
                owner = "1",
                kind = Section.Hive,
                title = "Anyone up for a photo walk?",
                tag = "Community",
                pic = 8,
                body = "Meet outside the library on Sunday morning at 7 AM. All cameras and phones welcome!",
                created = now - 3_600_000L
            ),
            Post(
                id = "11",
                owner = "2",
                kind = Section.Hive,
                title = "Library hours extended for finals",
                tag = "Update",
                pic = 5,
                body = "The main reading room is open until 10 PM on weekdays through the end of semester exams.",
                created = now - 9_000_000L,
                info = mapOf("pinned" to "true")
            ),
            Post(
                id = "12",
                owner = "2",
                kind = Section.Hive,
                title = "Best evening for the Hack the Hive kickoff?",
                tag = "Polls",
                pic = 9,
                body = "Vote for when your team can join the briefing session at Innovation Lab.",
                created = now - 18_000_000L,
                info = mapOf(
                    "board" to "Polls",
                    "options" to "Thursday 5:30 PM\nFriday 4:00 PM\nSaturday 10:00 AM"
                )
            ),
            Post(
                id = "13",
                owner = "3",
                kind = Section.Hive,
                title = "Found silver wireless earbuds case",
                tag = "Lost & Found",
                pic = 5,
                body = "Picked up near the Canteen benches around 2 PM. Describe the sticker inside to claim.",
                created = now - 25_000_000L,
                info = mapOf(
                    "board" to "Lost & Found",
                    "reportType" to "Found",
                    "location" to "Main Canteen"
                )
            )
        )

        val marks = listOf(
            Mark(uid = "1", post = "1", kind = "going", time = now - 40_000_000L),
            Mark(uid = "2", post = "1", kind = "going", time = now - 50_000_000L),
            Mark(uid = "1", post = "6", kind = "join", role = "member", time = now - 86_400_000L * 5),
            Mark(uid = "2", post = "5", kind = "join", role = "leader", time = now - 86_400_000L * 8),
            Mark(uid = "3", post = "5", kind = "join", role = "member", time = now - 86_400_000L * 6),
            Mark(uid = "2", post = "11", kind = "like", time = now - 8_000_000L),
            Mark(uid = "3", post = "11", kind = "like", time = now - 7_500_000L),
            Mark(uid = "1", post = "10", kind = "like", time = now - 2_000_000L)
        )

        val messages = listOf(
            Message(
                id = "m1",
                sender = "2",
                recipient = "1",
                body = "Hey Maya! Are you coming to Indie Night?",
                time = now - 1_800_000L,
                seen = false
            ),
            Message(
                id = "m2",
                sender = "2",
                club = "5",
                announcement = "Sunday Golden Hour Walk",
                body = "Meet at the library steps by 6:45 AM sharp. Bring charged batteries!",
                time = now - 10_000_000L,
                seen = true
            ),
            Message(
                id = "m3",
                sender = "2",
                club = "6",
                announcement = "Android Compose Jam",
                body = "This Tuesday at Lab 2 we will build a live campus widget together.",
                time = now - 22_000_000L,
                seen = true
            )
        )

        val deskEntries = listOf(
            DeskEntry(
                id = "d1",
                section = "Timetable",
                label = "Operating Systems",
                data = mapOf("day" to "1", "time" to "09:30", "end" to "10:30", "room" to "Hall A-204")
            ),
            DeskEntry(
                id = "d2",
                section = "Timetable",
                label = "Computer Networks",
                data = mapOf("day" to "3", "time" to "11:00", "end" to "12:00", "room" to "Lab 3")
            ),
            DeskEntry(
                id = "d3",
                section = "Tasks",
                label = "DBMS Normalization Sheet",
                data = mapOf("type" to "Assignment", "date" to CampusLogic.dateKey(now + 86_400_000L * 2), "done" to "")
            ),
            DeskEntry(
                id = "d4",
                section = "Attendance",
                label = "Operating Systems",
                data = mapOf("attended" to "18", "total" to "21", "target" to "75")
            ),
            DeskEntry(
                id = "d5",
                section = "Attendance",
                label = "Linear Algebra",
                data = mapOf("attended" to "11", "total" to "16", "target" to "75")
            ),
            DeskEntry(
                id = "d6",
                section = "Grades",
                label = "Data Structures",
                data = mapOf("term" to "4", "credits" to "4", "points" to "9")
            ),
            DeskEntry(
                id = "d7",
                section = "Grades",
                label = "Discrete Maths",
                data = mapOf("term" to "4", "credits" to "3", "points" to "8.5")
            ),
            DeskEntry(
                id = "d8",
                section = "Grades",
                label = "Algorithms",
                data = mapOf("term" to "5", "credits" to "4", "points" to "9.5")
            )
        )

        val votes = listOf(
            PollVote(postId = "12", studentId = "2", choice = "Thursday 5:30 PM"),
            PollVote(postId = "12", studentId = "3", choice = "Friday 4:00 PM")
        )

        val passes = listOf(
            EventPass(postId = "1", profileId = "1", code = "7a29e14c-83b5-4f2d-9c12-1e8b4d0f5a01", checkedIn = false),
            EventPass(postId = "1", profileId = "2", code = "b418c72e-19a4-4d6e-8b30-5a2c9e7f1d02", checkedIn = true)
        )

        val apps = listOf(
            StudentApplication(
                id = "app1",
                name = "Rohan Kulkarni",
                username = "rohan_k25",
                roll = "ME25-112",
                department = "Mechanical Engineering",
                year = 1,
                semester = 2,
                invited = true,
                submittedAt = now - 5_400_000L
            )
        )

        val colleges = listOf(
            College(
                id = "c1",
                name = "Riverdale College",
                city = "Bengaluru",
                website = "https://riverdale.edu.in",
                students = 342,
                pending = 1,
                status = "Open",
                adminName = "Maya Thomas",
                adminEmail = "admin@riverdale.edu.in"
            ),
            College(
                id = "c2",
                name = "Oakridge Institute of Tech",
                city = "Pune",
                website = "https://oakridge.edu.in",
                students = 198,
                pending = 0,
                status = "Open",
                adminName = "Dr. Kavita Rao",
                adminEmail = "campus@oakridge.edu.in"
            )
        )

        val activity = listOf(
            ActivityItem(
                id = "ac1",
                actor = "3",
                kind = "comment",
                post = "10",
                body = "Count me in! Bringing my 35mm film camera."
            )
        )

        val requests = listOf(
            MarketRequest(
                id = "req1",
                postId = "8",
                requesterId = "3",
                note = "Can pick this up after my 3 PM lecture tomorrow.",
                status = "Pending",
                offerPrice = "250"
            )
        )

        val audit = listOf(
            AdminAuditEntry(
                id = "au1",
                actor = "1",
                action = "Verified publisher badge",
                subject = "Arjun Nair",
                loggedAt = now - 86_400_000L * 4
            )
        )

        return CampusState(
            signedIn = true,
            registrationStatus = "approved",
            me = "1",
            hive = "Riverdale College",
            admin = true,
            platformOwner = true,
            people = people,
            posts = posts,
            messages = messages,
            marks = marks,
            activity = activity,
            requests = requests,
            deskEntries = deskEntries,
            pollVotes = votes,
            eventPasses = passes,
            applications = apps,
            invites = listOf("RV-HIVE-74K2"),
            auditLog = audit,
            colleges = colleges
        )
    }
}
