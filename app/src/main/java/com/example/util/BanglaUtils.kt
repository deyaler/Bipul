package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

sealed class BirthdayStatus {
    data object None : BirthdayStatus()
    data object Today : BirthdayStatus()
    data class Near(val days: Int) : BirthdayStatus()
    data class Past(val days: Int) : BirthdayStatus()
    data class Countdown(val days: Int) : BirthdayStatus()
}

data class SimpleDate(val year: Int, val month: Int, val day: Int) {
    fun toCalendar(): Calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun toIsoString(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
}

object BanglaUtils {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val banglaMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun toBanglaNumber(value: Int): String = toBanglaNumber(value.toString())

    fun toBanglaNumber(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun parseLocalDate(raw: String?): SimpleDate? {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return null

        val datePart = text.substringBefore('T').trim()
        val parts = datePart.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null && m in 1..12 && d in 1..31) {
                return SimpleDate(y, m, d)
            }
        }
        return null
    }

    fun formatBanglaDate(raw: String?): String {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return "তারিখ দেওয়া হয়নি"
        val parsed = parseLocalDate(text) ?: return text
        val monthName = banglaMonths.getOrNull(parsed.month - 1) ?: return text
        return "${toBanglaNumber(parsed.day)} $monthName ${toBanglaNumber(parsed.year)}"
    }

    fun getDhakaTodayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("Asia/Dhaka")
        return sdf.format(Date())
    }

    fun calculateAgeText(birthRaw: String?, endRaw: String? = null): String {
        val birth = parseLocalDate(birthRaw) ?: return "—"
        val end = if (endRaw != null) {
            parseLocalDate(endRaw) ?: return "জীবনকাল পাওয়া যায়নি"
        } else {
            parseLocalDate(getDhakaTodayIso()) ?: return "—"
        }

        val birthCal = birth.toCalendar()
        val endCal = end.toCalendar()
        if (birthCal.after(endCal)) return "—"

        var years = end.year - birth.year
        var months = end.month - birth.month
        var days = end.day - birth.day

        if (days < 0) {
            months--
            val prevMonthCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, end.year)
                set(Calendar.MONTH, end.month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.DAY_OF_MONTH, -1)
            }
            days += prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        if (months < 0) {
            years--
            months += 12
        }

        return "${toBanglaNumber(years)} বছর ${toBanglaNumber(months)} মাস ${toBanglaNumber(days)} দিন"
    }

    fun getBirthdayStatus(birthRaw: String?): BirthdayStatus {
        val birth = parseLocalDate(birthRaw) ?: return BirthdayStatus.None
        val today = parseLocalDate(getDhakaTodayIso()) ?: return BirthdayStatus.None

        val todayCal = today.toCalendar()
        var birthdayCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, today.year)
            set(Calendar.MONTH, birth.month - 1)
            set(Calendar.DAY_OF_MONTH, birth.day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var diffDays = ((birthdayCal.timeInMillis - todayCal.timeInMillis) / (1000L * 60L * 60L * 24L)).toInt()
        if (diffDays < -2) {
            birthdayCal.set(Calendar.YEAR, today.year + 1)
            diffDays = ((birthdayCal.timeInMillis - todayCal.timeInMillis) / (1000L * 60L * 60L * 24L)).toInt()
        }

        return when {
            diffDays == 0 -> BirthdayStatus.Today
            diffDays in 1..2 -> BirthdayStatus.Near(diffDays)
            diffDays in -2..-1 -> BirthdayStatus.Past(abs(diffDays))
            diffDays in 3..6 -> BirthdayStatus.Countdown(diffDays)
            else -> BirthdayStatus.None
        }
    }

    fun generateRandomPersonId(): String {
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
        return (1..6).map { chars.random() }.joinToString("")
    }
}
