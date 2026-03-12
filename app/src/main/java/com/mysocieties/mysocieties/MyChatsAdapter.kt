package com.mysocieties.mysocieties

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

// Adapter class for RecyclerView
class MyChatsAdapter(
    private val  chats: List<ChatItem>) :
    RecyclerView.Adapter<MyChatsAdapter.GroupchatViewHolder>() {



    // ViewHolder class holds references to the views in each society card
    class GroupchatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.society_name)
        val category: TextView = view.findViewById(R.id.society_category)
        val description: TextView = view.findViewById(R.id.society_description)
        val logo: ImageView = view.findViewById(R.id.society_logo)
        val view_groupchat: Button = view.findViewById(R.id.groupchatButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupchatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.society_chat_card, parent, false)
        return GroupchatViewHolder(view)
    }

    // Called by RecyclerView to display data at a certain position
    override fun onBindViewHolder(holder: GroupchatViewHolder, position: Int) {
        val chat = chats[position]
        val context = holder.itemView.context  // Get context from the view

        // Fill in all the TextViews with society data
        holder.name.text = chat.name
        holder.category.text = "Category: ${chat.category}"
        holder.description.text = "Description: ${chat.description}"
        holder.logo.setImageResource(R.drawable.event_logo_placeholder)
        holder.view_groupchat.text = "Groupchat"

        holder.description.setOnClickListener {
            showPopup(context, "Description", chat.description)
        }

        holder.view_groupchat.setOnClickListener {

            val bundle = Bundle().apply {
                putString("chatId", chat.id)
                putString("chatType", chat.type)
                putString("name", chat.name)
                /*
                putString("name", chat.name)
                putString("description", chat.description)
                putString("category", chat.category)
                putInt("members", chat.members)
                putString("links", chat.links)
                putString("societyId", chat.societyId)
                putBoolean("isMember", chat.isMember)

                 */
            }

            val navController = Navigation.findNavController(holder.itemView)
            navController.navigate(R.id.chatFragment, bundle)
        }
    }

    private fun showPopup(context: Context, title: String, fullText: String) {
        val dialog = AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(fullText)
            .setPositiveButton("Close", null)
            .create()
        dialog.show()
    }

    // Returns the total number of items in the list
    override fun getItemCount() = chats.size
}