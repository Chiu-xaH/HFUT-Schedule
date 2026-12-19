package com.hfut.schedule.logic.util.network.state

import androidx.lifecycle.MutableLiveData
import com.xah.common.logic.util.MainThreadHandler

@Deprecated("LiveData已不再作为本项目主力")
fun <T> reEmptyLiveDta(liveData: MutableLiveData<T?>) {
    MainThreadHandler().post { liveData.value = null }
}