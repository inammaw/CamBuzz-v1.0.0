package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.CampusLogic
import com.example.data.Mark
import com.example.data.Message
import com.example.data.Person
import com.example.data.Post
import com.example.data.Section
import com.example.ui.theme.AccentRust
import com.example.ui.theme.HiveBorder
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HiveMuted
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneyHero
import com.example.ui.theme.HoneyPrimary
import com.example.ui.theme.HoneySoft
import com.example.ui.theme.TagHoneyBg
import com.example.ui.theme.TagHoneyFg
import com.example.ui.theme.TagMintBg
import com.example.ui.theme.TagMintFg
import com.example.ui.theme.TagPurpleBg
import com.example.ui.theme.TagPurpleFg
import com.example.ui.theme.TagSkyBg
import com.example.ui.theme.TagSkyFg

@Composable
fun CampusDrawableImage(
    drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    imageUri: String? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    val preview = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    val model: Any = if (!imageUri.isNullOrBlank()) Uri.parse(imageUri) else drawableRes
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = preview,
        error = preview,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 30.dp else 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(HoneyPrimary)
                .border(1.5.dp, HiveInk, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            CampusDrawableImage(
                drawableRes = R.drawable.ic_launcher_fg,
                contentDescription = "CamBuzz mascot",
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "CamBuzz",
            style = if (compact) {
                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.9).sp)
            } else {
                MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.1).sp)
            },
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun CamBuzzAvatar(
    person: Person?,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    val initial = person?.name?.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val bgTint = TagPurpleBg
    val borderMod = if (borderColor != null) Modifier.border(2.5.dp, borderColor, CircleShape) else Modifier
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(borderMod)
            .background(bgTint),
        contentAlignment = Alignment.Center
    ) {
        if (!person?.avatarUri.isNullOrBlank()) {
            CampusDrawableImage(
                drawableRes = R.drawable.img_7,
                imageUri = person?.avatarUri,
                contentDescription = person?.name,
                modifier = Modifier.fillMaxSize()
            )
        } else if (person?.photo != null) {
            CampusDrawableImage(
                drawableRes = CampusLogic.drawableForPic(person.photo),
                contentDescription = person.name,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.4).sp,
                color = TagPurpleFg
            )
        }
    }
}

fun tagColorsForPic(pic: Int): Pair<Color, Color> = when (pic) {
    0, 8 -> TagPurpleBg to TagPurpleFg
    1, 4 -> TagMintBg to TagMintFg
    9 -> TagSkyBg to TagSkyFg
    else -> TagHoneyBg to TagHoneyFg
}

@Composable
fun TagPill(
    text: String,
    pic: Int = 5,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = tagColorsForPic(pic)
    Surface(
        color = bg,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun BeeHeroBanner(
    collegeName: String,
    headline: String,
    subtitle: String,
    ctaText: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryCta: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    Surface(
        color = HoneyHero,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, HiveInk.copy(alpha = 0.08f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 18.dp, bottom = 18.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.25f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = HiveInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = collegeName,
                        style = MaterialTheme.typography.labelLarge,
                        color = HiveInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 27.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = HiveInk
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HiveInk.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onCtaClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HiveInk,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier.testTag("hero_cta_button")
                    ) {
                        Text(ctaText, style = MaterialTheme.typography.labelLarge)
                    }
                    if (secondaryCta != null && onSecondaryClick != null) {
                        Surface(
                            color = Color.White.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(30.dp),
                            onClick = onSecondaryClick,
                            modifier = Modifier.height(40.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(secondaryCta, style = MaterialTheme.typography.labelMedium, color = HiveInk)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            CampusDrawableImage(
                drawableRes = R.drawable.img_bee_hero,
                contentDescription = "CamBuzz mascot illustration",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .weight(0.95f)
                    .aspectRatio(1.1f)
            )
        }
    }
}

@Composable
fun SectionHeading(
    title: String,
    accent: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (accent != null) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = accent,
                    fontSize = 20.sp,
                    color = Color(0xFFFF8350),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(20.dp),
                onClick = onAction
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    uid: String,
    author: Person?,
    marks: List<Mark>,
    latestClubUpdate: Message? = null,
    onOpen: (Post) -> Unit,
    onToggleMark: (Post, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val likes = marks.count { it.kind == "like" }
    val members = 1 + marks.count { it.kind == "join" }
    val saved = marks.any { it.uid == uid && it.kind == "save" }
    val liked = marks.any { it.uid == uid && it.kind == "like" }
    val isMember = post.owner == uid || marks.any { it.uid == uid && it.kind == "join" }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpen(post) }
            .testTag("post_card_${post.id}")
    ) {
        if (post.kind == Section.Hive) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CamBuzzAvatar(person = author, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = author?.name ?: "Student",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (author?.studentVerified == true || author?.official == true) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = if (author.official) Color(0xFFD4920B) else TagSkyFg,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = buildString {
                                append(CampusLogic.formatCampusDate(post.created))
                                append(" · ")
                                append(post.info["board"] ?: post.tag)
                                post.info["reportType"]?.let { append(" · $it") }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { onToggleMark(post, "save") },
                        modifier = Modifier.testTag("save_post_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (saved) "Unsave" else "Save",
                            tint = if (saved) Color(0xFFDAA400) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (author?.official == true && post.info["pinned"] == "true") {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(HoneySoft)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PushPin,
                            contentDescription = null,
                            tint = HiveInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Official announcement", style = MaterialTheme.typography.labelSmall, color = HiveInk)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = post.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )

                if (!post.imageUri.isNullOrBlank()) {
                    Spacer(Modifier.height(10.dp))
                    CampusDrawableImage(
                        drawableRes = CampusLogic.drawableForPic(post.pic),
                        imageUri = post.imageUri,
                        contentDescription = post.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (liked) HoneySoft else Color.Transparent,
                        shape = RoundedCornerShape(20.dp),
                        onClick = { onToggleMark(post, "like") },
                        modifier = Modifier.testTag("like_post_${post.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (liked) AccentRust else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = likes.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (liked) AccentRust else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(20.dp),
                        onClick = { onOpen(post) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (post.info["board"] == "Polls") "Vote & details" else "View post",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            // Event / Club / Market rich card with cover image
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.05f)
                ) {
                    CampusDrawableImage(
                        drawableRes = CampusLogic.drawableForPic(post.pic),
                        imageUri = post.imageUri,
                        contentDescription = post.title,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (post.start > 0L) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = CampusLogic.formatMonthShort(post.start),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AccentRust
                                )
                                Text(
                                    text = CampusLogic.formatDayOfMonth(post.start),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                        shadowElevation = 3.dp,
                        onClick = { onToggleMark(post, "save") },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .testTag("save_card_${post.id}")
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (saved) "Unsave" else "Save",
                                tint = if (saved) Color(0xFFDAA400) else HiveInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    TagPill(text = post.tag, pic = post.pic)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    when (post.kind) {
                        Section.Market -> {
                            val price = post.info["price"].orEmpty()
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (price.isNotBlank()) "₹$price" else "Contact for terms",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val condStatus = listOfNotNull(
                                post.info["condition"]?.takeIf { it.isNotBlank() },
                                post.info["status"] ?: "Available"
                            ).joinToString(" · ")
                            Text(
                                text = "$condStatus · ${post.info["listingType"] ?: "Selling"} · ${author?.name ?: "Student"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (post.place.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                MetaRow(icon = Icons.Outlined.LocationOn, text = post.place)
                            }
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = HoneyBright,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = when {
                                            post.owner == uid -> "Manage listing →"
                                            post.info["listingType"] == "Wanted" -> "Offer help →"
                                            (post.info["status"] ?: "Available") == "Available" -> "View item & request →"
                                            else -> "View listing →"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = HiveInk
                                    )
                                }
                            }
                        }

                        Section.Clubs -> {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isMember) "Joined" else "${post.info["access"] ?: "Open"} recruitment",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isMember) TagMintFg else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetaRow(
                                    icon = Icons.Outlined.Group,
                                    text = "$members ${if (members == 1) "member" else "members"}"
                                )
                                if (post.place.isNotBlank()) {
                                    MetaRow(icon = Icons.Outlined.LocationOn, text = post.place)
                                }
                            }
                            if (isMember && latestClubUpdate?.announcement != null) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = HoneySoft,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Latest · ${latestClubUpdate.announcement}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HiveInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Section.Events -> {
                            if (post.info["status"] == "Cancelled") {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Cancelled",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AccentRust
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (post.start > 0L) {
                                    MetaRow(
                                        icon = Icons.Outlined.Schedule,
                                        text = CampusLogic.formatShortTime(post.start)
                                    )
                                }
                                if (post.place.isNotBlank()) {
                                    MetaRow(icon = Icons.Outlined.LocationOn, text = post.place)
                                }
                            }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(HoneySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = HiveInk,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
