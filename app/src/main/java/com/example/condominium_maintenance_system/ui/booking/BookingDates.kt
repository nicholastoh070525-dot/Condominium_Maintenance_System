package com.example.condominium_maintenance_system.ui.booking

import java.util.GregorianCalendar

// A booking date is stored as one number: year * 10000 + month * 100 + day.
// Example: 3 Dec 2026 is 20261203. Later dates are always bigger numbers,
// so comparing two dates with < or > works.

private val monthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)
private val shortMonthNames = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)
private val shortWeekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

fun makeDate(year: Int, month: Int, day: Int): Int = year * 10_000 + month * 100 + day

fun dateYear(date: Int): Int = date / 10_000

// 1 to 12
fun dateMonth(date: Int): Int = date / 100 % 100

fun dateDay(date: Int): Int = date % 100

// GregorianCalendar is used on purpose: it is always the normal calendar,
// whatever the phone's language or region is.
private fun calendarFor(date: Int): GregorianCalendar =
    GregorianCalendar().apply {
        clear()
        set(dateYear(date), dateMonth(date) - 1, dateDay(date))
    }

private fun dateOf(calendar: GregorianCalendar): Int = makeDate(
    calendar.get(GregorianCalendar.YEAR),
    calendar.get(GregorianCalendar.MONTH) + 1,
    calendar.get(GregorianCalendar.DAY_OF_MONTH)
)

// Today's date on the phone
fun todayDate(): Int = dateOf(GregorianCalendar())

fun addDays(date: Int, days: Int): Int {
    val calendar = calendarFor(date)
    calendar.add(GregorianCalendar.DAY_OF_MONTH, days)
    return dateOf(calendar)
}

// addMonths(2026, 12, 1) -> (2027, 1)
fun addMonths(year: Int, month: Int, months: Int): Pair<Int, Int> {
    val index = year * 12 + (month - 1) + months
    return index / 12 to index % 12 + 1
}

fun daysInMonth(year: Int, month: Int): Int =
    GregorianCalendar(year, month - 1, 1).getActualMaximum(GregorianCalendar.DAY_OF_MONTH)

// Empty cells before the 1st when the week starts on Monday (Mon = 0 ... Sun = 6)
fun firstDayOffset(year: Int, month: Int): Int {
    val dayOfWeek = GregorianCalendar(year, month - 1, 1).get(GregorianCalendar.DAY_OF_WEEK)
    return (dayOfWeek + 5) % 7
}

fun monthTitle(year: Int, month: Int): String = "${monthNames[month - 1]} $year"

// 20261203 -> "Thu, 3 Dec" (the year is added when it is not the current year)
fun dayLabel(date: Int): String {
    if (date < 10_000_101) return ""
    val weekday = shortWeekdays[calendarFor(date).get(GregorianCalendar.DAY_OF_WEEK) - 1]
    val base = "$weekday, ${dateDay(date)} ${shortMonthNames[dateMonth(date) - 1]}"
    return if (dateYear(date) == dateYear(todayDate())) base else "$base ${dateYear(date)}"
}

// 20261203 -> "2026-12-03", the format of the Supabase date column
fun dateToIso(date: Int): String =
    dateYear(date).toString().padStart(4, '0') + "-" +
            dateMonth(date).toString().padStart(2, '0') + "-" +
            dateDay(date).toString().padStart(2, '0')

// "2026-12-03" -> 20261203 (0 when the text is not a date)
fun isoToDate(iso: String): Int {
    val parts = iso.take(10).split("-")
    if (parts.size != 3) return 0
    val year = parts[0].toIntOrNull() ?: return 0
    val month = parts[1].toIntOrNull() ?: return 0
    val day = parts[2].toIntOrNull() ?: return 0
    return makeDate(year, month, day)
}