package com.hfut.schedule.network.api.model.response.json.huixin

data class HuiXinSecureCodeResponse(
    val data : HuiXinSecureCode
)

data class HuiXinSecureCode(
    val uuid : String,
    val numberKeyboard : String,
    // 预留字段，登陆密码可能要支持混合形式了，之前都是纯数字
    val lowerLetterKeyboard : String,
    val upperLetterKeyboard : String,
    val symbolKeyboard : String
)