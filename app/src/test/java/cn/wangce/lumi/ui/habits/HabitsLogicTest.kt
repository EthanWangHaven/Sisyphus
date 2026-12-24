package cn.wangce.lumi.ui.habits

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class HabitsLogicTest {
    private val today = LocalDate.of(2026, 12, 24)

    @Test
    fun `streak includes today when checked`() {
        val checked = setOf("2026-12-24", "2026-12-23", "2026-12-22")
        assertEquals(3, calcStreak(checked, today))
    }

    @Test
    fun `streak counts from yesterday before today's check-in`() {
        val checked = setOf("2026-12-23", "2026-12-22", "2026-12-20")
        assertEquals(2, calcStreak(checked, today))
    }

    @Test
    fun `streak stops at first missing day`() {
        val checked = setOf("2026-12-24", "2026-12-22", "2026-12-21")
        assertEquals(1, calcStreak(checked, today))
    }

    @Test
    fun `empty history has zero streak`() {
        assertEquals(0, calcStreak(emptySet(), today))
    }
}