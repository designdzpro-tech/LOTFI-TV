package com.lotfi.tv


import androidx.compose.foundation.horizontalScroll
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

data class TvChannel(
    val name: String,
    val category: String,
    val url: String,
    val description: String
)

private val categories = listOf(
    "القرآن الكريم",
    "الإسلامية",
    "الأخبار",
    "الوثائقيات",
    "beIN SPORTS",
    "الرياضة العالمية",
    "الإعدادات"
)

private val channels = listOf(
    TvChannel(
        "قناة القرآن الكريم - مكة",
        "القرآن الكريم",
        "https://www.aloula.sa/ar/live/qurantv",
        "البث الرسمي من المسجد الحرام"
    ),
    TvChannel(
        "قناة السنة النبوية - المدينة",
        "القرآن الكريم",
        "https://www.aloula.sa/ar/live/sunnatvsa",
        "البث الرسمي من المسجد النبوي"
    ),
    TvChannel(
        "قناة اقرأ",
        "الإسلامية",
        "https://iqraa.com/",
        "الموقع الرسمي لقناة اقرأ"
    ),
    TvChannel(
        "الجزيرة مباشر",
        "الأخبار",
        "https://www.aljazeera.net/live",
        "البث والأخبار من شبكة الجزيرة"
    ),
    TvChannel(
        "فرانس 24 العربية",
        "الأخبار",
        "https://www.france24.com/ar/",
        "المصدر الرسمي"
    ),
    TvChannel(
        "سكاي نيوز عربية",
        "الأخبار",
        "https://www.skynewsarabia.com/",
        "المصدر الرسمي"
    ),
    TvChannel(
        "الجزيرة الوثائقية",
        "الوثائقيات",
        "https://doc.aljazeera.net/",
        "برامج وثائقية متنوعة"
    ),
    TvChannel(
        "NASA+",
        "الوثائقيات",
        "https://plus.nasa.gov/live/",
        "برامج علمية واستكشاف الفضاء"
    ),
    TvChannel(
        "beIN SPORTS XTRA",
        "beIN SPORTS",
        "https://www.beinsportsxtra.com/",
        "المصدر الرسمي - حسب التوفر الجغرافي"
    ),
    TvChannel(
        "beIN SPORTS",
        "beIN SPORTS",
        "https://www.bein.com/",
        "المنصة الرسمية - قد تتطلب اشتراكاً"
    ),
    TvChannel(
        "FIFA+",
        "الرياضة العالمية",
        "https://www.plus.fifa.com/",
        "محتوى رياضي رسمي حسب التوفر"
    ),
    TvChannel(
        "Olympics",
        "الرياضة العالمية",
        "https://olympics.com/",
        "المصدر الأولمبي الرسمي"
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
fun ChannelHome() {

    val context = LocalContext.current

    var selected by remember {
        mutableStateOf(categories.first())
    }

    var search by remember {
        mutableStateOf("")
    }

    val displayed = channels.filter {
        it.category == selected &&
        (it.name.contains(search, true) ||
         it.description.contains(search, true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {

        Text(
            "LOTFI TV",
            color = red,
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(vertical = 18.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    androidx.compose.foundation.rememberScrollState()
                ),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selected == category,
                    onClick = {
                        selected = category
                        search = ""
                    },
                    label = { Text(category) }
                )
            }
        }

        Text(
            selected,
            color = white,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp)
        )

        if (selected == "الإعدادات") {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "فلترة المحتوى الممنوع مفعّلة",
                    color = Color(0xFF55C98A),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "الفئات المستبعدة:",
                    color = white
                )

                listOf(
                    "قنوات الأفلام",
                    "قنوات البالغين",
                    "قنوات القمار",
                    "قنوات الموسيقى والأغاني"
                ).forEach {
                    Text("• $it", color = grey)
                }

                Text(
                    "مصادر القنوات الرسمية قد تختلف في التوفر حسب البلد وحقوق البث.",
                    color = grey
                )
            }

        } else {

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("البحث عن قناة") }
            )

            if (displayed.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "لا توجد قنوات في هذه الفئة",
                        color = grey
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(displayed) { channel ->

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
                                    "مصدر رسمي",
                                    color = red,
                                    fontSize = 12.sp
                                )

                                Text(
                                    channel.name,
                                    color = white,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )

                                Text(
                                    channel.description,
                                    color = grey
                                )

                                Button(
                                    onClick = {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(channel.url)
                                        )
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.padding(top = 12.dp)
                                ) {
                                    Text("فتح القناة")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
