package com.hfut.schedule.ui.screen.home.search.function.jxglstu.program

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.hfut.schedule.network.api.model.response.json.shared.ProgramSearchPlanCourse
import com.hfut.schedule.network.api.model.response.json.uniapp.UniAppProgramData
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.showDevelopingToast
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.containerBackDrop

import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.icon.DepartmentIcons
import com.hfut.schedule.ui.component.icon.filterDepartmentName
import com.hfut.schedule.ui.component.network.CommonNetworkScreen

import com.hfut.schedule.ui.component.screen.pager.PaddingForPageControllerButton
import com.hfut.schedule.ui.component.screen.pager.PageController
import com.hfut.schedule.ui.component.status.PrepareSearchIcon
import com.hfut.schedule.ui.component.text.HazeBottomSheetTopBar
import com.hfut.schedule.ui.nav.destination.AllProgramsDestination

import com.hfut.schedule.ui.style.color.textFiledAllTransplant
import com.hfut.schedule.ui.style.color.textFiledTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.HazeBottomSheet
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.isNullOrEmptyOrBlank
import com.xah.common.ui.component.chart.StackedBarChart
import com.xah.common.ui.component.chart.StackedBarData

import com.xah.common.ui.component.text.BottomTip
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.common.ui.style.padding.NavigationBarPaddingSpacer
import com.xah.common.ui.style.padding.appNavigationBarPadding
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProgramSearchScreen(
    vm : NetWorkViewModel,
    ifSaved: Boolean,
) {
    val hazeState = rememberHazeBlur()
    var input by remember { mutableStateOf(EMPTY_STRING) }
    val backdrop = rememberLayerBackdrop()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val jwt by DataStoreManager.uniAppJwt.collectAsState(initial = null)
    var page by remember { mutableIntStateOf(1) }
    val refreshNetwork: suspend () -> Unit = m@ {
        if(jwt.isNullOrEmptyOrBlank()) {
            return@m
        }
        vm.searchProgramsResp.clear()
        vm.searchPrograms(jwt!!,page,input)
    }
    val uiState by vm.searchProgramsResp.state.collectAsState()

    LaunchedEffect(Unit) {
        vm.searchProgramsResp.emitPrepare()
    }

    var id by remember { mutableIntStateOf(-1) }
    var title by remember { mutableStateOf("培养方案详情") }
    var showBottomSheet by remember { mutableStateOf(false) }
    if (showBottomSheet) {
        HazeBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            showBottomSheet = showBottomSheet,
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                    HazeBottomSheetTopBar(title) {
                        LiquidButton(
                            onClick = {
                                // TODO json分享
                                showDevelopingToast()
                            },
                            isCircle = true,
                            hazeState = hazeState,
                            backdrop = backdrop
                        ) {
                            Icon(painterResource(R.drawable.ios_share),null)
                        }
                    }
                },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    ProgramSearchInfo(vm,id, ifSaved,hazeState)
                }
            }
        }
    }
    val scope = rememberCoroutineScope()
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(
                modifier = Modifier.topBarBlur(hazeState),
            ) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(AllProgramsDestination.TITLE.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        LiquidButton(
                            modifier = Modifier.padding(end = BUTTON_END_PADDING),
                            onClick = {
                                // TODO json分享
                                showDevelopingToast()
                            },
                            hazeState = hazeState,
                            backdrop = backdrop
                        ) {
                            Text("从文件导入")
                        }
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextField(
                        colors = textFiledAllTransplant(),
                        modifier = Modifier
                            .padding(horizontal = APP_HORIZONTAL_DP)
                            .containerBackDrop(backdrop, hazeState,MaterialTheme.shapes.medium)
                            .weight(1f)
                            ,
                        value = input,
                        onValueChange = {
                            input = it
                        },
                        label = { Text("搜索") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    scope.launch{
                                        refreshNetwork()
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.search),
                                    contentDescription = "description"
                                )
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
//                        colors = textFiledTransplant()
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .backDropSource(backdrop)
                .hazeSource(hazeState)
                .fillMaxSize()
        ) {
            Column {
                CommonNetworkScreen(uiState, onReload = refreshNetwork, prepareContent = { PrepareSearchIcon() }) {
                    val programList = (uiState as NetworkUiState.Success).data
                    val listState = rememberLazyListState()

                    Box(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(state = listState) {
                            item { InnerPaddingHeight(innerPadding,true) }
                            item { Spacer(Modifier.height(CARD_NORMAL_DP))}
                            items(programList.size, key = { it }) { index ->
                                val data = programList[index]
                                var department = data.department.nameZh
                                val name = data.nameZh
                                department = department.filterDepartmentName()
                                CardListItem(
                                    headlineContent = { Text(name) },
                                    overlineContent = { ScrollText(data.grade + "级 | " + department + " | " + data.major.nameZh) },
                                    leadingContent = { DepartmentIcons(department) },
                                    modifier = Modifier.clickable {
                                        title = data.nameZh
                                        id = data.id
                                        showBottomSheet = true
                                    },
                                )
                            }
                            item { InnerPaddingHeight(innerPadding,false) }
                            item { PaddingForPageControllerButton() }
                        }
                        PageController(
                            listState,
                            page,
                            onNextPage = {
                                scope.launch {
                                    page = it
                                    refreshNetwork()
                                }
                            },
                            onPreviousPage = {
                                scope.launch {
                                    page = it
                                    refreshNetwork()
                                }
                            },
                            modifier = Modifier.appNavigationBarPadding()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgramSearchInfo(vm: NetWorkViewModel, id : Int, ifSaved: Boolean, hazeState: HazeState) {
    val uiState by vm.getProgramByIdResp.state.collectAsState()
    val jwt by DataStoreManager.uniAppJwt.collectAsState(initial = null)
    val refreshNetwork: suspend () -> Unit = m@ {
        if(jwt.isNullOrEmptyOrBlank()) {
            return@m
        }
        vm.getProgramByIdResp.clear()
        vm.getProgramById(id, jwt!!)
    }

    LaunchedEffect(jwt) {
        refreshNetwork()
    }

    CommonNetworkScreen(uiState, onReload = refreshNetwork) {
        val bean = (uiState as NetworkUiState.Success).data
        ProgramSearchChildrenUI(bean,hazeState,vm,ifSaved)
    }
}


@Composable
private fun ProgramSearchChildrenUI(entity : UniAppProgramData?, hazeState : HazeState, vm: NetWorkViewModel, ifSaved : Boolean) {
    if(entity == null) return
    val children = entity.children
    val planCourses = entity.planCourses.sortedBy {
        it.terms.let {
            if(it.isNotEmpty())
                it[0]
            else
                null
        }
    }

    var showBottomSheet_Program by remember { mutableStateOf(false) }

    if(children.isNotEmpty()) {
        var bean by remember { mutableStateOf<UniAppProgramData?>(null) }
        bean?.let {
            if (showBottomSheet_Program) {
                HazeBottomSheet(
                    onDismissRequest = { showBottomSheet_Program = false },
                    showBottomSheet = showBottomSheet_Program
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        topBar = {
                            HazeBottomSheetTopBar(it.type?.nameZh ?: "培养方案")
                        },) {innerPadding ->
                        Column(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize()
                        ){
                            ProgramSearchChildrenUI(it, hazeState = hazeState,vm,ifSaved)
                        }
                    }
                }
            }
        }


        LazyColumn {
            entity.requireInfo?.let { requireInfo ->
                if(requireInfo.requiredCredits == 0.0) {
                    return@let
                }
                item {
                    val list = children.map {
                        StackedBarData(
                            label = it.type?.nameZh?.substringBefore("课程") ?: "--",
                            value = it.requireInfo?.requiredCredits?.toFloat() ?: 0f
                        )
                    }
                    CustomCard(color = MaterialTheme.colorScheme.secondaryContainer) {
                        TransplantListItem(
                            headlineContent = {
                                Text(
                                    "要求 " +
                                            requireInfo.requiredCredits.let { num ->
                                                if(num == 0.0) EMPTY_STRING else EMPTY_STRING + num + "学分"
                                            }
                                )
                            },
                            supportingContent = {
                                entity.remark?.let { Text(it) }
                            }
                        )
                        StackedBarChart(list)
                    }
                }
            }
            items(children.size, key = { it }) { item ->
                val dataItem = children[item]
                CardListItem(
                    headlineContent = { Text(text = dataItem.type?.nameZh + dataItem.requireInfo?.requiredCredits.let { if(it != 0.0)" (要求" + it + "学分)" else EMPTY_STRING }) },
                    supportingContent = { dataItem.remark?.let { Text(it) } },
                    modifier = Modifier.clickable {
                        showBottomSheet_Program = true
                        bean = dataItem
                    }
                )
            }
            item { NavigationBarPaddingSpacer() }
        }
    }
    if(planCourses.isNotEmpty()) {
        var input by remember { mutableStateOf(EMPTY_STRING) }

        var courseInfo by remember { mutableStateOf<ProgramSearchPlanCourse?>(null) }
        var showInfo by remember { mutableStateOf(false) }
        if(showInfo) {
            courseInfo?.let {
                planCoursesTransform(it)?.let { b ->
                    ProgramDetailInfo(courseInfo = b, ifSaved){ showInfo = false }
                }
            }
        }


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TextField(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = APP_HORIZONTAL_DP),
                value = input,
                onValueChange = {
                    input = it
                },
                label = { Text("搜索课程、类型或代码" ) },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = {}) {
                        Icon(painter = painterResource(R.drawable.search), contentDescription = "description")
                    }
                },
                shape = MaterialTheme.shapes.medium,
                colors = textFiledTransplant(),
            )
        }
        val searchList = mutableListOf<ProgramSearchPlanCourse>()
        planCourses.forEach { item ->
            val has =
                item.course.nameZh.contains(input,ignoreCase = true) ||
                item.course.courseType.nameZh.contains(input) ||
                item.course.code.contains(input,ignoreCase = true) ||
                item.remark?.contains(input) == true ||
                item.openDepartment.nameZh.contains(input)
            if(has) {
                searchList.add(item)
            }
        }

        Spacer(modifier = Modifier.height(CARD_NORMAL_DP))
        LazyColumn {
            entity.requireInfo?.let { requireInfo ->
                if(requireInfo.requiredCredits == 0.0) {
                    return@let
                }
                item {
                    CardListItem(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        headlineContent = {
                            Text(
                                "要求 " +
                                        requireInfo.requiredCredits.let { num ->
                                            if(num == 0.0) EMPTY_STRING else EMPTY_STRING + num + "学分"
                                        }
                            )
                        },
                        supportingContent = {
                            entity.remark?.let { Text(it) }
                        }
                    )
                }
            }
            items(searchList.size, key = { it }) {item ->
                val listItem = searchList[item]
                val course = listItem.course
                val name = course.nameZh
                val department = listItem.openDepartment.nameZh.filterDepartmentName()
                val term = listItem.terms.let { if(it.isNotEmpty()) it[0] else null }?.substringAfter("_")?.toIntOrNull()
                CardListItem(
                    headlineContent = { Text(text = name) },
                    supportingContent = { Text(text = department) },
                    overlineContent = { Text(text = term?.let { "第" + it + "学期  " }+ course.credits?.let { "| 学分 $it" })},
                    leadingContent = { DepartmentIcons(name = department) },
                    trailingContent = if(!listItem.compulsory){{ Text("选修") }} else null,
                    modifier = Modifier.clickable {
                        courseInfo = listItem
                        showInfo = true
                    },
                )
            }
        }
    }
}



