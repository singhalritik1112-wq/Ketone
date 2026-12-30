package com.fastingtracker.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

enum class ColorSlot(val prefKey: String) {
    PRIMARY("primaryHex"),
    SECONDARY("secondaryHex"),
    BACKGROUND("backgroundHex"),
    BOTTOM_BAR("bottomBarHex"),
    CARD("cardHex")
}

data class CustomColorPalette(
    val primaryHex: String? = null,
    val secondaryHex: String? = null,
    val backgroundHex: String? = null,
    val bottomBarHex: String? = null,
    val cardHex: String? = null
) {
    val hasOverrides: Boolean
        get() = primaryHex != null || secondaryHex != null || backgroundHex != null ||
            bottomBarHex != null || cardHex != null

    fun hexFor(slot: ColorSlot): String? = when (slot) {
        ColorSlot.PRIMARY -> primaryHex
        ColorSlot.SECONDARY -> secondaryHex
        ColorSlot.BACKGROUND -> backgroundHex
        ColorSlot.BOTTOM_BAR -> bottomBarHex
        ColorSlot.CARD -> cardHex
    }

    fun withSlot(slot: ColorSlot, hex: String?): CustomColorPalette = when (slot) {
        ColorSlot.PRIMARY -> copy(primaryHex = hex)
        ColorSlot.SECONDARY -> copy(secondaryHex = hex)
        ColorSlot.BACKGROUND -> copy(backgroundHex = hex)
        ColorSlot.BOTTOM_BAR -> copy(bottomBarHex = hex)
        ColorSlot.CARD -> copy(cardHex = hex)
    }
}

fun parseHexColor(hex: String): Color? {
    val cleaned = hex.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    if (cleaned.any { it.digitToIntOrNull(16) == null }) return null
    val rgb = cleaned.toLongOrNull(16) ?: return null
    return Color(0xFF000000L or rgb)
}

fun Color.toHexRgb(): String = String.format(Locale.US, "#%06X", toArgb() and 0xFFFFFF)

object CustomColorPaletteStore {
    private const val PREFS_NAME = "ketone_custom_colors"

    private val _palette = MutableStateFlow(CustomColorPalette())
    val palette: StateFlow<CustomColorPalette> = _palette

    @Volatile
    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val prefs = prefs(context)
        fun read(slot: ColorSlot): String? =
            prefs.getString(slot.prefKey, null)?.let { parseHexColor(it)?.toHexRgb() }
        _palette.value = CustomColorPalette(
            primaryHex = read(ColorSlot.PRIMARY),
            secondaryHex = read(ColorSlot.SECONDARY),
            backgroundHex = read(ColorSlot.BACKGROUND),
            bottomBarHex = read(ColorSlot.BOTTOM_BAR),
            cardHex = read(ColorSlot.CARD)
        )
        initialized = true
    }

    fun updateSlot(context: Context, slot: ColorSlot, hex: String?) {
        val prefs = prefs(context)
        if (hex == null) {
            prefs.edit().remove(slot.prefKey).apply()
            _palette.value = _palette.value.withSlot(slot, null)
            return
        }
        val color = parseHexColor(hex) ?: return
        val normalized = color.toHexRgb()
        prefs.edit().putString(slot.prefKey, normalized).apply()
        _palette.value = _palette.value.withSlot(slot, normalized)
    }

    fun resetAll(context: Context) {
        prefs(context).edit().clear().apply()
        _palette.value = CustomColorPalette()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
