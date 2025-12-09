package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatDetailAdapter(private val messageList: ArrayList<ChatMessage>) :
    RecyclerView.Adapter<ChatDetailAdapter.MessageViewHolder>() {

    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val leftMsg: TextView = itemView.findViewById(R.id.tv_left_msg)
        val rightMsg: TextView = itemView.findViewById(R.id.tv_right_msg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messageList[position]

        if (message.isMe) {
            // 如果是我发的：显示右边，隐藏左边
            holder.rightMsg.visibility = View.VISIBLE
            holder.leftMsg.visibility = View.GONE
            holder.rightMsg.text = message.content
        } else {
            // 如果是对方发的：显示左边，隐藏右边
            holder.leftMsg.visibility = View.VISIBLE
            holder.rightMsg.visibility = View.GONE
            holder.leftMsg.text = message.content
        }
    }

    override fun getItemCount() = messageList.size
}