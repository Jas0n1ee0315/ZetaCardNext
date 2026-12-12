package io.github.hxfuxyy.zetacard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TileColorsTest {
    private val suica = 0xFF037515.toInt()
    private val pasmo = 0xFFE50273.toInt()

    @Test
    fun hexRoundTrip() {
        assertEquals("#037515", TileColors.format(suica))
        assertEquals(suica, TileColors.parse("#037515"))
        assertEquals(pasmo, TileColors.parse("e50273"))
        assertEquals(pasmo, TileColors.parse("  #E50273 "))
        assertEquals("", TileColors.format(TileColors.NONE))
    }

    @Test
    fun invalidHexIsRejected() {
        assertEquals(TileColors.NONE, TileColors.parse(null))
        assertEquals(TileColors.NONE, TileColors.parse(""))
        assertEquals(TileColors.NONE, TileColors.parse("#12345"))
        assertEquals(TileColors.NONE, TileColors.parse("#1234567"))
        assertEquals(TileColors.NONE, TileColors.parse("#GGGGGG"))
    }

    @Test
    fun composeColorRoundTrip() {
        // androidx.compose.ui.graphics.Color(0xFF037515).value
        val packed = 0xFF03751500000000uL.toLong()
        assertEquals(packed, TileColors.toCompose(suica))
        assertEquals(suica, TileColors.fromCompose(packed))
        assertEquals(pasmo, TileColors.fromCompose(TileColors.toCompose(pasmo)))
    }

    @Test
    fun nonSrgbComposeColorIsIgnored() {
        assertEquals(TileColors.NONE, TileColors.fromCompose(TileColors.toCompose(suica) or 7L))
    }

    @Test
    fun opaqueDropsTransparency() {
        assertEquals(suica, TileColors.opaque(0x00037515))
        assertEquals(TileColors.NONE, TileColors.opaque(TileColors.NONE))
    }

    @Test
    fun lightnessPicksReadableContrast() {
        assertTrue(TileColors.isLight(0xFFFFFFFF.toInt()))
        assertTrue(TileColors.isLight(0xFFF9A825.toInt()))
        assertFalse(TileColors.isLight(suica))
        assertFalse(TileColors.isLight(0xFF212121.toInt()))
    }

    @Test
    fun presetsAreOpaqueAndUnique() {
        assertEquals(TileColors.PRESETS.size, TileColors.PRESETS.toSet().size)
        TileColors.PRESETS.forEach { assertEquals(it, TileColors.opaque(it)) }
    }
}
