
package com.lotfi.tv

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView

class PlayerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val channelName =
            intent.getStringExtra("CHANNEL_NAME") ?: "قناة"

        val channelUrl =
            intent.getStringExtra("CHANNEL_URL") ?: ""

        val category =
            intent.getStringExtra("CATEGORY") ?: ""

        val channelNames =
            intent.getStringArrayListExtra("SAME_CAT_NAMES")
                ?: arrayListOf()

        val channelUrls =
            intent.getStringArrayListExtra("SAME_CAT_URLS")
                ?: arrayListOf()

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF00C853)
                )
            ) {
                PlayerScreen(
                    initialName = channelName,
                    initialUrl = channelUrl,
                    category = category,
                    sameCatNames = channelNames,
                    sameCatUrls = channelUrls
                )
            }
        }
    }
}

@Composable
fun PlayerScreen(
    initialName: String = "",
    initialUrl: String = "",
    category: String = "",
    sameCatNames: List<String> = emptyList(),
    sameCatUrls: List<String> = emptyList()
) {
    val context = LocalContext.current

    var currentName by remember {
        mutableStateOf(initialName)
    }

    var showSidebar by remember {
        mutableStateOf(false)
    }

    var isAudioOnly by remember {
        mutableStateOf(false)
    }

    val trackSelector = remember {
        DefaultTrackSelector(context)
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .build()
            .apply {
                if (initialUrl.isNotBlank()) {
                    setMediaItem(
                        MediaItem.fromUri(Uri.parse(initialUrl))
                    )
                    prepare()
                    playWhenReady = true
                }
            }
    }

    fun switchChannel(name: String, url: String) {
        if (url.isBlank()) {
            Toast.makeText(
                context,
                "رابط القناة غير صالح",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        currentName = name

        exoPlayer.setMediaItem(
            MediaItem.fromUri(Uri.parse(url))
        )

        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        showSidebar = false
    }

    fun toggleAudioOnly() {
        isAudioOnly = !isAudioOnly

        trackSelector.setParameters(
            trackSelector.buildUponParameters()
                .setTrackTypeDisabled(
                    C.TRACK_TYPE_VIDEO,
                    isAudioOnly
                )
        )

        Toast.makeText(
            context,
            if (isAudioOnly)
                "تم تفعيل وضع الصوت فقط"
            else
                "تمت إعادة عرض الفيديو",
            Toast.LENGTH_SHORT
        ).show()
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.Black.copy(alpha = 0.75f)
                )
                .padding(6.dp)
                .align(Alignment.TopCenter),

            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = currentName,
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = { toggleAudioOnly() }
            ) {
                Icon(
                    imageVector =
                        if (isAudioOnly)
                            Icons.Default.Headphones
                        else
                            Icons.Default.Videocam,
                    contentDescription = "وضع الصوت فقط",
                    tint = Color(0xFF00C853)
                )
            }

            IconButton(
                onClick = {
                    Toast.makeText(
                        context,
                        "التسجيل غير مفعّل بعد",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Icon(
                    Icons.Default.FiberManualRecord,
                    contentDescription = "تسجيل",
                    tint = Color.Red
                )
            }

            IconButton(
                onClick = {
                    Toast.makeText(
                        context,
                        "الإرسال إلى التلفاز غير مفعّل بعد",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Icon(
                    Icons.Default.Cast,
                    contentDescription = "مشاركة على التلفاز",
                    tint = Color.White
                )
            }

            IconButton(
                onClick = {
                    showSidebar = !showSidebar
                }
            ) {
                Icon(
                    Icons.Default.Menu,
                    contentDescription = "قنوات القسم",
                    tint = Color(0xFF00C853)
                )
            }
        }

        if (showSidebar) {

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(240.dp)
                    .background(Color(0xEE111820))
                    .align(Alignment.CenterEnd)
                    .padding(12.dp)
            ) {

                Text(
                    text = category,
                    color = Color(0xFF00C853),
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    itemsIndexed(sameCatNames) { index, name ->

                        Text(
                            text = name,

                            color =
                                if (name == currentName)
                                    Color(0xFF00C853)
                                else
                                    Color.White,

                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val url =
                                        sameCatUrls.getOrNull(index)

                                    if (url != null) {
                                        switchChannel(name, url)
                                    }
                                }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
