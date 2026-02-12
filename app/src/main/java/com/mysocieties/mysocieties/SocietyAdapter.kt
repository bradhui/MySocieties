package com.mysocieties.mysocieties

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase

// Adapter class for RecyclerView
class SocietyAdapter(private val societies: List<Society>) :
    RecyclerView.Adapter<SocietyAdapter.SocietyViewHolder>() {

    // ViewHolder class holds references to the views in each society card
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
            .inflate(R.layout.society_card, parent, false)
        return SocietyViewHolder(view)
    }

    // Called by RecyclerView to display data at a certain position
    override fun onBindViewHolder(holder: SocietyViewHolder, position: Int) {
        val society = societies[position]
        val context = holder.itemView.context  // Get context from the view

        // Fill in all the TextViews with society data
        holder.name.text = society.name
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
            val database = FirebaseDatabase.getInstance().reference
            val currentUserId = "student1" // TODO: Replace with actual logged-in user ID

            if (society.isMember) {
                // Leave society
                database.child("socMemberships").child(society.societyId).child(currentUserId)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Left ${society.name}", Toast.LENGTH_SHORT).show()
                        society.isMember = false
                        notifyItemChanged(position)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Failed to leave: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                // Join society
                val membership = hashMapOf(
                    "role" to "member"
                )
                database.child("socMemberships").child(society.societyId).child(currentUserId)
                    .setValue(membership)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Joined ${society.name}", Toast.LENGTH_SHORT).show()
                        society.isMember = true
                        notifyItemChanged(position)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Failed to join: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        holder.description.setOnClickListener {
            showPopup(context, "Description", society.description)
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