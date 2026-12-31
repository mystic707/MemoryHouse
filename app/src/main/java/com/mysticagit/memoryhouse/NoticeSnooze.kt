package com.mysticagit.memoryhouse

import android.content.Context
import java.util.Calendar

/**
 * 시작 안내 팝업의 "오늘은 그만보기" 상태.
 *
 * 누른 날짜를 저장해 두고, 그 날짜가 오늘과 같을 때만 팝업을 숨긴다.
 * 그래서 당일 23:59 까지는 다시 실행해도 뜨지 않고, 자정이 지나면 다시 뜬다.
 * 날짜는 기기의 현재 시간대 기준이다.
 */
class NoticeSnooze(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("notice", Context.MODE_PRIVATE)

    fun isSnoozedToday(now: Calendar = Calendar.getInstance()): Boolean =
        isSnoozed(prefs.getInt(KEY_SNOOZED_DAY, NEVER), dayKey(now))

    fun snoozeToday(now: Calendar = Calendar.getInstance()) {
        prefs.edit().putInt(KEY_SNOOZED_DAY, dayKey(now)).apply()
    }

    companion object {
        private const val KEY_SNOOZED_DAY = "snoozed_day"
        private const val NEVER = 0

        /** 날짜를 20261231 같은 정수로 만든다. minSdk 24 라 java.time 대신 Calendar 를 쓴다. */
        fun dayKey(calendar: Calendar): Int =
            calendar.get(Calendar.YEAR) * 10_000 +
                (calendar.get(Calendar.MONTH) + 1) * 100 +
                calendar.get(Calendar.DAY_OF_MONTH)

        /**
         * 같은 날일 때만 숨긴다. 기기 시계를 과거로 돌린 경우에도 팝업이 계속 숨겨지지 않도록
         * "이후 날짜" 비교가 아니라 일치 비교를 쓴다.
         */
        fun isSnoozed(snoozedDay: Int, today: Int): Boolean = snoozedDay == today
    }
}
