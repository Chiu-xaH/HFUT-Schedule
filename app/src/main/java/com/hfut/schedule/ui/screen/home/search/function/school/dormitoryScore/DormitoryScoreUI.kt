package com.hfut.schedule.ui.screen.home.search.function.school.dormitoryScore

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import com.hfut.schedule.R
import com.hfut.schedule.application.MyApplication
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.parse.SemesterParser
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.ClipBoardHelper
import com.hfut.schedule.logic.util.sys.datetime.DateTimeManager
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.network.CommonNetworkScreen

import com.hfut.schedule.ui.component.screen.pager.PaddingForPageControllerButton
import com.hfut.schedule.ui.component.screen.pager.PageController
import com.hfut.schedule.ui.component.status.EmptyIcon
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.nav.destination.DormitoryDestination
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.rememberHazeBlur

import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.component.text.BottomTip
import com.xah.common.ui.style.align.RowHorizontal
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.common.ui.style.padding.appNavigationBarPadding
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DormitoryScoreScreen(
    vm: NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val dormitoryUiState by vm.dormitoryFromCommunityResp.state.collectAsState()
    val dormitoryInfoUiState by vm.dormitoryInfoFromCommunityResp.state.collectAsState()
    val dormitoryScoreUiState by vm.dormitoryScoreResp.state.collectAsState()
    val semester by produceState<Int?>(initialValue = null) {
        value = SemesterParser.getSemester()
    }
    var week by remember { mutableStateOf<Int?>(null) }

    val refreshNetworkScore  : suspend () -> Unit = m@ {
        if(semester == null) {
            showToast("学期为空")
            return@m
        }
        prefs.getString("TOKEN",EMPTY_STRING)?.let {
            vm.dormitoryScoreResp.clear()
            vm.getDormitoryScore(it,week, semester?.let { s -> SemesterParser.parseSemesterForDormitory(s)})
        }
    }
    val scrollState = rememberScrollState()

    LaunchedEffect(week,semester) {
        if(semester == null) {
            return@LaunchedEffect
        }
        refreshNetworkScore()
    }

    val refreshNetwork : suspend () -> Unit = m@ {
        if(dormitoryInfoUiState is NetworkUiState.Success) {
            return@m
        }
        prefs.getString("TOKEN",EMPTY_STRING)?.let {
            vm.dormitoryFromCommunityResp.clear()
            vm.getDormitory(it)
            if(vm.dormitoryFromCommunityResp.state.first() is NetworkUiState.Success) {
                vm.getDormitoryInfo(it)
            }
        }
    }
    LaunchedEffect(Unit) {
        launch {
            week = if(DateTimeManager.currentWeek in 1..MyApplication.MAX_WEEK) {
                DateTimeManager.currentWeek.toInt()
            } else {
                1
            }
        }
        launch {
            refreshNetwork()
        }
    }
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                MediumTopAppBar(
                    modifier = Modifier.topBarBlur(hazeState),
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(DormitoryDestination.title.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            week?.let { page ->
                PageController(
                    scrollState = scrollState,
                    currentPage = page,
                    onNextPage = { week = it },
                    onPreviousPage = { week = it },
                    range = Pair(1, MyApplication.MAX_WEEK),
                    resetPage = DateTimeManager.currentWeek.toInt(),
                    text = "第${page}周",
                    modifier = Modifier.appNavigationBarPadding()
                )
            }
            Column(
                modifier = Modifier
                    .hazeSource(hazeState)
                    .verticalScroll(scrollState)
                    .fillMaxSize()
            ) {
                InnerPaddingHeight(innerPadding,true)
                DividerTextExpandedWith("寝室信息") {
                    CommonNetworkScreen(dormitoryUiState,isFullScreen = false, onReload = refreshNetwork) {
                        val data = (dormitoryUiState as NetworkUiState.Success).data
                        CustomCard(color = cardNormalColor()) {
                            Column {
                                TransplantListItem(
                                    headlineContent = { Text( data.dormitory + " " + data.room)},
                                    overlineContent = { Text("所在寝室") },
                                    leadingContent = {
                                        Icon(painterResource(R.drawable.bed),null)
                                    }
                                )
                                PaddingHorizontalDivider()
                                CommonNetworkScreen(dormitoryInfoUiState,isFullScreen = false, onReload = refreshNetwork) {
                                    val data2 = (dormitoryInfoUiState as NetworkUiState.Success).data
                                    Column {
                                        for(i in data2) {
                                            TransplantListItem(
                                                headlineContent = {
                                                    Text(i.name + " | " + i.studentId)
                                                },
                                                modifier = Modifier.clickable {
                                                    ClipBoardHelper.copy(i.studentId)
                                                },
                                                overlineContent = { Text("寝室成员") },
                                                leadingContent = {
                                                    Icon(painterResource(R.drawable.person),null)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                DividerTextExpandedWith("卫生评分") {
                    CommonNetworkScreen(dormitoryScoreUiState,isFullScreen = false, onReload = refreshNetworkScore) {
                        val data = (dormitoryScoreUiState as NetworkUiState.Success).data
                        Column {
                            if(data.isEmpty()) {
                                EmptyIcon("未查询到评分")
                            } else {
                                CustomCard(color = cardNormalColor())  {
                                    for(index in data.indices step 2) {
                                        val item = data[index]
                                        RowHorizontal {
                                            TransplantListItem(
                                                overlineContent = { Text(item.title) },
                                                headlineContent = { Text(item.value) },
                                                modifier = Modifier.weight(.5f)
                                            )
                                            if(index + 1 < data.size) {
                                                val item2 = data[index+1]
                                                TransplantListItem(
                                                    overlineContent = { Text(item2.title) },
                                                    headlineContent = { Text(item2.value) },
                                                    modifier = Modifier.weight(.5f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            semester?.let {
                                val text = SemesterParser.parseSemester(it)
                                BottomTip(text)
                            }
                        }
                    }
                }
                PaddingForPageControllerButton()
                InnerPaddingHeight(innerPadding,false)
            }
        }
    }
}