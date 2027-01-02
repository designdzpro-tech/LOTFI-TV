package com.lotfi.tv

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ChannelQuality(
    val label: String,
    val streamId: String
)

private data class TvChannel(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val qualities: List<ChannelQuality> = emptyList()
)

private val categories = listOf(
    "قنوات القرآن الكريم",
    "القنوات الإسلامية",
    "القنوات الإخبارية",
    "قنوات الأشرطة العلمية والوثائقية",
    "القنوات الرياضية",
    "قنوات beIN SPORTS",
    "الإعدادات"
)

private val channels = listOf(

    TvChannel(
        "quran_1",
        "الشيخ عبد الرحمن السديس",
        "قنوات القرآن الكريم",
        "تلاوات القرآن الكريم",
        listOf(ChannelQuality("البث المتاح", "1362025"))
    ),
    TvChannel(
        "quran_2",
        "الشيخ مشاري العفاسي",
        "قنوات القرآن الكريم",
        "تلاوات القرآن الكريم",
        listOf(ChannelQuality("البث المتاح", "1362015"))
    ),
    TvChannel(
        "quran_3",
        "الشيخ ماهر المعيقلي",
        "قنوات القرآن الكريم",
        "تلاوات القرآن الكريم",
        listOf(ChannelQuality("البث المتاح", "1362043"))
    ),
    TvChannel(
        "quran_4",
        "الشيخ عبد الباسط عبد الصمد",
        "قنوات القرآن الكريم",
        "تلاوات القرآن الكريم",
        listOf(ChannelQuality("البث المتاح", "1362050"))
    ),
    TvChannel(
        "quran_5",
        "الشيخ أحمد العجمي",
        "قنوات القرآن الكريم",
        "تلاوات القرآن الكريم",
        listOf(ChannelQuality("البث المتاح", "1362051"))
    ),

    TvChannel(
        "islamic_1",
        "قناة المجد للقرآن الكريم",
        "القنوات الإسلامية",
        "قناة إسلامية"
    ),
    TvChannel(
        "islamic_2",
        "قناة الرحمة",
        "القنوات الإسلامية",
        "برامج إسلامية"
    ),
    TvChannel(
        "islamic_3",
        "قناة الرسالة",
        "القنوات الإسلامية",
        "برامج إسلامية"
    ),
    TvChannel(
        "islamic_4",
        "قناة اقرأ",
        "القنوات الإسلامية",
        "برامج علمية وإسلامية"
    ),

    TvChannel(
        "news_1",
        "الجزيرة",
        "القنوات الإخبارية",
        "قناة إخبارية",
        listOf(ChannelQuality("FHD", "250187"))
    ),
    TvChannel(
        "news_2",
        "العربية",
        "القنوات الإخبارية",
        "قناة إخبارية",
        listOf(ChannelQuality("البث المتاح", "250185"))
    ),
    TvChannel(
        "news_3",
        "فرانس 24 العربية",
        "القنوات الإخبارية",
        "قناة إخبارية",
        listOf(ChannelQuality("البث المتاح", "250172"))
    ),
    TvChannel(
        "news_4",
        "سكاي نيوز عربية",
        "القنوات الإخبارية",
        "قناة إخبارية",
        listOf(ChannelQuality("البث المتاح", "250181"))
    ),

    TvChannel(
        "doc_1",
        "الجزيرة الوثائقية",
        "قنوات الأشرطة العلمية والوثائقية",
        "برامج وثائقية"
    ),
    TvChannel(
        "doc_2",
        "CGTN Documentary",
        "قنوات الأشرطة العلمية والوثائقية",
        "برامج وثائقية",
        listOf(ChannelQuality("البث المتاح", "250157"))
    ),

    TvChannel(
        "sport_1",
        "قناة الكأس 1",
        "القنوات الرياضية",
        "قناة رياضية",
        listOf(ChannelQuality("HEVC", "584498"))
    ),
    TvChannel(
        "sport_2",
        "قناة الكأس 2",
        "القنوات الرياضية",
        "قناة رياضية",
        listOf(ChannelQuality("HEVC", "584496"))
    ),
    TvChannel(
        "sport_3",
        "قناة الكأس 3",
        "القنوات الرياضية",
        "قناة رياضية",
        listOf(ChannelQuality("HEVC", "1205204"))
    ),
    TvChannel(
        "sport_4",
        "ON TIME SPORTS",
        "القنوات الرياضية",
        "قناة رياضية",
        listOf(ChannelQuality("UHD", "584468"))
    ),
    TvChannel(
        "sport_5",
        "ON TIME SPORTS 2",
        "القنوات الرياضية",
        "قناة رياضية",
        listOf(ChannelQuality("UHD", "584467"))
    ),
    TvChannel(
        "sport_6",
        "دبي الرياضية 1",
        "القنوات الرياضية",
        "قناة رياضية",
        listOf(ChannelQuality("HD", "584486"))
    ),

    // معرّفات beIN تحتاج إلى اختبار قبل اعتمادها.
    TvChannel(
        "bein_1",
        "beIN SPORTS 1",
        "قنوات beIN SPORTS",
        "قناة رياضية",
        listOf(
            ChannelQuality("8K", "1178453"),
            ChannelQuality("SD", "1178433"),
            ChannelQuality("LQ", "1178416")
        )
    ),
    TvChannel(
        "bein_2",
        "beIN SPORTS 2",
        "قنوات beIN SPORTS",
        "قناة رياضية",
        listOf(
            ChannelQuality("8K", "1178452"),
            ChannelQuality("SD", "1178432"),
            ChannelQuality("LQ", "1178415")
        )
    ),
    TvChannel(
        "bein_3",
        "beIN SPORTS 3",
        "قنوات beIN SPORTS",
        "قناة رياضية",
        listOf(
            ChannelQuality("8K", "1178451"),
            ChannelQuality("SD", "1178431"),
            ChannelQuality("LQ", "1178414")
        )
    ),
    TvChannel(
        "bein_xtra_1",
        "beIN SPORTS 1 XTRA",
        "قنوات beIN SPORTS",
        "قناة رياضية إضافية",
        listOf(
            ChannelQuality("8K", "1178444"),
            ChannelQuality("SD", "1178424"),
            ChannelQuality("LQ", "1178407")
        )
    ),
    TvChannel(
        "bein_xtra_2",
        "beIN SPORTS 2 XTRA",
        "قنوات beIN SPORTS",
        "قناة رياضية إضافية",
        listOf(
            ChannelQuality("8K", "1178443"),
            ChannelQuality("SD", "1178423"),
            ChannelQuality("LQ", "1178406")
        )
    ),
    TvChannel(
        "bein_xtra_3",
        "beIN SPORTS 3 XTRA",
        "قنوات beIN SPORTS",
        "قناة رياضية إضافية",
        listOf(
            ChannelQuality("8K", "1178442"),
            ChannelQuality("SD", "1178422"),
            ChannelQuality("LQ", "1178405")
        )
    )
)

private val bg = Color(0xFF0B0B0D)
private val card = Color(0xFF19191E)
private val red = Color(0xFFE31B2B)
private val white = Color(0xFFF5F5F5)
private val grey = Color(0xFFB8B8C0)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = red,
                    background = bg,
                    surface = card
                )
            ) {
                ChannelHome()
            }
        }
    }
}

@Composable
private fun ChannelHome() {

    var selected by remember {
        mutableStateOf(categories.first())
    }

    var search by remember {
        mutableStateOf("")
    }

    val displayed = channels.filter { channel ->
        channel.category == selected &&
            (
                channel.name.contains(search, ignoreCase = true) ||
                channel.description.contains(search, ignoreCase = true)
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {

        Text(
            text = "LOTFI TV",
            color = red,
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(vertical = 18.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selected == category,
                    onClick = {
                        selected = category
                        search = ""
                    },
                    label = {
                        Text(category)
                    }
                )
            }
        }

        Text(
            text = selected,
            color = white,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        if (selected == "الإعدادات") {

            SettingsContent()

        } else {

            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = {
                    Text("البحث عن قناة")
                }
            )

            if (displayed.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد قنوات في هذا القسم",
                        color = grey
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = displayed,
                        key = { it.id }
                    ) { channel ->
                        ChannelCard(channel)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelCard(channel: TvChannel) {

    val context = LocalContext.current

    var selectedQuality by remember(channel.id) {
        mutableStateOf(channel.qualities.firstOrNull())
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = card
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {

            Text(
                text = channel.name,
                color = white,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = channel.description,
                color = grey,
                modifier = Modifier.padding(top = 6.dp)
            )

            if (channel.qualities.isNotEmpty()) {

                Text(
                    text = "جودة الصورة",
                    color = grey,
                    modifier = Modifier.padding(top = 14.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    channel.qualities.forEach { quality ->
                        FilterChip(
                            selected = selectedQuality == quality,
                            onClick = {
                                selectedQuality = quality
                            },
                            label = {
                                Text(quality.label)
                            }
                        )
                    }
                }

                Button(
                    onClick = {

                        val quality = selectedQuality
                            ?: return@Button

                        val streamId =
                            quality.streamId.toIntOrNull()
                                ?: return@Button

                        val categoryChannels = channels.filter {
                            it.category == channel.category &&
                                it.qualities.isNotEmpty()
                        }

                        val channelNames =
                            categoryChannels.map {
                                it.name
                            }.toTypedArray()

                        val channelStreamIds =
                            categoryChannels.map { item ->

                                if (item.id == channel.id) {
                                    streamId
                                } else {
                                    item.qualities.first()
                                        .streamId.toIntOrNull() ?: -1
                                }

                            }.toIntArray()

                        val channelQualityLabels =
                            categoryChannels.map { item ->

                                if (item.id == channel.id) {
                                    quality.label
                                } else {
                                    item.qualities.first().label
                                }

                            }.toTypedArray()

                        val intent = Intent(
                            context,
                            PlayerActivity::class.java
                        ).apply {

                            putExtra(
                                PlayerActivity.EXTRA_CHANNEL_NAME,
                                channel.name
                            )

                            putExtra(
                                PlayerActivity.EXTRA_STREAM_ID,
                                streamId
                            )

                            putExtra(
                                PlayerActivity.EXTRA_CHANNEL_QUALITY,
                                quality.label
                            )

                            putExtra(
                                PlayerActivity.EXTRA_CHANNEL_NAMES,
                                channelNames
                            )

                            putExtra(
                                PlayerActivity.EXTRA_STREAM_IDS,
                                channelStreamIds
                            )

                            putExtra(
                                PlayerActivity.EXTRA_QUALITY_LABELS,
                                channelQualityLabels
                            )
                        }

                        context.startActivity(intent)
                    },
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text("فتح القناة")
                }

            } else {

                Text(
                    text = "مصدر البث غير مضاف حالياً",
                    color = grey,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsContent() {

    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Text(
            text = "إعدادات التطبيق",
            color = white,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Text(
            text = "إدارة القنوات وجودة العرض وإعدادات المشغّل",
            color = grey
        )

        Button(
            onClick = {
                val intent = Intent(
                    context,
                    IPTVSettingsActivity::class.java
                )
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("إعداد اتصال IPTV")
        }
    }
}
