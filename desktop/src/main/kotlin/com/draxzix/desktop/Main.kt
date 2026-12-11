package com.draxzix.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import javafx.application.Platform
import javafx.embed.swing.JFXPanel
import javafx.scene.Scene
import javafx.scene.layout.StackPane
import javafx.scene.media.Media
import javafx.scene.media.MediaPlayer
import javafx.scene.media.MediaView
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

private val Eclipse = Color(0xFF0B1020)
private val Panel = Color(0xFF141C30)
private val Blue = Color(0xFF2684FF)
private val Muted = Color(0xFF91A0B8)

/**
 * JavaFX Media runs inside the packaged app. Its Windows runtime is included
 * in the desktop distribution, so VLC does not need to be installed.
 */
private class DesktopMediaController {
    val panel = JFXPanel()
    @Volatile private var mediaPlayer: MediaPlayer? = null

    init {
        Platform.setImplicitExit(false)
        Platform.runLater {
            val video = MediaView().apply { isPreserveRatio = true }
            val root = StackPane(video).apply {
                style = "-fx-background-color: black;"
            }
            video.fitWidthProperty().bind(root.widthProperty())
            video.fitHeightProperty().bind(root.heightProperty())
            panel.scene = Scene(root)
        }
    }

    fun open(file: File) {
        Platform.runLater {
            mediaPlayer?.dispose()
            val media = Media(file.toURI().toString())
            val nextPlayer = MediaPlayer(media)
            mediaPlayer = nextPlayer
            val root = panel.scene.root as? StackPane ?: return@runLater
            val view = root.children.firstOrNull() as? MediaView ?: return@runLater
            view.mediaPlayer = nextPlayer
            nextPlayer.setOnReady { nextPlayer.play() }
        }
    }

    fun play() = Platform.runLater { mediaPlayer?.play() }
    fun pause() = Platform.runLater { mediaPlayer?.pause() }
    fun stop() = Platform.runLater { mediaPlayer?.stop() }

    fun release() {
        Platform.runLater {
            mediaPlayer?.dispose()
            mediaPlayer = null
        }
    }
}

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "DRAXZIX Player") {
        val player = remember { DesktopMediaController() }
        DisposableEffect(player) { onDispose { player.release() } }
        MaterialTheme(colorScheme = darkColorScheme(
            primary = Blue, background = Eclipse, surface = Panel,
            onPrimary = Color.White, onBackground = Color.White, onSurface = Color.White
        )) {
            DesktopPlayer(player)
        }
    }
}

@Composable
private fun DesktopPlayer(player: DesktopMediaController) {
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var playing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Ready when you are. Open a video to begin.") }

    Column(
        modifier = Modifier.fillMaxSize().background(Eclipse).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("DRAXZIX", color = Color.White, fontSize = 25.sp)
                Text("PLAYER  •  ECLIPSE DESKTOP", color = Blue, fontSize = 11.sp)
            }
            Text("V1.1.0", color = Muted, fontSize = 12.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("HOME", color = Blue, fontSize = 12.sp)
            Text("DISCOVER", color = Muted, fontSize = 12.sp)
            Text("PLUGINS", color = Muted, fontSize = 12.sp)
            Text("SETTINGS", color = Muted, fontSize = 12.sp)
        }
        Surface(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            color = Color.Black,
            shape = RoundedCornerShape(18.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                SwingPanel(factory = { player.panel }, modifier = Modifier.fillMaxSize())
                if (selectedFile == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("YOUR MEDIA, YOUR SPACE", color = Color.White, fontSize = 19.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Open a local video to start watching", color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = {
                val chooser = JFileChooser().apply {
                    dialogTitle = "Open media"
                    fileFilter = FileNameExtensionFilter(
                        "Video and audio files",
                        "mp4", "m4v", "mov", "mp3", "wav"
                    )
                }
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    selectedFile = chooser.selectedFile
                    player.open(chooser.selectedFile)
                    playing = true
                    status = "Opening ${chooser.selectedFile.name}"
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Blue)) { Text("OPEN FILE") }

            Button(onClick = {
                if (playing) {
                    player.pause()
                    playing = false
                    status = "Paused"
                } else if (selectedFile != null) {
                    player.play()
                    playing = true
                    status = "Playing ${selectedFile!!.name}"
                }
            }, enabled = selectedFile != null) { Text(if (playing) "PAUSE" else "PLAY") }

            Button(onClick = {
                player.stop()
                playing = false
                status = "Playback stopped"
            }, enabled = selectedFile != null) { Text("STOP") }

            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(selectedFile?.name ?: "No media selected", color = Color.White, fontSize = 12.sp)
                Text(status, color = Muted, fontSize = 11.sp)
            }
        }
    }
}
