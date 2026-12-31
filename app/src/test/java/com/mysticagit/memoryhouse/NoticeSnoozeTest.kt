package com.mysticagit.memoryhouse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/** "오늘은 그만보기" 는 누른 당일에만 유효하고 자정이 지나면 풀려야 한다. */
class NoticeSnoozeTest {

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, hour, minute)
        }

    @Test
    fun 날짜를_정수_키로_만든다() {
        assertEquals(20261231, NoticeSnooze.dayKey(at(2026, 12, 31, 23, 59)))
        assertEquals(20270101, NoticeSnooze.dayKey(at(2027, 1, 1, 0, 0)))
    }

    @Test
    fun 당일_23시_59분까지는_숨긴다() {
        val snoozed = NoticeSnooze.dayKey(at(2026, 12, 31, 9, 0))
        assertTrue(NoticeSnooze.isSnoozed(snoozed, NoticeSnooze.dayKey(at(2026, 12, 31, 23, 59))))
    }

    @Test
    fun 익일_0시부터는_다시_보인다() {
        val snoozed = NoticeSnooze.dayKey(at(2026, 12, 31, 9, 0))
        assertFalse(NoticeSnooze.isSnoozed(snoozed, NoticeSnooze.dayKey(at(2027, 1, 1, 0, 0))))
    }

    @Test
    fun 누른_적이_없으면_보인다() {
        assertFalse(NoticeSnooze.isSnoozed(0, NoticeSnooze.dayKey(at(2026, 12, 31, 9, 0))))
    }
}
