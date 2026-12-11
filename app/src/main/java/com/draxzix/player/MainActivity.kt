package com.draxzix.player

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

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

@Composable
private fun DraxzixHome() {
    val context = LocalContext.current
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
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
    LaunchedEffect(selectedVideo) {
        selectedVideo?.let {
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
            player.playWhenReady = true
        } ?: player.clearMediaItems()
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    Column(
        Modifier.fillMaxSize().background(Background).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("DRAXZIX", color = Color.White, fontSize = 29.sp,
                fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Text("PLAYER  •  ECLIPSE EDITION", color = Blue, fontSize = 11.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Box(
            Modifier.fillMaxWidth().weight(1f)
                .background(Panel, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (selectedVideo != null) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { viewContext ->
                        PlayerView(viewContext).apply {
                            this.player = player
                            useController = true
                        }
                    },
                    update = { it.player = player }
                )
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
