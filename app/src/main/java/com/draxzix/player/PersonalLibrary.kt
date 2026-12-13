package com.draxzix.player

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

internal data class LibrarySavedItem(
    val uri: String,
    val title: String,
    val watchlist: Boolean = false,
    val favorite: Boolean = false,
    val providerId: String = "local",
    val thumbnailUrl: String? = null
)

internal data class LibraryCollection(val name: String, val itemUris: Set<String> = emptySet())

internal fun loadLibraryCollections(context: Context): List<LibraryCollection> {
    val raw = context.getSharedPreferences("draxzix_personal_library", Context.MODE_PRIVATE)
        .getString("collections", "[]") ?: "[]"
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val name = item.optString("name").trim()
            if (name.isBlank()) null else {
                val uris = item.optJSONArray("itemUris") ?: JSONArray()
                LibraryCollection(name, (0 until uris.length()).map { uris.optString(it) }.filter { it.isNotBlank() }.toSet())
            }
        }
    }.getOrDefault(emptyList())
}

internal fun saveLibraryCollections(context: Context, collections: List<LibraryCollection>) {
    val array = JSONArray()
    collections.forEach { collection ->
        array.put(JSONObject().apply {
            put("name", collection.name)
            put("itemUris", JSONArray().apply { collection.itemUris.forEach { put(it) } })
        })
    }
    context.getSharedPreferences("draxzix_personal_library", Context.MODE_PRIVATE)
        .edit().putString("collections", array.toString()).apply()
}
internal data class LibraryHistoryEntry(
    val uri: String,
    val title: String,
    val positionMs: Long,
    val durationMs: Long,
    val completed: Boolean
)

internal fun loadLibrarySavedItems(context: Context): List<LibrarySavedItem> {
    val raw = context.getSharedPreferences("draxzix_personal_library", Context.MODE_PRIVATE)
        .getString("saved_items", "[]") ?: "[]"
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            LibrarySavedItem(
                uri = item.optString("uri"),
                title = item.optString("title", "Untitled video"),
                watchlist = item.optBoolean("watchlist"),
                favorite = item.optBoolean("favorite"),
                providerId = item.optString("providerId", "local"),
                thumbnailUrl = item.optString("thumbnailUrl").takeIf { it.isNotBlank() }
            ).takeIf { it.uri.isNotBlank() && (it.watchlist || it.favorite) }
        }
    }.getOrDefault(emptyList())
}

internal fun saveLibrarySavedItems(context: Context, items: List<LibrarySavedItem>) {
    val array = JSONArray()
    items.forEach { item ->
        array.put(JSONObject().apply {
            put("uri", item.uri)
            put("title", item.title)
            put("watchlist", item.watchlist)
            put("favorite", item.favorite)
            put("providerId", item.providerId)
            put("thumbnailUrl", item.thumbnailUrl ?: "")
        })
    }
    context.getSharedPreferences("draxzix_personal_library", Context.MODE_PRIVATE)
        .edit().putString("saved_items", array.toString()).apply()
}

private val LibraryBackground = Color(0xFF080B14)
private val LibraryPanel = Color(0xFF111827)
private val LibraryBlue = Color(0xFF2583FF)
private val LibraryMuted = Color(0xFF9AA8BD)

@Composable
internal fun PersonalLibraryScreen(
    savedItems: List<LibrarySavedItem>,
    history: List<LibraryHistoryEntry>,
    onPlay: (LibrarySavedItem) -> Unit,
    onToggleWatchlist: (String, String) -> Unit,
    onToggleFavorite: (String, String) -> Unit,
    onOpenSeries: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var collections by remember { mutableStateOf(loadLibraryCollections(context)) }
    var selectedSection by remember { mutableStateOf("Continue") }
    var showCreateCollection by remember { mutableStateOf(false) }
    var newCollectionName by remember { mutableStateOf("") }
    var collectionMenuUri by remember { mutableStateOf<String?>(null) }
    val sections = listOf("Continue", "Watchlist", "Favorites", "History")
    val historyByUri = history.associateBy { it.uri }
    val savedByUri = savedItems.associateBy { it.uri }
    val visibleUris = when (selectedSection) {
        "Continue" -> history.filter { !it.completed && it.positionMs > 0L }.map { it.uri }
        "Watchlist" -> savedItems.filter { it.watchlist }.map { it.uri }
        "Favorites" -> savedItems.filter { it.favorite }.map { it.uri }
        "History" -> history.sortedByDescending { it.positionMs }.map { it.uri }
        else -> collections.firstOrNull { it.name == selectedSection }?.itemUris?.toList() ?: emptyList()
    }.distinct()

    Column(
        Modifier.fillMaxSize().background(LibraryBackground)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("MY LIBRARY", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                Text("Your saved videos and watch activity", color = LibraryMuted, fontSize = 11.sp)
            }
            TextButton(onClick = onOpenSeries) {
                Text("SERIES", color = LibraryBlue, fontSize = 10.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            sections.forEach { section ->
                FilterChip(
                    selected = selectedSection == section,
                    onClick = { selectedSection = section },
                    label = { Text(section, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF17345D),
                        selectedLabelColor = Color.White,
                        labelColor = LibraryMuted
                    )
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            collections.forEach { collection ->
                FilterChip(
                    selected = selectedSection == collection.name,
                    onClick = { selectedSection = collection.name },
                    label = { Text(collection.name, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF17345D),
                        selectedLabelColor = Color.White,
                        labelColor = LibraryMuted
                    )
                )
            }
            OutlinedButton(onClick = { newCollectionName = ""; showCreateCollection = true }) {
                Text("+ COLLECTION", fontSize = 10.sp, color = LibraryBlue)
            }
        }
        Text("${visibleUris.size} ITEMS", color = LibraryMuted, fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)

        if (visibleUris.isEmpty()) {
            Surface(color = LibraryPanel, shape = RoundedCornerShape(16.dp)) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        when (selectedSection) {
                            "Favorites" -> Icons.Default.Favorite
                            "Watchlist" -> Icons.Default.Bookmark
                            else -> Icons.Default.PlayArrow
                        },
                        contentDescription = null, tint = LibraryBlue,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        when (selectedSection) {
                            "Continue" -> "Nothing to continue yet"
                            "Watchlist" -> "Your watchlist is empty"
                            "Favorites" -> "No favorites saved yet"
                            "History" -> "Your watch history is empty"
                            else -> "This collection is empty"
                        },
                        color = Color.White, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (collections.any { it.name == selectedSection })
                            "Add videos to this collection using the ADD TO button."
                        else "Save videos from the player and your activity will appear here.",
                        color = LibraryMuted, fontSize = 11.sp
                    )
                }
            }
        } else {
            visibleUris.forEach { uri ->
                val saved = savedByUri[uri]
                val watched = historyByUri[uri]
                val title = watched?.title ?: saved?.title ?: "Untitled video"
                Surface(color = LibraryPanel, shape = RoundedCornerShape(14.dp)) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (saved?.thumbnailUrl != null) {
                            AsyncImage(
                                model = saved.thumbnailUrl,
                                contentDescription = "Artwork for $title",
                                modifier = Modifier.fillMaxWidth().height(150.dp)
                                    .background(Color(0xFF1B2638), RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp)
                        if (watched != null && watched.durationMs > 0L) {
                            val progress = (watched.positionMs.toFloat() /
                                watched.durationMs.toFloat()).coerceIn(0f, 1f)
                            Text(
                                if (watched.completed) "COMPLETED" else
                                    "${formatLibraryTime(watched.positionMs)} / ${formatLibraryTime(watched.durationMs)}",
                                color = LibraryMuted, fontSize = 10.sp
                            )
                            LinearProgressIndicator(
                                progress = if (watched.completed) 1f else progress,
                                modifier = Modifier.fillMaxWidth(),
                                color = LibraryBlue,
                                trackColor = Color(0xFF273449)
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onPlay(saved ?: LibrarySavedItem(uri = uri, title = title)) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = LibraryBlue)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("PLAY", fontSize = 10.sp)
                            }
                            TextButton(onClick = { onToggleWatchlist(uri, title) }) {
                                Icon(Icons.Default.Bookmark, contentDescription = null,
                                    tint = if (saved?.watchlist == true) LibraryBlue else LibraryMuted)
                            }
                            TextButton(onClick = { onToggleFavorite(uri, title) }) {
                                Icon(Icons.Default.Favorite, contentDescription = null,
                                    tint = if (saved?.favorite == true) Color(0xFFFF6B88) else LibraryMuted)
                            }
                            Box {
                                TextButton(onClick = { collectionMenuUri = uri }) {
                                    Text("ADD TO", color = LibraryBlue, fontSize = 9.sp)
                                }
                                DropdownMenu(expanded = collectionMenuUri == uri,
                                    onDismissRequest = { collectionMenuUri = null }) {
                                    if (collections.isEmpty()) {
                                        DropdownMenuItem(text = { Text("Create a collection first") },
                                            onClick = { collectionMenuUri = null; showCreateCollection = true })
                                    }
                                    collections.forEach { collection ->
                                        val contains = uri in collection.itemUris
                                        DropdownMenuItem(
                                            text = { Text((if (contains) "✓ " else "") + collection.name) },
                                            onClick = {
                                                collections = collections.map { item ->
                                                    if (item.name == collection.name) item.copy(
                                                        itemUris = if (contains) item.itemUris - uri else item.itemUris + uri
                                                    ) else item
                                                }
                                                saveLibraryCollections(context, collections)
                                                collectionMenuUri = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
    if (showCreateCollection) {
        AlertDialog(
            onDismissRequest = { showCreateCollection = false },
            containerColor = LibraryPanel,
            title = { Text("New collection", color = Color.White) },
            text = {
                OutlinedTextField(value = newCollectionName, onValueChange = { newCollectionName = it },
                    singleLine = true, label = { Text("Collection name") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = newCollectionName.trim()
                    if (name.isNotBlank() && collections.none { it.name.equals(name, true) }) {
                        collections = collections + LibraryCollection(name)
                        saveLibraryCollections(context, collections)
                        selectedSection = name
                    }
                    showCreateCollection = false
                }) { Text("CREATE", color = LibraryBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateCollection = false }) { Text("CANCEL", color = LibraryMuted) }
            }
        )
    }
}


private fun formatLibraryTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) String.format("%d:%02d:%02d", hours, minutes, seconds)
        else String.format("%d:%02d", minutes, seconds)
}
