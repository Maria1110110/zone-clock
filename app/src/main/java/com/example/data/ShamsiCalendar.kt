package com.example.data

import java.util.Calendar

data class ShamsiDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val monthName: String,
    val weekdayName: String
)

object ShamsiCalendar {
    private val persianMonths = arrayOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    private val gregorianMonthsFa = arrayOf(
        "ژانویه", "فوریه", "مارس", "آوریل",
        "مه", "ژوئن", "ژوئیه", "اوت",
        "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )

    fun persianWeekday(calendarDayOfWeek: Int): String = when (calendarDayOfWeek) {
        Calendar.SATURDAY -> "شنبه"
        Calendar.SUNDAY -> "یکشنبه"
        Calendar.MONDAY -> "دوشنبه"
        Calendar.TUESDAY -> "سه‌شنبه"
        Calendar.WEDNESDAY -> "چهارشنبه"
        Calendar.THURSDAY -> "پنجشنبه"
        Calendar.FRIDAY -> "جمعه"
        else -> ""
    }

    fun gregorianMonthFa(monthIndexZeroBased: Int): String {
        return gregorianMonthsFa.getOrElse(monthIndexZeroBased) { "" }
    }

    /**
     * Converts a Gregorian date (year, 1-based month, day) to Persian Solar Hijri (Jalali).
     * Uses Kazimierz Borkowski's standard exact algorithm.
     */
    fun gregorianToShamsi(gYear: Int, gMonth: Int, gDay: Int, dayOfWeek: Int): ShamsiDate {
        val gDaysInMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gMonth > 2) gYear + 1 else gYear
        var days = 355666 + (365 * gYear) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gDay + gDaysInMonth[gMonth - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return ShamsiDate(
            year = jy,
            month = jm,
            day = jd,
            monthName = persianMonths.getOrElse(jm - 1) { "" },
            weekdayName = persianWeekday(dayOfWeek)
        )
    }
}

fun String.formatDigits(usePersianDigits: Boolean): String {
    if (!usePersianDigits) return this
    val sb = StringBuilder(length)
    for (ch in this) {
        sb.append(
            when (ch) {
                '0' -> '۰'
                '1' -> '۱'
                '2' -> '۲'
                '3' -> '۳'
                '4' -> '۴'
                '5' -> '۵'
                '6' -> '۶'
                '7' -> '۷'
                '8' -> '۸'
                '9' -> '۹'
                else -> ch
            }
        )
    }
    return sb.toString()
}
