package com.draxzix.player

import android.app.Activity
import android.app.PictureInPictureParams
import android.media.AudioManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.provider.OpenableColumns
import android.os.Bundle
import android.os.Build
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import androidx.media3.ui.TrackSelectionDialogBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min

private val Background = Color(0xFF080B14)
private val Panel = Color(0xFF111827)
private val Blue = Color(0xFF2583FF)
private val Muted = Color(0xFF9AA8BD)


private data class SubtitlePreferences(
    val fontScale: Float = 0.0533f,
    val textColor: Int = android.graphics.Color.WHITE,
    val backgroundColor: Int = android.graphics.Color.BLACK,
    val backgroundOpacity: Float = 0.65f,
    val edgeType: Int = CaptionStyleCompat.EDGE_TYPE_OUTLINE,
    val edgeColor: Int = android.graphics.Color.BLACK,
    val bottomPadding: Float = 0.08f
)

private fun loadSubtitlePreferences(context: Context): SubtitlePreferences {
    val prefs = context.getSharedPreferences("draxzix_subtitle_style", Context.MODE_PRIVATE)
    return SubtitlePreferences(
        fontScale = prefs.getFloat("fontScale", 0.0533f).coerceIn(0.035f, 0.09f),
        textColor = prefs.getInt("textColor", android.graphics.Color.WHITE),
        backgroundColor = prefs.getInt("backgroundColor", android.graphics.Color.BLACK),
        backgroundOpacity = prefs.getFloat("backgroundOpacity", 0.65f).coerceIn(0f, 1f),
        edgeType = prefs.getInt("edgeType", CaptionStyleCompat.EDGE_TYPE_OUTLINE)
            .coerceIn(CaptionStyleCompat.EDGE_TYPE_NONE, CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW),
        edgeColor = prefs.getInt("edgeColor", android.graphics.Color.BLACK),
        bottomPadding = prefs.getFloat("bottomPadding", 0.08f).coerceIn(0.02f, 0.30f)
    )
}

private fun saveSubtitlePreferences(context: Context, value: SubtitlePreferences) {
    context.getSharedPreferences("draxzix_subtitle_style", Context.MODE_PRIVATE).edit()
        .putFloat("fontScale", value.fontScale)
        .putInt("textColor", value.textColor)
        .putInt("backgroundColor", value.backgroundColor)
        .putFloat("backgroundOpacity", value.backgroundOpacity)
        .putInt("edgeType", value.edgeType)
        .putInt("edgeColor", value.edgeColor)
        .putFloat("bottomPadding", value.bottomPadding)
        .apply()
}

@Composable
private fun SubtitleSettingsDialog(
    preferences: SubtitlePreferences,
    onPreferencesChange: (SubtitlePreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val textColors = listOf(
        "White" to android.graphics.Color.WHITE,
        "Yellow" to android.graphics.Color.YELLOW,
        "Cyan" to android.graphics.Color.CYAN,
        "Green" to android.graphics.Color.GREEN
    )
    val backgroundColors = listOf(
        "Black" to android.graphics.Color.BLACK,
        "Navy" to android.graphics.Color.rgb(8, 18, 40),
        "Purple" to android.graphics.Color.rgb(55, 25, 75),
        "Transparent" to android.graphics.Color.TRANSPARENT
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Subtitle appearance", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("FONT SIZE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Slider(value = preferences.fontScale,
                    onValueChange = { onPreferencesChange(preferences.copy(fontScale = it)) },
                    valueRange = 0.035f..0.09f)
                Text("TEXT COLOR", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    textColors.forEach { (label, color) ->
                        FilterChip(selected = preferences.textColor == color,
                            onClick = { onPreferencesChange(preferences.copy(textColor = color)) },
                            label = { Text(label, fontSize = 10.sp) })
                    }
                }
                Text("BACKGROUND COLOR", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    backgroundColors.forEach { (label, color) ->
                        FilterChip(selected = preferences.backgroundColor == color,
                            onClick = { onPreferencesChange(preferences.copy(backgroundColor = color)) },
                            label = { Text(label, fontSize = 10.sp) })
                    }
                }
                Text("BACKGROUND OPACITY  ${(preferences.backgroundOpacity * 100).toInt()}%",
                    color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Slider(value = preferences.backgroundOpacity,
                    onValueChange = { onPreferencesChange(preferences.copy(backgroundOpacity = it)) },
                    valueRange = 0f..1f)
                Text("TEXT OUTLINE / SHADOW", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("None" to CaptionStyleCompat.EDGE_TYPE_NONE,
                        "Outline" to CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                        "Shadow" to CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW).forEach { (label, edge) ->
                        FilterChip(selected = preferences.edgeType == edge,
                            onClick = { onPreferencesChange(preferences.copy(edgeType = edge)) },
                            label = { Text(label, fontSize = 10.sp) })
                    }
                }
                Text("VERTICAL POSITION", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Slider(value = preferences.bottomPadding,
                    onValueChange = { onPreferencesChange(preferences.copy(bottomPadding = it)) },
                    valueRange = 0.02f..0.30f)
                Text("Move the slider to raise or lower subtitles.", color = Muted, fontSize = 10.sp)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("DONE", color = Blue) } },
        dismissButton = { TextButton(onClick = { onPreferencesChange(SubtitlePreferences()) }) { Text("RESET", color = Muted) } }
    )
}


@Composable
private fun SettingsScreen(
    updateStatus: String,
    isCheckingUpdates: Boolean,
    autoUpdateChecks: Boolean,
    onAutoUpdateChecksChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenPlugins: () -> Unit,
    onOpenCommunityPolicy: () -> Unit,
    onOpenSubtitles: () -> Unit,
    preferredAudioLanguage: String,
    onPreferredAudioLanguageChange: (String) -> Unit,
    preferredSubtitleLanguage: String,
    onPreferredSubtitleLanguageChange: (String) -> Unit,
    tmdbAccessToken: String,
    onTmdbAccessTokenChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val versionName = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "Unknown"
    }.getOrDefault("Unknown")
    Column(
        modifier = Modifier.fillMaxSize().background(Background)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("SETTINGS", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("Configure your DRAXZIX experience", color = Muted, fontSize = 11.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("GENERAL", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Eclipse Edition", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("DRAXZIX keeps its signature dark interface with electric-blue accents.", color = Muted, fontSize = 12.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PLAYER", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Playback gestures, speed controls, screen fit, audio tracks and watch progress are available from the player.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = preferredAudioLanguage,
                    onValueChange = onPreferredAudioLanguageChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Preferred audio language") },
                    placeholder = { Text("en, hi, fr…") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = preferredSubtitleLanguage,
                    onValueChange = onPreferredSubtitleLanguageChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Preferred subtitle language") },
                    placeholder = { Text("en, hi, fr…") },
                    singleLine = true
                )
                Text("Use a language code such as en, hi, es or fr. Leave blank to let the video choose.", color = Muted, fontSize = 10.sp)
                OutlinedButton(onClick = onOpenSubtitles, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Subtitles, contentDescription = null, tint = Blue)
                    Spacer(Modifier.width(8.dp))
                    Text("SUBTITLE APPEARANCE", color = Color.White)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("METADATA & CINEMA", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Connect TMDB for movie and series information, artwork, trending titles and search. TMDB does not provide playback streams.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = tmdbAccessToken,
                    onValueChange = onTmdbAccessTokenChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("TMDB API Read Access Token") },
                    placeholder = { Text("Paste your personal read access token") },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    singleLine = true
                )
                Text("Keep this token private. It is stored in this app's private settings. You can clear it at any time.", color = Muted, fontSize = 10.sp)
                Text("TMDB API use is subject to TMDB's terms and attribution requirements.", color = Muted, fontSize = 10.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PLUGINS", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Manage installed plugins, provider listings and catalogue sources.", color = Muted, fontSize = 12.sp)
                OutlinedButton(onClick = onOpenPlugins, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Extension, contentDescription = null, tint = Blue)
                    Spacer(Modifier.width(8.dp))
                    Text("OPEN PLUGIN BROWSER", color = Color.White)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("COMMUNITY & LEGAL", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Community plugins are independently maintained by third-party developers. Review the policy before installing or reporting a listing.", color = Muted, fontSize = 12.sp)
                OutlinedButton(onClick = onOpenCommunityPolicy, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = Blue)
                    Spacer(Modifier.width(8.dp))
                    Text("COMMUNITY PLUGIN POLICY", color = Color.White)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("UPDATES", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Check on app launch", color = Color.White, fontWeight = FontWeight.Medium)
                        Text("Look for the latest stable GitHub release.", color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = autoUpdateChecks, onCheckedChange = onAutoUpdateChecksChange)
                }
                OutlinedButton(onClick = onCheckUpdates, enabled = !isCheckingUpdates, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = Blue)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isCheckingUpdates) "CHECKING…" else "CHECK FOR UPDATES", color = Color.White)
                }
                Text(updateStatus, color = Muted, fontSize = 11.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("ABOUT", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher),
                    contentDescription = "DRAXZIX official logo",
                    modifier = Modifier.size(56.dp)
                )
                Text("DRAXZIX Player", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Version $versionName", color = Muted, fontSize = 12.sp)
                HorizontalDivider(color = Color(0xFF263247))
                Text("Owner / Created by", color = Muted, fontSize = 11.sp)
                Text("FEDIBETI", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Contact email", color = Muted, fontSize = 11.sp)
                Text("nee65578@gmail.com", color = Color.White, fontWeight = FontWeight.SemiBold)
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:nee65578@gmail.com"))) }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = Blue)
                    Spacer(Modifier.width(8.dp))
                    Text("CONTACT DEVELOPER", color = Color.White)
                }
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/FEDIBETI/DRAXZIX-Player"))) }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Code, contentDescription = null, tint = Blue)
                    Spacer(Modifier.width(8.dp))
                    Text("GITHUB REPOSITORY", color = Color.White)
                }
                Text("Built with AndroidX Media3 and Jetpack Compose.", color = Muted, fontSize = 11.sp)
            }
        }
        Text("DRAXZIX PLAYER  •  ECLIPSE EDITION", color = Muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}


private data class WatchEntry(
    val uri: String, val title: String, val positionMs: Long,
    val durationMs: Long, val completed: Boolean = false
)

private fun loadWatchEntries(context: Context): List<WatchEntry> {
    val raw = context.getSharedPreferences("draxzix_watch_progress", Context.MODE_PRIVATE)
        .getString("entries", "[]") ?: "[]"
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            WatchEntry(item.optString("uri"), item.optString("title", "Untitled video"),
                item.optLong("positionMs"), item.optLong("durationMs"),
                item.optBoolean("completed")).takeIf { it.uri.isNotBlank() }
        }
    }.getOrDefault(emptyList())
}

private fun saveWatchEntries(context: Context, entries: List<WatchEntry>) {
    val array = JSONArray()
    entries.forEach { entry ->
        array.put(JSONObject().apply {
            put("uri", entry.uri); put("title", entry.title)
            put("positionMs", entry.positionMs); put("durationMs", entry.durationMs)
            put("completed", entry.completed)
        })
    }
    context.getSharedPreferences("draxzix_watch_progress", Context.MODE_PRIVATE)
        .edit().putString("entries", array.toString()).apply()
}


private fun displayName(context: Context, uri: Uri): String {
    val name = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
    return name?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Selected video"
}

private fun formatTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%02d:%02d".format(minutes, seconds)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = Background) { DraxzixHome() }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun DraxzixHome() {
    val context = LocalContext.current
    val activity = context as? Activity
    var brightnessLevel by remember {
        mutableFloatStateOf(activity?.window?.attributes?.screenBrightness
            ?.takeIf { it in 0.05f..1f } ?: 0.5f)
    }
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
    var selectedTitle by remember { mutableStateOf("") }
    var controlsVisible by remember { mutableStateOf(true) }
    var isFastForwarding by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var preferredAudioLanguage by remember {
        mutableStateOf(context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
            .getString("preferred_audio_language", "") ?: "")
    }
    var preferredSubtitleLanguage by remember {
        mutableStateOf(context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
            .getString("preferred_subtitle_language", "") ?: "")
    }
    var tmdbAccessToken by remember {
        mutableStateOf(context.getSharedPreferences("draxzix_metadata_settings", Context.MODE_PRIVATE)
            .getString("tmdb_read_access_token", "") ?: "")
    }
    var playbackSpeed by remember {
        mutableFloatStateOf(
            context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
                .getFloat("playback_speed", 1f)
                .takeIf { it in listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f) } ?: 1f
        )
    }
    var resizeMode by remember {
        mutableIntStateOf(
            context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
                .getInt("resize_mode", AspectRatioFrameLayout.RESIZE_MODE_FIT)
                .takeIf { it in listOf(
                    AspectRatioFrameLayout.RESIZE_MODE_FIT,
                    AspectRatioFrameLayout.RESIZE_MODE_FILL,
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                    AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                ) } ?: AspectRatioFrameLayout.RESIZE_MODE_FIT
        )
    }
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showResizeMenu by remember { mutableStateOf(false) }
    var showSleepMenu by remember { mutableStateOf(false) }
    var showPluginStore by remember { mutableStateOf(false) }
    var showDiscover by remember { mutableStateOf(false) }
    var showCinema by remember { mutableStateOf(false) }
    var showLibrary by remember { mutableStateOf(false) }
    var showSeriesLibrary by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showCommunityPolicy by remember { mutableStateOf(false) }
    var autoUpdateChecks by remember { mutableStateOf(context.getSharedPreferences("draxzix_settings", Context.MODE_PRIVATE).getBoolean("auto_update_checks", true)) }
    var showSubtitleSettings by remember { mutableStateOf(false) }
    var availableUpdate by remember { mutableStateOf<DraxzixUpdate?>(null) }
    var updateCheckStatus by remember { mutableStateOf("Updates are checked automatically on launch.") }
    var isCheckingUpdates by remember { mutableStateOf(false) }
    var subtitlePreferences by remember { mutableStateOf(loadSubtitlePreferences(context)) }
    var sleepTimerLabel by remember { mutableStateOf("SLEEP TIMER") }
    val coroutineScope = rememberCoroutineScope()
    var sleepTimerJob by remember { mutableStateOf<Job?>(null) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var seekPreview by remember { mutableStateOf<Float?>(null) }
    var gestureSeekPreview by remember { mutableStateOf<Float?>(null) }
    var gestureSeekStart by remember { mutableLongStateOf(0L) }
    var watchEntries by remember { mutableStateOf(loadWatchEntries(context)) }
    var savedLibraryItems by remember { mutableStateOf(loadLibrarySavedItems(context)) }
    var resumePrompt by remember { mutableStateOf<WatchEntry?>(null) }
    val latestEntries = rememberUpdatedState(watchEntries)
    val player = remember {
        ExoPlayer.Builder(context).build().also { it.setPlaybackSpeed(playbackSpeed) }
    }

    fun updateLibraryItem(
        uri: String,
        title: String,
        watchlist: Boolean? = null,
        favorite: Boolean? = null,
        providerId: String = "local",
        thumbnailUrl: String? = null
    ) {
        val existing = savedLibraryItems.firstOrNull { it.uri == uri }
            ?: LibrarySavedItem(uri = uri, title = title)
        val updated = existing.copy(
            title = title,
            watchlist = watchlist ?: existing.watchlist,
            favorite = favorite ?: existing.favorite,
            providerId = if (providerId != "local") providerId else existing.providerId,
            thumbnailUrl = thumbnailUrl ?: existing.thumbnailUrl
        )
        val collectionUris = loadLibraryCollections(context).flatMap { it.itemUris }.toSet()
        savedLibraryItems = (savedLibraryItems.filterNot { it.uri == uri } + updated)
            .filter { it.watchlist || it.favorite || it.uri in collectionUris }
        saveLibrarySavedItems(context, savedLibraryItems)
    }

    fun closeCurrentVideo() {
        val uri = selectedVideo ?: return
        val total = player.duration.takeIf { it > 0L } ?: 0L
        val current = player.currentPosition.coerceAtLeast(0L)
        if (total > 0L) {
            val finished = current >= (total * 0.95f).toLong()
            val entry = WatchEntry(
                uri.toString(),
                selectedTitle.ifBlank { "Untitled video" },
                if (finished) total else current,
                total,
                finished
            )
            watchEntries = (watchEntries.filterNot { it.uri == entry.uri } + entry)
                .sortedByDescending { it.positionMs }
            saveWatchEntries(context, watchEntries)
        }
        player.pause()
        player.clearMediaItems()
        selectedVideo = null
        selectedTitle = ""
        isFullscreen = false
        controlsVisible = true
        isFastForwarding = false
    }

    BackHandler(enabled = selectedVideo != null) {
        if (isFullscreen) isFullscreen = false else closeCurrentVideo()
    }

    fun runUpdateCheck() {
        if (isCheckingUpdates) return
        coroutineScope.launch {
            isCheckingUpdates = true
            updateCheckStatus = "Checking GitHub for updates…"
            when (val result = checkForDraxzixUpdate(context)) {
                is UpdateCheckResult.UpToDate -> {
                    updateCheckStatus = "You're using the latest stable version."
                    availableUpdate = null
                }
                is UpdateCheckResult.Available -> {
                    updateCheckStatus = "Version ${result.update.version} is available."
                    availableUpdate = result.update
                }
                is UpdateCheckResult.Failed -> {
                    updateCheckStatus = "Couldn't check for updates: ${result.message}"
                }
            }
            isCheckingUpdates = false
        }
    }

    LaunchedEffect(autoUpdateChecks) {
        if (autoUpdateChecks) {
            delay(1_500)
            runUpdateCheck()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            selectedTitle = displayName(context, uri)
            selectedVideo = uri
        }
    }
    val subtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { subtitleUri ->
        if (subtitleUri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    subtitleUri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                val extension = displayName(context, subtitleUri).substringAfterLast('.', "").lowercase()
                val mimeType = when (extension) {
                    "srt" -> MimeTypes.APPLICATION_SUBRIP
                    "vtt" -> MimeTypes.TEXT_VTT
                    else -> error("Choose an SRT or WebVTT subtitle file.")
                }
                val videoUri = selectedVideo ?: error("Open a video first.")
                val resumeAt = player.currentPosition.coerceAtLeast(0L)
                val subtitle = MediaItem.SubtitleConfiguration.Builder(subtitleUri)
                    .setMimeType(mimeType)
                    .setLanguage("und")
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()
                val mediaItem = MediaItem.Builder()
                    .setUri(videoUri)
                    .setSubtitleConfigurations(listOf(subtitle))
                    .build()
                player.setMediaItem(mediaItem, resumeAt)
                player.prepare()
                player.playWhenReady = true
                controlsVisible = true
            }.onFailure { error ->
                android.widget.Toast.makeText(context,
                    error.message ?: "Unable to load subtitle file.", android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    LaunchedEffect(isFullscreen) {
        val window = activity?.window ?: return@LaunchedEffect
        WindowCompat.setDecorFitsSystemWindows(window, !isFullscreen)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (isFullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(activity) {
        onDispose {
            activity?.let {
                WindowCompat.setDecorFitsSystemWindows(it.window, true)
                WindowInsetsControllerCompat(it.window, it.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
                it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    DisposableEffect(player) {
        val errorListener = object : androidx.media3.common.Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                playbackError = when {
                    error.errorCodeName.contains("NETWORK", ignoreCase = true) ->
                        "A network problem interrupted playback. Check your connection and try again."
                    error.errorCodeName.contains("TIMEOUT", ignoreCase = true) ->
                        "The video source took too long to respond. Try again in a moment."
                    error.errorCodeName.contains("FILE_NOT_FOUND", ignoreCase = true) ->
                        "The video file or source could not be found. Choose another source or file."
                    error.errorCodeName.contains("DECODING", ignoreCase = true) ->
                        "This video format may not be supported by your device."
                    error.errorCodeName.contains("PARSING", ignoreCase = true) ->
                        "The video appears to be invalid or damaged."
                    else -> "DRAXZIX couldn't play this video. Check the file or source, then try again."
                }
                controlsVisible = true
            }
        }
        player.addListener(errorListener)
        onDispose { player.removeListener(errorListener) }
    }

    LaunchedEffect(selectedVideo) {
        val uri = selectedVideo
        playbackError = null
        if (uri == null) player.clearMediaItems()
        else {
            val trackParameters = player.trackSelectionParameters.buildUpon()
            preferredAudioLanguage.trim().takeIf { it.isNotEmpty() }?.let {
                trackParameters.setPreferredAudioLanguage(it)
            }
            preferredSubtitleLanguage.trim().takeIf { it.isNotEmpty() }?.let {
                trackParameters.setPreferredTextLanguage(it)
            }
            player.trackSelectionParameters = trackParameters.build()
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            val saved = watchEntries.firstOrNull { it.uri == uri.toString() && !it.completed }
            if (saved != null && saved.positionMs > 5_000L) {
                player.pause()
                resumePrompt = saved
            } else {
                player.playWhenReady = true
                controlsVisible = true
            }
        }
    }

    LaunchedEffect(player) {
        var lastSavedAt = 0L
        while (true) {
            position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.takeIf { it > 0L } ?: 0L
            isPlaying = player.isPlaying
            if (selectedVideo != null && duration > 0L &&
                System.currentTimeMillis() - lastSavedAt >= 2_000L
            ) {
                val finished = position >= (duration * 0.95f).toLong()
                val entry = WatchEntry(selectedVideo.toString(),
                    selectedTitle.ifBlank { "Untitled video" },
                    if (finished) duration else position, duration, finished)
                watchEntries = (watchEntries.filterNot { it.uri == entry.uri } + entry)
                    .sortedByDescending { it.positionMs }
                saveWatchEntries(context, watchEntries)
                lastSavedAt = System.currentTimeMillis()
            }
            delay(500)
        }
    }

    DisposableEffect(player) {
        onDispose {
            val uri = selectedVideo
            val total = player.duration.takeIf { it > 0L } ?: 0L
            val current = player.currentPosition.coerceAtLeast(0L)
            if (uri != null && total > 0L) {
                val finished = current >= (total * 0.95f).toLong()
                val entry = WatchEntry(uri.toString(), selectedTitle,
                    if (finished) total else current, total, finished)
                saveWatchEntries(context, latestEntries.value.filterNot { it.uri == entry.uri } + entry)
            }
            player.release()
        }
    }

    resumePrompt?.let { entry ->
        AlertDialog(
            onDismissRequest = { player.seekTo(entry.positionMs); player.play(); resumePrompt = null },
            containerColor = Panel,
            title = { Text("Continue watching?", color = Color.White) },
            text = { Text("Resume " + entry.title + " from " + formatTime(entry.positionMs) +
                " or start from the beginning.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    player.seekTo(entry.positionMs); player.play()
                    resumePrompt = null; controlsVisible = true
                }) { Text("RESUME", color = Blue) }
            },
            dismissButton = {
                TextButton(onClick = {
                    player.seekTo(0L); player.play()
                    resumePrompt = null; controlsVisible = true
                }) { Text("START OVER", color = Muted) }
            }
        )
    }

    availableUpdate?.let { update ->
        AlertDialog(
            onDismissRequest = { availableUpdate = null },
            containerColor = Panel,
            title = { Text("DRAXZIX update available", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Version ${update.version} is ready. You're using version " +
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName + ".",
                        color = Muted)
                    Text("What's new", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(update.releaseNotes.take(1200), color = Muted, fontSize = 12.sp)
                    if (update.apkUrl == null) {
                        Text("No APK is attached yet. Open the release page for details.",
                            color = Muted, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val destination = update.apkUrl ?: update.releaseUrl
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(destination)))
                    }.onFailure {
                        android.widget.Toast.makeText(context, "Unable to open the update page.",
                            android.widget.Toast.LENGTH_LONG).show()
                    }
                    availableUpdate = null
                }) { Text(if (update.apkUrl == null) "VIEW RELEASE" else "DOWNLOAD APK", color = Blue) }
            },
            dismissButton = {
                TextButton(onClick = { availableUpdate = null }) {
                    Text("LATER", color = Muted)
                }
            }
        )
    }

    if (showPluginStore) PluginStoreDialog(
        onDismiss = { showPluginStore = false },
        onOpenCommunityPolicy = { showPluginStore = false; showCommunityPolicy = true }
    )
    if (showCommunityPolicy) CommunityPolicyDialog(onDismiss = { showCommunityPolicy = false })
    if (showSubtitleSettings) SubtitleSettingsDialog(subtitlePreferences, { updated ->
        subtitlePreferences = updated
        saveSubtitlePreferences(context, updated)
    }, { showSubtitleSettings = false })

    if (showSettings && !isFullscreen) {
        SettingsScreen(
            updateStatus = updateCheckStatus,
            isCheckingUpdates = isCheckingUpdates,
            autoUpdateChecks = autoUpdateChecks,
            onAutoUpdateChecksChange = { enabled ->
                autoUpdateChecks = enabled
                context.getSharedPreferences("draxzix_settings", Context.MODE_PRIVATE)
                    .edit().putBoolean("auto_update_checks", enabled).apply()
            },
            onCheckUpdates = { runUpdateCheck() },
            onOpenPlugins = { showSettings = false; showPluginStore = true },
            onOpenCommunityPolicy = { showSettings = false; showCommunityPolicy = true },
            onOpenSubtitles = { showSettings = false; showSubtitleSettings = true },
            preferredAudioLanguage = preferredAudioLanguage,
            onPreferredAudioLanguageChange = { value ->
                val normalized = value.trim().lowercase().take(12)
                preferredAudioLanguage = normalized
                context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
                    .edit().putString("preferred_audio_language", normalized).apply()
            },
            preferredSubtitleLanguage = preferredSubtitleLanguage,
            onPreferredSubtitleLanguageChange = { value ->
                val normalized = value.trim().lowercase().take(12)
                preferredSubtitleLanguage = normalized
                context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
                    .edit().putString("preferred_subtitle_language", normalized).apply()
            },
            tmdbAccessToken = tmdbAccessToken,
            onTmdbAccessTokenChange = { value ->
                val normalized = value.trim().take(4096)
                tmdbAccessToken = normalized
                context.getSharedPreferences("draxzix_metadata_settings", Context.MODE_PRIVATE)
                    .edit().putString("tmdb_read_access_token", normalized).apply()
            },
            onBack = { showSettings = false }
        )
    } else if (showLibrary && !isFullscreen) {
        PersonalLibraryScreen(
            savedItems = savedLibraryItems,
            history = watchEntries.map { entry ->
                LibraryHistoryEntry(entry.uri, entry.title, entry.positionMs,
                    entry.durationMs, entry.completed)
            },
            onPlay = { saved ->
                if (saved.providerId == "archive" && saved.uri.startsWith("archive:")) {
                    coroutineScope.launch {
                        runCatching { resolveInternetArchiveMedia(saved.uri.removePrefix("archive:")) }
                            .onSuccess { mediaUrl ->
                                selectedTitle = saved.title
                                selectedVideo = Uri.parse(mediaUrl)
                                showLibrary = false
                                controlsVisible = true
                            }
                            .onFailure { error ->
                                android.widget.Toast.makeText(context,
                                    error.message ?: "Could not open this archived item.",
                                    android.widget.Toast.LENGTH_LONG).show()
                            }
                    }
                } else {
                    selectedTitle = saved.title
                    selectedVideo = Uri.parse(saved.uri)
                    showLibrary = false
                    controlsVisible = true
                }
            },
            onToggleWatchlist = { uri, title ->
                val enabled = savedLibraryItems.firstOrNull { it.uri == uri }?.watchlist != true
                updateLibraryItem(uri, title, watchlist = enabled)
            },
            onToggleFavorite = { uri, title ->
                val enabled = savedLibraryItems.firstOrNull { it.uri == uri }?.favorite != true
                updateLibraryItem(uri, title, favorite = enabled)
            },
            onOpenSeries = { showLibrary = false; showSeriesLibrary = true },
            onBack = { showLibrary = false }
        )
    } else if (showSeriesLibrary && !isFullscreen) {
        SeriesLibraryScreen(
            savedItems = savedLibraryItems,
            onPlay = { saved ->
                if (saved.providerId == "archive" && saved.uri.startsWith("archive:")) {
                    coroutineScope.launch {
                        runCatching { resolveInternetArchiveMedia(saved.uri.removePrefix("archive:")) }
                            .onSuccess { mediaUrl ->
                                selectedTitle = saved.title
                                selectedVideo = Uri.parse(mediaUrl)
                                showSeriesLibrary = false
                                controlsVisible = true
                            }
                            .onFailure { error ->
                                android.widget.Toast.makeText(context,
                                    error.message ?: "Could not open this episode.",
                                    android.widget.Toast.LENGTH_LONG).show()
                            }
                    }
                } else {
                    selectedTitle = saved.title
                    selectedVideo = Uri.parse(saved.uri)
                    showSeriesLibrary = false
                    controlsVisible = true
                }
            },
            onBack = { showSeriesLibrary = false; showLibrary = true }
        )
    } else if (showCinema && !isFullscreen) {
        CinemaCatalogScreen(
            tmdbAccessToken = tmdbAccessToken,
            onBack = { showCinema = false },
            onPlayArchive = { identifier, title ->
                coroutineScope.launch {
                    runCatching { resolveInternetArchiveMedia(identifier) }
                        .onSuccess { mediaUrl ->
                            selectedTitle = title
                            selectedVideo = Uri.parse(mediaUrl)
                            showCinema = false
                            controlsVisible = true
                        }
                        .onFailure { error ->
                            android.widget.Toast.makeText(context,
                                error.message ?: "Could not open this archive title.",
                                android.widget.Toast.LENGTH_LONG).show()
                        }
                }
            }
        )
    } else if (showDiscover && !isFullscreen) {
        DiscoverCatalogScreen(
            onBack = { showDiscover = false },
            onOpenPluginBrowser = { showDiscover = false; showPluginStore = true },
            onPlayMedia = { mediaUrl, title ->
                selectedTitle = title
                selectedVideo = Uri.parse(mediaUrl)
                showDiscover = false
                controlsVisible = true
            },
            onSaveToLibrary = { item ->
                val alreadySaved = savedLibraryItems.any { it.uri == item.id && it.watchlist }
                updateLibraryItem(item.id, item.title, watchlist = true,
                    providerId = item.providerId, thumbnailUrl = item.thumbnailUrl)
                android.widget.Toast.makeText(context,
                    if (alreadySaved) "Already in your watchlist" else "Added to your watchlist",
                    android.widget.Toast.LENGTH_SHORT).show()
            },
            isSaved = { itemId -> savedLibraryItems.any { it.uri == itemId && it.watchlist } },
            installedProviderIds = PluginRepository(context).installed()
                .filter { it.enabled }.map { it.id }.toSet()
        )
    } else {
    Column(
        Modifier.fillMaxSize()
            .background(Background)
            .then(if (isFullscreen) Modifier else Modifier.verticalScroll(rememberScrollState()))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!isFullscreen) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher),
                    contentDescription = "DRAXZIX official logo",
                    modifier = Modifier.size(54.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("DRAXZIX", color = Color.White, fontSize = 29.sp,
                        fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("PLAYER  •  ECLIPSE EDITION", color = Blue, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
            }
        }
        if (!isFullscreen) {
            OutlinedButton(onClick = { showPluginStore = true },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Extension, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(6.dp))
                Text("PLUGIN BROWSER", color = Color.White)
            }
        }

        if (!isFullscreen) {
            OutlinedButton(
                onClick = { runUpdateCheck() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = !isCheckingUpdates
            ) {
                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(6.dp))
                Text(if (isCheckingUpdates) "CHECKING FOR UPDATES…" else "CHECK FOR UPDATES",
                    color = Color.White)
            }
            Text(updateCheckStatus, color = Muted, fontSize = 11.sp)
        }

        if (!isFullscreen) {
            OutlinedButton(onClick = { showSettings = true },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(6.dp))
                Text("SETTINGS", color = Color.White)
            }
        }

        if (!isFullscreen) {
            OutlinedButton(onClick = { showDiscover = true },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Explore, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(6.dp))
                Text("DISCOVER", color = Color.White)
            }
            OutlinedButton(onClick = { showCinema = true },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Movie, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(6.dp))
                Text("CINEMA & METADATA", color = Color.White)
            }
            OutlinedButton(onClick = { showLibrary = true },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = Blue)
                Spacer(Modifier.width(6.dp))
                Text("MY LIBRARY", color = Color.White)
            }
        }

        Box(
            (if (isFullscreen) Modifier.fillMaxWidth().weight(1f)
             else Modifier.fillMaxWidth().height(260.dp))
                .background(Panel, RoundedCornerShape(if (isFullscreen) 0.dp else 22.dp)),
            contentAlignment = Alignment.Center) {
            if (selectedVideo != null) {
                Box(Modifier.fillMaxSize()) {
                    AndroidView(
                        factory = { viewContext ->
                            PlayerView(viewContext).also { view ->
                                view.player = player
                                view.useController = false
                                view.resizeMode = resizeMode
                                view.setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                                view.subtitleView?.apply {
                                    setStyle(CaptionStyleCompat(
                                    subtitlePreferences.textColor,
                                    android.graphics.Color.argb(
                                        (subtitlePreferences.backgroundOpacity * 255).toInt(),
                                        android.graphics.Color.red(subtitlePreferences.backgroundColor),
                                        android.graphics.Color.green(subtitlePreferences.backgroundColor),
                                        android.graphics.Color.blue(subtitlePreferences.backgroundColor)
                                    ),
                                    android.graphics.Color.TRANSPARENT,
                                    subtitlePreferences.edgeType,
                                    subtitlePreferences.edgeColor,
                                    android.graphics.Typeface.DEFAULT
                                ))
                                setFractionalTextSize(subtitlePreferences.fontScale)
                                setBottomPaddingFraction(subtitlePreferences.bottomPadding)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { view ->
                            view.player = player
                            view.resizeMode = resizeMode
                            view.subtitleView?.apply {
                                setStyle(CaptionStyleCompat(
                                    subtitlePreferences.textColor,
                                    android.graphics.Color.argb(
                                        (subtitlePreferences.backgroundOpacity * 255).toInt(),
                                        android.graphics.Color.red(subtitlePreferences.backgroundColor),
                                        android.graphics.Color.green(subtitlePreferences.backgroundColor),
                                        android.graphics.Color.blue(subtitlePreferences.backgroundColor)
                                    ),
                                    android.graphics.Color.TRANSPARENT,
                                    subtitlePreferences.edgeType,
                                    subtitlePreferences.edgeColor,
                                    android.graphics.Typeface.DEFAULT
                                ))
                                setFractionalTextSize(subtitlePreferences.fontScale)
                                setBottomPaddingFraction(subtitlePreferences.bottomPadding)
                            }
                        }
                    )
                    Box(Modifier.fillMaxSize()
                        .pointerInput(player, activity) {
                            detectVerticalDragGestures { change, dragAmount ->
                                change.consume()
                                if (change.position.x < size.width / 2f) {
                                    brightnessLevel = (brightnessLevel - dragAmount / size.height)
                                        .coerceIn(0.05f, 1f)
                                    activity?.window?.let { window ->
                                        val attributes = window.attributes
                                        attributes.screenBrightness = brightnessLevel
                                        window.attributes = attributes
                                    }
                                } else {
                                    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                                    val maximum = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    val step = if (dragAmount < 0f) 1 else -1
                                    audio.setStreamVolume(AudioManager.STREAM_MUSIC,
                                        (current + step).coerceIn(0, maximum), 0)
                                }
                            }
                        }
                        .pointerInput(player, duration) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                gestureSeekStart = player.currentPosition.coerceAtLeast(0L)
                                gestureSeekPreview = gestureSeekStart.toFloat()
                                controlsVisible = true
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val total = player.duration.takeIf { it > 0L } ?: duration
                                if (total > 0L) {
                                    val delta = (dragAmount / size.width * 60_000f)
                                    gestureSeekPreview = ((gestureSeekPreview ?: gestureSeekStart.toFloat()) + delta)
                                        .coerceIn(0f, total.toFloat())
                                }
                            },
                            onDragEnd = {
                                gestureSeekPreview?.let { player.seekTo(it.toLong()) }
                                gestureSeekPreview = null
                            },
                            onDragCancel = { gestureSeekPreview = null }
                        )
                    })
                    Box(Modifier.fillMaxSize().pointerInput(player) {
                        detectTapGestures(
                            onDoubleTap = { offset ->
                                val current = player.currentPosition.coerceAtLeast(0L)
                                val total = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
                                if (offset.x < size.width / 2f)
                                    player.seekTo(max(0L, current - 10_000L))
                                else player.seekTo(min(total, current + 10_000L))
                                controlsVisible = true
                            },
                            onTap = { controlsVisible = !controlsVisible },
                            onLongPress = { offset ->
                                if (offset.x >= size.width * 0.55f) {
                                    player.setPlaybackSpeed(2f); isFastForwarding = true
                                }
                            },
                            onPress = {
                                try { tryAwaitRelease() } finally {
                                    if (isFastForwarding) {
                                        player.setPlaybackSpeed(playbackSpeed); isFastForwarding = false
                                    }
                                }
                            }
                        )
                    })
                    gestureSeekPreview?.let { preview ->
                        Column(
                            modifier = Modifier.align(Alignment.Center)
                                .background(Color(0xDD101827), RoundedCornerShape(14.dp))
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("SEEKING", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(formatTime(preview.toLong()), color = Color.White,
                                fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (controlsVisible) {
                        IconButton(
                            onClick = { closeCurrentVideo() },
                            modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                                .background(Color(0xB8000000), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Close video and return to DRAXZIX",
                                tint = Color.White
                            )
                        }
                        Row(Modifier.align(Alignment.TopEnd).padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        val params = PictureInPictureParams.Builder()
                                            .setAspectRatio(Rational(16, 9))
                                            .build()
                                        activity?.enterPictureInPictureMode(params)
                                    } else {
                                        android.widget.Toast.makeText(context,
                                            "Picture-in-Picture requires Android 8.0 or newer.",
                                            android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                            ) { Text("PIP", fontWeight = FontWeight.Bold) }
                            IconButton(onClick = { isFullscreen = !isFullscreen },
                                modifier = Modifier.background(Color(0xB8000000), RoundedCornerShape(12.dp))) {
                                Icon(if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                    contentDescription = "Toggle fullscreen", tint = Color.White)
                            }
                        }
                        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                            .background(Color(0xB8000000)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Slider(value = (seekPreview ?: position.toFloat())
                                .coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
                                onValueChange = { seekPreview = it },
                                onValueChangeFinished = {
                                    seekPreview?.let { player.seekTo(it.toLong()) }; seekPreview = null
                                }, valueRange = 0f..duration.coerceAtLeast(1L).toFloat())
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                IconButton(onClick = { player.seekTo(max(0L, player.currentPosition - 10_000L)) }) {
                                    Icon(Icons.Default.Replay10, "Rewind 10 seconds", tint = Color.White)
                                }
                                IconButton(onClick = { if (player.isPlaying) player.pause() else player.play() }) {
                                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        if (isPlaying) "Pause" else "Play", tint = Color.White,
                                        modifier = Modifier.size(32.dp))
                                }
                                IconButton(onClick = {
                                    val total = player.duration.takeIf { it > 0L } ?: player.currentPosition
                                    player.seekTo(min(total, player.currentPosition + 10_000L))
                                }) { Icon(Icons.Default.Forward10, "Forward 10 seconds", tint = Color.White) }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = {
                                        TrackSelectionDialogBuilder(context, "Audio track", player, C.TRACK_TYPE_AUDIO)
                                            .setShowDisableOption(false).build().show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("AUDIO", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                TextButton(
                                    onClick = {
                                        TrackSelectionDialogBuilder(context, "Subtitles", player, C.TRACK_TYPE_TEXT)
                                            .setShowDisableOption(true).build().show()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("SUBTITLES", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                                Box(Modifier.weight(1f)) {
                                    TextButton(onClick = { showResizeMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                        Text("SCREEN FIT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    DropdownMenu(expanded = showResizeMenu, onDismissRequest = { showResizeMenu = false }) {
                                        listOf(
                                            "Fit" to AspectRatioFrameLayout.RESIZE_MODE_FIT,
                                            "Fill" to AspectRatioFrameLayout.RESIZE_MODE_FILL,
                                            "Zoom" to AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                                            "Stretch" to AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                                        ).forEach { (label, mode) ->
                                            DropdownMenuItem(text = { Text(label) }, onClick = {
                                                resizeMode = mode
                                                context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
                                                    .edit().putInt("resize_mode", mode).apply()
                                                showResizeMenu = false
                                            })
                                        }
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatTime(seekPreview?.toLong() ?: position), color = Color.White, fontSize = 11.sp)
                                Text(formatTime(duration), color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                    playbackError?.let { message ->
                        Column(
                            modifier = Modifier.align(Alignment.Center)
                                .padding(20.dp)
                                .background(Color(0xF0111827), RoundedCornerShape(16.dp))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null,
                                tint = Color(0xFFFFA6A6), modifier = Modifier.size(28.dp))
                            Text("PLAYBACK ISSUE", color = Color.White,
                                fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(message, color = Muted, fontSize = 12.sp)
                            Button(onClick = {
                                playbackError = null
                                player.prepare()
                                player.playWhenReady = true
                                controlsVisible = true
                            }, colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("TRY AGAIN", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (isFastForwarding) Text("2.0×  FAST",
                        Modifier.align(Alignment.Center).background(Color(0xCC101827), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        color = Blue, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(68.dp).background(Color(0xFF172B49), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PlayArrow, null, tint = Blue, modifier = Modifier.size(42.dp))
                    }
                    Text("Your next video starts here", color = Color.White,
                        fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text("Choose a video to begin playback", color = Muted, fontSize = 13.sp)
                }
            }
        }

        if (!isFullscreen) {
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (selectedVideo == null) "READY TO PLAY" else "NOW PLAYING",
                    color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text(selectedTitle.ifBlank { "No video selected" }, color = Color.White,
                    fontSize = 14.sp, maxLines = 1)
                if (selectedVideo != null) {
                    val currentUri = selectedVideo.toString()
                    val currentSaved = savedLibraryItems.firstOrNull { it.uri == currentUri }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { updateLibraryItem(currentUri, selectedTitle,
                                watchlist = currentSaved?.watchlist != true) },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = Blue)
                            Spacer(Modifier.width(4.dp))
                            Text(if (currentSaved?.watchlist == true) "IN WATCHLIST" else "WATCHLIST",
                                color = Color.White, fontSize = 10.sp)
                        }
                        OutlinedButton(
                            onClick = { updateLibraryItem(currentUri, selectedTitle,
                                favorite = currentSaved?.favorite != true) },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null,
                                tint = if (currentSaved?.favorite == true) Color(0xFFFF6B88) else Blue)
                            Spacer(Modifier.width(4.dp))
                            Text(if (currentSaved?.favorite == true) "FAVORITED" else "FAVORITE",
                                color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
                Button(onClick = { picker.launch(arrayOf("video/*")) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("OPEN VIDEO", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                if (selectedVideo != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                TrackSelectionDialogBuilder(context, "Audio track", player, C.TRACK_TYPE_AUDIO)
                                    .setShowDisableOption(false).build().show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("AUDIO TRACKS", fontSize = 11.sp, color = Color.White) }
                        OutlinedButton(
                            onClick = {
                                TrackSelectionDialogBuilder(context, "Subtitles", player, C.TRACK_TYPE_TEXT)
                                    .setShowDisableOption(true).build().show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("SUBTITLES", fontSize = 11.sp, color = Color.White) }
                    }
                    OutlinedButton(
                        onClick = { showSubtitleSettings = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = Blue)
                        Spacer(Modifier.width(6.dp))
                        Text("CUSTOMIZE SUBTITLES", fontSize = 11.sp, color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { subtitlePicker.launch(arrayOf("text/*", "application/x-subrip")) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("LOAD EXTERNAL SUBTITLE (.SRT / .VTT)", fontSize = 11.sp, color = Color.White) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showSleepMenu = true },
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                Text(sleepTimerLabel, fontSize = 11.sp, color = Color.White)
                            }
                            DropdownMenu(expanded = showSleepMenu, onDismissRequest = { showSleepMenu = false }) {
                                listOf(15, 30, 45, 60).forEach { minutes ->
                                    DropdownMenuItem(text = { Text("$minutes minutes") }, onClick = {
                                        sleepTimerJob?.cancel()
                                        sleepTimerLabel = "SLEEP: ${minutes}M"
                                        sleepTimerJob = coroutineScope.launch {
                                            delay(minutes * 60_000L)
                                            player.pause()
                                            controlsVisible = true
                                            sleepTimerLabel = "SLEEP TIMER"
                                        }
                                        showSleepMenu = false
                                    })
                                }
                                DropdownMenuItem(text = { Text("Cancel timer") }, onClick = {
                                    sleepTimerJob?.cancel()
                                    sleepTimerJob = null
                                    sleepTimerLabel = "SLEEP TIMER"
                                    showSleepMenu = false
                                })
                            }
                        }
                        Box(Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showSpeedMenu = true },
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                Text("SPEED  ${playbackSpeed}×", fontSize = 11.sp, color = Color.White)
                            }
                            DropdownMenu(expanded = showSpeedMenu, onDismissRequest = { showSpeedMenu = false }) {
                                listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f).forEach { speed ->
                                    DropdownMenuItem(text = { Text("${speed}×") }, onClick = {
                                        playbackSpeed = speed
                                        player.setPlaybackSpeed(speed)
                                        context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
                                            .edit().putFloat("playback_speed", speed).apply()
                                        showSpeedMenu = false
                                    })
                                }
                            }
                        }
                        Box(Modifier.weight(1f)) {
                            OutlinedButton(onClick = { showResizeMenu = true },
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                Text("SCREEN FIT", fontSize = 11.sp, color = Color.White)
                            }
                            DropdownMenu(expanded = showResizeMenu, onDismissRequest = { showResizeMenu = false }) {
                                listOf(
                                    "Fit" to AspectRatioFrameLayout.RESIZE_MODE_FIT,
                                    "Fill" to AspectRatioFrameLayout.RESIZE_MODE_FILL,
                                    "Zoom" to AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                                    "Stretch" to AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                                ).forEach { (label, mode) ->
                                    DropdownMenuItem(text = { Text(label) }, onClick = {
                                        resizeMode = mode
                                        context.getSharedPreferences("draxzix_player_preferences", Context.MODE_PRIVATE)
                                            .edit().putInt("resize_mode", mode).apply()
                                        showResizeMenu = false
                                    })
                                }
                            }
                        }
                    }
                }
            }

            val continueItems = watchEntries.filter { !it.completed && it.positionMs > 0L }
                .sortedByDescending { it.positionMs }
            if (continueItems.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CONTINUE WATCHING", color = Color.White,
                        fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                    continueItems.take(3).forEach { entry ->
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.title, color = Color.White, fontSize = 12.sp, maxLines = 1)
                                    Text(formatTime(entry.positionMs) + " / " + formatTime(entry.durationMs),
                                        color = Muted, fontSize = 10.sp)
                                }
                                TextButton(onClick = {
                                    selectedTitle = entry.title; selectedVideo = Uri.parse(entry.uri)
                                }) { Text("RESUME", color = Blue) }
                                IconButton(onClick = {
                                    watchEntries = watchEntries.filterNot { it.uri == entry.uri }
                                    saveWatchEntries(context, watchEntries)
                                }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Close, "Remove from Continue Watching",
                                        tint = Muted, modifier = Modifier.size(16.dp))
                                }
                            }
                            val progress = if (entry.durationMs > 0L)
                                (entry.positionMs.toFloat() / entry.durationMs).coerceIn(0f, 1f) else 0f
                            Box(Modifier.fillMaxWidth().height(4.dp)
                                .background(Color(0xFF273449), RoundedCornerShape(4.dp))) {
                                Box(Modifier.fillMaxWidth(progress).height(4.dp)
                                    .background(Blue, RoundedCornerShape(4.dp)))
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("BUILT FOR YOUR MEDIA", color = Color(0xFF53627A), fontSize = 10.sp, letterSpacing = 2.sp)
            }
        }
    }
    }
}
