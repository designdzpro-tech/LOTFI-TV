package com.lotfi.tv

import android.content.Context
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.net.URLEncoder

class PlayerActivity : ComponentActivity() {

    private var exoPlayer: ExoPlayer? = null

    private lateinit var root: FrameLayout
    private lateinit var playerView: PlayerView
    private lateinit var sidebar: LinearLayout
    private lateinit var controls: LinearLayout
    private lateinit var channelTitle: TextView

    private val handler = Handler(Looper.getMainLooper())

    private var currentStreamId = -1
    private var currentChannelName = "القناة"
    private var currentQuality = ""

    private var channelNames = emptyArray<String>()
    private var streamIds = emptyArray<Int>()
    private var qualityLabels = emptyArray<String>()

    private var sidebarVisible = false
    private var controlsVisible = true
    private var retryCount = 0

    private val hideSidebarRunnable = Runnable {
        hideSidebar()
    }

    private val hideControlsRunnable = Runnable {
        controls.visibility = View.GONE
        controlsVisible = false
    }

    companion object {
        const val PREFS_NAME = "lotfi_tv_settings"
        const val KEY_SERVER = "iptv_server"
        const val KEY_USERNAME = "iptv_username"
        const val KEY_PASSWORD = "iptv_password"

        const val EXTRA_CHANNEL_NAME = "CHANNEL_NAME"
        const val EXTRA_STREAM_ID = "STREAM_ID"
        const val EXTRA_CHANNEL_QUALITY = "CHANNEL_QUALITY"

        const val EXTRA_CHANNEL_NAMES = "CHANNEL_NAMES"
        const val EXTRA_STREAM_IDS = "CHANNEL_STREAM_IDS"
        const val EXTRA_QUALITY_LABELS = "CHANNEL_QUALITY_LABELS"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enterFullscreen()

        currentChannelName =
            intent.getStringExtra(EXTRA_CHANNEL_NAME) ?: "القناة"

        currentStreamId =
            intent.getIntExtra(EXTRA_STREAM_ID, -1)

        currentQuality =
            intent.getStringExtra(EXTRA_CHANNEL_QUALITY) ?: ""

        channelNames =
            intent.getStringArrayExtra(EXTRA_CHANNEL_NAMES) ?: emptyArray()

        streamIds =
            intent.getIntArrayExtra(EXTRA_STREAM_IDS)
                ?.toTypedArray() ?: emptyArray()

        qualityLabels =
            intent.getStringArrayExtra(EXTRA_QUALITY_LABELS)
                ?: emptyArray()

        if (currentStreamId <= 0) {
            showError("معرّف البث غير صالح")
            finish()
            return
        }

        createPlayerInterface()
        initializePlayer()
    }

    private fun enterFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun createPlayerInterface() {

        root = FrameLayout(this).apply {
            setBackgroundColor(0xFF000000.toInt())
        }

        playerView = PlayerView(this).apply {
            useController = false
            keepScreenOn = true
        }

        root.addView(
            playerView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        createSidebar()
        createControls()

        setContentView(root)

        root.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    touchStartX = event.x
                    true
                }

                MotionEvent.ACTION_UP -> {

                    val distance = event.x - touchStartX

                    if (distance < -80 && sidebarVisible) {
                        hideSidebar()
                    } else if (distance > 80 && !sidebarVisible) {
                        showSidebar()
                    } else {
                        toggleControls()
                    }

                    true
                }

                else -> true
            }
        }

        scheduleControlsHide()
    }

    private var touchStartX = 0f

    private fun createSidebar() {

        sidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 16, 12, 16)
            setBackgroundColor(0xEE17171B.toInt())
            visibility = View.GONE
        }

        val title = TextView(this).apply {
            text = "قائمة القنوات"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 16)
        }

        sidebar.addView(title)

        val closeButton = Button(this).apply {
            text = "إخفاء القائمة"
            setOnClickListener {
                hideSidebar()
            }
        }

        sidebar.addView(closeButton)

        val width = (resources.displayMetrics.widthPixels * 0.72f).toInt()

        root.addView(
            sidebar,
            FrameLayout.LayoutParams(
                width,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.END
            )
        )
    }

    private fun rebuildSidebar() {

        while (sidebar.childCount > 2) {
            sidebar.removeViewAt(2)
        }

        if (channelNames.isEmpty() ||
            streamIds.isEmpty()
        ) {
            val message = TextView(this).apply {
                text = "قائمة التبديل غير متاحة حالياً"
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER
                setPadding(8, 20, 8, 20)
            }

            sidebar.addView(message)
            return
        }

        channelNames.forEachIndexed { index, name ->

            if (index >= streamIds.size) return@forEachIndexed

            val id = streamIds[index]

            val button = Button(this).apply {
                text = if (id == currentStreamId) {
                    "▶ $name"
                } else {
                    name
                }

                setOnClickListener {
                    if (id > 0 && id != currentStreamId) {
                        currentChannelName = name
                        currentStreamId = id

                        currentQuality =
                            qualityLabels.getOrNull(index) ?: ""

                        channelTitle.text = currentChannelName

                        initializePlayer()
                    }

                    scheduleSidebarHide()
                }
            }

            sidebar.addView(button)
        }
    }

    private fun showSidebar() {

        rebuildSidebar()

        sidebar.visibility = View.VISIBLE
        sidebarVisible = true

        scheduleSidebarHide()
    }

    private fun hideSidebar() {

        sidebar.visibility = View.GONE
        sidebarVisible = false

        handler.removeCallbacks(hideSidebarRunnable)
    }

    private fun scheduleSidebarHide() {
        handler.removeCallbacks(hideSidebarRunnable)
        handler.postDelayed(hideSidebarRunnable, 5000)
    }

    private fun createControls() {

        controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0x99000000.toInt())
        }

        channelTitle = TextView(this).apply {
            text = currentChannelName
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }

        controls.addView(channelTitle)

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val playButton = Button(this).apply {
            text = "تشغيل / إيقاف"
            setOnClickListener {
                exoPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.pause()
                    } else {
                        player.play()
                    }
                }
                scheduleControlsHide()
            }
        }

        val retryButton = Button(this).apply {
            text = "إعادة المحاولة"
            setOnClickListener {
                retryCount = 0
                initializePlayer()
            }
        }

        val channelsButton = Button(this).apply {
            text = "القنوات"
            setOnClickListener {
                showSidebar()
            }
        }

        val minimizeButton = Button(this).apply {
            text = "رجوع"
            setOnClickListener {
                finish()
            }
        }

        buttons.addView(playButton)
        buttons.addView(retryButton)
        buttons.addView(channelsButton)
        buttons.addView(minimizeButton)

        controls.addView(buttons)

        val volumeLabel = TextView(this).apply {
            text = "مستوى الصوت"
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        controls.addView(volumeLabel)

        val volumeSeekBar = SeekBar(this).apply {

            max = 100

            val audioManager =
                getSystemService(Context.AUDIO_SERVICE) as AudioManager

            val maxVolume =
                audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

            val currentVolume =
                audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

            progress =
                if (maxVolume > 0) {
                    currentVolume * 100 / maxVolume
                } else {
                    50
                }

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {

                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        if (fromUser) {
                            val volume =
                                maxVolume * progress / 100

                            audioManager.setStreamVolume(
                                AudioManager.STREAM_MUSIC,
                                volume,
                                0
                            )
                        }
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {
                        scheduleControlsHide()
                    }
                }
            )
        }

        controls.addView(volumeSeekBar)

        root.addView(
            controls,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            )
        )
    }

    private fun toggleControls() {

        controlsVisible = !controlsVisible

        controls.visibility =
            if (controlsVisible) View.VISIBLE else View.GONE

        if (controlsVisible) {
            scheduleControlsHide()
        }
    }

    private fun scheduleControlsHide() {
        handler.removeCallbacks(hideControlsRunnable)
        handler.postDelayed(hideControlsRunnable, 5000)
    }

    private fun buildStreamUrl(streamId: Int): String? {

        val prefs =
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        val server =
            prefs.getString(KEY_SERVER, null)
                ?.trim()
                ?.trimEnd('/')
                ?: return null

        val username =
            prefs.getString(KEY_USERNAME, null)
                ?.trim()
                ?: return null

        val password =
            prefs.getString(KEY_PASSWORD, null)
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

    private fun initializePlayer() {

        val streamUrl = buildStreamUrl(currentStreamId)

        if (streamUrl == null) {
            showError("تحقق من بيانات اتصال IPTV")
            return
        }

        exoPlayer?.release()
        exoPlayer = null

        exoPlayer = ExoPlayer.Builder(this).build().also { player ->

            playerView.player = player

            player.addListener(
                object : Player.Listener {

                    override fun onPlayerError(
                        error: PlaybackException
                    ) {
                        showError(
                            "تعذر تشغيل البث: ${error.errorCodeName}"
                        )

                        if (retryCount < 3) {
                            retryCount++

                            handler.postDelayed({
                                if (!isFinishing) {
                                    player.prepare()
                                    player.play()
                                }
                            }, 3000)
                        }
                    }

                    override fun onPlaybackStateChanged(
                        playbackState: Int
                    ) {
                        if (playbackState == Player.STATE_READY) {
                            retryCount = 0
                        }
                    }
                }
            )

            player.setMediaItem(
                MediaItem.fromUri(Uri.parse(streamUrl))
            )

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

        handler.removeCallbacksAndMessages(null)

        playerView.player = null

        exoPlayer?.release()
        exoPlayer = null

        window.clearFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        super.onDestroy()
    }
}
