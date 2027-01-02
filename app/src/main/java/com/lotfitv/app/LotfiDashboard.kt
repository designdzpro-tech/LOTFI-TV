
package com.lotfi.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class HomeSection(
    val title: String,
    val icon: ImageVector,
    val subtitle: String
)

private val homeSections = listOf(
    HomeSection("قنوات القرآن الكريم", Icons.Outlined.MenuBook, "التلاوات القرآنية"),
    HomeSection("القنوات الإسلامية", Icons.Outlined.AccountBalance, "المحتوى الإسلامي"),
    HomeSection("القنوات الإخبارية", Icons.Outlined.Newspaper, "آخر الأخبار"),
    HomeSection("القنوات الرياضية", Icons.Outlined.SportsSoccer, "البث الرياضي"),
    HomeSection("قنوات beIN SPORTS", Icons.Outlined.LiveTv, "القنوات الرياضية"),
    HomeSection("قنوات الأشرطة العلمية والوثائقية", Icons.Outlined.Movie, "المعرفة والوثائقيات")
)

private const val HOME_PREFS = "lotfi_home_preferences"
private const val HOME_ITEMS = "selected_home_sections"

@Composable
fun LotfiDashboard(
    onOpenCategory: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalLotfiPalette.current
    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences(
            HOME_PREFS,
            android.content.Context.MODE_PRIVATE
        )
    }

    var selectedItems by remember {
        mutableStateOf(
            preferences.getStringSet(HOME_ITEMS, emptySet())
                ?.toSet() ?: emptySet()
        )
    }

    var showCustomize by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }

    val visibleSections = homeSections.filter {
        selectedItems.contains(it.title)
    }.filter {
        it.title.contains(search, ignoreCase = true)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        palette.surface.copy(alpha = 0.95f),
                        palette.background
                    ),
                    radius = 1100f
                )
            )
    ) {
        val wideLayout = maxWidth >= 700.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 18.dp)
        ) {

            // HEADER

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 15.dp, bottom = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "LOTFI",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        "TV",
                        color = palette.primary,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderButton(
                        Icons.Outlined.Search,
                        "بحث",
                        palette
                    ) {
                        showSearch = !showSearch
                    }

                    HeaderButton(
                        Icons.Outlined.History,
                        "السجل",
                        palette
                    ) {}

                    HeaderButton(
                        Icons.Outlined.Refresh,
                        "تحديث",
                        palette
                    ) {}

                    HeaderButton(
                        Icons.Outlined.Settings,
                        "الإعدادات",
                        palette,
                        onOpenSettings
                    )
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 15.dp),
                    singleLine = true,
                    placeholder = {
                        Text(
                            "ابحث في الأقسام المختارة",
                            color = palette.mutedText
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.primary,
                        unfocusedBorderColor = palette.border,
                        cursorColor = palette.primary,
                        focusedTextColor = palette.text,
                        unfocusedTextColor = palette.text
                    )
                )
            }

            // EMPTY HOME

            if (selectedItems.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(15.dp)
                    ) {

                        Icon(
                            Icons.Outlined.DashboardCustomize,
                            null,
                            tint = palette.primary,
                            modifier = Modifier.size(60.dp)
                        )

                        Text(
                            "شاشتك الرئيسية بانتظار اختياراتك",
                            color = palette.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "أضف الأقسام التي تريد ظهورها هنا",
                            color = palette.mutedText
                        )

                        GlowButton(
                            "تخصيص الشاشة الرئيسية",
                            Icons.Outlined.Tune,
                            palette
                        ) {
                            showCustomize = true
                        }
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 25.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    item {

                        if (wideLayout) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(15.dp)
                            ) {

                                Column(
                                    modifier = Modifier.weight(3f)
                                ) {

                                    SectionTitle(
                                        "الأقسام",
                                        "اختر القسم الذي تريد مشاهدته",
                                        palette
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(
                                                rememberScrollState()
                                            ),
                                        horizontalArrangement =
                                            Arrangement.spacedBy(12.dp)
                                    ) {

                                        visibleSections.forEachIndexed {
                                                index, section ->

                                            SectionCard(
                                                section,
                                                palette,
                                                index == 0
                                            ) {
                                                onOpenCategory(section.title)
                                            }
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1.25f),
                                    verticalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {

                                    SideCard(
                                        "المفضلة",
                                        "قنواتك المفضلة",
                                        Icons.Outlined.FavoriteBorder,
                                        palette
                                    ) {
                                        showCustomize = true
                                    }

                                    SideCard(
                                        "قوائم التشغيل",
                                        "إدارة قوائمك",
                                        Icons.Outlined.PlaylistPlay,
                                        palette
                                    ) {
                                        showCustomize = true
                                    }
                                }
                            }

                        } else {

                            SectionTitle(
                                "الأقسام",
                                "اختر القسم الذي تريد مشاهدته",
                                palette
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                visibleSections.forEachIndexed {
                                        index, section ->

                                    SectionCard(
                                        section,
                                        palette,
                                        index == 0,
                                        compact = true
                                    ) {
                                        onOpenCategory(section.title)
                                    }
                                }
                            }
                        }
                    }

                    item {

                        SectionTitle(
                            "مساحة LOTFI TV",
                            "إدارة المحتوى والوصول السريع",
                            palette
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            SideCard(
                                "المفضلة",
                                "إدارة القنوات المفضلة",
                                Icons.Outlined.FavoriteBorder,
                                palette
                            ) {
                                showCustomize = true
                            }

                            SideCard(
                                "قوائم التشغيل",
                                "قوائمك المحفوظة",
                                Icons.Outlined.PlaylistPlay,
                                palette
                            ) {
                                showCustomize = true
                            }
                        }
                    }

                    item {
                        GlowButton(
                            "تعديل محتوى الشاشة الرئيسية",
                            Icons.Outlined.Edit,
                            palette
                        ) {
                            showCustomize = true
                        }
                    }
                }
            }
        }
    }

    // CUSTOMIZATION DIALOG

    if (showCustomize) {

        AlertDialog(
            onDismissRequest = {
                showCustomize = false
            },
            containerColor = palette.surface,
            title = {
                Text(
                    "تخصيص الشاشة الرئيسية",
                    color = palette.text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        "حدد الأقسام التي تريد ظهورها:",
                        color = palette.mutedText
                    )

                    homeSections.forEach { section ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    val updated =
                                        selectedItems.toMutableSet()

                                    if (updated.contains(section.title)) {
                                        updated.remove(section.title)
                                    } else {
                                        updated.add(section.title)
                                    }

                                    selectedItems = updated

                                    preferences.edit()
                                        .putStringSet(HOME_ITEMS, updated)
                                        .apply()
                                }
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked =
                                    selectedItems.contains(section.title),
                                onCheckedChange = { checked ->

                                    val updated =
                                        selectedItems.toMutableSet()

                                    if (checked) {
                                        updated.add(section.title)
                                    } else {
                                        updated.remove(section.title)
                                    }

                                    selectedItems = updated

                                    preferences.edit()
                                        .putStringSet(HOME_ITEMS, updated)
                                        .apply()
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = palette.primary
                                )
                            )

                            Text(
                                section.title,
                                color = palette.text
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showCustomize = false }
                ) {
                    Text(
                        "تم",
                        color = palette.primary
                    )
                }
            }
        )
    }
}

// HEADER BUTTON

@Composable
private fun HeaderButton(
    icon: ImageVector,
    description: String,
    palette: LotfiPalette,
    onClick: () -> Unit
) {

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = palette.surface.copy(alpha = 0.75f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            palette.border.copy(alpha = 0.55f)
        ),
        modifier = Modifier.size(46.dp)
    ) {

        Box(
            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                contentDescription = description,
                tint = if (description == "بحث") {
                    palette.primary
                } else {
                    palette.text
                },
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// SECTION TITLE

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String,
    palette: LotfiPalette
) {

    Column(
        modifier = Modifier.padding(bottom = 13.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .background(
                        palette.primary,
                        RoundedCornerShape(4.dp)
                    )
            )

            Text(
                title,
                color = palette.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            subtitle,
            color = palette.mutedText,
            fontSize = 12.sp,
            modifier = Modifier.padding(
                start = 13.dp,
                top = 4.dp
            )
        )
    }
}

// MAIN SECTION CARD

@Composable
private fun SectionCard(
    section: HomeSection,
    palette: LotfiPalette,
    selected: Boolean,
    compact: Boolean = false,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(23.dp)

    Surface(
        onClick = onClick,
        color = if (selected) {
            palette.selectedCard.copy(alpha = 0.88f)
        } else {
            palette.card.copy(alpha = 0.58f)
        },
        shape = shape,
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) {
                palette.primary.copy(alpha = 0.75f)
            } else {
                palette.border.copy(alpha = 0.48f)
            }
        ),
        modifier = Modifier
            .then(
                if (compact) {
                    Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                } else {
                    Modifier
                        .width(205.dp)
                        .height(188.dp)
                }
            )
            .shadow(
                if (selected) 13.dp else 5.dp,
                shape,
                ambientColor = palette.glow.copy(
                    alpha = if (selected) 0.22f else 0.08f
                ),
                spotColor = palette.glow.copy(
                    alpha = if (selected) 0.20f else 0.06f
                )
            )
    ) {

        if (compact) {

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Icon(
                    section.icon,
                    null,
                    tint = palette.primary,
                    modifier = Modifier.size(42.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        section.title,
                        color = palette.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        section.subtitle,
                        color = palette.mutedText,
                        fontSize = 12.sp
                    )
                }

                Icon(
                    Icons.Outlined.ChevronLeft,
                    null,
                    tint = palette.primary
                )
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    "LOTFI TV",
                    color = palette.mutedText.copy(alpha = 0.68f),
                    fontSize = 10.sp
                )

                Icon(
                    section.icon,
                    null,
                    tint = palette.primary,
                    modifier = Modifier.size(55.dp)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        section.title,
                        color = palette.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        section.subtitle,
                        color = palette.mutedText,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// SIDE CARDS

@Composable
private fun SideCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    palette: LotfiPalette,
    onClick: () -> Unit
) {

    Surface(
        onClick = onClick,
        color = palette.surface.copy(alpha = 0.72f),
        shape = RoundedCornerShape(21.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            palette.border.copy(alpha = 0.42f)
        ),
        modifier = Modifier
            .widthIn(min = 120.dp)
            .heightIn(min = 92.dp)
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Icon(
                icon,
                null,
                tint = palette.primary,
                modifier = Modifier.size(30.dp)
            )

            Column {
                Text(
                    title,
                    color = palette.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    subtitle,
                    color = palette.mutedText,
                    fontSize = 10.sp,
                    maxLines = 2
                )
            }
        }
    }
}

// GLOW BUTTON

@Composable
private fun GlowButton(
    label: String,
    icon: ImageVector,
    palette: LotfiPalette,
    onClick: () -> Unit
) {

    Surface(
        onClick = onClick,
        color = palette.selectedCard,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            palette.border
        ),
        modifier = Modifier.shadow(
            7.dp,
            RoundedCornerShape(14.dp),
            ambientColor = palette.glow.copy(alpha = 0.14f)
        )
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 11.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Icon(
                icon,
                null,
                tint = palette.primary,
                modifier = Modifier.size(18.dp)
            )

            Text(
                label,
                color = palette.primary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}
 
