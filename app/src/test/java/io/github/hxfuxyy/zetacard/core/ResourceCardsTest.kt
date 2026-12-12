package io.github.hxfuxyy.zetacard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResourceCardsTest {
    @Test
    fun acceptsOnlyCardArtResources() {
        assertTrue(ResourceCards.isCardArt("suica_card_art"))
        assertTrue(ResourceCards.isCardArt("pasmo_card_art"))
        assertFalse(ResourceCards.isCardArt("gs_add_vd_theme_24"))
        assertFalse(ResourceCards.isCardArt("suica_provision_value_proposition_image_dark"))
        assertFalse(ResourceCards.isCardArt("_card_art"))
        assertFalse(ResourceCards.isCardArt("../suica_card_art"))
        assertFalse(ResourceCards.isCardArt(null))
    }

    @Test
    fun sourceIsStableAndRecognized() {
        val suica = ResourceCards.source("suica_card_art")
        assertEquals("android.resource://com.google.android.apps.walletnfcrel/drawable/suica_card_art", suica)
        assertTrue(ResourceCards.isSource(suica))
        assertFalse(ResourceCards.isSource("https://lh3.googleusercontent.com/card"))
        assertEquals(CardIds.fromSource(suica), CardIds.fromSource(ResourceCards.source("suica_card_art")))
        assertNotEquals(CardIds.fromSource(suica), CardIds.fromSource(ResourceCards.source("pasmo_card_art")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOtherResources() {
        ResourceCards.source("gs_add_vd_theme_24")
    }

    @Test
    fun labelsReadLikeTheCardBrand() {
        assertEquals("Suica", ResourceCards.label("suica_card_art"))
        assertEquals("PASMO", ResourceCards.label("pasmo_card_art"))
        assertEquals("ICOCA", ResourceCards.label("icoca_card_art"))
        assertEquals(CardLabels.DEFAULT, ResourceCards.label("not_art"))
    }
}
