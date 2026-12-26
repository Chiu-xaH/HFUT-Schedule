package com.hfut.schedule.logic.model.enumeration

enum class ChatModel(val url : String) {
    DeepSeek("https://api.deepseek.com/"),
    Hfut("http://172.31.243.207/v1"),
}


enum class DeepSeekModel(val modelName : String) {
    FLASH("deepseek-flash"),
    PRO("deepseek-v4-pro")
}

enum class ChatRole {
    ASSISTANT,USER,SYSTEM
}