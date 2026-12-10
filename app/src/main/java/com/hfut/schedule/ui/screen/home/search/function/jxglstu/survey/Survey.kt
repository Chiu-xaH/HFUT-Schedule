package com.hfut.schedule.ui.screen.home.search.function.jxglstu.survey

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.hfut.schedule.logic.model.enumeration.PostMode
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.Starter.refreshLogin
import com.hfut.schedule.logic.util.sys.showToast
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.icon.LoadingIcon
import com.hfut.schedule.ui.nav.destination.SurveyDestination

import com.hfut.schedule.ui.screen.home.getJxglstuCookie
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.util.EMPTY_STRING


import com.xah.navigation.util.LocalNavController
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun Survey(
    ifSaved : Boolean,
) {
    val navController = LocalNavController.current
    val context = LocalContext.current

    TransplantListItem(
        headlineContent = { ScrollText(text = SurveyDestination.TITLE.asString())},
        leadingContent = {
            Icon(painterResource(SurveyDestination.ICON), contentDescription = null)
        },
        modifier = Modifier.clickable {
            if(ifSaved) refreshLogin(context) else {
                navController.push(SurveyDestination(ifSaved))
            }
        }
    )
}

private const val PAGE_UNI_APP = 0
private const val PAGE_JXGLSTU = 1

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SurveyScreen(
    ifSaved: Boolean,
    vm: NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    var refresh by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val backDrop = rememberLayerBackdrop()
//    val pagerState = rememberPagerState(initialPage = if(ifSaved) PAGE_UNI_APP else PAGE_JXGLSTU) { 2 }

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(
                modifier = Modifier.topBarBlur(hazeState),
            ) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(SurveyDestination.TITLE.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        Box(modifier = Modifier.padding(end = BUTTON_END_PADDING)) {
                            SurveyAllButton(vm,backDrop,hazeState) {
                                refresh = !refresh
                            }
                        }
                    }
                )
//                CustomTabRow(pagerState,listOf("合工大教务","教务系统"))
            }
        },
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .backDropSource(backDrop)
                .hazeSource(hazeState)
                .fillMaxSize()
        ) {
//            HorizontalPager(pagerState) { page ->
//                when(page) {
//                    PAGE_JXGLSTU -> {
                        SurveyUI(vm,hazeState,refresh,innerPadding)
//                    }
//                    PAGE_UNI_APP -> {
//                        CenterScreen {
//                            DevelopingIcon()
//                        }
//                    }
//                }
//            }
        }
    }
}

@Composable
private fun SurveyAllButton(
    vm: NetWorkViewModel,
    backDrop : Backdrop,
    hazeState : HazeState,
    refresh : suspend () -> Unit
) {
    val surveyListData by vm.surveyListData.state.collectAsState()
    val scope = rememberCoroutineScope()
    val refreshOne: suspend (Int) -> Unit = { id : Int ->
        val cookie = getJxglstuCookie()
        cookie?.let {
            vm.surveyData.clear()
            vm.getSurveyToken(it,id.toString())
            vm.getSurvey(it,id.toString())
        }
    }
    var successfulNum by remember { mutableIntStateOf(0) }
    var failedNum by remember { mutableIntStateOf(0) }
    var currentTeacherTask by remember { mutableStateOf(EMPTY_STRING) }
    var currentNumTask by remember { mutableIntStateOf(0) }
    var totalNum by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    Row {
        if(loading) {
            LiquidButton(
                onClick = {},
                backdrop = backDrop,
                hazeState = hazeState,
                enabled = false
            ) {
                Text("$currentTeacherTask $currentNumTask/$totalNum")
            }
            Spacer(Modifier.width(BUTTON_PADDING))
        }
        LiquidButton(
            onClick = {
                // 未评教的教师们
                scope.launch(Dispatchers.IO) {
                    val list = (surveyListData as NetworkUiState.Success).data.flatMap { it.lessonSurveyTasks }.filter { it.submitted == false }
                    if(list.isEmpty()) {
                        showToast("无未完成的评教")
                        refresh()
                        return@launch
                    }
                    totalNum = list.size
                    loading = true
                    for(task in list) {
                        val teacherName = task.teacher.person?.nameZh
                        currentTeacherTask = teacherName ?: EMPTY_STRING
                        // 跳过评教过的
                        if(task.submitted) {
                            currentNumTask++
                            continue
                        }
                        // 获取下一个教师
                        refreshOne(task.id)
                        val bean = vm.surveyData.state.first()
                        if(bean !is NetworkUiState.Success) {
                            showToast("逻辑出错(可能是教务系统反爬机制)")
                            failedNum++
                            continue
                        }
                        // 发送教评
                        val result = postSurvey(vm, PostMode.HIGH,bean.data,"好",task.id,teacherName)
                        if(result) {
                            successfulNum++
                        } else {
                            failedNum++
                        }
                        currentNumTask++
                    }
                    loading = false
                    showToast("评教完成: 成功${successfulNum} 失败${failedNum}")
                    successfulNum = 0
                    failedNum = 0
                    currentTeacherTask = EMPTY_STRING
                    currentNumTask = 0
                    totalNum = 0
                    refresh()
                }
            },
            isCircle = loading,
            backdrop = backDrop,
            hazeState = hazeState,
            enabled = surveyListData is NetworkUiState.Success && !loading
        ) {
            if(loading) {
                LoadingIcon()
            } else {
                Text("全部评教(100分)")
            }
        }
    }
}

