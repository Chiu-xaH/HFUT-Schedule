package com.hfut.schedule.network.api.impl

import com.hfut.schedule.network.api.model.Constant
import com.hfut.schedule.network.api.util.HuiXinPayInterceptor
import com.hfut.schedule.network.core.BaseServiceCreator
import okhttp3.OkHttpClient

object HuiXinServiceCreator : BaseServiceCreator(
    Constant.HUI_XIN_URL,
    client = OkHttpClient.Builder().addInterceptor(HuiXinPayInterceptor).build()
)
