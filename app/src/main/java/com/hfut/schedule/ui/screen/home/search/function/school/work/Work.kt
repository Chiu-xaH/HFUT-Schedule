package com.hfut.schedule.ui.screen.home.search.function.school.work


import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastMap
import com.hfut.schedule.R
import com.hfut.schedule.logic.model.enumeration.WorkSearchType
import com.hfut.schedule.logic.util.helper.getCampusRegion
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.containerBackDrop
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.input.CustomTextField
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.screen.pager.CustomTabRow
import com.hfut.schedule.ui.component.screen.pager.PaddingForPageControllerButton
import com.hfut.schedule.ui.component.screen.pager.PageController
import com.hfut.schedule.ui.nav.destination.WorkDestination
import com.hfut.schedule.ui.screen.home.search.QuickButtonForSearchScreen
import com.hfut.schedule.ui.style.color.textFiledAllTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.model.CampusRegion
import com.xah.common.logic.state.NetworkUiState
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.isEmptyOrBlank
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.common.ui.style.padding.appNavigationBarPadding
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Work() {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    TransplantListItem(
        headlineContent = { ScrollText(text = WorkDestination.title.asString()) },
        leadingContent = {
            Icon(painterResource(WorkDestination.icon),null)
        },
        trailingContent = {
            QuickButtonForSearchScreen(
                onClick = {
                    scope.launch {
                        Starter.startWebUrlInner(context, Constant.WORK_SYSTEM_URL + "Login.aspx","就业系统（学生端）")
                    }
                }
            ) {
                // 特殊加大size
                Icon(painterResource(R.drawable.person),null, modifier = Modifier.size(CARD_NORMAL_DP*8+2.dp))
            }
        },
        modifier = Modifier.clickable {
            navController.push(WorkDestination)
        }
    )
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WorkScreen(
    vm: NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    val backDrop = rememberLayerBackdrop()
    var campus by rememberSaveable { mutableStateOf(getCampusRegion()) }
    val types = remember { WorkSearchType.entries }
    val pagerState = rememberPagerState(pageCount = { types.size })
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf(EMPTY_STRING) }
    val refreshNetwork: suspend (Int,Int) -> Unit =  { currentPage,page ->
        vm.workSearchResult.clear()
        vm.searchWorks(keyword = input.let { if(it.isEmptyOrBlank()) null else it }, page = currentPage, type = page,campus)
    }
    val context = LocalContext.current
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column (
                modifier = Modifier.topBarBlur(hazeState),
            ) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(WorkDestination.title.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        Row(modifier = Modifier.padding(end = BUTTON_END_PADDING)) {
                            val url = when(campus) {
                                CampusRegion.HEFEI -> Constant.WORK_URL
                                CampusRegion.XUANCHENG -> Constant.WORK_XC_URL
                            }
                            LiquidButton(
                                backdrop = backDrop,
                                hazeState = hazeState,
                                onClick = {
                                    scope.launch {
                                        Starter.startWebUrlInner(
                                            context,
                                            url = url,
                                            title = "就业网(${campus.description})",
                                            icon = R.drawable.net,
                                        )
                                    }
                                },
                                isCircle = true
                            ) {
                                Icon(painterResource(R.drawable.net), contentDescription = null)
                            }
                            Spacer(Modifier.width(BUTTON_PADDING))
                            LiquidButton(
                                isCircle = true,
                                backdrop = backDrop,
                                hazeState = hazeState,
                                onClick = {
                                    scope.launch {
                                        Starter.startWebUrlInner(context, Constant.WORK_SYSTEM_URL + "Login.aspx","就业系统（学生端）")
                                    }
                                },
                            ) {
                                Icon(painterResource(R.drawable.person),null)
                            }
                            Spacer(Modifier.width(BUTTON_PADDING))
                            LiquidButton(
                                backdrop = backDrop,
                                hazeState = hazeState,
                                onClick = {
                                    campus = when(campus) {
                                        CampusRegion.HEFEI -> CampusRegion.XUANCHENG
                                        CampusRegion.XUANCHENG -> CampusRegion.HEFEI
                                    }
                                },
                            ) {
                                Text(campus.description)
                            }
                        }
                    }
                )
                CustomTabRow(pagerState,types.fastMap { it.description })
                CustomTextField(
                    colors = textFiledAllTransplant(),

                    input = input,
                    label = { Text("搜索") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = APP_HORIZONTAL_DP)
                        .containerBackDrop(backDrop, hazeState,MaterialTheme.shapes.medium),
                    trailingIcon = { IconButton(
                        onClick = { scope.launch { refreshNetwork(1,pagerState.currentPage) } }
                    ) { Icon(painterResource(R.drawable.search),null) } },
//                    leadingIcon = if(!(input.isEmpty() || input.isEmptyOrBlank())) {
//                        {
//                            IconButton(
//                                onClick = {
//                                    scope.launch {
//                                        input = EMPTY_STRING
//                                        refreshNetwork()
//                                    }
//                                }
//                            ) { Icon(painterResource(R.drawable.close),null) }
//                        }
//                    } else null
                ) { input = it }
                Spacer(Modifier.height(CARD_NORMAL_DP))
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .backDropSource(backDrop)
                .hazeSource(hazeState)
                .fillMaxSize()
        ) {
            WorkSearchUI(vm,campus,pagerState,innerPadding,refreshNetwork)
        }
    }
}
// 模范写法
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterialApi::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun WorkSearchUI(
    vm : NetWorkViewModel,
    campus: CampusRegion,
    pagerState : PagerState,
    innerPadding : PaddingValues,
//    input : String,
    refreshNetwork: suspend (Int,Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    HorizontalPager(state = pagerState) { page ->
        val uiState by vm.workSearchResult.state.collectAsState()
        var currentPage by remember { mutableIntStateOf(1) }
//        val refreshNetwork: suspend () -> Unit =  {
//            vm.workSearchResult.clear()
//            vm.searchWorks(keyword = input.let { if(it.isEmptyOrBlank() || it.isEmpty()) null else it }, page = currentPage, type = page,campus)
//        }

        LaunchedEffect(currentPage,campus) {
            // 避免旧数据影响
            refreshNetwork(currentPage,page)
        }

        CommonNetworkScreen(uiState, onReload = { refreshNetwork(currentPage,page) }) {
            val response = (uiState as NetworkUiState.Success).data
            val repos = response.data
            val listState = rememberLazyListState()
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(state = listState) {
                    item { InnerPaddingHeight(innerPadding,true) }
                    items(repos.size, key = { it }) { index ->
                        with(repos[index]) {
                            val enumType = when(type) {
                                WorkSearchType.JOB_FAIR.code.toString() -> WorkSearchType.JOB_FAIR
                                WorkSearchType.JOB_FAIR_COMPANY.code.toString() -> WorkSearchType.JOB_FAIR_COMPANY
                                WorkSearchType.PRESENTATION.code.toString() -> WorkSearchType.PRESENTATION
                                WorkSearchType.ONLINE_RECRUITMENT.code.toString() -> WorkSearchType.ONLINE_RECRUITMENT
                                WorkSearchType.POSITION.code.toString() -> WorkSearchType.POSITION
                                WorkSearchType.ANNOUNCEMENT.code.toString() -> WorkSearchType.ANNOUNCEMENT
                                else -> WorkSearchType.ALL
                            }
                                val url = when(campus) {
                                    CampusRegion.HEFEI -> Constant.WORK_URL
                                    CampusRegion.XUANCHENG -> Constant.WORK_XC_URL
                                } + "detail/" + enumType.url +  id
                            CardListItem(
                                    color = cardNormalColor(),
                                    headlineContent = { Text(title) },
                                    overlineContent = { Text(time + if(page == 0) " " + enumType.description else EMPTY_STRING) },
                                
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            Starter.startWebUrlInner(context,url,title, icon = WorkDestination.icon)
                                        }
                                    },
                                    leadingContent = { Text((index+1).toString()) }
                                )
                        }
                    }
                    item { PaddingForPageControllerButton() }
                    item { InnerPaddingHeight(innerPadding,false) }
                }
                PageController(
                    listState,
                    currentPage,
                    onNextPage = { currentPage = it },
                    onPreviousPage = { currentPage = it },
                    modifier = Modifier.appNavigationBarPadding()
                )
            }
        }
    }
}