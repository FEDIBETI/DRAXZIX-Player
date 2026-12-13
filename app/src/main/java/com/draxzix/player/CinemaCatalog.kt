package com.draxzix.player

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val CinemaBackground = Color(0xFF080B14)
private val CinemaPanel = Color(0xFF111827)
private val CinemaBlue = Color(0xFF2583FF)
private val CinemaMuted = Color(0xFF9AA8BD)

private data class MetadataTitle(
    val id: Int,
    val name: String,
    val overview: String,
    val posterUrl: String?,
    val mediaType: String,
    val releaseDate: String
)

private data class RightsTitle(
    val identifier: String,
    val name: String,
    val description: String,
    val licenseUrl: String,
    val rights: String
)

@Composable
fun CinemaCatalogScreen(
    tmdbAccessToken: String,
    onBack: () -> Unit,
    onPlayArchive: (String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("TRENDING") }
    var query by remember { mutableStateOf("") }
    var metadataItems by remember { mutableStateOf<List<MetadataTitle>>(emptyList()) }
    var rightsItems by remember { mutableStateOf<List<RightsTitle>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var rightsLoading by remember { mutableStateOf(false) }
    var rightsError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedTab, query, tmdbAccessToken) {
        if (selectedTab == "PUBLIC DOMAIN") return@LaunchedEffect
        if (tmdbAccessToken.isBlank()) {
            metadataItems = emptyList()
            error = "Add your TMDB API Read Access Token in Settings to enable metadata."
            loading = false
            return@LaunchedEffect
        }
        try {
            delay(if (query.isBlank()) 0 else 350)
            loading = true
            error = null
            metadataItems = fetchTmdbTitles(tmdbAccessToken, selectedTab, query)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (currentCoroutineContext().isActive) {
                metadataItems = emptyList()
                error = failure.message ?: "TMDB metadata could not be loaded."
            }
        } finally {
            if (currentCoroutineContext().isActive) loading = false
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab != "PUBLIC DOMAIN" || rightsItems.isNotEmpty()) return@LaunchedEffect
        try {
            rightsLoading = true
            rightsError = null
            rightsItems = fetchRightsLabelledCinema()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (currentCoroutineContext().isActive) {
                rightsError = failure.message ?: "Internet Archive catalogue could not be loaded."
            }
        } finally {
            if (currentCoroutineContext().isActive) rightsLoading = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(CinemaBackground)
            .verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text("CINEMA & METADATA", color = Color.White, fontSize = 20.sp,
                    fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("DISCOVER TITLES. CHECK THEIR SOURCES.", color = CinemaBlue,
                    fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("TRENDING", "MOVIES", "TV", "PUBLIC DOMAIN").forEach { tab ->
                FilterChip(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    label = { Text(tab, fontSize = 9.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF17345D),
                        selectedLabelColor = Color.White,
                        labelColor = CinemaMuted
                    )
                )
            }
        }

        if (selectedTab != "PUBLIC DOMAIN") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Search movies and series", color = CinemaMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CinemaBlue) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = CinemaBlue,
                    unfocusedBorderColor = Color(0xFF273449),
                    cursorColor = CinemaBlue
                )
            )
            Surface(color = CinemaPanel, shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("METADATA ONLY", color = CinemaBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("TMDB provides title information and artwork here. It does not provide video streams or playback rights.",
                        color = CinemaMuted, fontSize = 11.sp, lineHeight = 16.sp)
                    Text("This product uses the TMDB API but is not endorsed or certified by TMDB.",
                        color = CinemaMuted, fontSize = 10.sp)
                }
            }
            when {
                loading -> {
                    Row(Modifier.fillMaxWidth().padding(24.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = CinemaBlue, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Loading catalogue…", color = CinemaMuted, fontSize = 12.sp)
                    }
                }
                error != null -> {
                    Surface(color = CinemaPanel, shape = RoundedCornerShape(12.dp)) {
                        Text(error ?: "Unable to load metadata.", color = CinemaMuted,
                            modifier = Modifier.padding(14.dp), fontSize = 12.sp)
                    }
                }
                metadataItems.isEmpty() -> {
                    Text("No matching titles were found.", color = CinemaMuted, fontSize = 12.sp)
                }
                else -> metadataItems.forEach { item ->
                    Surface(color = CinemaPanel, shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top) {
                            if (item.posterUrl != null) {
                                AsyncImage(
                                    model = item.posterUrl,
                                    contentDescription = "Poster for ${item.name}",
                                    modifier = Modifier.size(width = 92.dp, height = 138.dp)
                                        .background(Color(0xFF1B2638), RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("${item.mediaType.uppercase()}  •  ${item.releaseDate.take(4).ifBlank { "DATE UNKNOWN" }}",
                                    color = CinemaBlue, fontSize = 9.sp)
                                Text(item.overview.ifBlank { "No overview supplied." },
                                    color = CinemaMuted, fontSize = 11.sp, maxLines = 5, lineHeight = 15.sp)
                                TextButton(onClick = {
                                    val type = if (item.mediaType == "tv") "tv" else "movie"
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW,
                                            Uri.parse("https://www.themoviedb.org/$type/${item.id}")))
                                    }
                                }) { Text("VIEW TMDB DETAILS", color = CinemaBlue, fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        } else {
            Surface(color = CinemaPanel, shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("RIGHTS-LABELLED ARCHIVE TITLES", color = CinemaBlue,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Only items whose Internet Archive metadata names Creative Commons Public Domain Mark 1.0 or CC0 are listed. These labels are supplied by uploaders; Internet Archive does not guarantee copyright status. Laws differ by country, so this is a rights-information filter, not a legal certification.",
                        color = CinemaMuted, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
            when {
                rightsLoading -> {
                    Row(Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(color = CinemaBlue, modifier = Modifier.size(22.dp))
                    }
                }
                rightsError != null -> Text(rightsError ?: "Could not load rights-labelled titles.",
                    color = Color(0xFFFF9A9A), fontSize = 12.sp)
                rightsItems.isEmpty() -> Text("No matching rights-labelled films were returned.",
                    color = CinemaMuted, fontSize = 12.sp)
                else -> rightsItems.forEach { item ->
                    Surface(color = CinemaPanel, shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(if (item.licenseUrl.contains("/zero/1.0")) "CC0 PUBLIC DOMAIN DEDICATION"
                                else "CREATIVE COMMONS PUBLIC DOMAIN MARK 1.0",
                                color = CinemaBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            if (item.description.isNotBlank()) {
                                Text(item.description, color = CinemaMuted, fontSize = 11.sp, maxLines = 3)
                            }
                            if (item.rights.isNotBlank()) {
                                Text("UPLOADER RIGHTS NOTE: ${item.rights.take(220)}",
                                    color = CinemaMuted, fontSize = 10.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = { onPlayArchive(item.identifier, item.name) }) {
                                    Text("PLAY IN DRAXZIX", color = CinemaBlue, fontSize = 10.sp)
                                }
                                TextButton(onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW,
                                            Uri.parse("https://archive.org/details/${Uri.encode(item.identifier)}")))
                                    }
                                }) { Text("VIEW SOURCE", color = CinemaMuted, fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

private suspend fun fetchTmdbTitles(
    token: String,
    tab: String,
    query: String
): List<MetadataTitle> = withContext(Dispatchers.IO) {
    val path = when {
        query.isNotBlank() -> "/search/multi?query=${URLEncoder.encode(query.trim().take(100), "UTF-8")}&include_adult=false&language=en-US"
        tab == "MOVIES" -> "/movie/popular?language=en-US"
        tab == "TV" -> "/tv/popular?language=en-US"
        else -> "/trending/all/week?language=en-US"
    }
    val connection = (URL("https://api.themoviedb.org/3$path").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 12000
        readTimeout = 15000
        instanceFollowRedirects = false
        setRequestProperty("Authorization", "Bearer ${token.trim()}")
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "DRAXZIX-Player")
    }
    try {
        if (connection.responseCode !in 200..299) {
            throw IllegalStateException(when (connection.responseCode) {
                401 -> "TMDB rejected the token. Check the API Read Access Token in Settings."
                429 -> "TMDB rate limit reached. Please wait and try again."
                else -> "TMDB returned HTTP ${connection.responseCode}."
            })
        }
        val body = readBoundedResponse(connection, 2_000_000)
        val results = JSONObject(body).optJSONArray("results") ?: JSONArray()
        (0 until results.length()).mapNotNull { index ->
            val item = results.optJSONObject(index) ?: return@mapNotNull null
            val id = item.optInt("id", -1)
            if (id <= 0) return@mapNotNull null
            val mediaType = item.optString("media_type").takeIf { it == "tv" || it == "movie" }
                ?: if (tab == "TV") "tv" else "movie"
            val name = (if (mediaType == "tv") item.optString("name") else item.optString("title"))
                .ifBlank { item.optString("original_name").ifBlank { item.optString("original_title") } }
            if (name.isBlank()) return@mapNotNull null
            val poster = item.optString("poster_path").takeIf { it.startsWith("/") }
                ?.let { "https://image.tmdb.org/t/p/w342$it" }
            MetadataTitle(
                id = id,
                name = name,
                overview = item.optString("overview"),
                posterUrl = poster,
                mediaType = mediaType,
                releaseDate = item.optString("release_date").ifBlank { item.optString("first_air_date") }
            )
        }.distinctBy { "${it.mediaType}:${it.id}" }
    } finally {
        connection.disconnect()
    }
}

private suspend fun fetchRightsLabelledCinema(): List<RightsTitle> = withContext(Dispatchers.IO) {
    val licenses = listOf(
        "http://creativecommons.org/publicdomain/mark/1.0/",
        "https://creativecommons.org/publicdomain/mark/1.0/",
        "http://creativecommons.org/publicdomain/zero/1.0/",
        "https://creativecommons.org/publicdomain/zero/1.0/"
    )
    val licenseQuery = licenses.joinToString(" OR ") { "licenseurl:\"$it\"" }
    val expression = "mediatype:movies AND ($licenseQuery)"
    val fields = listOf("identifier", "title", "description", "licenseurl", "rights")
        .joinToString("") { "&fl%5B%5D=${URLEncoder.encode(it, "UTF-8")}" }
    val endpoint = "https://archive.org/advancedsearch.php?q=${URLEncoder.encode(expression, "UTF-8")}$fields&rows=40&page=1&output=json"
    val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 12000
        readTimeout = 15000
        instanceFollowRedirects = false
        setRequestProperty("User-Agent", "DRAXZIX-Player")
    }
    try {
        if (connection.responseCode !in 200..299) {
            throw IllegalStateException("Internet Archive returned HTTP ${connection.responseCode}.")
        }
        val response = JSONObject(readBoundedResponse(connection, 2_000_000))
        val docs = response.optJSONObject("response")?.optJSONArray("docs") ?: JSONArray()
        (0 until docs.length()).mapNotNull { index ->
            val doc = docs.optJSONObject(index) ?: return@mapNotNull null
            val identifier = doc.optString("identifier").takeIf { it.matches(Regex("[A-Za-z0-9._-]{1,200}")) }
                ?: return@mapNotNull null
            val licenseValue = doc.opt("licenseurl")
            val licenseUrl = when (licenseValue) {
                is JSONArray -> (0 until licenseValue.length()).joinToString(" ") { licenseValue.optString(it) }
                null, JSONObject.NULL -> ""
                else -> licenseValue.toString()
            }
            val accepted = licenses.firstOrNull { licenseUrl.contains(it, ignoreCase = true) }
                ?: return@mapNotNull null
            val descriptionValue = doc.opt("description")
            val description = when (descriptionValue) {
                is JSONArray -> (0 until descriptionValue.length()).joinToString(" ") { descriptionValue.optString(it) }
                null, JSONObject.NULL -> ""
                else -> descriptionValue.toString()
            }.take(300)
            val rightsValue = doc.opt("rights")
            val rights = when (rightsValue) {
                is JSONArray -> (0 until rightsValue.length()).joinToString(" ") { rightsValue.optString(it) }
                null, JSONObject.NULL -> ""
                else -> rightsValue.toString()
            }
            RightsTitle(
                identifier = identifier,
                name = doc.optString("title").ifBlank { identifier },
                description = description,
                licenseUrl = accepted,
                rights = rights
            )
        }.distinctBy { it.identifier }
    } finally {
        connection.disconnect()
    }
}

private fun readBoundedResponse(connection: HttpURLConnection, maxBytes: Int): String {
    val declaredLength = connection.contentLengthLong
    require(declaredLength <= maxBytes.toLong() || declaredLength < 0) {
        "The server response is larger than the allowed limit."
    }
    connection.inputStream.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= maxBytes) { "The server response is larger than the allowed limit." }
            output.write(buffer, 0, count)
        }
        return output.toString(Charsets.UTF_8.name())
    }
}
