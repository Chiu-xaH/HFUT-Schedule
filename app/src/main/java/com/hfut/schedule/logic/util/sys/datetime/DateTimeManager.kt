package com.hfut.schedule.logic.util.sys.datetime

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.DateTimeBean
import com.xah.common.logic.util.LogUtil
import com.xah.common.logic.util.safeDiv
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.MonthDay
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date

object DateTimeManager {
    /**
     * 初始化&更新本周
     */
    suspend fun initCurrentWeekValue() {
        val firstWeekStartJxglstu = LocalDate.parse(
            DataStoreManager.termStartDate.first(),
            formatter_YYYY_MM_DD
        )
        val days = ChronoUnit.DAYS.between(firstWeekStartJxglstu, today)
        currentWeek = if (days >= 0) {
            (days / 7) + 1
        } else {
            (days - 6) / 7
        }
        LogUtil.debug("result=$currentWeek firstWeekStartJxglstu=$firstWeekStartJxglstu currentDate=$Date_yyyy_MM_dd")
    }

    fun isInVacation() : Boolean = currentWeek !in 1..MyApplication.MAX_WEEK


    // 解析
    val simpleFormatter_YYYY_MM = SimpleDateFormat("yyyy-MM")
    val simpleFormatter_YYYY_MM_DD = SimpleDateFormat("yyyy-MM-dd")
    val simpleFormatter_MM_DD = SimpleDateFormat("MM-dd")
    val simpleFormatter_Year = SimpleDateFormat("yyyy")
    val simpleFormatter_Month = SimpleDateFormat("MM")
    val simpleFormatter_Day = SimpleDateFormat("dd")

    val formatter_YYYY_MM_DD = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val formatter_YYYY_MM = DateTimeFormatter.ofPattern("yyyy-MM")
    val formatter_MM_DD = DateTimeFormatter.ofPattern("MM-dd")

    val formatterTime_HH_MM = DateTimeFormatter.ofPattern("HH:mm")
    val formatterTime_HH_MM_SS = DateTimeFormatter.ofPattern("HH:mm:ss")
    val formatterTime_Hour = DateTimeFormatter.ofPattern("HH")
    val formatterTime_Minute = DateTimeFormatter.ofPattern("mm")
    val formatterTime_Second = DateTimeFormatter.ofPattern("ss")

    val formatterAllWithT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
    val formatterAll = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    // 常量池
    const val APP_BIRTHDAY = "2023-10-16"

    // 日期
    private var today: LocalDate = LocalDate.now()
    var currentTime = LocalDateTime.now()
        private set
    private var date = Date()


    val Date_yyyy_MM: String = simpleFormatter_YYYY_MM.format(date)
    val Date_MM_dd: String = simpleFormatter_MM_DD.format(date)
    val Date_MM: String = simpleFormatter_Month.format(date)
    val Date_dd: String = simpleFormatter_Day.format(date)
    val Date_yyyy: String = simpleFormatter_Year.format(date)
    val Date_yyyy_MM_dd: String = simpleFormatter_YYYY_MM_DD.format(date)
    private var dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)

    // 周数
    var currentWeek by mutableStateOf(1L)
        private set
    //周几
    val dayWeek = dayOfWeek - 1

    //时间
    val Time_HH_MM = currentTime.format(formatterTime_HH_MM)
    val Time_HH_MM_SS = currentTime.format(formatterTime_HH_MM_SS)
    val Time_Hour = currentTime.format(formatterTime_Hour)
    val Time_Minute = currentTime.format(formatterTime_Minute)
    val Time_Second = currentTime.format(formatterTime_Second)

    // 明天
    val tomorrow_MM_DD: String = today.plusDays(1).format(formatter_MM_DD)
    val tomorrow_YYYY_MM_DD: String = today.plusDays(1).format(formatter_YYYY_MM_DD)

    val DateTime_T = Date_yyyy_MM_dd + "T" + Time_HH_MM_SS
    val DateTimeBeanNow = DateTimeBean(
        Date_yyyy.toInt(),
        Date_MM.toInt(),
        Date_dd.toInt(),
        Time_Hour.toInt(),
        Time_Minute.toInt()
    )

    //计算目前已经过了多久
    fun getPercent(startDateStr: String, endDateStr: String): Double {
        // 将字符串转换为 LocalDate
        val startDate = LocalDate.parse(startDateStr, formatter_YYYY_MM_DD)
        val endDate = LocalDate.parse(endDateStr, formatter_YYYY_MM_DD)
        // 计算总天数和已过天数
        val totalDays = endDate.toEpochDay() - startDate.toEpochDay()
        val pastDays = today.toEpochDay() - startDate.toEpochDay()
        // 计算百分比
        val percentage = pastDays.toDouble() safeDiv totalDays.toDouble()
        return percentage
    }
    //计算目前已经过了多久
    fun getPercentTime(startTimeStr: String, endTimeStr: String): Double {
        val startTime = LocalTime.parse(startTimeStr, formatterTime_HH_MM)
        val endTime = LocalTime.parse(endTimeStr, formatterTime_HH_MM)

        val totalSeconds = Duration.between(startTime, endTime).seconds.toDouble()
        val passedSeconds = Duration.between(startTime, currentTime).seconds.toDouble()

        val percentage = (passedSeconds safeDiv totalSeconds).coerceIn(0.0, 1.0)
        return percentage
    }
    fun getPassedMinutesInRange(startTimeStr: String, endTimeStr: String): Int? {
        val startTime = LocalTime.parse(startTimeStr, formatterTime_HH_MM)
        val endTime = LocalTime.parse(endTimeStr, formatterTime_HH_MM)
        val now = LocalTime.now()
        return when {
            now.isBefore(startTime) -> 0
            now.isAfter(endTime) -> null
            else -> Duration.between(startTime, currentTime).toMinutes().toInt()
        }
    }


    //<0是已完成 >0未完成
    fun compareTime(endTime: String,startTime : String = Time_HH_MM): TimeState {
        // 将字符串转换为 LocalTime 格式
        try {
            val last = LocalTime.parse(endTime, formatterTime_HH_MM)
            val now = LocalTime.parse(startTime, formatterTime_HH_MM)

            // 比较时间：返回值 <0 表示 last 早于 now，>0 表示 last 晚于 now，0 表示相等
            return if(last > now) {
                TimeState.NOT_STARTED
            } else if(last < now) {
                TimeState.ENDED
            } else {
                TimeState.ONGOING
            }
        } catch (e: Exception) {
            LogUtil.error(e)
            return TimeState.NOT_STARTED
        }
    }
    //<0是已完成 >0未完成
    fun compareTimeDate(endTime: String,startTime : String = Date_yyyy_MM_dd): TimeState {
        // 将字符串转换为 LocalTime 格式
        try {
            val last = LocalTime.parse(endTime, formatter_YYYY_MM_DD)
            val now = LocalTime.parse(startTime, formatter_YYYY_MM_DD)

            // 比较时间：返回值 <0 表示 last 早于 now，>0 表示 last 晚于 now，0 表示相等
            return if(last > now) {
                TimeState.NOT_STARTED
            } else if(last < now) {
                TimeState.ENDED
            } else {
                TimeState.ONGOING
            }
        } catch (e: Exception) {
            LogUtil.error(e)
            return TimeState.NOT_STARTED
        }
    }


    /*
    传入startTime,endTime都是HH:MM字符串，比较本地时间，是否进行中，未开始，已结束，返回三种结果，用枚举enums定义返回类型
     */

    enum class TimeState {
        ONGOING,      // 进行中
        NOT_STARTED,  // 未开始
        ENDED         // 已结束
    }

    fun getTimeStateReal(startTime: String, endTime: String) = getTimeState(startTime,endTime, LocalTime.now().format(formatterTime_HH_MM))

    // 空 则用初始化的时间作为now，若想传入最新时间，需要自己在外面更新，用updateTime方法
    fun getTimeState(startTime: String, endTime: String,nowTime : String? = null): Pair<TimeState, Float> {
        try {
            val start = LocalTime.parse(startTime, formatterTime_HH_MM)
            val end = LocalTime.parse(endTime, formatterTime_HH_MM)
            val now = LocalTime.parse(nowTime ?: Time_HH_MM, formatterTime_HH_MM)

            return when {
                now.isBefore(start) -> Pair(TimeState.NOT_STARTED,0f) // 当前时间早于开始时间
                now.isAfter(end) -> Pair(TimeState.ENDED,1f)       // 当前时间晚于结束时间
                else -> {
                    // 当前时间在开始和结束之间
                    val total = Duration.between(start, end).toMillis()
                    val elapsed = Duration.between(start, now).toMillis()
                    Pair(TimeState.ONGOING,elapsed.toFloat() safeDiv total.toFloat() )
                }
            }
        } catch (e : Exception) {
            LogUtil.error(e)
            return Pair(TimeState.NOT_STARTED,0f)
        }
    }

    fun daysBetween(dateString: String): Long {
        val inputDate = LocalDate.parse(dateString, formatter_YYYY_MM_DD)
        // 计算两个日期之间的天数
        return ChronoUnit.DAYS.between(today, inputDate)
    }

    fun getToday() = today

    fun updateTime(formatter : DateTimeFormatter = formatterTime_HH_MM, onChange : (String) -> Unit) = onChange(
        LocalDateTime.now().format(formatter))

    fun isTodayAnniversary(dateString: String): Boolean {
        return try {
            val inputMonthDay = MonthDay.parse(dateString, formatter_MM_DD)
            val todayMonthDay = MonthDay.from(today)
            inputMonthDay == todayMonthDay
        } catch (e: Exception) {
            LogUtil.error(e)
            false // 日期格式不对时，返回 false
        }
    }

    fun getMondayOfWeek(date: LocalDate): String {
        // Kotlin 的 DayOfWeek 是 1=Monday, 7=Sunday
        val diff = date.dayOfWeek.value - DayOfWeek.MONDAY.value
        val monday = date.minusDays(diff.toLong())
        return monday.toString() // 默认格式就是 YYYY-MM-DD
    }

    fun isCurrentMonth(yearMonthString: String): Boolean {
        return try {
            val inputYearMonth = YearMonth.parse(yearMonthString, formatter_YYYY_MM)
            val currentYearMonth = YearMonth.now()
            inputYearMonth == currentYearMonth
        } catch (e: Exception) {
            LogUtil.error(e)
            false // 格式错误时返回 false
        }
    }
    fun isOnWeekend() = dayWeek == 6 || dayWeek == 0


    fun addMinutes(time: String,minutesToAdd : Long = MyApplication.MINUTES_DURATION_OF_EACH_PERIOD.toLong()): String? = try {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        LocalTime.parse(time, formatter).plusMinutes(minutesToAdd).format(formatter)
    } catch (e : Exception) {
        LogUtil.error(e)
        null
    }

    // 计算两个HH:MM的分钟数
    fun getMinutesBetween(time : Pair<String,String>) = try {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        val first = LocalTime.parse(time.first, formatter)
        val second = LocalTime.parse(time.second, formatter)
        (second.hour * 60 + second.minute) - (first.hour * 60 + first.minute)
    } catch (e : Exception) {
        LogUtil.error(e)
        null
    }

    fun getMinutesBetweenDesc(time: Pair<String, String>) : String? {
        val minutes = getMinutesBetween(time) ?: return null
        val minute = minutes % 60L
        val hour = minutes / 60L
        return if(minute == 0L) {
            if(hour == 0L) {
                "0分钟"
            } else {
                "${hour}小时"
            }
        } else {
            if(hour == 0L) {
                "${minute}分钟"
            } else {
                "${hour}小时${minute}分钟"
            }
        }
    }
}