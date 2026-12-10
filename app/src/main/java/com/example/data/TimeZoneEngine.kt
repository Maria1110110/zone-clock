package com.example.data

import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class DayPhase(val labelFa: String, val labelEn: String) {
    DAWN("سپیده‌دم", "Dawn"),
    MORNING("صبح", "Morning"),
    AFTERNOON("بعدازظهر", "Afternoon"),
    EVENING("غروب", "Evening"),
    NIGHT("شب", "Night");

    fun label(language: AppLanguage): String = when (language) {
        AppLanguage.FA -> labelFa
        AppLanguage.EN -> labelEn
    }
}

data class ZoneClockSnapshot(
    val item: TimeZoneItem,
    val hour24: Int,
    val hour12: Int,
    val minute: Int,
    val second: Int,
    val isAm: Boolean,
    val amPmLabel: String,
    val timeText: String,
    val secondsText: String,
    val gregorianDateText: String,
    val shamsiDateFa: String,
    val utcOffsetText: String,
    val offsetMillis: Int,
    val isDstActive: Boolean,
    val dayPhase: DayPhase,
    val year: Int,
    val dayOfYear: Int
)

object TimeZoneEngine {

    private val enWeekdays = mapOf(
        Calendar.SUNDAY to "Sun",
        Calendar.MONDAY to "Mon",
        Calendar.TUESDAY to "Tue",
        Calendar.WEDNESDAY to "Wed",
        Calendar.THURSDAY to "Thu",
        Calendar.FRIDAY to "Fri",
        Calendar.SATURDAY to "Sat"
    )

    private val enMonths = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    /**
     * Computes exact local clock values for [zoneId] strictly from UTC [epochMillis],
     * completely independent of TimeZone.getDefault().
     */
    fun snapshotForZone(
        zoneId: String,
        epochMillis: Long,
        is24Hour: Boolean,
        usePersianDigits: Boolean,
        language: AppLanguage = AppLanguage.FA
    ): ZoneClockSnapshot {
        val tz = TimeZone.getTimeZone(zoneId)
        val cal = Calendar.getInstance(tz, Locale.US).apply {
            timeInMillis = epochMillis
        }

        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)
        val isAm = cal.get(Calendar.AM_PM) == Calendar.AM
        val hour12Raw = cal.get(Calendar.HOUR)
        val hour12 = if (hour12Raw == 0) 12 else hour12Raw

        val effectivePersianDigits = usePersianDigits && language == AppLanguage.FA
        val displayHour = if (is24Hour) hour24 else hour12
        val timeRaw = String.format(Locale.US, "%02d:%02d", displayHour, minute)
        val secondsRaw = String.format(Locale.US, "%02d", second)

        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)

        val gregorianDateText = if (language == AppLanguage.EN) {
            val wd = enWeekdays[dayOfWeek].orEmpty()
            val mon = enMonths.getOrElse(gMonth - 1) { "" }
            "$wd, $gDay $mon $gYear"
        } else {
            val weekdayFa = ShamsiCalendar.persianWeekday(dayOfWeek)
            val gregorianMonthFa = ShamsiCalendar.gregorianMonthFa(gMonth - 1)
            "$weekdayFa، $gDay $gregorianMonthFa $gYear".formatDigits(effectivePersianDigits)
        }

        val shamsi = ShamsiCalendar.gregorianToShamsi(gYear, gMonth, gDay, dayOfWeek)
        val shamsiDateFa = "${shamsi.weekdayName}، ${shamsi.day} ${shamsi.monthName} ${shamsi.year}"
            .formatDigits(effectivePersianDigits)

        val offsetMillis = tz.getOffset(epochMillis)
        val utcOffsetText = formatOffsetMillis(offsetMillis)
        val isDst = tz.inDaylightTime(Date(epochMillis))

        val phase = when (hour24) {
            in 5..6 -> DayPhase.DAWN
            in 7..11 -> DayPhase.MORNING
            in 12..16 -> DayPhase.AFTERNOON
            in 17..19 -> DayPhase.EVENING
            else -> DayPhase.NIGHT
        }

        val amPmLabel = when (language) {
            AppLanguage.FA -> if (isAm) "ق.ظ" else "ب.ظ"
            AppLanguage.EN -> if (isAm) "AM" else "PM"
        }

        return ZoneClockSnapshot(
            item = TimeZoneCatalog.findById(zoneId),
            hour24 = hour24,
            hour12 = hour12,
            minute = minute,
            second = second,
            isAm = isAm,
            amPmLabel = amPmLabel,
            timeText = timeRaw.formatDigits(effectivePersianDigits),
            secondsText = secondsRaw.formatDigits(effectivePersianDigits),
            gregorianDateText = gregorianDateText,
            shamsiDateFa = shamsiDateFa,
            utcOffsetText = utcOffsetText,
            offsetMillis = offsetMillis,
            isDstActive = isDst,
            dayPhase = phase,
            year = gYear,
            dayOfYear = dayOfYear
        )
    }

    fun formatUtcOffset(zoneId: String, epochMillis: Long): String {
        val offsetMillis = TimeZone.getTimeZone(zoneId).getOffset(epochMillis)
        return formatOffsetMillis(offsetMillis)
    }

    fun formatOffsetMillis(offsetMillis: Int): String {
        val sign = if (offsetMillis >= 0) "+" else "-"
        val totalMinutes = abs(offsetMillis) / 60_000
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return String.format(Locale.US, "UTC%s%02d:%02d", sign, hours, minutes)
    }

    fun formatDifference(
        targetZoneId: String,
        referenceZoneId: String,
        epochMillis: Long,
        usePersianDigits: Boolean,
        language: AppLanguage = AppLanguage.FA
    ): String {
        val targetOffset = TimeZone.getTimeZone(targetZoneId).getOffset(epochMillis)
        val refOffset = TimeZone.getTimeZone(referenceZoneId).getOffset(epochMillis)
        val diffMinutes = (targetOffset - refOffset) / 60_000
        if (diffMinutes == 0) {
            return if (language == AppLanguage.EN) "Same time" else "هم‌زمان"
        }

        val ahead = diffMinutes > 0
        val absMinutes = abs(diffMinutes)
        val hours = absMinutes / 60
        val mins = absMinutes % 60

        return if (language == AppLanguage.EN) {
            val amount = when {
                hours > 0 && mins > 0 -> "${hours}h ${mins}m"
                hours > 0 -> "${hours}h"
                else -> "${mins}m"
            }
            if (ahead) "$amount ahead" else "$amount behind"
        } else {
            val amount = when {
                hours > 0 && mins > 0 -> "$hours ساعت و $mins دقیقه"
                hours > 0 -> "$hours ساعت"
                else -> "$mins دقیقه"
            }.formatDigits(usePersianDigits)
            if (ahead) "$amount جلوتر" else "$amount عقب‌تر"
        }
    }

    fun isSameOffset(targetZoneId: String, referenceZoneId: String, epochMillis: Long): Boolean {
        val targetOffset = TimeZone.getTimeZone(targetZoneId).getOffset(epochMillis)
        val refOffset = TimeZone.getTimeZone(referenceZoneId).getOffset(epochMillis)
        return targetOffset == refOffset
    }

    fun relativeDayLabel(
        target: ZoneClockSnapshot,
        reference: ZoneClockSnapshot,
        language: AppLanguage = AppLanguage.FA
    ): String {
        if (target.year == reference.year && target.dayOfYear == reference.dayOfYear) {
            return if (language == AppLanguage.EN) "Today" else "امروز"
        }
        val targetIsAfter = target.year > reference.year ||
            (target.year == reference.year && target.dayOfYear > reference.dayOfYear)
        return if (language == AppLanguage.EN) {
            if (targetIsAfter) "Tomorrow" else "Yesterday"
        } else {
            if (targetIsAfter) "فردا" else "دیروز"
        }
    }

    fun epochForMinuteOfDayInZone(
        primaryZoneId: String,
        baseEpochMillis: Long,
        targetMinuteOfDay: Int
    ): Long {
        val tz = TimeZone.getTimeZone(primaryZoneId)
        val cal = Calendar.getInstance(tz, Locale.US).apply {
            timeInMillis = baseEpochMillis
            set(Calendar.HOUR_OF_DAY, targetMinuteOfDay / 60)
            set(Calendar.MINUTE, targetMinuteOfDay % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
