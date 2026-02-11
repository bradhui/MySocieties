package com.mysocieties.mysocieties

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView

// Adapter class for RecyclerView
// It takes a list of Society objects and binds CardViews for each
class SocietyAdapter(private val societies: List<Society>) :
    RecyclerView.Adapter<SocietyAdapter.SocietyViewHolder>() {

    // ViewHolder class holds references to the views in each society card
    // RecyclerView reuses these views for better performance
    class SocietyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.society_name)
        val category: TextView = view.findViewById(R.id.society_catagory)
        val members: TextView = view.findViewById(R.id.society_members)
        val description: TextView = view.findViewById(R.id.society_description)
        val links: TextView = view.findViewById(R.id.society_links)
        val logo: ImageView = view.findViewById(R.id.society_logo)
        val join_leave_Button: Button = view.findViewById(R.id.button)
    }

    // Called when RecyclerView needs a new card view
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SocietyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.society_card, parent, false) // Inflate society_card layout
        return SocietyViewHolder(view)
    }

    // Called by RecyclerView to display data at a certain position
    override fun onBindViewHolder(holder: SocietyViewHolder, position: Int) {
        val society = societies[position] // Get society for this position

        // Fill in all the TextViews with society data
        holder.name.text = society.societyName
        holder.category.text = "Category: ${society.category}"
        holder.members.text = "Members: ${society.members}"
        holder.description.text = "Description: ${society.description}"
        holder.links.text = "Links: ${society.links}"
        holder.logo.setImageResource(R.drawable.event_logo_placeholder)

        if (society.isMember) {
            holder.join_leave_Button.text = "Leave"
            holder.join_leave_Button.setBackgroundColor(android.graphics.Color.parseColor("#FF0000"))
        } else {
            holder.join_leave_Button.text = "Join"
            holder.join_leave_Button.setBackgroundColor(android.graphics.Color.parseColor("#0000FF"))

        }

        holder.join_leave_Button.setOnClickListener {
            if (society.isMember) {
                println("Leave ${society.societyName}")
            } else {
                println("Join ${society.societyName}")
            }
        }

        holder.description.setOnClickListener {
            showPopup(it.context, "Description", society.description)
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
    override fun getItemCount() = societies.size
}
