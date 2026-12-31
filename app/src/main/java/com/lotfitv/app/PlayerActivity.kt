package com.lotfitv.app

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        val channelName = intent.getStringExtra("CHANNEL_NAME") ?: "LOTFI TV"
        val streamUrl = intent.getStringExtra("STREAM_URL") ?: ""

        findViewById<TextView>(R.id.playerTitle).text = channelName
        val playerView = findViewById<PlayerView>(R.id.playerView)

        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            val mediaItem = MediaItem.fromUri(streamUrl)
            exo.setMediaItem(mediaItem)
            exo.prepare()
            exo.playWhenReady = true
        }

        findViewById<Button>(R.id.btnRecord).setOnClickListener {
            Toast.makeText(this, "تم تفعيل وضع التسجيل (نسخة تجريبية)", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnQuality).setOnClickListener {
            Toast.makeText(this, "تغيير الجودة: FHD / HD / SD", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnCast).setOnClickListener {
            Toast.makeText(this, "مشاركة الشاشة (Cast / DLNA)", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
}
