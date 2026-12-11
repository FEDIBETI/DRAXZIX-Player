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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    val playbackUri: String? = null
)

data class DiscoverProvider(
    val id: String,
    val name: String,
    val description: String
)

private val discoverProviders = listOf(
    DiscoverProvider("youtube", "YouTube", "Videos and creator content"),
    DiscoverProvider("archive", "Internet Archive", "Publicly accessible archive media"),
    DiscoverProvider("vimeo", "Vimeo", "Creative videos and films"),
    DiscoverProvider("dailymotion", "Dailymotion", "News, entertainment and videos"),
    DiscoverProvider("peertube", "PeerTube", "Federated video platforms"),
    DiscoverProvider("plex", "Plex", "Your personal media library"),
    DiscoverProvider("jellyfin", "Jellyfin", "Your self-hosted media library"),
    DiscoverProvider("drive", "Google Drive", "Your permitted Drive media")
)

@Composable
fun DiscoverCatalogScreen(
    onBack: () -> Unit,
    onOpenPluginBrowser: () -> Unit,
    installedProviderIds: Set<String> = emptySet(),
    items: List<DiscoverItem> = emptyList()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("For you") }
    var selectedProvider by remember { mutableStateOf("all") }
    val categories = listOf("For you", "Movies", "Shows", "Documentaries", "Animation", "Recently added")
    val filteredItems = remember(items, searchQuery, selectedCategory, selectedProvider) {
        items.filter { item ->
            (searchQuery.isBlank() || item.title.contains(searchQuery, true) ||
                item.description.contains(searchQuery, true)) &&
                (selectedProvider == "all" || item.providerId == selectedProvider) &&
                (selectedCategory == "For you" || selectedCategory == "Recently added" ||
                    item.contentType.equals(selectedCategory.removeSuffix("s"), true) ||
                    item.contentType.equals(selectedCategory, true))
        }
    }
    val connectedProviders = discoverProviders.filter { it.id in installedProviderIds }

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
            if (filteredItems.isEmpty()) {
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
                                "When provider plugins are connected, their available media will appear in this catalogue."
                            else "Try another title or change your source and category filters.",
                            color = DiscoverMuted, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                }
            } else {
                filteredItems.forEach { item ->
                    Surface(color = DiscoverPanel, shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                            if (item.description.isNotBlank()) {
                                Text(item.description, color = DiscoverMuted, fontSize = 12.sp)
                            }
                            Text(
                                "${discoverProviders.firstOrNull { it.id == item.providerId }?.name ?: item.providerId}  •  ${item.contentType}",
                                color = DiscoverBlue, fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}
