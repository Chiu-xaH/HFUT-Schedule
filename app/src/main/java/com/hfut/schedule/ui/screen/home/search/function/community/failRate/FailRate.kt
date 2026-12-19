package com.hfut.schedule.ui.screen.home.search.function.community.failRate

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import com.hfut.schedule.R
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.logic.util.storage.kv.SharedPrefs
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.button.containerBackDrop
import com.hfut.schedule.ui.component.container.TransplantListItem
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.status.PrepareSearchIcon
import com.hfut.schedule.ui.nav.destination.FailRateDestination
import com.hfut.schedule.ui.style.color.textFiledAllTransplant
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.xah.common.logic.util.EMPTY_STRING
import com.xah.common.ui.component.text.ScrollText
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.navigation.util.LocalNavController
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun FailRate() {
    val navController = LocalNavController.current

    TransplantListItem(
        headlineContent = { ScrollText(text = FailRateDestination.title.asString()) },
        leadingContent = {
            Icon(painterResource(FailRateDestination.icon), contentDescription = null)
        },
        modifier = Modifier.clickable {
            navController.push(FailRateDestination)
        }
    )
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FailRateScreen(
    vm: NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    var input by rememberSaveable { mutableStateOf( EMPTY_STRING) }
    val uiState by vm.failRateData.state.collectAsState()

    LaunchedEffect(Unit) {
        // 成功&&first不为null时需要emitPrepare；不成功时需要emitPrepare
        if(uiState !is NetworkUiState.Success || (uiState as? NetworkUiState.Success)?.data?.first != null) {
            vm.failRateData.emitPrepare()
        }
    }

//    var firstUse by remember { mutableStateOf(true) }
    var page by rememberSaveable { mutableIntStateOf(1) }
    val refreshNetwork : suspend () -> Unit = {
        SharedPrefs.prefs.getString("TOKEN",EMPTY_STRING)?.let {
            vm.failRateData.clear()
            vm.searchFailRate(it,input,page,null)
//            firstUse = false
        }
    }
//    LaunchedEffect(page) {
//        if(!firstUse) {
//            refreshNetwork()
//        }
//    }
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val backdrop = rememberLayerBackdrop()
    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column (
                modifier = Modifier.topBarBlur(hazeState),
            ){
                MediumTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = topBarTransplantColor(),
                    title = { Text(FailRateDestination.title.asString(), style = topBarTitleStyle()) },
                    navigationIcon = {
                        TopBarNavigationIcon()
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextField(
                        colors = textFiledAllTransplant(),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = APP_HORIZONTAL_DP)
                            .containerBackDrop(backdrop,hazeState, MaterialTheme.shapes.medium)
                        ,
                        value = input,
                        onValueChange = {
                            input = it
                        },
                        label = { Text("搜索课程" ) },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        page = 1
                                        refreshNetwork()
                                    }
                                }) {
                                Icon(painter = painterResource(R.drawable.search), contentDescription = "description")
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .hazeSource(hazeState)
                .backDropSource(backdrop)
                .fillMaxSize()
        ) {
            CommonNetworkScreen(uiState, onReload = refreshNetwork, prepareContent = { PrepareSearchIcon() }) {
                FailRateUI(
                    vm,
                    page,
                    nextPage = {
                        page = it
                        scope.launch { refreshNetwork() }
                    },
                    previousPage = {
                        page = it
                        scope.launch { refreshNetwork() }
                    },
                    innerPadding
                )
            }
        }
    }
}

@Composable
fun ApiToFailRate(
    input : String,
    vm: NetWorkViewModel,
    innerPadding : PaddingValues,
    lessonCode : String?
) {
    val uiState by vm.failRateData.state.collectAsState()
    val scope = rememberCoroutineScope()
    var page by remember { mutableIntStateOf(1) }
    val refreshNetwork : suspend () -> Unit = m@ {
        SharedPrefs.prefs.getString("TOKEN",EMPTY_STRING)?.let {
            vm.failRateData.clear()
            vm.searchFailRate(it,input,page,lessonCode)
        }
    }
    LaunchedEffect(Unit) {
        if((uiState as? NetworkUiState.Success)?.data?.first == lessonCode) {
            return@LaunchedEffect
        }
        refreshNetwork()
    }
    CommonNetworkScreen(uiState, onReload = refreshNetwork) {
        FailRateUI(
            vm,
            page,
            nextPage = {
                page = it
                scope.launch { refreshNetwork() }
            },
            previousPage = {
                page = it
                scope.launch { refreshNetwork() }

            },
            innerPadding,
            lessonCode
        )
    }
}