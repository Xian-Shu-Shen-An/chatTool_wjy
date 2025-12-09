package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etUser = findViewById<EditText>(R.id.et_reg_username)
        val etPass = findViewById<EditText>(R.id.et_reg_password)
        val etConfirm = findViewById<EditText>(R.id.et_reg_confirm_pass)
        val btnSubmit = findViewById<Button>(R.id.btn_register_submit)
        val dbHelper = ChatDatabaseHelper(this)

        btnSubmit.setOnClickListener {
            val username = etUser.text.toString().trim()
            val password = etPass.text.toString().trim()
            val confirm = etConfirm.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirm) {
                Toast.makeText(this, "两次密码输入不一致", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 调用数据库注册
            val result = dbHelper.registerUser(username, password)
            if (result > 0) {
                Toast.makeText(this, "注册成功！请登录", Toast.LENGTH_SHORT).show()
                finish() // 关闭注册页，返回登录页
            } else {
                Toast.makeText(this, "注册失败，用户名可能已存在", Toast.LENGTH_SHORT).show()
            }
        }
    }
}