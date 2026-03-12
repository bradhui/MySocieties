package com.mysocieties.mysocieties

import android.content.Context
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
class SocietyAdapter(private val societies: List<Society>, private val onDataChanged: (() -> Unit)? = null) :

    RecyclerView.Adapter<SocietyAdapter.SocietyViewHolder>() {

    // ViewHolder class holds references to the views in each society card
    class SocietyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.society_name)
        val category: TextView = view.findViewById(R.id.society_category)
        val description: TextView = view.findViewById(R.id.society_description)
        val logo: ImageView = view.findViewById(R.id.society_logo)
        val join_leave_Button: Button = view.findViewById(R.id.button1)
        val view_society_Button: Button = view.findViewById(R.id.button2)
    }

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
        holder.description.text = "Description: ${society.description}"
        holder.logo.setImageResource(R.drawable.event_logo_placeholder)
        holder.view_society_Button.text = "View Page"

        if (society.isMember) {
            holder.join_leave_Button.text = "Leave"
            holder.join_leave_Button.setBackgroundColor(android.graphics.Color.parseColor("#FF0000"))
        } else {
            holder.join_leave_Button.text = "Join"
            holder.join_leave_Button.setBackgroundColor(android.graphics.Color.parseColor("#0000FF"))
        }

        holder.description.setOnClickListener {
            showPopup(context, "Description", society.description)
        }

        holder.join_leave_Button.setOnClickListener {
            val database = FirebaseDatabase.getInstance().reference
            val currentUserId = SessionManager.userId // TODO: Replace with actual logged-in user ID

            if (society.isMember) {
                // Leave society
                database.child("socMemberships").child(society.societyId).child(currentUserId)
                    .removeValue()
                    .addOnSuccessListener {
                        database.child("societies").child(society.societyId).child("members")
                            .setValue(com.google.firebase.database.ServerValue.increment(-1)) //Deincrements member count
                        Toast.makeText(context, "Left ${society.name}", Toast.LENGTH_SHORT).show()
                        society.isMember = false
                        notifyItemChanged(position)
                        onDataChanged?.invoke()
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
                        database.child("societies").child(society.societyId).child("members")
                            .setValue(com.google.firebase.database.ServerValue.increment(1)) //Increments member count
                        Toast.makeText(context, "Joined ${society.name}", Toast.LENGTH_SHORT).show()
                        society.isMember = true
                        notifyItemChanged(position)
                        onDataChanged?.invoke()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Failed to join: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        holder.view_society_Button.setOnClickListener {
            val bundle = Bundle().apply {
                putString("name", society.name)
                putString("description", society.description)
                putString("category", society.category)
                putInt("members", society.members)
                putString("links", society.links)
                putString("societyId", society.societyId)
                putBoolean("isMember", society.isMember)
            }

            val navController = Navigation.findNavController(holder.itemView)
            navController.navigate(R.id.societyPageFragment, bundle)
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