package com.hfut.schedule.ui.screen.home.search.function.school.hall

import android.content.Context
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hfut.schedule.R
import com.hfut.schedule.network.api.model.response.json.hall.OfficeHallSearchRecord
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.sys.Starter
import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.containerBackDrop
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CustomCard
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.container.cardNormalColor
import com.hfut.schedule.ui.component.divider.PaddingHorizontalDivider
import com.hfut.schedule.ui.component.input.CustomTextField
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.network.UrlImage
import com.hfut.schedule.ui.component.screen.pager.PaddingForPageControllerButton
import com.hfut.schedule.ui.component.screen.pager.PageController
import com.hfut.schedule.ui.nav.destination.OfficeHallDestination

import com.hfut.schedule.ui.screen.home.search.function.my.webLab.isValidWebUrl
import com.hfut.schedule.ui.style.color.textFiledAllTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.ui.util.state.GlobalUiStateHolder
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.util.EMPTY_STRING

import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import com.xah.common.ui.style.padding.appNavigationBarPadding
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

private enum class OfficeHallType(val serviceMode : String,val description: String) {
    GUIDANCE("13","指南"),
    SEARCH("11","查找"),
    HANDLE("12","办理")
}
private suspend fun openDetail(context: Context, bean : OfficeHallSearchRecord, needLogin : Boolean) = with(bean) {
    val finalUrl = if(url != null && isValidWebUrl(url!!)) {
        url!!
    } else {
        Constant.OFFICE_HALL_URL + "ServiceHall/ServiceDetail/" + id
    }
    if(!needLogin || GlobalUiStateHolder.globalWebVpn == true) {
        Starter.startWebUrlInner(context,finalUrl,name,null, OfficeHallDestination.icon)
    } else {
        Starter.startWebUrlOuter(context,finalUrl)
    }
}
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OfficeHallScreen(
    vm : NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    var input by remember { mutableStateOf(EMPTY_STRING) }
    var page by remember { mutableIntStateOf(1) }
    val refreshNetwork : suspend () -> Unit =  {
        vm.officeHallSearchResponse.clear()
        vm.officeHallSearch(input,page)
    }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scope = rememberCoroutineScope()
    val imageSize = remember { CARD_NORMAL_DP*10 }
    val backdrop = rememberLayerBackdrop()
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column(
                modifier = Modifier.topBarBlur(hazeState),
            ) {
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(OfficeHallDestination.title.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    },
                )
                CustomTextField(
                    colors = textFiledAllTransplant(),
                    modifier = Modifier
                        .padding(horizontal = APP_HORIZONTAL_DP)
                        .containerBackDrop(backdrop, hazeState,MaterialTheme.shapes.medium),
                    input = input,
                    label = { Text("搜索") },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                scope.launch { refreshNetwork() }
                            }
                        ) {
                            Icon(painterResource(R.drawable.search),null)
                        }
                    }
                ) { input = it }
                Spacer(Modifier.height(CARD_NORMAL_DP))
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .backDropSource(backdrop)
                .hazeSource(hazeState)
                .fillMaxSize()
        ) {
            val context = LocalContext.current
            val uiState by vm.officeHallSearchResponse.state.collectAsState()
            LaunchedEffect(page) {
                refreshNetwork()
            }
            val listState = rememberLazyListState()
            CommonNetworkScreen(uiState, onReload = refreshNetwork) {
                val list = (uiState as NetworkUiState.Success).data
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(state = listState) {
                        item { InnerPaddingHeight(innerPadding,true) }
                        items(list.size, key = { list[it].id }) { index ->
                            val item = list[index]
                            with(item) {
                                val needLogin = false
//                                    serviceMode == OfficeHallType.HANDLE.serviceMode
                                CustomCard (
                                    color = cardNormalColor(),
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            openDetail(context,item,needLogin)
                                        }
                                    }
                                ){
                                    TransplantListItem(
                                        headlineContent = {
                                            Text(name)
                                        },
                                        overlineContent = {
                                            Text(serviceDpt)
                                        },
                                        leadingContent = {
                                            UrlImage(
                                                photoUrl,
                                                modifier = Modifier.size(imageSize)
                                            )
                                        },
                                        trailingContent = if(needLogin) {
                                            { Text("需登录") }
                                        } else null
                                    )
                                    if(serviceTime == null && processingPlace == null) {
                                        return@CustomCard
                                    }
                                    PaddingHorizontalDivider()
                                    serviceTime?.let {
                                        TransplantListItem(
                                            headlineContent = {
                                                Text(it)
                                            },
                                            overlineContent = { Text("时间") },
                                            leadingContent = {
                                                Icon(painterResource(R.drawable.schedule),null)
                                            }
                                        )
                                    }
                                    processingPlace?.let {
                                        TransplantListItem(
                                            headlineContent = {
                                                Text(it)
                                            },
                                            overlineContent = { Text("地点") },
                                            leadingContent = {
                                                Icon(painterResource(R.drawable.near_me),null)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        item { PaddingForPageControllerButton() }
                        item { InnerPaddingHeight(innerPadding,false) }
                    }
                    PageController(
                        listState,
                        page,
                        onNextPage = { page = it },
                        onPreviousPage = { page = it },
                        modifier = Modifier.appNavigationBarPadding()
                    )
                }
            }
        }
    }
}