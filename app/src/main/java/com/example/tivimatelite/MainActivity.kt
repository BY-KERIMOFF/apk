package com.example.tivimatelite

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.tivimatelite.data.M3uParser
import com.example.tivimatelite.model.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                TiviMateLiteScreen()
            }
        }
    }
}

@Composable
private fun TiviMateLiteScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val channels = remember { mutableStateListOf<Channel>() }
    var playlistUrl by remember {
        mutableStateOf("https://iptv-org.github.io/iptv/index.m3u")
    }
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = playlistUrl,
            onValueChange = { playlistUrl = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("M3U URL") },
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                scope.launch {
                    try {
                        val playlistText = withContext(Dispatchers.IO) {
                            URL(playlistUrl).readText()
                        }
                        val parsed = M3uParser.parse(playlistText)
                        channels.clear()
                        channels.addAll(parsed.take(200))
                        Toast.makeText(
                            context,
                            "${parsed.size} kanal tapildi",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Playlist yuklenmedi: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }) {
                Text("Playlist yukle")
            }

            Text(
                text = "Kanal sayi: ${channels.size}",
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = true
                }
            },
            update = { view ->
                view.player = player
            }
        )

        HorizontalDivider()

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(channels) { channel ->
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        selectedChannel = channel
                        player.setMediaItem(MediaItem.fromUri(channel.url))
                        player.prepare()
                        player.play()
                    }
                ) {
                    Text(channel.name)
                }
            }
        }

        selectedChannel?.let {
            Text(
                text = "Secilen: ${it.name}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
