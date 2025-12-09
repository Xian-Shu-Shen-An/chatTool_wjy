package com.example.myapplication

data class ChatMessage(
    val content: String, // 消息内容
    val isMe: Boolean,   // true表示是我发的(显示在右边)，false表示对方发的(显示在左边)
    val time: String     // 时间
)