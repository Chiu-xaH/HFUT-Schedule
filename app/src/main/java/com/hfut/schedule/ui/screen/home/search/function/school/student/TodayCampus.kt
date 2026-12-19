package com.hfut.schedule.ui.screen.home.search.function.school.student

import android.content.Context
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.hfut.schedule.network.api.model.response.json.stu.TodayCampusApp
import com.hfut.schedule.network.api.model.response.json.stu.TodayCampusAppResponse
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs.prefs
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.network.core.GsonInstance
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.BUTTON_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.StartAppIconButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.containerBackDrop
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.SmallCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.input.CustomTextField
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.network.UrlImage
import com.hfut.schedule.ui.component.text.DividerTextExpandedWith
import com.hfut.schedule.ui.nav.destination.StuTodayCampusDestination
import com.hfut.schedule.ui.nav.destination.WebViewDestination
import com.hfut.schedule.ui.style.color.textFiledAllTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.logic.util.LogUtil
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.container.component.base.sharedContainer
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun ToadyCampus() {
    val navController = LocalNavController.current

    TransplantListItem(
        headlineContent = { ScrollText(text = StuTodayCampusDestination.title.asString()) },
        leadingContent = {
            Icon(painterResource(StuTodayCampusDestination.icon), contentDescription = null)
        },
        modifier = Modifier.clickable {
            navController.push(StuTodayCampusDestination)
        }
    )
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StuTodayCampusScreen(
    vm: NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    val context = LocalContext.current
    val backDrop = rememberLayerBackdrop()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var input by remember { mutableStateOf(EMPTY_STRING) }

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column (
                modifier = Modifier.topBarBlur(hazeState),
            ){
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(StuTodayCampusDestination.title.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                    actions = {
                        Row(modifier = Modifier.padding(end = BUTTON_END_PADDING)) {
                            StartAppIconButton(backDrop,hazeState,Starter.AppPackages.TODAY_CAMPUS)
                            Spacer(Modifier.width(BUTTON_PADDING))
                            LiquidButton(
                                backdrop = backDrop,
                                hazeState = hazeState,
                                onClick = {
                                    Starter.startWebUrlOuter(context,Constant.STU_URL)
                                },
                            ) {
                                Text("学工系统")
                            }
                        }
                    }
                )
                CustomTextField(
                    modifier = Modifier
                        .padding(horizontal = APP_HORIZONTAL_DP)
                        .containerBackDrop(backDrop, hazeState,MaterialTheme.shapes.medium),
                    colors = textFiledAllTransplant(),
                    input = input,
                    label = { Text("检索功能") },
                    leadingIcon = { Icon(painterResource(R.drawable.search),null) },
                ) {
                    input = it
                }
                Spacer(Modifier.height(CARD_NORMAL_DP))
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .backDropSource(backDrop)
                .hazeSource(hazeState)
        ) {
            StuAppsScreen(vm,input,innerPadding)
        }
    }
}


@Composable
fun StuAppsScreen(
    vm : NetWorkViewModel,
    input : String,
    innerPadding : PaddingValues,
) {
    val refreshNetwork : suspend () -> Unit = {
        prefs.getString("TOKEN",EMPTY_STRING)?.let {
            vm.stuAppsResponse.clear()
            vm.getStuApps(it)
        }
    }
    val cookie = remember { prefs.getString("stu",EMPTY_STRING) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val size = remember { 30.dp }
    val uiState by vm.stuAppsResponse.state.collectAsState()
    val localList = remember { getTodayCampusApps(context) }
    LaunchedEffect(Unit) {
        if(uiState is NetworkUiState.Success) {
            return@LaunchedEffect
        }
        refreshNetwork()
    }
    val l = localList.flatMap { it.apps }.map { it.openUrl.substringAfter("stu.hfut.edu.cn/").substringBefore("?")  }
    val dataCommunity = (uiState as? NetworkUiState.Success)?.data?.filter {
        val filteredUrl = it.url?.substringAfter("stu.hfut.edu.cn/")?.substringBefore("?")
        it.name.contains(input) && (filteredUrl !in l)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if(input.isNotEmpty() || input.isNotBlank()) {
            val data = localList.flatMap { it.apps }.filter { it.name.contains(input) }
            LazyVerticalGrid(columns = GridCells.Fixed(2),modifier = Modifier.padding(horizontal = APP_HORIZONTAL_DP-3.dp)) {
                item(span = { GridItemSpan(maxLineSpan) }) { InnerPaddingHeight(innerPadding, true) }
                items(data.size, key = { data[it].openUrl }) { index ->
                    val item = data[index]
                    with(item) {
                        val route = WebViewDestination.getKey(openUrl)
                        SmallCard(
                            color = cardNormalColor(),
                            modifier = Modifier
                                .sharedContainer(
                                    route,
                                    MaterialTheme.shapes.small,
                                    cardNormalColor()
                                )
                                .padding(horizontal = 3.dp, vertical = 3.dp)
                        ) {
                            TransplantListItem(
                                leadingContent = {
                                    UrlImage(iconUrl, modifier = Modifier.size(size), shape = MaterialTheme.shapes.extraSmall)
                                },
                                headlineContent = { ScrollText(name) },
                                modifier = Modifier.clickable {
                                    scope.launch {
                                        Starter.startWebUrlInner(context,openUrl, title = name, cookie =cookie, icon = StuTodayCampusDestination.icon)
                                    }
                                }
                            )
                        }
                    }
                }
                dataCommunity?.let { list ->
                    items(list.size, key = { list[it].hashCode() }) { index ->
                        val item = list[index]
                        with(item) {
                            if(url == null) {
                                return@with
                            }
                            val route = WebViewDestination.getKey(url!!)
                            SmallCard(
                                color = cardNormalColor(),
                                modifier = Modifier
                                    .sharedContainer(route, MaterialTheme.shapes.small,cardNormalColor())
                                    .padding(horizontal = 3.dp, vertical = 3.dp)
                            ) {
                                TransplantListItem(
                                    leadingContent = {
                                        UrlImage(logo, modifier = Modifier.size(size),shape = MaterialTheme.shapes.extraSmall)
                                    },
                                    headlineContent = { ScrollText(name) },
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            Starter.startWebUrlInner(context, url!!, title = name, cookie =cookie, icon = StuTodayCampusDestination.icon)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) { InnerPaddingHeight(innerPadding, false) }
            }
        } else {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                InnerPaddingHeight(innerPadding,true)
                for(i in localList) {
                    val list = i.apps
                    if(list.isNotEmpty()) {
                        DividerTextExpandedWith(i.categoryName) {
                            for(j in list.indices step 2) {
                                val item1 = list[j]
                                Row(Modifier.padding(horizontal = APP_HORIZONTAL_DP-3.dp)) {
                                    with(item1) {
                                        val route = WebViewDestination.getKey(openUrl)
                                        SmallCard(
                                            color = cardNormalColor(),
                                            modifier = Modifier
                                                .sharedContainer(route, MaterialTheme.shapes.small,cardNormalColor())
                                                .padding(horizontal = 3.dp, vertical = 3.dp)
                                                .weight(.5f)

                                        ) {
                                            TransplantListItem(
                                                leadingContent = {
                                                    UrlImage(iconUrl, modifier = Modifier.size(size),shape = MaterialTheme.shapes.extraSmall)
                                                },
                                                headlineContent = { ScrollText(name) },
                                                modifier = Modifier.clickable {
                                                    scope.launch {
                                                        Starter.startWebUrlInner(context,openUrl, title = name, cookie =cookie, icon = StuTodayCampusDestination.icon)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                    if(j + 1 < i.apps.size) {
                                        val item2 = list[j+1]
                                        with(item2) {
                                            val route = WebViewDestination.getKey(openUrl)
                                            SmallCard(
                                                color = cardNormalColor(),
                                                modifier = Modifier
                                                    .sharedContainer(route, MaterialTheme.shapes.small,cardNormalColor())
                                                    .padding(horizontal = 3.dp, vertical = 3.dp)
                                                    .weight(.5f)
                                            ) {
                                                TransplantListItem(
                                                    leadingContent = {
                                                        UrlImage(iconUrl, modifier = Modifier.size(size),shape = MaterialTheme.shapes.extraSmall)
                                                    },
                                                    headlineContent = { ScrollText(name) },
                                                    modifier = Modifier.clickable {
                                                        scope.launch {
                                                            Starter.startWebUrlInner(context,openUrl, title = name, cookie =cookie, icon = StuTodayCampusDestination.icon)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.width(1.dp).weight(.5f))
                                    }
                                }
                            }
                        }
                    }
                }
                DividerTextExpandedWith("智慧社区") {
                    CommonNetworkScreen(uiState, onReload = refreshNetwork, isFullScreen = false) {
                        val data = dataCommunity!!
                        for(j in data.indices step 2) {
                            val item1 = data[j]
                            Row(Modifier.padding(horizontal = APP_HORIZONTAL_DP-3.dp)) {
                                with(item1) {
                                    if(url == null) {
                                        return@with
                                    }
                                    val route = WebViewDestination.getKey(url!!)
                                    SmallCard(
                                        color = cardNormalColor(),
                                        modifier = Modifier
                                            .sharedContainer(route, MaterialTheme.shapes.small,cardNormalColor())
                                            .padding(horizontal = 3.dp, vertical = 3.dp)
                                            .weight(.5f)
                                    ) {
                                        TransplantListItem(
                                            leadingContent = {
                                                UrlImage(logo, modifier = Modifier.size(size),shape = MaterialTheme.shapes.extraSmall)
                                            },
                                            headlineContent = { ScrollText(name) },
                                            modifier = Modifier.clickable {
                                                scope.launch {
                                                    Starter.startWebUrlInner(context,url!!, title = name, cookie =cookie, icon = StuTodayCampusDestination.icon)
                                                }
                                            }
                                        )
                                    }
                                }
                                if(j + 1 < data.size) {
                                    val item2 = data[j+1]
                                    with(item2) {
                                        if(url == null) {
                                            return@with
                                        }
                                        val route = WebViewDestination.getKey(url!!)
                                        SmallCard(
                                            color = cardNormalColor(),
                                            modifier = Modifier
                                                .sharedContainer(route, MaterialTheme.shapes.small,cardNormalColor())
                                                .padding(horizontal = 3.dp, vertical = 3.dp)
                                                .weight(.5f)
                                        ) {
                                            TransplantListItem(
                                                leadingContent = {
                                                    UrlImage(logo,modifier = Modifier.size(size),shape = MaterialTheme.shapes.extraSmall)
                                                },
                                                headlineContent = { ScrollText(name) },
                                                modifier = Modifier.clickable {
                                                    scope.launch {
                                                        Starter.startWebUrlInner(context,url!!, title = name, cookie =cookie, icon = StuTodayCampusDestination.icon)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.width(1.dp).weight(.5f))
                                }
                            }
                        }
                    }
                }
                InnerPaddingHeight(innerPadding,false)
            }
        }
    }
}

private fun getTodayCampusApps(context: Context) : List<TodayCampusApp> {
    try {
        val json = with(Dispatchers.IO) {
            context.assets.open("stu.json").bufferedReader().use { it.readText() }
        }
        return with(Dispatchers.Default) {
            GsonInstance.fromJson(json, TodayCampusAppResponse::class.java).list
        }
    } catch (e : Exception) {
        LogUtil.error(e)
        return emptyList()
    }
}


