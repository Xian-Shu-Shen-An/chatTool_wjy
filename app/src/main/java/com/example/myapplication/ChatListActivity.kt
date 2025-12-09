package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChatListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatListAdapter
    private lateinit var dbHelper: ChatDatabaseHelper
    private val chatData = ArrayList<ChatSession>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_list)

        dbHelper = ChatDatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ChatListAdapter(chatData)
        recyclerView.adapter = adapter

        initDefaultData()

        // === 新增：退出登录逻辑 ===
        val btnLogout = findViewById<TextView>(R.id.btn_logout)
        btnLogout.setOnClickListener {
            // 1. 清除 SharedPreferences 中的登录状态
            val prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply() // clear() 会删除所有数据，apply() 提交修改

            // 2. 跳转回登录页 (MainActivity)
            val intent = Intent(this, MainActivity::class.java)
            // 添加这两个 Flag 是为了清空任务栈，防止用户按返回键又回到列表页
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

            // 3. 结束当前页面 (其实上面的 CLEAR_TASK 已经会处理，但加个 finish 更保险)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun refreshList() {
        chatData.clear()
        val sessions = dbHelper.getRecentSessions()
        chatData.addAll(sessions)
        adapter.notifyDataSetChanged()
    }

    private fun initDefaultData() {
        val sessions = dbHelper.getRecentSessions()
        if (sessions.isEmpty()) {
            dbHelper.addMessage("系统通知", ChatMessage("欢迎使用 SimpleChat!", false, "12:00"))
            dbHelper.addMessage("客服助手", ChatMessage("点击这里开始聊天吧", false, "12:01"))
        }
    }
}