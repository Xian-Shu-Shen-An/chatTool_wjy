package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatListAdapter(private val chatList: List<ChatSession>) :
    RecyclerView.Adapter<ChatListAdapter.ChatViewHolder>() {

    // 1. 定义 ViewHolder：它持有列表项视图中的控件引用
    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivAvatar: ImageView = itemView.findViewById(R.id.iv_avatar)
        val tvName: TextView = itemView.findViewById(R.id.tv_name)
        val tvMessage: TextView = itemView.findViewById(R.id.tv_message)
        val tvTime: TextView = itemView.findViewById(R.id.tv_time)
    }

    // 2. 创建 ViewHolder：加载布局文件
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_session, parent, false)
        return ChatViewHolder(view)
    }

    // 3. 绑定数据：把数据填入 ViewHolder
    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val session = chatList[position]
        holder.tvName.text = session.name
        holder.tvMessage.text = session.lastMessage
        holder.tvTime.text = session.time
        holder.ivAvatar.setImageResource(session.avatarResId)

        // 点击事件（后续我们会用到）
        holder.itemView.setOnClickListener {
            // 跳转到 ChatDetailActivity，并把名字传过去
            val context = holder.itemView.context
            val intent = android.content.Intent(context, ChatDetailActivity::class.java)
            intent.putExtra("name", session.name)
            context.startActivity(intent)
        }
    }

    // 4. 告诉列表有多少条数据
    override fun getItemCount() = chatList.size
}