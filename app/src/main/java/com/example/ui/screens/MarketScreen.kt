package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusConstants
import com.example.data.CampusState
import com.example.data.Post
import com.example.data.Section
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PostCard
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneySoft

@Composable
fun MarketScreen(
    campus: CampusState,
    onOpenPost: (Post) -> Unit,
    onToggleMark: (Post, String) -> Unit,
    onCreateListing: () -> Unit,
    onUpdateRequestStatus: (String, String) -> Unit,
    onCompleteExchange: (String, String) -> Unit,
    onRateExchange: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf("Buy") } // Buy, Wanted, Requests, Sell
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Newest") } // Newest, Price low, Price high
    var availableOnly by remember { mutableStateOf(false) }

    val peopleMap = campus.people.associateBy { it.id }
    val marksByPost = campus.marks.groupBy { it.post }
    val postsById = campus.posts.associateBy { it.id }

    val allMarket = campus.posts.filter { !it.hidden && it.kind == Section.Market }

    val filtered = allMarket.filter { post ->
        val listingType = post.info["listingType"] ?: "Selling"
        val matchesMode = when (mode) {
            "Buy" -> listingType != "Wanted"
            "Wanted" -> listingType == "Wanted"
            "Sell" -> post.owner == campus.me
            else -> true
        }
        val matchesQuery = query.isBlank() ||
            post.title.contains(query, ignoreCase = true) ||
            post.tag.contains(query, ignoreCase = true) ||
            post.place.contains(query, ignoreCase = true)
        val matchesCat = category == "All" || post.tag.equals(category, ignoreCase = true)
        val matchesAvail = !availableOnly || (post.info["status"] ?: "Available") == "Available"
        matchesMode && matchesQuery && matchesCat && matchesAvail
    }.let { list ->
        when (sortBy) {
            "Price low" -> list.sortedBy { it.info["price"]?.toIntOrNull() ?: Int.MAX_VALUE }
            "Price high" -> list.sortedByDescending { it.info["price"]?.toIntOrNull() ?: 0 }
            else -> list.sortedByDescending { it.created }
        }
    }

    val myRequests = campus.requests.filter { req ->
        val post = postsById[req.postId]
        req.requesterId == campus.me || post?.owner == campus.me
    }

    val tabs = listOf("Buy", "Wanted", "Requests", "Sell")

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Marketplace", style = MaterialTheme.typography.headlineLarge)
                Button(
                    onClick = onCreateListing,
                    colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("market_list_item_button")
                ) {
                    Text("+ List item")
                }
            }
        }

        item {
            TabRow(
                selectedTabIndex = tabs.indexOf(mode).coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = HiveInk
            ) {
                tabs.forEach { tab ->
                    Tab(
                        selected = mode == tab,
                        onClick = { mode = tab },
                        text = {
                            Text(
                                tab,
                                fontWeight = if (mode == tab) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }

        if (mode == "Requests") {
            if (myRequests.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Storefront,
                        title = "No exchange requests yet",
                        subtitle = "Request an item or offer help on a wanted listing to coordinate a campus handoff."
                    )
                }
            } else {
                items(myRequests, key = { it.id }) { req ->
                    val post = postsById[req.postId]
                    val requester = peopleMap[req.requesterId]
                    val isOwner = post?.owner == campus.me
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = post?.title ?: "Listing removed",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "${if (isOwner) "From ${requester?.name ?: "Student"}" else "Your request"} · Status: ${req.status}${if (req.completedAt != null) " · Completed" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (req.note.isNotBlank()) {
                                Text(req.note, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (req.offerPrice.isNotBlank()) {
                                Text("Offer: ₹${req.offerPrice}", style = MaterialTheme.typography.labelLarge)
                            }
                            if (isOwner && req.status == "Pending") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onUpdateRequestStatus(req.id, "Accepted") },
                                        colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                                        shape = RoundedCornerShape(20.dp)
                                    ) { Text("Accept") }
                                    OutlinedButton(
                                        onClick = { onUpdateRequestStatus(req.id, "Declined") },
                                        shape = RoundedCornerShape(20.dp)
                                    ) { Text("Decline") }
                                }
                            } else if (isOwner && req.status == "Accepted" && req.completedAt == null && post != null) {
                                Button(
                                    onClick = { onCompleteExchange(post.id, req.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = HoneyBright, contentColor = HiveInk),
                                    shape = RoundedCornerShape(20.dp)
                                ) { Text("Confirm exchange complete") }
                            }
                            if (!isOwner && req.completedAt != null) {
                                if (req.rating != null) {
                                    Surface(color = HoneySoft, shape = RoundedCornerShape(10.dp)) {
                                        Text(
                                            "Rated ${req.rating}/5 ★",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Rate:", style = MaterialTheme.typography.labelMedium, modifier = Modifier.align(Alignment.CenterVertically))
                                        (1..5).forEach { stars ->
                                            Surface(
                                                color = HoneySoft,
                                                shape = RoundedCornerShape(10.dp),
                                                onClick = { onRateExchange(req.id, stars) }
                                            ) {
                                                Text("$stars★", modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp), style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search books, gear, pickup spots") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = availableOnly,
                            onClick = { availableOnly = !availableOnly },
                            label = { Text("Available") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HoneyBright,
                                selectedLabelColor = HiveInk
                            )
                        )
                    }
                    items(listOf("Newest", "Price low", "Price high")) { sort ->
                        FilterChip(
                            selected = sortBy == sort,
                            onClick = { sortBy = sort },
                            label = { Text(sort) }
                        )
                    }
                    items(CampusConstants.marketCategories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            item {
                Text(
                    "Note: Requests coordinate student handoffs only. No payments are processed in-app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.Storefront,
                        title = "No listings match",
                        subtitle = "Post an item to sell, rent, or request help from classmates.",
                        actionLabel = "List item",
                        onAction = onCreateListing
                    )
                }
            } else {
                items(filtered, key = { it.id }) { listing ->
                    PostCard(
                        post = listing,
                        uid = campus.me,
                        author = peopleMap[listing.owner],
                        marks = marksByPost[listing.id].orEmpty(),
                        onOpen = onOpenPost,
                        onToggleMark = onToggleMark
                    )
                }
            }
        }
    }
}
