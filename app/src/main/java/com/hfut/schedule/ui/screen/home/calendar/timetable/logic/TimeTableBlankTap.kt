package com.hfut.schedule.ui.screen.home.calendar.timetable.logic

import androidx.compose.ui.geometry.Offset
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.safeDiv
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt


data class TimeTableBlankTap(
    val columnIndex : Int?,
    val time : String?
) {
    fun columnIndexToDate(today : LocalDate) = try {
        columnIndex?.toLong()?.let {
            today
                .minusDays((today.dayOfWeek.value - 1).toLong())
                .plusDays(it)
                .toString()
        }
    } catch (e : Exception) {
        LogUtil.error(e)
        null
    }
}

class TimeTableBlankTapFactory(
    private val startTime: Float,
    private val endTime: Float,
    private val hourPx: Float,
    private val columnWidthPx: Float,
    private val columnCount: Float,
    private val zipTime: List<Pair<Float, Float>>,
    private val zipTimeFactor: Float,
    private val granularityHours: Float = 0.5f,// 颗粒度0.5h
) {
    private fun yToTime(
        y: Float,
        hourPx: Float,
        startTime: Float,
        compressList: List<Pair<Float, Float>>,
        compressFactor: Float
    ): Float {
        val safeHourPx = if (hourPx > 0f) hourPx else 1f
        val safeFactor = if (compressFactor > 0f) compressFactor else 0.1f

        var offset = 0f
        var lastEnd = startTime

        for ((compressStart, compressEnd) in compressList.sortedBy { it.first }) {
            if (compressEnd <= compressStart) continue

            // 压缩段之前的线性区
            val before = (compressStart - lastEnd) * safeHourPx
            if (y <= offset + before) {
                return lastEnd + (y - offset) / safeHourPx
            }
            offset += before

            // 压缩段内部
            val compressed = (compressEnd - compressStart) * safeHourPx * safeFactor
            if (y <= offset + compressed) {
                return compressStart + (y - offset) / (safeHourPx * safeFactor)
            }
            offset += compressed
            lastEnd = compressEnd
        }

        return lastEnd + (y - offset) / safeHourPx
    }


    fun create(
        offset : Offset,
        granularityHours : Float = this.granularityHours
    ) : TimeTableBlankTap = TimeTableBlankTap(
        columnAt(offset.x),
        hourAt(offset.y,granularityHours)
    )

    fun columnAt(x: Float): Int? {
        try {
            val columns = columnCount.toInt().coerceAtLeast(1)
            return if (columnWidthPx > 0f) {
                (x safeDiv columnWidthPx).toInt().coerceIn(0, columns - 1)
            } else {
                0
            }
        } catch (e : Exception) {
            LogUtil.error(e)
            return null
        }
    }

    // 算法：向过去最近的时间靠拢，比如11:40，应该向11:00而不是12:00
    fun hourAt(y: Float,granularityHours : Float = this.granularityHours): String? {
        try {
            val stepMinutes = (granularityHours * 60f).roundToInt().coerceAtLeast(1)
            val rawHour = yToTime(y, hourPx, startTime, zipTime, zipTimeFactor)
            val firstRowMinutes = ceil(startTime * 60f / stepMinutes).toInt() * stepMinutes
            val lastRowMinutes = (floor(endTime * 60f / stepMinutes).toInt() * stepMinutes - stepMinutes).coerceAtLeast(firstRowMinutes)
            val startMinutes = (floor(rawHour * 60f / stepMinutes).toInt() * stepMinutes).coerceIn(firstRowMinutes, lastRowMinutes)
            return "%02d:%02d".format(startMinutes / 60, startMinutes % 60)
        } catch (e : Exception) {
            LogUtil.error(e)
            return null
        }
    }
}
