package com.djlibandro.ui.inbox

sealed class DateFilter {
    object All : DateFilter()
    object Today : DateFilter()
    object SevenDays : DateFilter()
    object ThirtyDays : DateFilter()
    data class Custom(val startEpochMs: Long, val endEpochMs: Long) : DateFilter()

    fun getRangeEpochMs(): Pair<Long, Long>? {
        val calendar = java.util.Calendar.getInstance()
        return when (this) {
            is All -> null
            is Today -> {
                calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                calendar.set(java.util.Calendar.MINUTE, 0)
                calendar.set(java.util.Calendar.SECOND, 0)
                calendar.set(java.util.Calendar.MILLISECOND, 0)
                val start = calendar.timeInMillis
                calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
                calendar.set(java.util.Calendar.MINUTE, 59)
                calendar.set(java.util.Calendar.SECOND, 59)
                calendar.set(java.util.Calendar.MILLISECOND, 999)
                val end = calendar.timeInMillis
                Pair(start, end)
            }
            is SevenDays -> {
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -6)
                calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                calendar.set(java.util.Calendar.MINUTE, 0)
                calendar.set(java.util.Calendar.SECOND, 0)
                calendar.set(java.util.Calendar.MILLISECOND, 0)
                val start = calendar.timeInMillis

                val calEnd = java.util.Calendar.getInstance()
                calEnd.set(java.util.Calendar.HOUR_OF_DAY, 23)
                calEnd.set(java.util.Calendar.MINUTE, 59)
                calEnd.set(java.util.Calendar.SECOND, 59)
                calEnd.set(java.util.Calendar.MILLISECOND, 999)
                val end = calEnd.timeInMillis
                Pair(start, end)
            }
            is ThirtyDays -> {
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -29)
                calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                calendar.set(java.util.Calendar.MINUTE, 0)
                calendar.set(java.util.Calendar.SECOND, 0)
                calendar.set(java.util.Calendar.MILLISECOND, 0)
                val start = calendar.timeInMillis

                val calEnd = java.util.Calendar.getInstance()
                calEnd.set(java.util.Calendar.HOUR_OF_DAY, 23)
                calEnd.set(java.util.Calendar.MINUTE, 59)
                calEnd.set(java.util.Calendar.SECOND, 59)
                calEnd.set(java.util.Calendar.MILLISECOND, 999)
                val end = calEnd.timeInMillis
                Pair(start, end)
            }
            is Custom -> {
                // DateRangePicker returns UTC epoch millis; extract UTC date components and bind to local midnight-to-midnight
                val utcStartCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                    timeInMillis = startEpochMs
                }
                val startYear = utcStartCal.get(java.util.Calendar.YEAR)
                val startMonth = utcStartCal.get(java.util.Calendar.MONTH)
                val startDay = utcStartCal.get(java.util.Calendar.DAY_OF_MONTH)

                val calStart = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.YEAR, startYear)
                    set(java.util.Calendar.MONTH, startMonth)
                    set(java.util.Calendar.DAY_OF_MONTH, startDay)
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                val start = calStart.timeInMillis

                val utcEndCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                    timeInMillis = endEpochMs
                }
                val endYear = utcEndCal.get(java.util.Calendar.YEAR)
                val endMonth = utcEndCal.get(java.util.Calendar.MONTH)
                val endDay = utcEndCal.get(java.util.Calendar.DAY_OF_MONTH)

                val calEnd = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.YEAR, endYear)
                    set(java.util.Calendar.MONTH, endMonth)
                    set(java.util.Calendar.DAY_OF_MONTH, endDay)
                    set(java.util.Calendar.HOUR_OF_DAY, 23)
                    set(java.util.Calendar.MINUTE, 59)
                    set(java.util.Calendar.SECOND, 59)
                    set(java.util.Calendar.MILLISECOND, 999)
                }
                val end = calEnd.timeInMillis
                Pair(start, end)
            }
        }
    }

    fun getDisplayText(resources: android.content.res.Resources): String? {
        val sdf = java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault())
        return when (this) {
            is All -> null
            is Today -> resources.getString(com.djlibandro.R.string.date_filter_today)
            is SevenDays -> resources.getString(com.djlibandro.R.string.date_filter_last_7_days)
            is ThirtyDays -> resources.getString(com.djlibandro.R.string.date_filter_last_30_days)
            is Custom -> {
                val range = getRangeEpochMs() ?: return null
                val startStr = sdf.format(java.util.Date(range.first))
                val endStr = sdf.format(java.util.Date(range.second))
                if (startStr == endStr) startStr else "$startStr – $endStr"
            }
        }
    }
}

@androidx.compose.runtime.Immutable
data class InboxAccountItem(
    val key: String,
    val scId: Long,
    val title: String,
    val isPlaylist: Boolean,
    val inboxCount: Int,
    val kinds: List<String>
) {
    companion object {
        fun all(count: Int, allTitle: String) = InboxAccountItem(
            key = "all",
            scId = -1L,
            title = allTitle,
            isPlaylist = false,
            inboxCount = count,
            kinds = emptyList()
        )
    }
}
