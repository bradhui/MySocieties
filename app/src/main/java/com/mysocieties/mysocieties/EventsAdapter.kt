package com.mysocieties.mysocieties

import androidx.appcompat.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.material3.AlertDialog
import androidx.recyclerview.widget.RecyclerView

// Adapter class for RecyclerView
// It takes a list of Event objects and binds CardViews for each
class EventsAdapter(private val events: List<Event>) :
    RecyclerView.Adapter<EventsAdapter.EventViewHolder>() {

    // ViewHolder class holds references to the views in each card
    // RecyclerView reuses these views for performance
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

        // Set placeholder logo (can replace with image loading library later)
        holder.logo.setImageResource(R.drawable.event_logo_placeholder)

        // Optional: click listeners for buttons (currently just logging)
        holder.showInterest.setOnClickListener {
            println("Show Interest clicked for ${event.eventTitle}")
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
