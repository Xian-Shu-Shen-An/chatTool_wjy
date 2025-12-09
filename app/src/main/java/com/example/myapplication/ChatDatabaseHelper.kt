package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ChatDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "SimpleChat.db", null, 2) {

    // 数据库表创建语句
    // 我们需要保存：联系人名字(区分是和谁聊)、内容、是否是我发的(1是0否)、时间
    private val createTableMessages = """
        CREATE TABLE messages (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            contact_name TEXT,
            content TEXT,
            is_me INTEGER,
            time TEXT
        )
    """
    // === 新增：用户表 SQL ===
    private val createTableUsers = """
        CREATE TABLE users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            username TEXT UNIQUE, 
            password TEXT
        )
    """

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(createTableMessages)
        db.execSQL(createTableUsers) // 创建用户表
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 简单粗暴的升级策略：删表重建 (实际开发中要写 ALTER TABLE)
        db.execSQL("DROP TABLE IF EXISTS messages")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    // === 下面是两个核心方法：保存消息 和 读取消息 ===

    // 1. 保存一条消息
    fun addMessage(contactName: String, message: ChatMessage) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("contact_name", contactName)
            put("content", message.content)
            put("is_me", if (message.isMe) 1 else 0) // Boolean转Int存储
            put("time", message.time)
        }
        db.insert("messages", null, values)
        db.close()
    }

    // 2. 读取某个联系人的所有消息
    fun getMessages(contactName: String): ArrayList<ChatMessage> {
        val list = ArrayList<ChatMessage>()
        val db = readableDatabase

        // 查询语句：查找 contact_name 等于当前聊天对象的数据
        val cursor = db.query(
            "messages",
            null,
            "contact_name = ?",
            arrayOf(contactName),
            null, null, null
        )

        if (cursor.moveToFirst()) {
            do {
                val content = cursor.getString(cursor.getColumnIndexOrThrow("content"))
                val isMeInt = cursor.getInt(cursor.getColumnIndexOrThrow("is_me"))
                val time = cursor.getString(cursor.getColumnIndexOrThrow("time"))

                list.add(ChatMessage(content, isMeInt == 1, time))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    // === 新增方法：获取最近的会话列表 ===
    fun getRecentSessions(): ArrayList<ChatSession> {
        val list = ArrayList<ChatSession>()
        val db = readableDatabase

        // SQL 复杂查询：按 contact_name 分组，找出 ID 最大的那条（也就是最新的）
        // 这里的逻辑是：先找到每个人的最大ID，然后把这些ID对应的消息取出来
        val sql = """
            SELECT * FROM messages 
            WHERE id IN (
                SELECT MAX(id) FROM messages GROUP BY contact_name
            )
            ORDER BY id DESC
        """

        val cursor = db.rawQuery(sql, null)

        if (cursor.moveToFirst()) {
            do {
                val name = cursor.getString(cursor.getColumnIndexOrThrow("contact_name"))
                val content = cursor.getString(cursor.getColumnIndexOrThrow("content"))
                val time = cursor.getString(cursor.getColumnIndexOrThrow("time"))

                // 这里我们暂时随机分配一个头像，或者根据名字固定一个头像
                // 实际开发中这里应该去查 User 表获取头像 URL
                val avatarId = android.R.drawable.sym_def_app_icon

                list.add(ChatSession(name, content, time, avatarId))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    // === 新增：用户注册 ===
    // 返回值：-1 表示失败(用户名已存在)，>0 表示成功
    fun registerUser(username: String, password: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("username", username)
            put("password", password)
        }
        return try {
            val id = db.insert("users", null, values)
            db.close()
            id
        } catch (e: Exception) {
            db.close()
            -1 // 插入失败通常是因为 UNIQUE 约束冲突
        }
    }
    // === 新增：用户登录验证 ===
    fun login(username: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            "users",
            null,
            "username = ? AND password = ?",
            arrayOf(username, password),
            null, null, null
        )
        val success = cursor.count > 0
        cursor.close()
        db.close()
        return success
    }

}