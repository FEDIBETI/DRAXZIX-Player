package com.draxzix.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val DiscoverBackground = Color(0xFF080B14)
private val DiscoverPanel = Color(0xFF111827)
private val DiscoverBlue = Color(0xFF2583FF)
private val DiscoverMuted = Color(0xFF9AA8BD)

data class DiscoverItem(
    val id: String,
    val title: String,
    val description: String = "",
    val providerId: String,
    val thumbnailUrl: String? = null,
    val contentType: String = "Video",
    val playbackUri: String? = null,
    val publicDate: String = ""
)

data class DiscoverProvider(
    val id: String,
    val name: String,
    val description: String
)

// Only providers with a real, implemented search adapter belong here.
private val discoverProviders = listOf(
    DiscoverProvider("archive", "Internet Archive", "Search publicly accessible archive media")
)

@Composable
fun DiscoverCatalogScreen(
    onBack: () -> Unit,
    onOpenPluginBrowser: () -> Unit,
    onPlayMedia: (String, String) -> Unit,
    onSaveToLibrary: (DiscoverItem) -> Unit = {},
    isSaved: (String) -> Boolean = { false },
    installedProviderIds: Set<String> = emptySet(),
    items: List<DiscoverItem> = emptyList()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("For you") }
    var selectedProvider by remember { mutableStateOf("all") }
    var sortOrder by remember { mutableStateOf("Recommended") }
    var selectedArchiveYear by remember { mutableStateOf("All dates") }
    var archiveDateMenuExpanded by remember { mutableStateOf(false) }
    var onlineItems by remember { mutableStateOf<List<DiscoverItem>>(emptyList()) }
    // Preserve year choices when selecting a year narrows the source query.
    var knownArchiveYears by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var resolvingItemId by remember { mutableStateOf<String?>(null) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    val playbackScope = rememberCoroutineScope()
    val context = LocalContext.current
    val archiveEnabled = "archive" in installedProviderIds
    val categories = listOf("For you", "Movies", "Shows", "Documentaries", "Animation", "Recently added")
    LaunchedEffect(searchQuery, selectedCategory, archiveEnabled, sortOrder, selectedArchiveYear) {
        // Every key change cancels the previous request. Reset the visible state
        // immediately so a cancelled request cannot leave the loading indicator stuck.
        isLoading = false
        loadError = null

        if (!archiveEnabled) {
            onlineItems = emptyList()
        } else {
            try {
                delay(350)
                isLoading = true
                val results = searchInternetArchive(
                    query = searchQuery,
                    category = selectedCategory,
                    sortOrder = sortOrder,
                    archiveYear = selectedArchiveYear
                )
                // LaunchedEffect cancellation prevents stale results from being applied.
                onlineItems = results
                knownArchiveYears = knownArchiveYears + results.mapNotNull {
                    it.publicDate.take(4).takeIf { year -> year.matches(Regex("\\d{4}")) }
                }
            } catch (cancelled: CancellationException) {
                // Cancellation is normal when the query changes or Discover leaves.
                // Never turn it into a user-facing source error.
                throw cancelled
            } catch (error: Exception) {
                if (currentCoroutineContext().isActive) {
                    loadError = error.message ?: "Could not load Internet Archive results."
                    onlineItems = emptyList()
                }
            } finally {
                // A cancelled effect must not write Compose state after leaving composition.
                if (currentCoroutineContext().isActive) {
                    isLoading = false
                }
            }
        }
    }
    val allItems = items + onlineItems
    val availableArchiveYears = remember(allItems, knownArchiveYears) {
        (knownArchiveYears + allItems.mapNotNull {
            it.publicDate.take(4).takeIf { year -> year.matches(Regex("\\d{4}")) }
        }).sortedDescending()
    }
    val filteredItems = remember(allItems, searchQuery, selectedCategory, selectedProvider, selectedArchiveYear) {
        allItems.distinctBy { it.id }.filter { item ->
            (searchQuery.isBlank() || item.title.contains(searchQuery, true) ||
                item.description.contains(searchQuery, true)) &&
                (selectedProvider == "all" || item.providerId == selectedProvider) &&
                (selectedArchiveYear == "All dates" || item.publicDate.startsWith(selectedArchiveYear)) &&
                (selectedCategory == "For you" || selectedCategory == "Recently added" ||
                    when (selectedCategory) {
                        "Documentaries" -> item.contentType.equals("Documentary", true)
                        "Animation" -> item.contentType.equals("Animation", true)
                        "Shows" -> item.contentType.equals("Show", true)
                        else -> item.contentType.equals("Movie", true)
                    })
        }
    }
    val sortedItems = remember(filteredItems, sortOrder) {
        when (sortOrder) {
            "Newest" -> filteredItems.sortedByDescending { it.publicDate }
            "A–Z" -> filteredItems.sortedBy { it.title.lowercase() }
            else -> filteredItems
        }
    }
    val connectedProviders = discoverProviders.filter { it.id in installedProviderIds }
    val hasActiveFilters = searchQuery.isNotBlank() || selectedCategory != "For you" ||
        selectedProvider != "all" || sortOrder != "Recommended" || selectedArchiveYear != "All dates"

    Column(
        modifier = Modifier.fillMaxSize().background(DiscoverBackground)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text("DRAXZIX DISCOVER", color = Color.White, fontSize = 20.sp,
                    fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("ONE PLACE. ALL YOUR MEDIA.", color = DiscoverBlue,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            }
            Icon(Icons.Default.Tune, contentDescription = null, tint = DiscoverMuted)
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search across your providers", color = DiscoverMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DiscoverBlue) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = DiscoverBlue,
                unfocusedBorderColor = Color(0xFF273449),
                cursorColor = DiscoverBlue
            )
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("BROWSE", color = DiscoverMuted, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.take(3).forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF17345D),
                            selectedLabelColor = Color.White,
                            labelColor = DiscoverMuted
                        )
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.drop(3).forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF17345D),
                            selectedLabelColor = Color.White,
                            labelColor = DiscoverMuted
                        )
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("SORT RESULTS", color = DiscoverMuted, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Recommended", "Newest", "A–Z").forEach { option ->
                    FilterChip(
                        selected = sortOrder == option,
                        onClick = { sortOrder = option },
                        label = { Text(option, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF17345D),
                            selectedLabelColor = Color.White,
                            labelColor = DiscoverMuted
                        )
                    )
                }
            }
            if (hasActiveFilters) {
                TextButton(onClick = {
                    searchQuery = ""
                    selectedCategory = "For you"
                    selectedProvider = "all"
                    sortOrder = "Recommended"
                    selectedArchiveYear = "All dates"
                }) {
                    Text("CLEAR ALL FILTERS", color = DiscoverBlue, fontSize = 10.sp)
                }
            }
        }

        if (archiveEnabled && availableArchiveYears.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("INTERNET ARCHIVE DATE", color = DiscoverMuted, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Box {
                    OutlinedButton(onClick = { archiveDateMenuExpanded = true }) {
                        Text(selectedArchiveYear, color = Color.White, fontSize = 12.sp)
                    }
                    DropdownMenu(
                        expanded = archiveDateMenuExpanded,
                        onDismissRequest = { archiveDateMenuExpanded = false }
                    ) {
                        (listOf("All dates") + availableArchiveYears).forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year) },
                                onClick = {
                                    selectedArchiveYear = year
                                    archiveDateMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Text("Filters by the item's Internet Archive publication date, not its original release year.",
                    color = DiscoverMuted, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SOURCES", color = DiscoverMuted, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = onOpenPluginBrowser) {
                    Text("PLUGIN BROWSER", color = DiscoverBlue, fontSize = 10.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedProvider == "all",
                    onClick = { selectedProvider = "all" },
                    label = { Text("All sources") }
                )
                connectedProviders.forEach { provider ->
                    FilterChip(
                        selected = selectedProvider == provider.id,
                        onClick = { selectedProvider = provider.id },
                        label = { Text(provider.name) }
                    )
                }
            }
            if (connectedProviders.isEmpty()) {
                Surface(color = DiscoverPanel, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("YOUR DISCOVER SPACE IS READY", color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "Install media-provider plugins to populate this catalogue. Your sources will appear here and their results can be searched together.",
                            color = DiscoverMuted, fontSize = 12.sp, lineHeight = 18.sp
                        )
                        Button(onClick = onOpenPluginBrowser,
                            colors = ButtonDefaults.buttonColors(containerColor = DiscoverBlue),
                            shape = RoundedCornerShape(10.dp)) {
                            Text("OPEN PLUGIN BROWSER", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                if (searchQuery.isBlank()) "CATALOGUE" else "SEARCH RESULTS",
                color = DiscoverMuted, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp
            )
            if (!isLoading && loadError == null) {
                Text("${sortedItems.size} RESULTS", color = DiscoverMuted, fontSize = 10.sp)
            }
            if (isLoading) {
                Surface(color = DiscoverPanel, shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = DiscoverBlue, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Searching connected sources…", color = DiscoverMuted, fontSize = 12.sp)
                    }
                }
            } else if (loadError != null) {
                Surface(color = DiscoverPanel, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("SOURCE ERROR", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(loadError ?: "Unknown error", color = DiscoverMuted, fontSize = 12.sp)
                    }
                }
            } else if (sortedItems.isEmpty()) {
                Surface(color = DiscoverPanel, shape = RoundedCornerShape(16.dp)) {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 26.dp, horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            if (searchQuery.isBlank()) "Nothing here yet" else "No matching results",
                            color = Color.White, fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (searchQuery.isBlank())
                                if (connectedProviders.isEmpty()) "Install and enable the Internet Archive connector in Plugin Browser to search its public media catalogue."
                                else "Try a search term or change the category filter."
                            else "Try another title or change your source and category filters.",
                            color = DiscoverMuted, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                }
            } else {
                sortedItems.forEach { item ->
                    Surface(color = DiscoverPanel, shape = RoundedCornerShape(14.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            if (item.thumbnailUrl != null) {
                                AsyncImage(
                                    model = item.thumbnailUrl,
                                    contentDescription = "Artwork for ${item.title}",
                                    modifier = Modifier.size(width = 104.dp, height = 76.dp)
                                        .background(Color(0xFF1B2638), RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                                if (item.description.isNotBlank()) {
                                    Text(item.description, color = DiscoverMuted, fontSize = 12.sp, maxLines = 3)
                                }
                                Text(
                                    "${discoverProviders.firstOrNull { it.id == item.providerId }?.name ?: item.providerId}  •  ${item.contentType}",
                                    color = DiscoverBlue, fontSize = 10.sp
                                )
                                if (item.publicDate.isNotBlank()) {
                                    Text("ARCHIVE DATE  ${item.publicDate.take(10)}",
                                        color = DiscoverMuted, fontSize = 10.sp)
                                }
                                if (item.providerId == "archive" && item.id.startsWith("archive:")) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { onSaveToLibrary(item) }) {
                                            Text(if (isSaved(item.id)) "SAVED" else "＋ WATCHLIST",
                                                color = if (isSaved(item.id)) DiscoverMuted else DiscoverBlue,
                                                fontSize = 10.sp)
                                        }
                                        TextButton(enabled = resolvingItemId != item.id, onClick = {
                                            playbackError = null
                                            resolvingItemId = item.id
                                            playbackScope.launch {
                                                try {
                                                    val identifier = item.id.removePrefix("archive:")
                                                    val mediaUrl = resolveInternetArchiveMedia(identifier)
                                                    onPlayMedia(mediaUrl, item.title)
                                                } catch (cancelled: CancellationException) {
                                                    // Leaving Discover cancels this UI-owned operation.
                                                    throw cancelled
                                                } catch (error: Exception) {
                                                    if (currentCoroutineContext().isActive) {
                                                        playbackError = error.message
                                                            ?: "No supported video file was found."
                                                    }
                                                } finally {
                                                    if (currentCoroutineContext().isActive) {
                                                        resolvingItemId = null
                                                    }
                                                }
                                            }
                                        }) {
                                            Text(if (resolvingItemId == item.id) "PREPARING…" else "PLAY IN DRAXZIX",
                                                color = DiscoverBlue, fontSize = 10.sp)
                                        }
                                        if (item.playbackUri != null) {
                                            TextButton(onClick = {
                                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.playbackUri))) }
                                            }) { Text("VIEW ITEM", color = DiscoverMuted, fontSize = 10.sp) }
                                        }
                                    }
                                }
                                playbackError?.let { message ->
                                    Text(message, color = Color(0xFFFF8A8A), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}


private suspend fun searchInternetArchive(
    query: String,
    category: String,
    sortOrder: String,
    archiveYear: String
): List<DiscoverItem> =
    withContext(Dispatchers.IO) {
        val mediaFilter = when (category) {
            "Shows" -> "mediatype:tv"
            "Movies" -> "mediatype:movies"
            "Documentaries" -> "mediatype:movies AND (subject:documentary OR title:documentary OR description:documentary)"
            "Animation" -> "mediatype:movies AND (subject:animation OR title:animation OR description:animation)"
            "Recently added" -> "(mediatype:movies OR mediatype:tv)"
            else -> "(mediatype:movies OR mediatype:tv)"
        }
        val safeQuery = query.trim().take(100)
        val escaped = safeQuery.replace("\\", " ").replace("(", " ").replace(")", " ")
            .replace(":", " ").replace("\"", " ").trim()
        val textFilter = if (escaped.isBlank()) mediaFilter
            else "$mediaFilter AND (title:($escaped) OR description:($escaped))"
        val dateFilter = if (archiveYear.matches(Regex("\\d{4}"))) {
            " AND publicdate:[${archiveYear}-01-01T00:00:00Z TO ${archiveYear}-12-31T23:59:59Z]"
        } else ""
        val searchExpression = textFilter + dateFilter
        val encoded = URLEncoder.encode(searchExpression, "UTF-8")
        val sort = when {
            sortOrder == "Newest" || category == "Recently added" -> "&sort%5B%5D=publicdate+desc"
            sortOrder == "A–Z" -> "&sort%5B%5D=title+asc"
            else -> ""
        }
        val endpoint = "https://archive.org/advancedsearch.php?q=$encoded&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=description&fl%5B%5D=mediatype&fl%5B%5D=publicdate&rows=30&page=1&output=json$sort"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 15000
            setRequestProperty("User-Agent", "DRAXZIX-Player/1.1.0")
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Internet Archive returned HTTP ${connection.responseCode}.")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val response = JSONObject(body)
            val docs = response.getJSONObject("response").getJSONArray("docs")
            (0 until docs.length()).mapNotNull { index ->
                val doc = docs.optJSONObject(index) ?: return@mapNotNull null
                val identifier = doc.optString("identifier").takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                val title = doc.optString("title").takeIf { it.isNotBlank() } ?: identifier
                val descriptionValue = doc.opt("description")
                val description = when (descriptionValue) {
                    is org.json.JSONArray -> (0 until descriptionValue.length()).joinToString(" ") {
                        descriptionValue.optString(it)
                    }
                    null, JSONObject.NULL -> ""
                    else -> descriptionValue.toString()
                }.take(280)
                DiscoverItem(
                    id = "archive:$identifier",
                    title = title,
                    description = description,
                    providerId = "archive",
                    thumbnailUrl = "https://archive.org/services/img/${Uri.encode(identifier)}",
                    contentType = when (doc.optString("mediatype")) {
                        "tv" -> "Show"
                        else -> when (category) {
                            "Documentaries" -> "Documentary"
                            "Animation" -> "Animation"
                            else -> "Movie"
                        }
                    },
                    playbackUri = "https://archive.org/details/${Uri.encode(identifier)}",
                    publicDate = doc.optString("publicdate")
                )
            }
        } finally {
            connection.disconnect()
        }
    }

internal suspend fun resolveInternetArchiveMedia(identifier: String): String =
    withContext(Dispatchers.IO) {
        require(identifier.matches(Regex("[A-Za-z0-9._-]{1,200}"))) {
            "This Internet Archive identifier is not valid."
        }
        val endpoint = "https://archive.org/metadata/${Uri.encode(identifier)}"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 20000
            setRequestProperty("User-Agent", "DRAXZIX-Player/1.1.0")
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Internet Archive could not provide this item (HTTP ${connection.responseCode}).")
            }
            val record = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val files = record.optJSONArray("files")
                ?: throw IllegalStateException("No media files were listed for this item.")
            val supportedExtensions = setOf("mp4", "m4v", "webm", "mkv", "mov", "ogv")
            val candidates = (0 until files.length()).mapNotNull { index ->
                val file = files.optJSONObject(index) ?: return@mapNotNull null
                val name = file.optString("name").takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                val extension = name.substringAfterLast(".", "").lowercase()
                if (extension !in supportedExtensions || file.optString("private") == "true") {
                    return@mapNotNull null
                }
                val rank = when (extension) {
                    "mp4" -> 0
                    "m4v" -> 1
                    "webm" -> 2
                    "mkv" -> 3
                    "mov" -> 4
                    else -> 5
                }
                Triple(name, rank, file.optString("size").toLongOrNull() ?: 0L)
            }.sortedWith(compareBy<Triple<String, Int, Long>> { it.second }.thenByDescending { it.third })
            val selected = candidates.firstOrNull()?.first
                ?: throw IllegalStateException("No supported video file was found in this Internet Archive item.")
            val encodedPath = selected.split("/").joinToString("/") { Uri.encode(it) }
            "https://archive.org/download/${Uri.encode(identifier)}/$encodedPath"
        } finally {
            connection.disconnect()
        }
    }
