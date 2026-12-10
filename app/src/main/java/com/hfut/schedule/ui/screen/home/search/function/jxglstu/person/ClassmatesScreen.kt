package com.hfut.schedule.ui.screen.home.search.function.jxglstu.person

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.xah.common.logic.state.NetworkUiState
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.ui.component.button.BUTTON_END_PADDING
import com.hfut.schedule.ui.component.button.LiquidButton
import com.hfut.schedule.ui.component.button.TopBarNavigationIcon
import com.hfut.schedule.ui.component.container.CARD_NORMAL_DP
import com.hfut.schedule.ui.component.container.CardListItem
import com.hfut.schedule.ui.component.network.CommonNetworkScreen
import com.hfut.schedule.ui.component.network.DEFAULT_IMAGE_SIZE
import com.hfut.schedule.ui.component.network.UrlImage
import com.hfut.schedule.ui.nav.destination.ClassmatesDestination

import com.hfut.schedule.ui.screen.home.getWxAuth
import com.hfut.schedule.ui.screen.home.search.function.my.webLab.isValidWebUrl
import com.hfut.schedule.ui.style.color.topBarTitleStyle
import com.hfut.schedule.ui.style.special.backDropSource
import com.hfut.schedule.ui.style.special.rememberHazeBlur
import com.hfut.schedule.ui.style.special.topBarBlur
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

import com.xah.common.ui.component.text.BottomTip
import com.xah.common.ui.style.APP_HORIZONTAL_DP
import com.xah.common.ui.style.color.topBarTransplantColor
import com.xah.common.ui.style.padding.InnerPaddingHeight
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ClassmatesScreen(
    vm: NetWorkViewModel,
) {
    val hazeState = rememberHazeBlur()
    var nameSort by remember { mutableStateOf(true) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val backdrop = rememberLayerBackdrop()

    Scaffold (
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                scrollBehavior = scrollBehavior,
                modifier = Modifier.topBarBlur(hazeState),
                colors = topBarTransplantColor(),
                title = { Text(getPersonInfo().className ?: ClassmatesDestination.title.asString(), style = topBarTitleStyle()) },
                navigationIcon = {
                    TopBarNavigationIcon()
                },
                actions = {
                    LiquidButton(
                        modifier = Modifier.padding(end = BUTTON_END_PADDING),
                        onClick = {
                            nameSort = !nameSort
                        },
                        hazeState = hazeState,
                        backdrop = backdrop
                    ) {
                        Text(
                            if(nameSort)"按姓名" else "按学号"
                        )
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
            val uiState by vm.wxClassmatesResponse.state.collectAsState()
            val refreshNetwork = suspend m@ {
                val auth = getWxAuth() ?: return@m
                vm.wxClassmatesResponse.clear()
                vm.wxGetClassmates(auth)
            }
            LaunchedEffect(Unit) {
                if(uiState is NetworkUiState.Success) {
                    return@LaunchedEffect
                }
                refreshNetwork()
            }
            CommonNetworkScreen(uiState, onReload = refreshNetwork) {
                val bean = (uiState as NetworkUiState.Success).data
                val list = bean.records.sortedBy {
                    if(nameSort){
                        null
                    } else {
                        it.id
                    }
                }
                LazyColumn {
                    item { InnerPaddingHeight(innerPadding,true) }
                    items(list.size, key = { list[it].id }) { index ->
                        val item = list[index]
                        with(item) {
                            Box(modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)) {
                                CardListItem(
                                    headlineContent = { Text(name) },
                                    overlineContent = { Text(id) },
                                    supportingContent = {
                                        phone?.let {
                                            if(it.contains("1")) {
                                                Text("电话 $it")
                                            }
                                        }
                                        email?.let {
                                            if (it.contains("@")) {
                                                Text("邮件 $it")
                                            }
                                        }
                                    },
                                    leadingContent = {
                                        FilledTonalIconButton(
                                            onClick = {},
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            if(photoUrl != null && isValidWebUrl(photoUrl!!)) {
                                                UrlImage(photoUrl!!, modifier = Modifier.size(DEFAULT_IMAGE_SIZE), shape = MaterialTheme.shapes.small)
                                            } else {
                                                Text(name.substring(0,1))
                                            }
                                        }
                                    }
                                )
                            }

                        }
                    }
                    item {
                        BottomTip("共 ${bean.total} 位")
                    }
                    item { InnerPaddingHeight(innerPadding,false) }
                }
            }
        }
    }
//    }
}


