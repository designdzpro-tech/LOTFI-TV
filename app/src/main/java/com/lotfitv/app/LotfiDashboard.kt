package com.lotfi.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class HomeSection(
    val title: String,
    val icon: ImageVector,
    val subtitle: String
)

private val homeSections = listOf(
    HomeSection("قنوات القرآن الكريم", Icons.Outlined.MenuBook, "التلاوات القرآنية"),
    HomeSection("القنوات الإسلامية", Icons.Outlined.Mosque, "المحتوى الإسلامي"),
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
        context.getSharedPreferences(HOME_PREFS, android.content.Context.MODE_PRIVATE)
    }

    var selectedItems by remember {
        mutableStateOf(
            preferences.getStringSet(HOME_ITEMS, emptySet())
                ?.toSet() ?: emptySet()
        )
    }

    var showCustomize by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val visibleSections = homeSections.filter {
        selectedItems.contains(it.title)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 18.dp)
    ) {

        // Header

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "LOTFI TV",
                color = palette.primary,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DashboardIconButton(
                    icon = Icons.Outlined.Search,
                    palette = palette
                ) {
                    showSearch = !showSearch
                }

                DashboardIconButton(
                    icon = Icons.Outlined.Settings,
                    palette = palette
                ) {
                    showCustomize = true
                }
            }
        }

        if (showSearch) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ابحث في أقسامك المختارة") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.border,
                    cursorColor = palette.primary,
                    focusedTextColor = palette.text,
                    unfocusedTextColor = palette.text
                )
            )

            Spacer(Modifier.height(14.dp))
        }

        // Selected content only

        if (visibleSections.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        Icons.Outlined.DashboardCustomize,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(58.dp)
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

                    Button(
                        onClick = { showCustomize = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("تخصيص الشاشة الرئيسية")
                    }
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                val filtered = visibleSections.filter {
                    it.title.contains(search, ignoreCase = true)
                }

                items(filtered.chunked(2)) { pair ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { section ->
                            Box(modifier = Modifier.weight(1f)) {
                                HomeSectionCard(
                                    section = section,
                                    palette = palette,
                                    onClick = {
                                        onOpenCategory(section.title)
                                    }
                                )
                            }
                        }

                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showCustomize = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("تعديل محتوى الشاشة الرئيسية")
                    }
                }
            }
        }
    }

    if (showCustomize) {
        AlertDialog(
            onDismissRequest = { showCustomize = false },
            containerColor = palette.surface,
            title = {
                Text(
                    "تخصيص الشاشة الرئيسية",
                    color = palette.text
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
                                    val updated = selectedItems.toMutableSet()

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
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = selectedItems.contains(section.title),
                                onCheckedChange = { checked ->
                                    val updated = selectedItems.toMutableSet()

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
                TextButton(onClick = { showCustomize = false }) {
                    Text("تم", color = palette.primary)
                }
            }
        )
    }
}

@Composable
private fun HomeSectionCard(
    section: HomeSection,
    palette: LotfiPalette,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = palette.card,
        shape = RoundedCornerShape(23.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            palette.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(23.dp),
                ambientColor = palette.glow.copy(alpha = 0.12f),
                spotColor = palette.glow.copy(alpha = 0.12f)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                section.icon,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(48.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    section.title,
                    color = palette.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    section.subtitle,
                    color = palette.mutedText,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun DashboardIconButton(
    icon: ImageVector,
    palette: LotfiPalette,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            palette.border
        )
    ) {
        Box(
            modifier = Modifier.size(46.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = palette.text,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}
