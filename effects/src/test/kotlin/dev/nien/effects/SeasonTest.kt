package dev.nien.effects

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class SeasonTest {

    private fun season(date: String) = seasonOn(LocalDate.parse(date))

    @Test
    fun `snows all winter except at New Year`() {
        assertEquals(null, season("2026-11-30"))
        assertEquals(Season.Snow, season("2026-12-01"))
        assertEquals(Season.Snow, season("2026-12-30"))
        assertEquals(Season.Fireworks, season("2026-12-31"))
        assertEquals(Season.Fireworks, season("2027-01-01"))
        assertEquals(Season.Snow, season("2027-01-02"))
        assertEquals(Season.Snow, season("2028-02-29"))
        assertEquals(null, season("2027-03-01"))
    }

    @Test
    fun `finds Easter in every year`() {
        val sundays = listOf("2024-03-31", "2025-04-20", "2026-04-05", "2027-03-28", "2028-04-16", "2038-04-25", "2285-03-22")

        sundays.map(LocalDate::parse).forEach { assertEquals(it, easterSunday(it.year)) }
    }

    @Test
    fun `celebrates Easter from Good Friday to Easter Monday`() {
        assertEquals(null, season("2027-03-25"))
        assertEquals(Season.Easter, season("2027-03-26"))
        assertEquals(Season.Easter, season("2027-03-29"))
        assertEquals(null, season("2027-03-30"))
    }
}
