package com.hfut.schedule.ui.nav.destination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.hfut.schedule.R
import com.hfut.schedule.logic.util.storage.kv.DataStoreManager
import com.hfut.schedule.ui.screen.home.focus.funiction.AddEventScreen
import com.hfut.schedule.ui.nav.destination.base.NavDestination
import com.hfut.schedule.ui.screen.home.focus.funiction.AddEventScreenOld
import com.hfut.schedule.viewmodel.network.NetWorkViewModel
import com.xah.navigation.util.LocalNavDependencies
import com.xah.common.ui.model.text.UiText
import com.xah.common.ui.util.res
import com.xah.common.ui.util.text

data class AddEventDestination(
    val id : Int? = null,
    val origin : String? = null,
    val enableCopy : Boolean = false,
    val isSupabase : Boolean = false
) : NavDestination() {
    override val key: String = "${KEY}_${origin}_${id}_${isSupabase}_${enableCopy}"
    override val title: UiText = text(
        if(id == null) "添加日程" else "修改日程"
    )
    override val description = if(id == null) null else "日程id: $id"
    override val icon = if(id == null) ADD_ICON else EDIT_ICON

    companion object {
        const val KEY = "add_event"
        val TITLE = res(R.string.navigation_label_add_event)
        val EDIT_ICON = R.drawable.edit
        val ADD_ICON = R.drawable.add
    }

    @Composable
    override fun Content() {
        val vm = LocalNavDependencies.current.get<NetWorkViewModel>()
        val eventId = if(id == null || id <= 0) {
            -1
        } else {
            id
        }
        val enableNewAddEvent by DataStoreManager.enableNewAddEvent.collectAsState(initial = false)
        if(enableNewAddEvent) {
            AddEventScreen(vm,eventId,enableCopy,isSupabase)
        } else {
            AddEventScreenOld(vm,eventId,enableCopy,isSupabase)
        }
    }
}
