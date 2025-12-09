package com.example.myapplication

// data class 专门用于存放数据
data class ChatSession(
    val name: String,       // 联系人名字
    val lastMessage: String,// 最后一条消息内容
    val time: String,       // 时间
    val avatarResId: Int    // 头像图片资源ID (暂时用内置图标代替)
)