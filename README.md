# CamBuzz (Android)

Native Kotlin & Jetpack Compose rewrite of **CamBuzz** (imported from `inammaw/StuRent-beta`).

CamBuzz is a private college campus community app preserving the original warm honey-yellow (`#FFD549` / `#FFE272`), cream (`#FBFAF6`), charcoal ink (`#1F1E1A`), and **DM Sans** design language.

## Features Ported

- **My Hive**: Campus hero banner, quick hub shortcuts (Campus desk, Saved, Messages, Campus admin, Main admin), upcoming events carousel, and pinned official campus feed posts.
- **Events**: Event discovery with Upcoming/Going/Past/All & category filters, interactive Month Calendar view, RSVP toggle, `.ics` calendar export, real **ZXing QR Event Passes**, organiser attendance check-in sheet, and CSV export.
- **Clubs**: Joined & Discover club directory, club detail pages, join/leave recruitment controls, leader announcements, member management (promote/demote/remove/ownership transfer), and direct shortcut to club chat.
- **Marketplace**: Buy, Wanted, Requests, and Sell tabs with category/sort/availability filters, seller average ratings, acquisition requests, accept/decline workflow, exchange confirmation, and 1–5 star ratings.
- **Messages (Inbox)**: Direct messages, club chats, private rooms, directory search, pin/archive threads, replies, room lock toggle, pinned spotlight message, photo attachment via Android Photo Picker, and starring messages directly to Campus Desk.
- **Campus Desk**: Unified campus search, 6 private Academic Hub tools (Timetable, Tasks, Attendance tracker with target % math, 10-point SGPA/CGPA calculator, Saved Searches, Starred Messages), and all 13 Campus Boards including interactive **Campus Polls**.
- **Profile, Auth & Verification**: Student profile with academics/verified & alumni badges/completion progress/portfolio/social links, Edit Profile sheet, Share Profile QR code, Settings preferences, Welcome/Sign-in flow, Student Registration with college picker, and College Request sheet.
- **Administration**: Campus Admin dashboard (Reports, Applications, single-use Invites, Content hide/restore, Publisher verification & graduation badges, Audit trail) and Main Admin console (Colleges, Requests, annual Term Review, Add College, Pause/Suspend/Renew).

## Persistence & Backend Notes

- The app runs fully standalone on Android using atomic local JSON persistence (`filesDir/cambuzz_state.json` via `kotlinx.serialization`), pre-seeded with the original Riverdale College dataset (`Maya Thomas`, `Arjun Nair`, `Diya Roy`).
- **TODO / Omitted Live Services**: Live Supabase Auth/PostgreSQL/Realtime, Backblaze B2 media uploads, private PDF storage, Web Push notifications, and live camera QR photo decoding were replaced with local state persistence, Android Photo Picker URIs, and manual/shareable QR pass check-in. To wire a live backend, replace `CampusStore` with a Supabase/Ktor repository and configure credentials securely via Secrets / `BuildConfig`.

## Assets & Licenses

- Bundled campus photography (`app/src/main/res/drawable/img_*.webp`) retained from the original repository.
- DM Sans font installed locally (`app/src/main/res/font/dm_sans.ttf`); license retained in `static/font-license.txt`.
- Custom adaptive launcher icon and hero bee mascot generated for Android.
