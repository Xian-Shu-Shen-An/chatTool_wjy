package com.example.myapplication


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

class ChatDetailActivity : AppCompatActivity() {

    private lateinit var adapter: ChatDetailAdapter
    private var messageList = ArrayList<ChatMessage>()
    private lateinit var dbHelper: ChatDatabaseHelper
    private lateinit var currentChatName: String

    // === 网络相关变量 ===
    private var socket: Socket? = null
    private var writer: PrintWriter? = null
    // 模拟器访问本机电脑的专用 IP，如果你用真机，请改成本机局域网 IP
    private val serverIp = "10.0.2.2"
    private val serverPort = 30000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_detail)

        dbHelper = ChatDatabaseHelper(this)
        currentChatName = intent.getStringExtra("name") ?: "未知用户"

        // 标题栏设置
        findViewById<TextView>(R.id.tv_chat_title).text = currentChatName
        findViewById<TextView>(R.id.tv_chat_title).setOnClickListener { finish() }

        // 初始化列表
        val recyclerView = findViewById<RecyclerView>(R.id.rv_chat_detail)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 加载历史记录 (为了不混淆，我们暂时只加载，不把新消息存入旧的单机记录里，或者你可以选择继续存)
        // loadMessagesFromDb()

        adapter = ChatDetailAdapter(messageList)
        recyclerView.adapter = adapter

        // === 1. 启动网络连接 ===
        connectToServer()

        // === 2. 发送按钮逻辑 ===
        val etInput = findViewById<EditText>(R.id.et_input_msg)
        val btnSend = findViewById<Button>(R.id.btn_send)

        btnSend.setOnClickListener {
            val content = etInput.text.toString().trim()
            if (content.isNotEmpty()) {
                // 发送消息给服务器
                sendMessageToServer(content)
                etInput.setText("")
            }
        }
    }

    private fun connectToServer() {
        // 网络操作必须在子线程进行，不能卡主界面
        thread {
            try {
                // 建立连接
                socket = Socket(serverIp, serverPort)

                // 获取输出流（用来发消息）
                val out = socket?.getOutputStream()
                writer = PrintWriter(OutputStreamWriter(out, "UTF-8"), true)

                // 获取输入流（用来收消息）
                val input = socket?.getInputStream()
                val reader = BufferedReader(InputStreamReader(input, "UTF-8"))

                // === 3. 循环接收消息 ===
                while (true) {
                    val msg = reader.readLine() ?: break // 如果读到 null 说明断开了

                    // 收到消息后，更新 UI (必须回到主线程)
                    runOnUiThread {
                        handleReceivedMessage(msg)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "连接服务器失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun sendMessageToServer(content: String) {
        thread {
            // 简单的协议： "我的名字:消息内容"
            // 这里的“我的名字”暂时写死或者用 currentChatName，实际应该用登录的用户名
            // 为了演示效果，我们假设当前登录的是 "UserA"
            val msgToSend = "UserA:$content"
            writer?.println(msgToSend)
        }
    }

    private fun handleReceivedMessage(msg: String) {
        // 解析消息，格式 "名字:内容"
        val parts = msg.split(":", limit = 2)
        if (parts.size == 2) {
            val senderName = parts[0]
            val content = parts[1]
            val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

            // 判断是不是我发的
            // 如果发送者的名字是 "UserA"，那就是我发的 (isMe = true)
            val isMe = (senderName == "UserA")

            val newMessage = ChatMessage(content, isMe, time)
            messageList.add(newMessage)
            adapter.notifyItemInserted(messageList.size - 1)
            findViewById<RecyclerView>(R.id.rv_chat_detail).scrollToPosition(messageList.size - 1)

            // 可选：这里也可以把消息存入数据库 dbHelper.addMessage(...)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // 退出页面时关闭连接
        try {
            socket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}