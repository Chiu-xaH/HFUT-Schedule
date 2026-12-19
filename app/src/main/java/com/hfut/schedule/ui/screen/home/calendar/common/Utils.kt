package com.hfut.schedule.ui.screen.home.calendar.common

import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.remove
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


fun numToChinese(num : Int) : String {
    return when(num) {
        1 -> "一"
        2 -> "二"
        3 -> "三"
        4 -> "四"
        5 -> "五"
        6 -> "六"
        0,7 -> "日"
        else -> EMPTY_STRING
    }
}

fun parseSingleChineseDigit(text: Char): Int = when (text) {
    '零', '〇' -> 0
    '一' -> 1
    '二', '两' -> 2
    '三' -> 3
    '四' -> 4
    '五' -> 5
    '六' -> 6
    '七', '日' -> 7
    '八' -> 8
    '九' -> 9
    else -> throw IllegalArgumentException("未知数字: $text")
}

// 传入YYYY-MM-DD 返回当前第几周周几
suspend fun dateToWeek(date : String) : Pair<Int,Int>? {
    try {
        // 第一周的开始日期 为周一  LocalDate
        val start = LocalDate.parse(DataStoreManager.termStartDate.first(), DateTimeManager.formatter_YYYY_MM_DD)
        val target = LocalDate.parse(date)

        val days = ChronoUnit.DAYS.between(start, target)
        return if (days < 0) {
            // 目标日期早于学期开始
            null
        } else {
            val week = (days / 7 + 1).toInt()   // 第几周（从1开始）
            val dayOfWeek = ((days % 7) + 1).toInt() // 周几（1=周一，7=周日）
            Pair(week, dayOfWeek)
        }
    } catch (e : Exception) {
        LogUtil.error(e)
        return null
    }
}
// 反函数
suspend fun weekToDate(week : Int,weekday : Int) : String? {
    try {
        if (week < 1 || weekday !in 1..7) return null

        val start = LocalDate.parse(DataStoreManager.termStartDate.first(), DateTimeManager.formatter_YYYY_MM_DD)
        val daysToAdd = (week - 1) * 7L + (weekday - 1)
        val target = start.plusDays(daysToAdd)
        return target.toString() // 返回 "YYYY-MM-DD"
    } catch (e : Exception) {
        LogUtil.error(e)
        return null
    }
}

/**
 * 计算学期开始时间（第一周周一的YYYY-MM-DD）
 * @param week 第几周
 * @param weekday 星期几（1=周一，7=周日）
 * @param date YYYY-MM-DD
 */
fun calculateTermStartDate(
    week: Int,
    weekday: Int,
    date: String
): String? {
    if (week < 1 || weekday !in 1..7) return null

    return try {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val currentDate = LocalDate.parse(date, formatter)

        // 需要回退的天数
        val daysToSubtract = (week - 1) * 7 + (weekday - 1)

        currentDate
            .minusDays(daysToSubtract.toLong())
            .format(formatter)
    } catch (e: Exception) {
        LogUtil.error(e)
        null
    }
}

suspend fun autoCalculateAndUpdateTermStartDate(
    week: Int,
    weekday: Int,
    date: String
) {
    val result = calculateTermStartDate(week,weekday,date) ?: return
    LogUtil.debug("save $result")
    DataStoreManager.saveTermStartDate(result)
}

fun String.simplifyPlace() : String {
    return this
        // 尾括号（）去掉
        .substringBefore("（")
        // 对宣城校区建筑进行过滤
        .remove("学堂")
        .replace("电子电气楼","电气楼")
        .replace("大学生活动中心","大活")
        .replace("综合实验楼","实验楼")
        .replace("化学化工楼","化工楼")
        .replace("工程训练中心","工训中心")
         // by @Junpgle
        .replace("教学楼", "教")
        .replace("综合楼", "综")
        .replace("科教楼", "科教")
}