package com.mysocieties.mysocieties

import androidx.appcompat.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class EventsAdapter(
    private val events: List<Event>,
    private val currentUserId: String = "student1"
) : RecyclerView.Adapter<EventsAdapter.EventViewHolder>() {

    class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.event_title)
        val society: TextView = view.findViewById(R.id.society_name)
        val date: TextView = view.findViewById(R.id.event_date)
        val location: TextView = view.findViewById(R.id.event_location)
        val info: TextView = view.findViewById(R.id.event_info)
        val logo: ImageView = view.findViewById(R.id.society_logo)
        val showInterest: Button = view.findViewById(R.id.show_interest_button)
        val whosGoing: Button = view.findViewById(R.id.whos_going_button)
    }

    // Called when RecyclerView needs a new card view
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.event_card, parent, false) // Use prev created card layout
        return EventViewHolder(view)
    }

    // Called by RecyclerView to display data at a certain position
    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position] // Get event for this position

        // Fill in all the TextViews with event data
        holder.title.text = event.eventTitle
        holder.society.text = event.society
        holder.date.text = event.eventDate
        holder.location.text = event.eventLocation
        holder.info.text = event.eventInfo

        // Set placeholder logo
        holder.logo.setImageResource(R.drawable.event_logo_placeholder)

        holder.showInterest.setOnClickListener { view ->
            if (event.eventId.isEmpty()) {
                Toast.makeText(view.context, "Cannot record interest for this event", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val respondedAt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val attendance = hashMapOf(
                "respondedAt" to respondedAt,
                "status" to "interested"
            )
            val db = FirebaseDatabase.getInstance().reference
            db.child("eventAttendance").child(event.eventId).child(currentUserId)
                .setValue(attendance)
                .addOnSuccessListener {
                    Toast.makeText(view.context, "Interest recorded!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(view.context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        holder.whosGoing.setOnClickListener {
            println("Who's Going clicked for ${event.eventTitle}")
        }

        holder.info.setOnClickListener {
            showPopup(it.context, "Event Info", event.eventInfo)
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
    override fun getItemCount() = events.size
}
