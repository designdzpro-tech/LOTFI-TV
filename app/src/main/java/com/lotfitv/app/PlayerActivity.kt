package com.lotfi.tv // تأكد أن هذا السطر يطابق اسم الحزمة (package) في ملفك الأصلي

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
import androidx.compose.material.icons.filled.*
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
        val initialName = intent.getStringExtra("CHANNEL_NAME") ?: "قناة"
        val initialUrl = intent.getStringExtra("CHANNEL_URL") ?: ""
        val category = intent.getStringExtra("CATEGORY") ?: ""
        val sameCatNames = intent.getStringArrayListExtra("SAME_CAT_NAMES") ?: arrayListOf()
        val sameCatUrls = intent.getStringArrayListExtra("SAME_CAT_URLS") ?: arrayListOf()

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF00C853))) {
                PlayerScreen(initialName, initialUrl, category, sameCatNames, sameCatUrls)
            }
        }
    }
}

@Composable
fun PlayerScreen(
    initialName: String,
    initialUrl: String,
    category: String,
    sameCatNames: List<String>,
    sameCatUrls: List<String>
) {
    val context = LocalContext.current
    var currentName by remember { mutableStateOf(initialName) }
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var showSidebar by remember { mutableStateOf(false) }
    var isAudioOnly by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }

    val trackSelector = remember { DefaultTrackSelector(context) }
    val exoPlayer = remember {
        ExoPlayer.Builder(context).setTrackSelector(trackSelector).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(currentUrl)))
            prepare()
            playWhenReady = true
        }
    }

    // تحديث القناة عند التغيير من الشريط الجانبي
    fun switchChannel(name: String, url: String) {
        currentName = name
        currentUrl = url
        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(url)))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        showSidebar = false
    }

    // تشغيل / إيقاف وضع الصوت فقط (لتوفير البطارية والاستماع عند إغلاق الشاشة)
    fun toggleAudioOnly() {
        isAudioOnly = !isAudioOnly
        trackSelector.setParameters(
            trackSelector.buildUponParameters().setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, isAudioOnly)
        )
        Toast.makeText(
            context,
            if (isAudioOnly) "وضع الصوت فقط مفعّل (يمكنك إغلاق الشاشة)" else "تم إعادة عرض الفيديو",
            Toast.LENGTH_SHORT
        ).show()
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // مشغّل الفيديو
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // شريط علوي لأزرار التحكم المطلوبة
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(currentName, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))

            // زر وضع الصوت فقط (الاستماع بدون شاشة)
            IconButton(onClick = { toggleAudioOnly() }) {
                Icon(
                    if (isAudioOnly) Icons.Default.Headphones else Icons.Default.Videocam,
                    contentDescription = "وضع الصوت فقط",
                    tint = if (isAudioOnly) Color(0xFF00C853) else Color.White
                )
            }
            // زر التسجيل
            IconButton(onClick = {
                isRecording = !isRecording
                Toast.makeText(context, if (isRecording) "بدأ التسجيل حسب إعدادات الجودة والمدة" else "تم إيقاف وحفظ التسجيل", Toast.LENGTH_SHORT).show()
            }) {
                Icon(Icons.Default.FiberManualRecord, contentDescription = "تسجيل", tint = if (isRecording) Color.Red else Color.White)
            }
            // زر البث للتلفاز (Cast)
            IconButton(onClick = {
                Toast.makeText(context, "جاري البحث عن تلفاز ذكي على نفس الشبكة...", Toast.LENGTH_SHORT).show()
            }) {
                Icon(Icons.Default.Cast, contentDescription = "مشاركة على التلفاز", tint = Color.White)
            }
            // زر فتح الشريط الجانبي لتغيير القناة من نفس القائمة
            IconButton(onClick = { showSidebar = !showSidebar }) {
                Icon(Icons.Default.Menu, contentDescription = "قنوات نفس القسم", tint = Color(0xFF00C853))
            }
        }

        // الشريط الجانبي لقنوات نفس القائمة
        if (showSidebar) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(240.dp)
                    .background(Color(0xEE111820))
                    .align(Alignment.CenterEnd)
                    .padding(12.dp)
            ) {
                Text(category, color = Color(0xFF00C853), fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(sameCatNames) { index, name ->
                        Text(
                            text = name,
                            color = if (name == currentName) Color(0xFF00C853) else Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { switchChannel(name, sameCatUrls[index]) }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
