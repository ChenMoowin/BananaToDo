package com.chr.a202318120224.bananatodo.model

data class TodoItem(
    val id: Long = 0,
    val content: String,
    val date: String, // 格式 "yyyy-MM-dd"
    val isCompleted: Int = 0, // 0: 未完成, 1: 已完成/历史
    val remindTime: Long = 0 // 时间戳，0表示无提醒
)
