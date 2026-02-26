package com.mysocieties.mysocieties

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter: ListAdapter<Message, RecyclerView.ViewHolder>(Diff){
    companion object{
        private const val TYPE_SENT = 1
        private const val TYPE_RECEIVED = 2

        val Diff = object: DiffUtil.ItemCallback<Message>(){
            override fun areItemsTheSame(oldItem: Message, newItem: Message) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Message, newItem: Message) = oldItem == newItem
        }
    }

    override fun getItemViewType(position: Int): Int{
        //determines whether a message is yours or senders
        return if (getItem(position).isMine) TYPE_SENT else TYPE_RECEIVED
    }

    //creates the message
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder{
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType){
            TYPE_SENT ->{
                val view = inflater.inflate(R.layout.item_message_sent, parent, false)
                SentVH(view)
            }
            else ->{
                val view = inflater.inflate(R.layout.item_message_received, parent, false)
                ReceivedVH(view)
            }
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
        fun bind(m: Message) {tvBody.text = m.text}
    }

    class ReceivedVH(itemView: View): RecyclerView.ViewHolder(itemView){
        private val tvBody: TextView = itemView.findViewById(R.id.tvBody)
        fun bind(m: Message) {tvBody.text = m.text}
    }


}