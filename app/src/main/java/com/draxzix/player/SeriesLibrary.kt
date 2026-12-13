package com.draxzix.player

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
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

private data class SeriesEpisode(
    val uri: String,
    val title: String,
    val episodeNumber: Int
)

private data class SeriesSeason(
    val number: Int,
    val episodes: List<SeriesEpisode> = emptyList()
)

private data class SeriesEntry(
    val name: String,
    val seasons: List<SeriesSeason> = emptyList()
)

private val SeriesBackground = Color(0xFF080B14)
private val SeriesPanel = Color(0xFF111827)
private val SeriesBlue = Color(0xFF2583FF)
private val SeriesMuted = Color(0xFF9AA8BD)

private fun loadSeriesEntries(context: Context): List<SeriesEntry> {
    val raw = context.getSharedPreferences("draxzix_series_library", Context.MODE_PRIVATE)
        .getString("series", "[]") ?: "[]"
    return runCatching {
        val root = JSONArray(raw)
        (0 until root.length()).mapNotNull seriesLoop@ { index ->
            val series = root.optJSONObject(index) ?: return@seriesLoop null
            val name = series.optString("name").trim()
            if (name.isBlank()) return@mapNotNull null
            val seasonsJson = series.optJSONArray("seasons") ?: JSONArray()
            val seasons = (0 until seasonsJson.length()).mapNotNull seasonLoop@ { seasonIndex ->
                val season = seasonsJson.optJSONObject(seasonIndex) ?: return@seasonLoop null
                val number = season.optInt("number", -1)
                if (number < 1) return@mapNotNull null
                val episodesJson = season.optJSONArray("episodes") ?: JSONArray()
                val episodes = (0 until episodesJson.length()).mapNotNull episodeLoop@ { episodeIndex ->
                    val episode = episodesJson.optJSONObject(episodeIndex) ?: return@episodeLoop null
                    val uri = episode.optString("uri")
                    if (uri.isBlank()) null else SeriesEpisode(
                        uri, episode.optString("title", "Untitled episode"),
                        episode.optInt("number", 1).coerceAtLeast(1)
                    )
                }.sortedBy { it.episodeNumber }
                SeriesSeason(number, episodes)
            }.sortedBy { it.number }
            SeriesEntry(name, seasons)
        }
    }.getOrDefault(emptyList())
}

private fun saveSeriesEntries(context: Context, entries: List<SeriesEntry>) {
    val root = JSONArray()
    entries.forEach { series ->
        root.put(JSONObject().apply {
            put("name", series.name)
            put("seasons", JSONArray().apply {
                series.seasons.forEach { season ->
                    put(JSONObject().apply {
                        put("number", season.number)
                        put("episodes", JSONArray().apply {
                            season.episodes.forEach { episode ->
                                put(JSONObject().apply {
                                    put("uri", episode.uri)
                                    put("title", episode.title)
                                    put("number", episode.episodeNumber)
                                })
                            }
                        })
                    })
                }
            })
        })
    }
    context.getSharedPreferences("draxzix_series_library", Context.MODE_PRIVATE)
        .edit().putString("series", root.toString()).apply()
}

@Composable
internal fun SeriesLibraryScreen(
    savedItems: List<LibrarySavedItem>,
    onPlay: (LibrarySavedItem) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var seriesEntries by remember { mutableStateOf(loadSeriesEntries(context)) }
    var selectedSeriesName by remember { mutableStateOf<String?>(null) }
    var showCreateSeries by remember { mutableStateOf(false) }
    var showAddSeason by remember { mutableStateOf(false) }
    var showAddEpisode by remember { mutableStateOf(false) }
    var seriesNameInput by remember { mutableStateOf("") }
    var seasonNumberInput by remember { mutableStateOf("") }
    var episodeNumberInput by remember { mutableStateOf("") }
    var selectedSeasonNumber by remember { mutableIntStateOf(1) }
    var selectedEpisodeUri by remember { mutableStateOf("") }
    var mediaMenuExpanded by remember { mutableStateOf(false) }

    val selectedSeries = seriesEntries.firstOrNull { it.name == selectedSeriesName }
    val savedByUri = savedItems.associateBy { it.uri }

    fun persist(updated: List<SeriesEntry>) {
        seriesEntries = updated
        saveSeriesEntries(context, updated)
    }

    Column(
        Modifier.fillMaxSize().background(SeriesBackground)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text("SERIES LIBRARY", color = Color.White, fontSize = 22.sp,
                    fontWeight = FontWeight.Black)
                Text("Organize shows into seasons and episodes", color = SeriesMuted, fontSize = 11.sp)
            }
            if (selectedSeries != null) {
                TextButton(onClick = { selectedSeriesName = null }) {
                    Text("ALL SERIES", color = SeriesBlue, fontSize = 10.sp)
                }
            }
        }

        if (selectedSeries == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("YOUR SERIES", color = SeriesMuted, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp,
                    modifier = Modifier.weight(1f))
                Button(onClick = { seriesNameInput = ""; showCreateSeries = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SeriesBlue)) {
                    Text("+ NEW SERIES", color = Color.White, fontSize = 10.sp)
                }
            }
            if (seriesEntries.isEmpty()) {
                Surface(color = SeriesPanel, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("NO SERIES YET", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Create a series, add seasons, then add episodes from your saved library.",
                            color = SeriesMuted, fontSize = 12.sp)
                    }
                }
            }
            seriesEntries.forEach { series ->
                Surface(onClick = { selectedSeriesName = series.name },
                    color = SeriesPanel, shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(series.name, color = Color.White, fontWeight = FontWeight.Bold,
                            fontSize = 16.sp)
                        Text("${series.seasons.size} seasons • ${series.seasons.sumOf { it.episodes.size }} episodes",
                            color = SeriesMuted, fontSize = 11.sp)
                    }
                }
            }
        } else {
            Text(selectedSeries.name, color = Color.White, fontSize = 20.sp,
                fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showAddSeason = true }) {
                    Text("+ SEASON", color = SeriesBlue, fontSize = 10.sp)
                }
                Button(onClick = {
                    selectedSeasonNumber = selectedSeries.seasons.firstOrNull()?.number ?: 1
                    selectedEpisodeUri = savedItems.firstOrNull()?.uri.orEmpty()
                    episodeNumberInput = ""
                    showAddEpisode = true
                }, enabled = selectedSeries.seasons.isNotEmpty() && savedItems.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = SeriesBlue)) {
                    Text("+ EPISODE", color = Color.White, fontSize = 10.sp)
                }
            }
            if (selectedSeries.seasons.isEmpty()) {
                Text("Add your first season to get started.", color = SeriesMuted, fontSize = 12.sp)
            }
            if (savedItems.isEmpty()) {
                Text("Save videos to your Watchlist or Favorites first; they will appear here as episode choices.",
                    color = SeriesMuted, fontSize = 11.sp)
            }
            selectedSeries.seasons.forEach { season ->
                Surface(color = SeriesPanel, shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("SEASON ${season.number}", color = SeriesBlue,
                            fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        if (season.episodes.isEmpty()) {
                            Text("No episodes added yet.", color = SeriesMuted, fontSize = 11.sp)
                        }
                        season.episodes.forEach { episode ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("EP ${episode.episodeNumber}  •  ${episode.title}",
                                        color = Color.White, fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold)
                                }
                                IconButton(onClick = {
                                    val saved = savedByUri[episode.uri]
                                        ?: LibrarySavedItem(episode.uri, episode.title)
                                    onPlay(saved)
                                }) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play episode",
                                        tint = SeriesBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSeries) {
        AlertDialog(
            onDismissRequest = { showCreateSeries = false },
            containerColor = SeriesPanel,
            title = { Text("Create series", color = Color.White) },
            text = {
                OutlinedTextField(value = seriesNameInput, onValueChange = { seriesNameInput = it },
                    singleLine = true, label = { Text("Series name") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = seriesNameInput.trim()
                    if (name.isNotBlank() && seriesEntries.none { it.name.equals(name, true) }) {
                        persist(seriesEntries + SeriesEntry(name))
                        selectedSeriesName = name
                    }
                    showCreateSeries = false
                }) { Text("CREATE", color = SeriesBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSeries = false }) {
                    Text("CANCEL", color = SeriesMuted)
                }
            }
        )
    }

    if (showAddSeason && selectedSeries != null) {
        AlertDialog(
            onDismissRequest = { showAddSeason = false },
            containerColor = SeriesPanel,
            title = { Text("Add season", color = Color.White) },
            text = {
                OutlinedTextField(value = seasonNumberInput,
                    onValueChange = { seasonNumberInput = it.filter(Char::isDigit).take(3) },
                    singleLine = true, label = { Text("Season number") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val number = seasonNumberInput.toIntOrNull()
                    if (number != null && number > 0 &&
                        selectedSeries.seasons.none { it.number == number }) {
                        persist(seriesEntries.map { series ->
                            if (series.name == selectedSeries.name)
                                series.copy(seasons = (series.seasons + SeriesSeason(number)).sortedBy { it.number })
                            else series
                        })
                    }
                    seasonNumberInput = ""
                    showAddSeason = false
                }) { Text("ADD", color = SeriesBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showAddSeason = false }) {
                    Text("CANCEL", color = SeriesMuted)
                }
            }
        )
    }

    if (showAddEpisode && selectedSeries != null) {
        AlertDialog(
            onDismissRequest = { showAddEpisode = false },
            containerColor = SeriesPanel,
            title = { Text("Add episode", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SEASON", color = SeriesMuted, fontSize = 10.sp)
                    var seasonMenuExpanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { seasonMenuExpanded = true }) {
                            Text("Season $selectedSeasonNumber", color = Color.White)
                        }
                        DropdownMenu(expanded = seasonMenuExpanded,
                            onDismissRequest = { seasonMenuExpanded = false }) {
                            selectedSeries.seasons.forEach { season ->
                                DropdownMenuItem(text = { Text("Season ${season.number}") },
                                    onClick = {
                                        selectedSeasonNumber = season.number
                                        seasonMenuExpanded = false
                                    })
                            }
                        }
                    }
                    Text("VIDEO FROM YOUR LIBRARY", color = SeriesMuted, fontSize = 10.sp)
                    Box {
                        OutlinedButton(onClick = { mediaMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth()) {
                            Text(savedByUri[selectedEpisodeUri]?.title ?: "Choose saved video",
                                color = Color.White, maxLines = 1)
                        }
                        DropdownMenu(expanded = mediaMenuExpanded,
                            onDismissRequest = { mediaMenuExpanded = false }) {
                            savedItems.forEach { item ->
                                DropdownMenuItem(text = { Text(item.title, maxLines = 1) },
                                    onClick = {
                                        selectedEpisodeUri = item.uri
                                        mediaMenuExpanded = false
                                    })
                            }
                        }
                    }
                    OutlinedTextField(value = episodeNumberInput,
                        onValueChange = { episodeNumberInput = it.filter(Char::isDigit).take(3) },
                        singleLine = true, label = { Text("Episode number") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val number = episodeNumberInput.toIntOrNull()
                    val item = savedByUri[selectedEpisodeUri]
                    if (number != null && number > 0 && item != null) {
                        persist(seriesEntries.map { series ->
                            if (series.name == selectedSeries.name) series.copy(
                                seasons = series.seasons.map { season ->
                                    if (season.number == selectedSeasonNumber) season.copy(
                                        episodes = (season.episodes.filterNot { it.uri == item.uri } +
                                            SeriesEpisode(item.uri, item.title, number)).sortedBy { it.episodeNumber }
                                    ) else season
                                }
                            ) else series
                        })
                    }
                    showAddEpisode = false
                }) { Text("ADD EPISODE", color = SeriesBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showAddEpisode = false }) {
                    Text("CANCEL", color = SeriesMuted)
                }
            }
        )
    }
}
