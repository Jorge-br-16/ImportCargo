package pe.aimportcargo.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.aimportcargo.app.core.barcode.Code128BarcodeGenerator
import pe.aimportcargo.app.feature.courier.Delivery
import pe.aimportcargo.app.feature.supervisor.matchesOrderZoneFilter

class Code128AndZoneFilterTest {

    @Test
    fun code128PatternTableIsValidAndUnique() {
        val patterns = Code128BarcodeGenerator.CODE_128_PATTERNS
        assertEquals(107, patterns.size)
        assertEquals(107, patterns.toSet().size)

        for (i in 0..105) {
            val pattern = patterns[i]
            assertEquals("Pattern $i length", 6, pattern.length)
            val sum = pattern.sumOf { it - '0' }
            assertEquals("Pattern $i module sum", 11, sum)
        }

        val stopPattern = patterns[106]
        assertEquals(7, stopPattern.length)
        assertEquals(13, stopPattern.sumOf { it - '0' })
    }

    @Test
    fun code128EncodesNumericAndAlphanumericIds() {
        val numericModules = Code128BarcodeGenerator.encodeToModules("10555015")
        // 10 quiet + StartC(11) + 4 pairs(44) + Checksum(11) + Stop(13) + 10 quiet = 99
        assertEquals(99, numericModules.size)
        assertFalse(numericModules.first())
        assertFalse(numericModules.last())

        val alphaModules = Code128BarcodeGenerator.encodeToModules("AIC-105")
        // 10 quiet + StartB(11) + 7 chars(77) + Checksum(11) + Stop(13) + 10 quiet = 132
        assertEquals(132, alphaModules.size)
    }

    @Test
    fun zoneFilterSeparatesUcayaliHuanucoAndTingoMaria() {
        val ucayaliOrder = Delivery(
            id = "1",
            trackingCode = "10555015",
            region = "Pucallpa (Ucayali)",
            district = "CALLERIA"
        )
        val tingoOrder = Delivery(
            id = "2",
            trackingCode = "10555234",
            region = "Huánuco",
            district = "RUPA-RUPA",
            address = "JR TINGALES 120"
        )
        val huanucoOrder = Delivery(
            id = "3",
            trackingCode = "10557753",
            region = "Huánuco",
            district = "AMARILIS"
        )

        assertTrue(matchesOrderZoneFilter(ucayaliOrder, "Ucayali"))
        assertFalse(matchesOrderZoneFilter(ucayaliOrder, "Huánuco"))
        assertFalse(matchesOrderZoneFilter(ucayaliOrder, "Tingo María"))

        assertTrue(matchesOrderZoneFilter(tingoOrder, "Tingo María"))
        assertFalse(matchesOrderZoneFilter(tingoOrder, "Huánuco"))

        assertTrue(matchesOrderZoneFilter(huanucoOrder, "Huánuco"))
        assertFalse(matchesOrderZoneFilter(huanucoOrder, "Tingo María"))
        assertFalse(matchesOrderZoneFilter(huanucoOrder, "Ucayali"))
    }
}
