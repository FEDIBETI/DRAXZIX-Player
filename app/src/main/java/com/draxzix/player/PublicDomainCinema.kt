package com.draxzix.player

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Movie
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
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val PdcBackground = Color(0xFF080B14)
private val PdcPanel = Color(0xFF111827)
private val PdcBlue = Color(0xFF2583FF)
private val PdcMuted = Color(0xFF9AA8BD)

private data class PublicDomainTitle(
    val identifier: String,
    val title: String,
    val description: String,
    val licenseUrl: String,
    val rightsNote: String,
    val year: String
)

private val pdcLicenses = listOf(
    "http://creativecommons.org/publicdomain/mark/1.0/",
    "https://creativecommons.org/publicdomain/mark/1.0/",
    "http://creativecommons.org/publicdomain/zero/1.0/",
    "https://creativecommons.org/publicdomain/zero/1.0/"
)

@Composable
fun PublicDomainCinemaScreen(
    onBack: () -> Unit,
    onPlayArchive: (String, String) -> Unit
) {
    val context = LocalContext.current
    val genres = listOf("All films", "Drama", "Comedy", "Horror", "Sci-Fi", "Animation", "Documentary", "Silent films")
    var selectedGenre by remember { mutableStateOf("All films") }
    var titles by remember { mutableStateOf<List<PublicDomainTitle>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedGenre, refreshKey) {
        loading = true
        error = null
        try {
            titles = fetchPublicDomainTitles(selectedGenre)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (currentCoroutineContext().isActive) {
                error = failure.message ?: "The Internet Archive catalogue could not be loaded."
            }
        } finally {
            if (currentCoroutineContext().isActive) loading = false
        }
    }

    Column(
        Modifier.fillMaxSize().background(PdcBackground).padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text("PUBLIC DOMAIN CINEMA", color = Color.White, fontSize = 19.sp,
                    fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("CLASSIC FILMS • RIGHTS-LABELLED SOURCES", color = PdcBlue,
                    fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.Movie, contentDescription = null, tint = PdcBlue)
        }
        Text(
            "Films are included only when Internet Archive metadata declares Public Domain Mark 1.0 or CC0. These uploader-supplied labels are not independent legal verification; copyright rules vary by country.",
            color = PdcMuted, fontSize = 11.sp, lineHeight = 16.sp,
            modifier = Modifier.padding(vertical = 10.dp)
        )
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            items(genres) { genre ->
                FilterChip(
                    selected = selectedGenre == genre,
                    onClick = { selectedGenre = genre },
                    label = { Text(genre, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF17345D),
                        selectedLabelColor = Color.White,
                        labelColor = PdcMuted
                    )
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        when {
            loading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PdcBlue)
            }
            error != null -> Column(
                Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(error ?: "Unable to load films.", color = PdcMuted, fontSize = 12.sp)
                TextButton(onClick = { refreshKey++ }) { Text("TRY AGAIN", color = PdcBlue) }
            }
            titles.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No rights-labelled films found in this category.", color = PdcMuted, fontSize = 12.sp)
            }
            else -> LazyColumn(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    Text("${titles.size} FILMS FOUND", color = PdcMuted, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                items(titles, key = { it.identifier }) { film ->
                    Surface(color = PdcPanel, shape = RoundedCornerShape(14.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(11.dp),
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            AsyncImage(
                                model = "https://archive.org/services/img/${Uri.encode(film.identifier)}",
                                contentDescription = "Artwork for ${film.title}",
                                modifier = Modifier.size(86.dp, 126.dp)
                                    .background(Color(0xFF1B2638), RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(film.title, color = Color.White, fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp, maxLines = 2)
                                Text(
                                    "${film.year.ifBlank { "YEAR UNKNOWN" }} • " +
                                        if (film.licenseUrl.contains("/zero/1.0")) "CC0" else "PUBLIC DOMAIN MARK 1.0",
                                    color = PdcBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold
                                )
                                if (film.description.isNotBlank()) {
                                    Text(film.description, color = PdcMuted, fontSize = 10.sp,
                                        maxLines = 3, lineHeight = 14.sp)
                                }
                                if (film.rightsNote.isNotBlank()) {
                                    Text("UPLOADER NOTE: ${film.rightsNote}", color = PdcMuted,
                                        fontSize = 9.sp, maxLines = 2)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { onPlayArchive(film.identifier, film.title) }) {
                                        Text("PLAY", color = PdcBlue, fontSize = 10.sp)
                                    }
                                    TextButton(onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW,
                                                Uri.parse("https://archive.org/details/${Uri.encode(film.identifier)}")))
                                        }
                                    }) { Text("SOURCE", color = PdcMuted, fontSize = 10.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private suspend fun fetchPublicDomainTitles(genre: String): List<PublicDomainTitle> =
    withContext(Dispatchers.IO) {
        val genreFilter = when (genre) {
            "Drama" -> " AND (subject:drama OR title:drama)"
            "Comedy" -> " AND (subject:comedy OR title:comedy)"
            "Horror" -> " AND (subject:horror OR title:horror)"
            "Sci-Fi" -> " AND (subject:science_fiction OR subject:sci-fi OR title:sci-fi)"
            "Animation" -> " AND (subject:animation OR title:animation)"
            "Documentary" -> " AND (subject:documentary OR title:documentary)"
            "Silent films" -> " AND (subject:silent_film OR subject:silent OR title:silent)"
            else -> ""
        }
        val licenseFilter = pdcLicenses.joinToString(" OR ") { "licenseurl:\"$it\"" }
        val expression = "mediatype:movies AND ($licenseFilter)$genreFilter"
        val fields = listOf("identifier", "title", "description", "licenseurl", "rights", "year")
            .joinToString("") { "&fl%5B%5D=${URLEncoder.encode(it, "UTF-8")}" }
        val endpoint = "https://archive.org/advancedsearch.php?q=${URLEncoder.encode(expression, "UTF-8")}$fields&rows=60&page=1&output=json"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 18000
            instanceFollowRedirects = false
            setRequestProperty("User-Agent", "DRAXZIX-Player/1.2.0")
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Internet Archive returned HTTP ${connection.responseCode}.")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText().take(2_000_000) }
            val docs = JSONObject(body).optJSONObject("response")?.optJSONArray("docs") ?: JSONArray()
            (0 until docs.length()).mapNotNull { index ->
                val doc = docs.optJSONObject(index) ?: return@mapNotNull null
                val identifier = doc.optString("identifier")
                    .takeIf { it.matches(Regex("[A-Za-z0-9._-]{1,200}")) } ?: return@mapNotNull null
                val licenseRaw = doc.opt("licenseurl")
                val licenseText = when (licenseRaw) {
                    is JSONArray -> (0 until licenseRaw.length()).joinToString(" ") { licenseRaw.optString(it) }
                    null, JSONObject.NULL -> ""
                    else -> licenseRaw.toString()
                }
                val accepted = pdcLicenses.firstOrNull { licenseText.contains(it, ignoreCase = true) }
                    ?: return@mapNotNull null
                fun textField(name: String): String {
                    val value = doc.opt(name)
                    return when (value) {
                        is JSONArray -> (0 until value.length()).joinToString(" ") { value.optString(it) }
                        null, JSONObject.NULL -> ""
                        else -> value.toString()
                    }
                }
                val title = textField("title").ifBlank { identifier }.take(180)
                PublicDomainTitle(
                    identifier = identifier,
                    title = title,
                    description = textField("description").take(260),
                    licenseUrl = accepted,
                    rightsNote = textField("rights").take(180),
                    year = textField("year").take(4)
                )
            }.distinctBy { it.identifier }
        } finally {
            connection.disconnect()
        }
    }
