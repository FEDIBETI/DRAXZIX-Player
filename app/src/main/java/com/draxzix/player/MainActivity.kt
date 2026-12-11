package com.draxzix.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

private val Background = Color(0xFF080B14)
private val Panel = Color(0xFF111827)
private val Blue = Color(0xFF2583FF)
private val Muted = Color(0xFF9AA8BD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = Background) {
                    DraxzixHome()
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun DraxzixHome() {
    val context = LocalContext.current
    val activity = context as? Activity
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isFastForwarding by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var seekPreview by remember { mutableStateOf<Float?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        selectedVideo = uri
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
    }

    val player = remember { ExoPlayer.Builder(context).build() }

    LaunchedEffect(isFullscreen) {
        val window = activity?.window ?: return@LaunchedEffect
        WindowCompat.setDecorFitsSystemWindows(window, !isFullscreen)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (isFullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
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

    LaunchedEffect(selectedVideo) {
        selectedVideo?.let {
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
            player.playWhenReady = true
            controlsVisible = true
        } ?: player.clearMediaItems()
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.takeIf { it > 0L } ?: 0L
            isPlaying = player.isPlaying
            delay(250)
        }
    }

    Column(
        Modifier.fillMaxSize().background(Background).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (!isFullscreen) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("DRAXZIX", color = Color.White, fontSize = 29.sp,
                    fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                Text("PLAYER  •  ECLIPSE EDITION", color = Blue, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }

        Box(
            Modifier.fillMaxWidth().weight(1f)
                .background(Panel, RoundedCornerShape(if (isFullscreen) 0.dp else 22.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (selectedVideo != null) {
                Box(Modifier.fillMaxSize()) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            PlayerView(viewContext).apply {
                                this.player = player
                                useController = false
                                setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                            }
                        },
                        update = { it.player = player }
                    )

                    Box(
                        Modifier.fillMaxSize().pointerInput(player) {
                            detectTapGestures(
                                onDoubleTap = { offset ->
                                    val current = player.currentPosition.coerceAtLeast(0L)
                                    val total = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
                                    if (offset.x < size.width / 2f) {
                                        player.seekTo(max(0L, current - 10_000L))
                                    } else {
                                        player.seekTo(min(total, current + 10_000L))
                                    }
                                    controlsVisible = true
                                },
                                onTap = { controlsVisible = !controlsVisible },
                                onLongPress = { offset ->
                                    if (offset.x >= size.width * 0.55f) {
                                        player.setPlaybackSpeed(2f)
                                        isFastForwarding = true
                                    }
                                },
                                onPress = {
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        if (isFastForwarding) {
                                            player.setPlaybackSpeed(1f)
                                            isFastForwarding = false
                                        }
                                    }
                                }
                            )
                        }
                    )

                    if (controlsVisible) {
                        IconButton(
                            onClick = { isFullscreen = !isFullscreen },
                            modifier = Modifier.align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color(0xB8000000), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                if (isFullscreen) Icons.Default.FullscreenExit
                                else Icons.Default.Fullscreen,
                                contentDescription = if (isFullscreen) "Exit fullscreen"
                                else "Enter fullscreen",
                                tint = Color.White
                            )
                        }

                        Column(
                            Modifier.align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color(0xB8000000))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Slider(
                                value = (seekPreview ?: position.toFloat())
                                    .coerceIn(0f, duration.coerceAtLeast(1L).toFloat()),
                                onValueChange = { seekPreview = it },
                                onValueChangeFinished = {
                                    seekPreview?.let { player.seekTo(it.toLong()) }
                                    seekPreview = null
                                },
                                valueRange = 0f..duration.coerceAtLeast(1L).toFloat()
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(onClick = {
                                    player.seekTo(max(0L, player.currentPosition - 10_000L))
                                }) {
                                    Icon(Icons.Default.Replay10, "Rewind 10 seconds",
                                        tint = Color.White)
                                }
                                IconButton(onClick = {
                                    if (player.isPlaying) player.pause() else player.play()
                                }) {
                                    Icon(
                                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        if (isPlaying) "Pause" else "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                IconButton(onClick = {
                                    val total = player.duration.takeIf { it > 0L } ?: player.currentPosition
                                    player.seekTo(min(total, player.currentPosition + 10_000L))
                                }) {
                                    Icon(Icons.Default.Forward10, "Forward 10 seconds",
                                        tint = Color.White)
                                }
                            }
                            Row(Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatTime(seekPreview?.toLong() ?: position),
                                    color = Color.White, fontSize = 11.sp)
                                Text(formatTime(duration), color = Muted, fontSize = 11.sp)
                            }
                        }
                    }

                    if (isFastForwarding) {
                        Text(
                            "2.0×  FAST",
                            Modifier.align(Alignment.Center)
                                .background(Color(0xCC101827), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            color = Blue, fontWeight = FontWeight.Bold, fontSize = 17.sp
                        )
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier.size(68.dp).background(
                            Color(0xFF172B49), RoundedCornerShape(22.dp)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = Blue,
                            modifier = Modifier.size(42.dp))
                    }
                    Text("Your next video starts here", color = Color.White,
                        fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                    Text("Choose a video to begin playback", color = Muted,
                        fontSize = 13.sp)
                }
            }
        }

        if (!isFullscreen) {
            Column(
                Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(if (selectedVideo == null) "READY TO PLAY" else "NOW PLAYING",
                    color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp)
                Text(selectedVideo?.lastPathSegment ?: "No video selected",
                    color = Color.White, fontSize = 14.sp, maxLines = 1)
                Button(
                    onClick = { picker.launch(arrayOf("video/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Blue, contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("OPEN VIDEO", fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp)
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("BUILT FOR YOUR MEDIA", color = Color(0xFF53627A),
                    fontSize = 10.sp, letterSpacing = 2.sp)
            }
        }
    }
}

private fun formatTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%02d:%02d".format(minutes, seconds)
}
