package com.lotfi.tv

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// =====================================
// 1. أنماط LOTFI TV الخمسة
// =====================================

enum class LotfiThemeMode(val id: String, val title: String) {
    EMERALD("emerald", "الأخضر الزمردي"),
    RUBY("ruby", "الأحمر الياقوتي"),
    BLUE("blue", "الأزرق الملكي"),
    PURPLE("purple", "البنفسجي الملكي"),
    GOLD("gold", "الذهبي الكهرماني");

    companion object {
        fun fromId(id: String?): LotfiThemeMode {
            return entries.firstOrNull { it.id == id }
                ?: EMERALD
        }
    }
}

// =====================================
// 2. لوحة ألوان التصميم
// =====================================

data class LotfiPalette(
    val background: Color,
    val surface: Color,
    val card: Color,
    val selectedCard: Color,
    val primary: Color,
    val secondary: Color,
    val text: Color,
    val mutedText: Color,
    val border: Color,
    val glow: Color,
    val progress: Color,
    val progressTrack: Color
)

// =====================================
// 3. الألوان الأساسية
// =====================================

private val EmeraldPalette = LotfiPalette(
    background = Color(0xFF020907),
    surface = Color(0xFF06150F),
    card = Color(0xFF071C14),
    selectedCard = Color(0xFF0B3525),
    primary = Color(0xFF00D58A),
    secondary = Color(0xFF00A96B),
    text = Color(0xFFFFFFFF),
    mutedText = Color(0xFF9BAFA5),
    border = Color(0xFF075B3B),
    glow = Color(0xFF00E69A),
    progress = Color(0xFF00D58A),
    progressTrack = Color(0xFF263D33)
)

private val RubyPalette = LotfiPalette(
    background = Color(0xFF090304),
    surface = Color(0xFF19090B),
    card = Color(0xFF210C10),
    selectedCard = Color(0xFF45131D),
    primary = Color(0xFFFF4055),
    secondary = Color(0xFFCC263D),
    text = Color(0xFFFFFFFF),
    mutedText = Color(0xFFC1A3A7),
    border = Color(0xFF722334),
    glow = Color(0xFFFF536A),
    progress = Color(0xFFFF4055),
    progressTrack = Color(0xFF48242A)
)

private val BluePalette = LotfiPalette(
    background = Color(0xFF020611),
    surface = Color(0xFF071326),
    card = Color(0xFF0A1B32),
    selectedCard = Color(0xFF12345D),
    primary = Color(0xFF328AFF),
    secondary = Color(0xFF1768D0),
    text = Color(0xFFFFFFFF),
    mutedText = Color(0xFFA0B5D1),
    border = Color(0xFF174B83),
    glow = Color(0xFF438FFF),
    progress = Color(0xFF328AFF),
    progressTrack = Color(0xFF273B58)
)

private val PurplePalette = LotfiPalette(
    background = Color(0xFF08040D),
    surface = Color(0xFF170D22),
    card = Color(0xFF20132E),
    selectedCard = Color(0xFF3A2056),
    primary = Color(0xFFAC65FF),
    secondary = Color(0xFF8138CE),
    text = Color(0xFFFFFFFF),
    mutedText = Color(0xFFB8A5CC),
    border = Color(0xFF59317C),
    glow = Color(0xFFB875FF),
    progress = Color(0xFFAC65FF),
    progressTrack = Color(0xFF3C2B4B)
)

private val GoldPalette = LotfiPalette(
    background = Color(0xFF090704),
    surface = Color(0xFF191307),
    card = Color(0xFF211A0B),
    selectedCard = Color(0xFF403014),
    primary = Color(0xFFFFC94D),
    secondary = Color(0xFFD99A22),
    text = Color(0xFFFFFFFF),
    mutedText = Color(0xFFC2B28D),
    border = Color(0xFF74551B),
    glow = Color(0xFFFFD45C),
    progress = Color(0xFFFFC94D),
    progressTrack = Color(0xFF493A20)
)

// =====================================
// 4. اختيار لوحة الألوان
// =====================================

fun getLotfiPalette(mode: LotfiThemeMode): LotfiPalette {
    return when (mode) {
        LotfiThemeMode.EMERALD -> EmeraldPalette
        LotfiThemeMode.RUBY -> RubyPalette
        LotfiThemeMode.BLUE -> BluePalette
        LotfiThemeMode.PURPLE -> PurplePalette
        LotfiThemeMode.GOLD -> GoldPalette
    }
}

// =====================================
// 5. إتاحة الألوان لجميع الشاشات
// =====================================

val LocalLotfiPalette = staticCompositionLocalOf {
    EmeraldPalette
}

// =====================================
// 6. حفظ الستايل واسترجاعه
// =====================================

private const val LOTFI_THEME_PREFS = "lotfi_tv_appearance"
private const val LOTFI_THEME_KEY = "selected_theme"

fun loadLotfiTheme(context: Context): LotfiThemeMode {
    val preferences = context.getSharedPreferences(
        LOTFI_THEME_PREFS,
        Context.MODE_PRIVATE
    )

    return LotfiThemeMode.fromId(
        preferences.getString(LOTFI_THEME_KEY, "emerald")
    )
}

fun saveLotfiTheme(
    context: Context,
    mode: LotfiThemeMode
) {
    context.getSharedPreferences(
        LOTFI_THEME_PREFS,
        Context.MODE_PRIVATE
    ).edit()
        .putString(LOTFI_THEME_KEY, mode.id)
        .apply()
}

// =====================================
// 7. تطبيق الستايل على واجهة التطبيق
// =====================================

@Composable
fun LotfiTheme(
    mode: LotfiThemeMode,
    content: @Composable () -> Unit
) {
    val palette = getLotfiPalette(mode)

    val materialColors = darkColorScheme(
        primary = palette.primary,
        secondary = palette.secondary,
        background = palette.background,
        surface = palette.surface,
        onPrimary = Color.Black,
        onSecondary = Color.Black,
        onBackground = palette.text,
        onSurface = palette.text
    )

    CompositionLocalProvider(
        LocalLotfiPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            content = content
        )
    }
}
