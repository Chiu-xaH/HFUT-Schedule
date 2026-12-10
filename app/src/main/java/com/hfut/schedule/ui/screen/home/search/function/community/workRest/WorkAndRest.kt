package com.hfut.schedule.ui.screen.home.search.function.community.workRest


import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.hfut.schedule.R
import com.hfut.schedule.logic.network.repo.JxglstuRepository
import com.hfut.schedule.logic.util.network.MyApiParse.getMy
import com.hfut.schedule.logic.util.parse.roundOffString
import com.hfut.schedule.logic.util.sys.ClipBoardHelper
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.network.api.model.response.json.jxglstu.lesson.JxglstuCourseTimeResult
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.LargeCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.text.DividerText
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.nav.destination.WorkAndRestDestination
import com.hfut.schedule.ui.screen.home.search.function.jxglstu.totalCourse.getFormCommunity
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

@Composable
private fun WorkAndRestUi(
    friendUserName : String? = null,
    innerPadding : PaddingValues
) {
    val data = remember(friendUserName) { getFormCommunity(friendUserName) } ?: return
    with(data) {
        LazyColumn {
            item { InnerPaddingHeight(innerPadding,true) }
            item {
                val startDate = remember(data) { start.substringBefore(" ") }
                val endDate = remember(data) { end.substringBefore(" ") }
                DividerTextExpandedWith("学期") {
                    LargeCard(title = termYear + "学年 第${termPeriod}学期") {
                        Row {
                            TransplantListItem(
                                headlineContent = { Text(startDate) },
                                overlineContent = { Text("开始")},
                                modifier = Modifier.weight(.5f),
                            )
                            TransplantListItem(
                                overlineContent = { Text("结束")},
                                headlineContent = { Text(endDate) },
                                modifier = Modifier.weight(.5f)
                            )
                        }
                        Row {
                            TransplantListItem(
                                headlineContent = { Text("$currentWeek / $totalWeekCount") },
                                overlineContent = { Text("教学周")},
                                modifier = Modifier.weight(.5f)
                            )
                            val percent = DateTimeManager.getPercent(startDate,endDate)

                            if(percent < 0.0) {
                                // 未开始
                                TransplantListItem(
                                    headlineContent = { Text("${DateTimeManager.daysBetween(startDate)}天后") },
                                    overlineContent = { Text("未开学")},
                                    modifier = Modifier.weight(.5f)
                                )
                            } else if(percent >= 1.0) {
                                // 已结束
                                TransplantListItem(
                                    headlineContent = { Text("本学期已结束")},
                                    modifier = Modifier.weight(.5f)
                                )
                            } else {
                                TransplantListItem(
                                    headlineContent = { Text("${(percent*100).roundOffString(1)}%") },
                                    overlineContent = { Text("已过")},
                                    modifier = Modifier.weight(.5f)
                                )
                            }
                        }
                    }
                }
            }
            item {
                DividerTextExpandedWith("作息") {
                    CustomCard(color = cardNormalColor()) {
                        Column {
                            if(startTime.size == endTime.size) {
                                for(i in startTime.indices step 2) {
                                    Row {
                                        TransplantListItem(
                                            headlineContent = { Text(startTime[i] + " ~ " + endTime[i]) },
                                            overlineContent = { Text("第${i+1}节")},
                                            modifier = Modifier.weight(.5f)
                                        )
                                        if(i+1 < startTime.size) {
                                            TransplantListItem(
                                                headlineContent = { Text(startTime[i+1] + " ~ " + endTime[i+1]) },
                                                overlineContent = { Text("第${i+2}节")},
                                                modifier = Modifier.weight(.5f)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row {
                                    TransplantListItem(
                                        headlineContent = { Text(startTime.joinToString("\n")) },
                                        overlineContent = { Text("上课时间")},
                                        modifier = Modifier.weight(.5f)
                                    )
                                    TransplantListItem(
                                        headlineContent = { Text(endTime.joinToString("\n")) },
                                        overlineContent = { Text("下课时间")},
                                        modifier = Modifier.weight(.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if(basicInfoList.isNotEmpty()) {
                item {
                    DividerText("线下课程")
                }
            }
            items(basicInfoList.size, key = { basicInfoList[it].courseId }) { index ->
                val item = basicInfoList[index]
                val type = item.type
                val str = type?.let { " | $it" } ?: EMPTY_STRING
                val id = item.courseId
                CardListItem(
                    headlineContent = { Text(item.courseName) },
                    supportingContent = { Text(item.className)},
                    overlineContent = { Text("学分 ${item.credit}" + " | $id"+ str)},
                    leadingContent = { Text((index+1).toString())},
                    modifier = Modifier.clickable {
                        ClipBoardHelper.copy(id)
                    }
                )
            }
            item { InnerPaddingHeight(innerPadding,false) }
        }
    }
}

@Composable
private fun WorkAndRestUiV2(
    innerPadding : PaddingValues
) {
    val communityData = remember { getFormCommunity() }
    val jxglstuData by produceState<JxglstuCourseTimeResult?>(initialValue = null) {
        value = JxglstuRepository.getLessonTimesFromCache()
    }
    val jxglstuList = jxglstuData?.courseUnitList ?: emptyList()

    LazyColumn {
        item { InnerPaddingHeight(innerPadding,true) }
        if(communityData != null) {
            item {
                with(communityData) {
                    val startDate = remember(communityData) { start.substringBefore(" ") }
                    val endDate = remember(communityData) { end.substringBefore(" ") }
                    DividerTextExpandedWith("学期") {
                        LargeCard(title = termYear + "学年 第${termPeriod}学期") {
                            Row {
                                TransplantListItem(
                                    headlineContent = { Text(startDate) },
                                    overlineContent = { Text("开始")},
                                    modifier = Modifier.weight(.5f),
                                )
                                TransplantListItem(
                                    overlineContent = { Text("结束")},
                                    headlineContent = { Text(endDate) },
                                    modifier = Modifier.weight(.5f)
                                )
                            }
                            Row {
                                TransplantListItem(
                                    headlineContent = { Text("$currentWeek / $totalWeekCount") },
                                    overlineContent = { Text("教学周")},
                                    modifier = Modifier.weight(.5f)
                                )
                                val percent = DateTimeManager.getPercent(startDate,endDate)

                                if(percent < 0.0) {
                                    // 未开始
                                    TransplantListItem(
                                        headlineContent = { Text("${DateTimeManager.daysBetween(startDate)}天后") },
                                        overlineContent = { Text("未开学")},
                                        modifier = Modifier.weight(.5f)
                                    )
                                } else if(percent >= 1.0) {
                                    // 已结束
                                    TransplantListItem(
                                        headlineContent = { Text("本学期已结束")},
                                        modifier = Modifier.weight(.5f)
                                    )
                                } else {
                                    TransplantListItem(
                                        headlineContent = { Text("${(percent*100).roundOffString(1)}%") },
                                        overlineContent = { Text("已过")},
                                        modifier = Modifier.weight(.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if(jxglstuList.isNotEmpty()) {
            item {
                DividerTextExpandedWith( jxglstuData?.nameZh ?: "作息") {
                    CustomCard(color = cardNormalColor()) {
                        Column {
                            for(i in jxglstuList.indices step 2) {
                                Row {
                                    val item = jxglstuList[i]
                                    TransplantListItem(
                                        headlineContent = { Text(item.startTimeText + " ~ " + item.endTimeText) },
                                        overlineContent = { Text(item.nameZh)},
                                        modifier = Modifier.weight(.5f)
                                    )
                                    if(i+1 < jxglstuList.size) {
                                        val item2 = jxglstuList[i+1]
                                        TransplantListItem(
                                            headlineContent = { Text(item2.startTimeText + " ~ " + item2.endTimeText) },
                                            overlineContent = { Text(item2.nameZh)},
                                            modifier = Modifier.weight(.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { InnerPaddingHeight(innerPadding,false) }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun WorkAndRest() {
    val navController = LocalNavController.current

    TransplantListItem(
        headlineContent = { ScrollText(text = WorkAndRestDestination.TITLE.asString()) },
        leadingContent = {
            Icon(painterResource(WorkAndRestDestination.ICON), contentDescription = null)
        },
        modifier = Modifier.clickable {
            navController.push(WorkAndRestDestination())
        }
    )
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TimeTableScreen(
    friendId : String?
) {
    val hazeState = rememberHazeBlur()
    val url by produceState<String?>(initialValue = null) {
        value = try {
            getMy()!!.schoolCalendarUrl
        } catch (e:Exception) {
            LogUtil.error(e)
            null
        }
    }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val backdrop = rememberLayerBackdrop()

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = Modifier.topBarBlur(hazeState),
                colors = topBarTransplantColor(),
                title = { Text(WorkAndRestDestination.TITLE.asString(), style = topBarTitleStyle()) },
                navigationIcon = {
                    TopBarNavigationIcon()
                },
                actions = {
                    LiquidButton(
                        onClick = {
                            scope.launch {
                                if(url == null) {
                                    showToast("正在从云端获取数据")
                                } else {
                                    Starter.startWebUrlInner(context,url!!,"校历", icon = R.drawable.schedule)
                                    showToast("即将打开网页链接,可自行下载或保存图片")
                                }
                            }
                        },
                        backdrop = backdrop,
                        hazeState = hazeState,
                        modifier = Modifier.padding(end = BUTTON_END_PADDING)
                    ) {
                        Text("校历")
                    }
                }
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .backDropSource(backdrop)
                .hazeSource(hazeState)
                .fillMaxSize()
        ) {
            if(friendId == null) {
                WorkAndRestUiV2(innerPadding)
            } else {
                WorkAndRestUi(friendId,innerPadding)
            }
        }
    }
}