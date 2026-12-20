package com.hfut.schedule.ui.screen.home.calendar.timetable.logic

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

import com.hfut.schedule.application.MyApplication
import com.hfut.schedule.logic.database.core.DataBaseManager
import com.hfut.schedule.logic.database.entity.CustomEventType
import com.hfut.schedule.logic.database.util.CustomEventMapper.entityToDto
import com.hfut.schedule.network.api.model.response.json.jxglstu.lesson.JxglstuCourseTableResponse
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppCourseTableResponse
import com.hfut.schedule.logic.util.network.toStr
import com.hfut.schedule.logic.util.parse.SemesterParser
import com.hfut.schedule.logic.util.storage.file.LargeStringDataManager
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager.ShowTeacherConfig
import com.hfut.schedule.network.core.GsonInstance
import com.hfut.schedule.ui.screen.home.calendar.common.autoCalculateAndUpdateTermStartDate
import com.hfut.schedule.ui.screen.home.calendar.common.dateToWeek
import com.hfut.schedule.ui.screen.home.calendar.common.examToCalendar
import com.hfut.schedule.ui.screen.home.calendar.common.weekToDate
import com.hfut.schedule.ui.screen.home.calendar.jxglstu.distinctUnit
import com.hfut.schedule.ui.screen.home.focus.funiction.parseTimeItem
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.totalCourse.getCoursesFromCommunity
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.first
import kotlin.collections.plus

// 分配20周
suspend fun allToTimeTableDataUniApp(): List<List<TimeTableItem>> = withContext(Dispatchers.Default) {
    // 并发调用三个数据源
    val jxglstuDeferred = async { uniAppToTimeTableData() }
    val focusDeferred = async { focusToTimeTableData() }
    val examDeferred = async { examToTimeTableData() }

    val jxglstuList = jxglstuDeferred.await()
    val focusList = focusDeferred.await()
    val examList = examDeferred.await()

    // 合并：按周（index）叠加三个来源
    List(MyApplication.MAX_WEEK) { i ->
        jxglstuList[i] + focusList[i]+ examList[i]
    }
}

suspend fun allToTimeTableData(friendStudentId: String?): List<List<TimeTableItem>> = withContext(Dispatchers.Default) {
    // 并发调用三个数据源
    val jxglstuDeferred = async { communityToTimeTableData(friendStudentId) }
    if(friendStudentId != null) {
        return@withContext jxglstuDeferred.await()
    }
    val focusDeferred = async { focusToTimeTableData() }
    val examDeferred = async { examToTimeTableData() }

    val jxglstuList = jxglstuDeferred.await()
    val focusList = focusDeferred.await()
    val examList = examDeferred.await()

    // 合并：按周（index）叠加三个来源
    List(MyApplication.MAX_WEEK) { i ->
        jxglstuList[i] + focusList[i]+ examList[i]
    }
}

suspend fun allToTimeTableData(): List<List<TimeTableItem>> = withContext(Dispatchers.Default) {
    // 并发调用三个数据源
    val jxglstuDeferred = async { jxglstuToTimeTableData() }
    val focusDeferred = async { focusToTimeTableData() }
    val examDeferred = async { examToTimeTableData() }

    val jxglstuList = jxglstuDeferred.await()
    val focusList = focusDeferred.await()
    val examList = examDeferred.await()

    // 合并：按周（index）叠加三个来源
    List(MyApplication.MAX_WEEK) { i ->
        jxglstuList[i] + focusList[i]+ examList[i]
    }
}

private suspend fun uniAppToTimeTableData(): List<List<TimeTableItem>> {
    val json = LargeStringDataManager.read(LargeStringDataManager.getUniAppCoursesKey(SemesterParser.getSemester()))
        ?: return List(MyApplication.MAX_WEEK) { emptyList<TimeTableItem>() }
    var tag = false
    try {
        val result = List(MyApplication.MAX_WEEK) { mutableStateListOf<TimeTableItem>() }
        val list = GsonInstance.fromJson(json, UniAppCourseTableResponse::class.java).data
        val enableCalendarShowTeacher = DataStoreManager.enableCalendarShowTeacher.first()
        for(item in list) {
            val courseName = item.course.nameZh
            val multiTeacher = item.teacherAssignmentList.size > 1
            for(schedule in item.schedules) {
                val list = result[schedule.weekIndex-1]
                if(!tag) {
                    autoCalculateAndUpdateTermStartDate(schedule.weekIndex,schedule.weekday,schedule.date)
                    tag = true
                }
                val teacher = when(enableCalendarShowTeacher) {
                    ShowTeacherConfig.ALL.code -> schedule.teacherName
                    ShowTeacherConfig.ONLY_MULTI.code -> {
                        if(multiTeacher) {
                            schedule.teacherName
                        } else {
                            null
                        }
                    }
                    else -> null
                }
                list.add(
                    TimeTableItem(
                        teacher = teacher?.trim(),
                        type = TimeTableType.COURSE,
                        name = courseName.trim(),
                        dayOfWeek = schedule.weekday,
                        startTime = parseJxglstuIntTime(schedule.startTime),
                        endTime = parseJxglstuIntTime(schedule.endTime),
                        place = schedule.room?.nameZh?.trim(),
                        detail = TimeTableDetail(
                            teacher = schedule.teacherName,
                            date = schedule.date,
                            classes = null,
                            code = item.code
                        )
                    )
                )
            }
        }
        // 去重
        distinctForUniApp(result)
        return result
    } catch (e : Exception) {
        LogUtil.error(e)
        return List(MyApplication.MAX_WEEK) { emptyList<TimeTableItem>() }
    }
}

private suspend fun jxglstuToTimeTableData(): List<List<TimeTableItem>> {
    val json = LargeStringDataManager.read(LargeStringDataManager.getJxglstuDatumKey(SemesterParser.getSemester()))
        ?: return List(MyApplication.MAX_WEEK) { emptyList<TimeTableItem>() }
    var tag = false
    try {
        val result = List(MyApplication.MAX_WEEK) { mutableStateListOf<TimeTableItem>() }

        val datumResponse = GsonInstance.fromJson(json, JxglstuCourseTableResponse::class.java)
        val scheduleList = datumResponse.result.scheduleList
        val lessonList = datumResponse.result.lessonList
        // 根据id得到课程名
        val courseNameMap = mutableMapOf<String, String>()
        val multiTeacherMap = mutableMapOf<String, Int>()
        for(item in lessonList) {
            courseNameMap[item.id] = item.courseName
            multiTeacherMap[item.id] = item.teacherAssignmentList.size
        }
        val enableCalendarShowTeacher = DataStoreManager.enableCalendarShowTeacher.first()

        // 一堂课有多个老师的，合并
        val scheduleGroups = scheduleList.groupBy {
            listOf(
                // 课程
                it.lessonId,
                // 日期
                it.date,
                // 时间
                it.startTime, it.endTime,
                // 地点
                it.room
            )
        }
        for(group in scheduleGroups.values) {
            val item = group.first()
            val list = result[item.weekIndex-1]
            if(!tag) {
                autoCalculateAndUpdateTermStartDate(item.weekIndex,item.weekday,item.date)
                tag = true
            }
            val personNames = group
                .map { it.personName.trim() }
                .distinct()
            val teachers = personNames.joinToString(", ")
            val teacher = when(enableCalendarShowTeacher) {
                ShowTeacherConfig.ALL.code -> teachers
                ShowTeacherConfig.ONLY_MULTI.code -> {
                    multiTeacherMap[item.lessonId.toString()]?.let { size ->
                        if(size > 1) {
                            teachers
                        } else {
                            null
                        }
                    }
                }
                else -> null
            }
            list.add(
                TimeTableItem(
                    teacher = teacher?.trim(),
                    type = TimeTableType.COURSE,
                    name = item.lessonId.toString().let { courseNameMap[it] ?: it }.trim(),
                    dayOfWeek = item.weekday,
                    startTime = parseJxglstuIntTime(item.startTime),
                    endTime = parseJxglstuIntTime(item.endTime),
                    place = item.room?.nameZh?.trim(),
                    detail = TimeTableDetail(
                        teacher = teachers,
                        date = item.date,
                        classes = null,
                        code = null
                    )
                )
            )
        }
        // 去重
        distinctUnit(result)
        return result
    } catch (e : Exception) {
        LogUtil.error(e)
        return List(MyApplication.MAX_WEEK) { emptyList() }
    }
}

private suspend fun focusToTimeTableData(): List<List<TimeTableItem>> {
    try {
        val result = List(MyApplication.MAX_WEEK) { mutableStateListOf<TimeTableItem>() }
        val focusList = DataBaseManager.customEventDao.getAll(CustomEventType.SCHEDULE.name).map {
            entityToDto(it)
        }
        for(item in focusList) {
            val start = item.dateTime.start.toStr().split(" ")
            if(start.size != 2) {
                continue
            }
            val startDate = start[0]
            val startTime = start[1]
            val weekInfo = dateToWeek(startDate) ?: continue

            val end = item.dateTime.end.toStr().split(" ")
            if(end.size != 2) {
                continue
            }
            val endDate = end[0]
            val endTime = end[1]

            // 是同一周
            val week = weekInfo.first
            if(week > MyApplication.MAX_WEEK || week < 1) {
                // 跳过
                continue
            }
            val list = result[week-1]
            val name = item.title
            val place = item.description

            // 跨天日程将其分裂 但是顶部强制8:00，底部强制22:00 例如一个12-05 12:00 ~ 12-07 14:00 日程，分裂为12-05 12:00~22:00,12-06 08:00~22:00,12-07 08:00~14:00
            if(endDate != startDate) {
                var currentDate = LocalDate.parse(startDate)
                val endLocalDate = LocalDate.parse(endDate)

                while (!currentDate.isAfter(endLocalDate)) {
                    val isFirstDay = currentDate == LocalDate.parse(startDate)
                    val isLastDay = currentDate == endLocalDate

                    val currentWeek = dateToWeek(currentDate.toString()) ?: continue
                    val list = result[currentWeek.first - 1]

                    val currentStartTime = when {
                        isFirstDay -> startTime
                        else -> DEFAULT_START_TIME
                    }
                    val currentEndTime = when {
                        isLastDay -> endTime
                        else -> DEFAULT_END_TIME
                    }

                    list.add(
                        TimeTableItem(
                            type = TimeTableType.FOCUS,
                            name = name.trim(),
                            dayOfWeek = currentWeek.second,
                            startTime = currentStartTime,
                            endTime = currentEndTime,
                            place = place?.trim(),
                            teacher = null,
                            detail = TimeTableDetail(
                                teacher = null,
                                date = currentDate.toString(),
                                classes = null,
                                code = null,
                                eventId = item.id,
                            )
                        )
                    )
                    currentDate = currentDate.plusDays(1)
                }

            } else {
                // 同一天
                list.add(
                    TimeTableItem(
                        type = TimeTableType.FOCUS,
                        name = name.trim(),
                        dayOfWeek = weekInfo.second,
                        startTime = startTime,
                        endTime = endTime,
                        place = place?.trim(),
                        teacher = null,
                        detail = TimeTableDetail(
                            teacher = null,
                            date = startDate,
                            classes = null,
                            code = null,
                            eventId = item.id,
                        )
                    )
                )
            }
        }
        return result
    } catch (e : Exception) {
        LogUtil.error(e)
        return List(MyApplication.MAX_WEEK) { emptyList() }
    }
}

private suspend fun examToTimeTableData(): List<List<TimeTableItem>> {
    try {
        val result = List(MyApplication.MAX_WEEK) { mutableStateListOf<TimeTableItem>() }
        val examList = examToCalendar()
        for (item in examList) {
            val startTime = item.startTime ?: continue
            val endTime = item.endTime ?: continue
            val startDate = item.day ?: continue
            val weekInfo = dateToWeek(startDate) ?: continue

            val list = result[weekInfo.first-1]

            val name = item.course ?: continue
            val place = item.place
            list.add(
                TimeTableItem(
                    type = TimeTableType.EXAM,
                    name = (name + (item.type?.let { "-$it" } ?: EMPTY_STRING)).trim(),
                    dayOfWeek = weekInfo.second,
                    startTime = startTime,
                    endTime = endTime,
                    place = place?.trim(),
                    teacher = null,
                    detail = TimeTableDetail(
                        teacher = null,
                        date = startDate,
                        classes = null,
                        code = null
                    )
                )
            )
        }
        return result
    } catch (e : Exception) {
        LogUtil.error(e)
        return List(MyApplication.MAX_WEEK) { emptyList() }
    }
}

private suspend fun communityToTimeTableData(friendStudentId : String? = null) : List<List<TimeTableItem>> {
    val result = List(MyApplication.MAX_WEEK) { mutableStateListOf<TimeTableItem>() }
    try {
        val enableCalendarShowTeacher = DataStoreManager.enableCalendarShowTeacher.first()

        repeat(MyApplication.MAX_WEEK) { week ->
            val originalData = getCoursesFromCommunity(targetWeek = week+1, friendUserName = friendStudentId)
            val list = result[week]
            repeat(7) { weekday ->
                val data = originalData[weekday].flatten()
                for(item in data) {
                    val time = item.classTime.split("-")
                    if(time.size != 2) {
                        continue
                    }
                    val teacher = when(enableCalendarShowTeacher) {
                        ShowTeacherConfig.ALL.code -> item.teacher
                        else -> null
                    }
                    list.add(
                        TimeTableItem(
                            teacher = teacher?.trim(),
                            type = TimeTableType.COURSE,
                            name = item.name.trim(),
                            dayOfWeek = weekday + 1,
                            startTime = time[0],
                            endTime = time[1],
                            place = item.place?.trim(),
                            detail = TimeTableDetail(
                                teacher = item.teacher,
                                date = weekToDate(week+1,weekday+1) ?: "Error",
                                classes = null,
                                code = null
                            )
                        )
                    )
                }
            }
        }
    } catch (e : Exception) {
        LogUtil.error(e)
    }
    distinctForCommunity(result)
    return result
}

fun parseJxglstuIntTime(time : Int) : String {
    val hour = time / 100
    val minute = time % 100
    return "${parseTimeItem(hour)}:${parseTimeItem(minute)}"
}



private data class TimeTableItemKey(
    val type: TimeTableType,
    val name: String,
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val place: String?
)

fun distinctForUniApp(list: List<SnapshotStateList<TimeTableItem>>) {
    for (weekList in list) {
        val uniqueItems = weekList
            .groupBy { item ->
                // 使用自定义的 Key 类进行分组
                TimeTableItemKey(
                    item.type,
                    item.name,
                    item.dayOfWeek,
                    item.startTime,
                    item.endTime,
                    item.place
                )
            }
            .map { (_, items) ->
                // 如果有多个教师，则合并
                val teachers = items.mapNotNull { it.teacher }.distinct()
                if (teachers.size > 1) {
                    // 合并教师
                    items.first().copy(teacher = teachers.joinToString(", "))
                } else {
                    // 只有一个教师
                    items.first()
                }
            }

        // 清空原列表，加入去重后的数据
        weekList.clear()
        weekList.addAll(uniqueItems)
    }
}

fun distinctForCommunity(list: List<SnapshotStateList<TimeTableItem>>) {
    for(t in list) {
        val uniqueItems = t.distinctBy {
            it.name + it.place + it.dayOfWeek + it.startTime + it.endTime
        }
        t.clear()
        t.addAll(uniqueItems)
    }
}