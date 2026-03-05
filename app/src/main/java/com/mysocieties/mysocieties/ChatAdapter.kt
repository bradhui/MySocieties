package com.mysocieties.mysocieties

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

//class ChatAdapter: ListAdapter<Message, RecyclerView.ViewHolder>(Diff){
class ChatAdapter(
    private var messages: MutableList<Message>,
    private val currentUserId: String
): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object{
        private const val TYPE_SENT = 1
        private const val TYPE_RECEIVED = 2

        val Diff = object: DiffUtil.ItemCallback<Message>(){
            override fun areItemsTheSame(oldItem: Message, newItem: Message) = oldItem.senderId == newItem.senderId
            override fun areContentsTheSame(oldItem: Message, newItem: Message) = oldItem == newItem
        }
    }

    fun updateMessages(newMessages: MutableList<Message>){
        messages = newMessages
        notifyDataSetChanged()
    }

    private fun getItem(position: Int) = messages[position]

    override fun getItemCount() = messages.size


    override fun getItemViewType(position: Int): Int{
        //determines whether a message is yours or senders
        return if (getItem(position).senderId == currentUserId) TYPE_SENT else TYPE_RECEIVED
    }

    //creates the message
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when(viewType){
            TYPE_SENT ->SentVH(inflater.inflate(R.layout.item_message_sent, parent, false))
            else -> ReceivedVH(inflater.inflate(R.layout.item_message_received, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int){
        val msg = getItem(position)
        when(holder){
            is SentVH -> holder.bind(msg)
            is ReceivedVH -> holder.bind(msg)
        }
    }

    class SentVH(itemView: View): RecyclerView.ViewHolder(itemView){
        private val tvBody: TextView = itemView.findViewById(R.id.tvBody)
        private val tvSenderName: TextView = itemView.findViewById(R.id.tvSenderName)
        fun bind(m: Message) {
            tvBody.text = m.text
            tvSenderName.text = m.senderName
        }
    }

    class ReceivedVH(itemView: View): RecyclerView.ViewHolder(itemView) {
        private val tvBody: TextView = itemView.findViewById(R.id.tvBody)
        private val tvSenderName: TextView = itemView.findViewById(R.id.tvSenderName)
        fun bind(m: Message) {
            tvBody.text = m.text
            tvSenderName.text = m.senderName
        }
    }
}