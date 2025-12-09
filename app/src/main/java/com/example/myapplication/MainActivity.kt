package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: ChatDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // === 1. 自动登录检查 ===
        // SharedPreferences 是 Android 用来保存简单配置的小文件
        val prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)

        if (isLoggedIn) {
            // 如果已经登录过，直接跳转到列表页
            goToChatList()
            return // 结束 onCreate，不加载登录界面
        }

        setContentView(R.layout.activity_main)
        dbHelper = ChatDatabaseHelper(this)

        val etUsername = findViewById<EditText>(R.id.et_username)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnLogin = findViewById<Button>(R.id.btn_login)
        val tvRegister = findViewById<TextView>(R.id.tv_register)

        // === 2. 登录按钮逻辑 ===
        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请输入账号密码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 查数据库验证
            if (dbHelper.login(username, password)) {
                Toast.makeText(this, "登录成功", Toast.LENGTH_SHORT).show()

                // 保存登录状态
                prefs.edit().putBoolean("is_logged_in", true).apply()

                goToChatList()
            } else {
                Toast.makeText(this, "账号或密码错误", Toast.LENGTH_SHORT).show()
            }
        }

        // === 3. 跳转注册页 ===
        tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun goToChatList() {
        val intent = Intent(this, ChatListActivity::class.java)
        startActivity(intent)
        finish() // 关闭登录页
    }
}