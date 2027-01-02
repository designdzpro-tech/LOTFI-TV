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
import android.widget.ScrollView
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
import kotlin.math.abs

class PlayerActivity : ComponentActivity() {

    private var exoPlayer: ExoPlayer? = null

    private lateinit var root: FrameLayout
    private lateinit var playerView: PlayerView
    private lateinit var sidebar: LinearLayout
    private lateinit var sidebarContent: LinearLayout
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
    private var playerGeneration = 0

    private var touchStartX = 0f
    private var touchStartY = 0f

    private var retryRunnable: Runnable? = null

    private val hideSidebarRunnable = Runnable {
        hideSidebar()
    }

    private val hideControlsRunnable = Runnable {
        if (::controls.isInitialized) {
            controls.visibility = View.GONE
            controlsVisible = false
        }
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

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        enterFullscreen()

        currentChannelName =
            intent.getStringExtra(EXTRA_CHANNEL_NAME) ?: "القناة"

        currentStreamId =
            intent.getIntExtra(EXTRA_STREAM_ID, -1)

        currentQuality =
            intent.getStringExtra(EXTRA_CHANNEL_QUALITY) ?: ""

        channelNames =
            intent.getStringArrayExtra(EXTRA_CHANNEL_NAMES)
                ?: emptyArray()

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
                WindowInsetsControllerCompat
                    .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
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

        // معالجة الإيماءات من مساحة الفيديو فقط.
        playerView.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    touchStartX = event.x
                    touchStartY = event.y
                    true
                }

                MotionEvent.ACTION_UP -> {

                    val distanceX = event.x - touchStartX
                    val distanceY = event.y - touchStartY

                    if (
                        abs(distanceX) > 80 &&
                        abs(distanceX) > abs(distanceY)
                    ) {
                        if (distanceX > 0 && !sidebarVisible) {
                            showSidebar()
                        } else if (
                            distanceX < 0 && sidebarVisible
                        ) {
                            hideSidebar()
                        }
                    } else if (
                        abs(distanceX) < 30 &&
                        abs(distanceY) < 30
                    ) {
                        toggleControls()
                    }

                    true
                }

                MotionEvent.ACTION_CANCEL -> true
                else -> true
            }
        }

        scheduleControlsHide()
    }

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

        val scrollView = ScrollView(this)

        sidebarContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scrollView.addView(sidebarContent)

        sidebar.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val width =
            (resources.displayMetrics.widthPixels * 0.75f).toInt()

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

        sidebarContent.removeAllViews()

        if (channelNames.isEmpty() || streamIds.isEmpty()) {

            val message = TextView(this).apply {
                text = "قائمة التبديل غير متاحة حالياً"
                setTextColor(0xFFFFFFFF.toInt())
                gravity = Gravity.CENTER
                setPadding(8, 20, 8, 20)
            }

            sidebarContent.addView(message)
            return
        }

        channelNames.forEachIndexed { index, name ->

            if (index >= streamIds.size) {
                return@forEachIndexed
            }

            val id = streamIds[index]

            if (id <= 0) {
                return@forEachIndexed
            }

            val button = Button(this).apply {

                text = if (id == currentStreamId) {
                    "▶ $name"
                } else {
                    name
                }

                isAllCaps = false

                setOnClickListener {

                    if (id != currentStreamId) {

                        currentChannelName = name
                        currentStreamId = id

                        currentQuality =
                            qualityLabels.getOrNull(index) ?: ""

                        channelTitle.text = buildChannelTitle()

                        retryCount = 0

                        initializePlayer()
                        rebuildSidebar()
                    }

                    hideSidebar()
                    showControls()
                }
            }

            sidebarContent.addView(
                button,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }

    private fun showSidebar() {

        rebuildSidebar()

        sidebar.visibility = View.VISIBLE
        sidebarVisible = true

        handler.removeCallbacks(hideSidebarRunnable)
        handler.postDelayed(hideSidebarRunnable, 10000)
    }

    private fun hideSidebar() {

        if (!::sidebar.isInitialized) return

        sidebar.visibility = View.GONE
        sidebarVisible = false

        handler.removeCallbacks(hideSidebarRunnable)
    }

    private fun createControls() {

        controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0x99000000.toInt())
        }

        channelTitle = TextView(this).apply {
            text = buildChannelTitle()
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(4, 4, 4, 10)
        }

        controls.addView(channelTitle)

        val buttonScroll = ScrollView(this)

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val playButton = Button(this).apply {
            text = "تشغيل / إيقاف"
            isAllCaps = false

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
            isAllCaps = false

            setOnClickListener {
                retryCount = 0
                initializePlayer()
                scheduleControlsHide()
            }
        }

        val channelsButton = Button(this).apply {
            text = "القنوات"
            isAllCaps = false

            setOnClickListener {
                showSidebar()
            }
        }

        val backButton = Button(this).apply {
            text = "رجوع"
            isAllCaps = false

            setOnClickListener {
                finish()
            }
        }

        buttons.addView(playButton)
        buttons.addView(retryButton)
        buttons.addView(channelsButton)
        buttons.addView(backButton)

        buttonScroll.addView(buttons)

        controls.addView(
            buttonScroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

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
                audioManager.getStreamMaxVolume(
                    AudioManager.STREAM_MUSIC
                )

            val currentVolume =
                audioManager.getStreamVolume(
                    AudioManager.STREAM_MUSIC
                )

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
                    ) {
                        handler.removeCallbacks(
                            hideControlsRunnable
                        )
                    }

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

    private fun buildChannelTitle(): String {
        return if (currentQuality.isNotBlank()) {
            "$currentChannelName - $currentQuality"
        } else {
            currentChannelName
        }
    }

    private fun showControls() {

        controlsVisible = true
        controls.visibility = View.VISIBLE

        scheduleControlsHide()
    }

    private fun toggleControls() {

        controlsVisible = !controlsVisible

        controls.visibility =
            if (controlsVisible) View.VISIBLE else View.GONE

        if (controlsVisible) {
            scheduleControlsHide()
        } else {
            handler.removeCallbacks(hideControlsRunnable)
        }
    }

    private fun scheduleControlsHide() {

        handler.removeCallbacks(hideControlsRunnable)

        handler.postDelayed(
            hideControlsRunnable,
            5000
        )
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

        if (
            server.isBlank() ||
            username.isBlank() ||
            password.isBlank() ||
            streamId <= 0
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

        retryRunnable?.let {
            handler.removeCallbacks(it)
        }

        retryRunnable = null

        playerGeneration++
        val generation = playerGeneration

        playerView.player = null

        exoPlayer?.release()
        exoPlayer = null

        val newPlayer = ExoPlayer.Builder(this).build()

        exoPlayer = newPlayer
        playerView.player = newPlayer

        newPlayer.addListener(
            object : Player.Listener {

                override fun onPlayerError(
                    error: PlaybackException
                ) {

                    if (generation != playerGeneration) {
                        return
                    }

                    showError(
                        "تعذر تشغيل البث: ${error.errorCodeName}"
                    )

                    scheduleRetry(newPlayer, generation)
                }
            }
        )

        newPlayer.setMediaItem(
            MediaItem.fromUri(Uri.parse(streamUrl))
        )

        newPlayer.prepare()
        newPlayer.playWhenReady = true
    }

    private fun scheduleRetry(
        player: ExoPlayer,
        generation: Int
    ) {

        if (retryCount >= 3) {
            showError("تعذّر تشغيل القناة بعد عدة محاولات")
            return
        }

        retryCount++

        retryRunnable?.let {
            handler.removeCallbacks(it)
        }

        val runnable = Runnable {

            if (
                !isFinishing &&
                !isDestroyed &&
                generation == playerGeneration &&
                exoPlayer === player
            ) {
                player.prepare()
                player.playWhenReady = true
            }
        }

        retryRunnable = runnable

        handler.postDelayed(runnable, 3000)
    }

    private fun showError(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onStop() {
        exoPlayer?.playWhenReady = false
        super.onStop()
    }

    override fun onDestroy() {

        handler.removeCallbacksAndMessages(null)

        retryRunnable = null

        if (::playerView.isInitialized) {
            playerView.player = null
        }

        exoPlayer?.release()
        exoPlayer = null

        window.clearFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        super.onDestroy()
    }
}
