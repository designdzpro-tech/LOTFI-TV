package com.lotfi.tv

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.net.URLEncoder

class PlayerActivity : ComponentActivity() {

    private var exoPlayer: ExoPlayer? = null
    private lateinit var playerView: PlayerView

    companion object {
        const val PREFS_NAME = "lotfi_tv_settings"
        const val KEY_SERVER = "iptv_server"
        const val KEY_USERNAME = "iptv_username"
        const val KEY_PASSWORD = "iptv_password"

        const val EXTRA_CHANNEL_NAME = "CHANNEL_NAME"
        const val EXTRA_STREAM_ID = "STREAM_ID"
        const val EXTRA_CHANNEL_QUALITY = "CHANNEL_QUALITY"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        playerView = PlayerView(this)
        playerView.useController = true
        playerView.keepScreenOn = true
        playerView.visibility = View.VISIBLE

        setContentView(playerView)

        val channelName =
            intent.getStringExtra(EXTRA_CHANNEL_NAME) ?: "القناة"

        val streamId =
            intent.getIntExtra(EXTRA_STREAM_ID, -1)

        if (streamId <= 0) {
            showError("معرّف البث غير صالح")
            return
        }

        val streamUrl = buildStreamUrl(streamId)

        if (streamUrl == null) {
            showError("يرجى ضبط بيانات اتصال IPTV أولاً")
            return
        }

        title = channelName
        initializePlayer(streamUrl)
    }

    private fun buildStreamUrl(streamId: Int): String? {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        val server = prefs.getString(KEY_SERVER, null)
            ?.trim()
            ?.trimEnd('/')
            ?: return null

        val username = prefs.getString(KEY_USERNAME, null)
            ?.trim()
            ?: return null

        val password = prefs.getString(KEY_PASSWORD, null)
            ?: return null

        if (server.isBlank() ||
            username.isBlank() ||
            password.isBlank()
        ) {
            return null
        }

        val encodedUsername =
            URLEncoder.encode(username, "UTF-8")

        val encodedPassword =
            URLEncoder.encode(password, "UTF-8")

        return "$server/live/$encodedUsername/$encodedPassword/$streamId.m3u8"
    }

    private fun initializePlayer(streamUrl: String) {
        exoPlayer = ExoPlayer.Builder(this).build().also { player ->

            playerView.player = player

            player.addListener(object : Player.Listener {

                override fun onPlayerError(error: PlaybackException) {
                    showError(
                        "تعذر تشغيل البث: ${error.errorCodeName}"
                    )
                }
            })

            val mediaItem = MediaItem.fromUri(
                Uri.parse(streamUrl)
            )

            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true
        }
    }

    private fun showError(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onStart() {
        super.onStart()
        exoPlayer?.playWhenReady = true
    }

    override fun onStop() {
        exoPlayer?.playWhenReady = false
        super.onStop()
    }

    override fun onDestroy() {
        playerView.player = null
        exoPlayer?.release()
        exoPlayer = null
        super.onDestroy()
    }
}
