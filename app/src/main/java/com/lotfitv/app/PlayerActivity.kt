
package com.lotfi.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@UnstableApi
class PlayerActivity : ComponentActivity() {

    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val channelName =
            intent.getStringExtra("CHANNEL_NAME") ?: "القناة"

        val channelUrl =
            intent.getStringExtra("CHANNEL_URL") ?: ""

        player = ExoPlayer.Builder(this).build()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFE31B2B),
                    background = Color.Black,
                    surface = Color(0xFF19191E)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF19191E))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = channelName,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(onClick = { finish() }) {
                            Text("إغلاق", color = Color.Red)
                        }
                    }

                    AndroidView(
                        factory = { context ->
                            PlayerView(context).apply {
                                player = this@PlayerActivity.player
                                useController = true
                                controllerAutoShow = true
                                setShowBuffering(
                                    PlayerView.SHOW_BUFFERING_WHEN_PLAYING
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    Text(
                        text = "مشغّل LOTFI TV",
                        color = Color.LightGray,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (channelUrl.startsWith("https://") ||
            channelUrl.startsWith("http://")) {

            player?.apply {
                setMediaItem(MediaItem.fromUri(channelUrl))
                prepare()
                playWhenReady = true
            }
        }
    }

    override fun onStop() {
        player?.pause()
        super.onStop()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
