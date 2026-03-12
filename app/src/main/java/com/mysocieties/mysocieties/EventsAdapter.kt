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
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventsAdapter(
    private val events: List<Event>,
    private val currentUserId: String = SessionManager.userId,
    private val onAttendanceChanged: (() -> Unit)? = null
) : RecyclerView.Adapter<EventsAdapter.EventViewHolder>() {

    private val attendanceState = mutableMapOf<String, Boolean>()
    private val db = FirebaseDatabase.getInstance().reference

    class EventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.event_title)
        val society: TextView = view.findViewById(R.id.society_name)
        val date: TextView = view.findViewById(R.id.event_date)
        val location: TextView = view.findViewById(R.id.event_location)
        val info: TextView = view.findViewById(R.id.event_info)
        val logo: ImageView = view.findViewById(R.id.society_logo)
        val attendance: Button = view.findViewById(R.id.attendance_button)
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

        // Load initial attendance state from Firebase
        if (event.eventId.isNotEmpty()) {
            loadAttendanceState(event.eventId, holder.attendance)
        }


        holder.attendance.setOnClickListener { view ->
            if (event.eventId.isEmpty()) {
                Toast.makeText(view.context, "Cannot record attendance for this event", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            toggleAttendance(event.eventId, holder.attendance, view.context)
        }

        holder.whosGoing.setOnClickListener {
            if (event.eventId.isNotEmpty()) {
                showAttendeesList(it.context, event.eventId, event.eventTitle)
            }
        }

        holder.info.setOnClickListener {
            showPopup(it.context, "Event Info", event.eventInfo)
        }
    }

    private fun loadAttendanceState(eventId: String, button: Button) {
        db.child("eventAttendance").child(eventId).child(currentUserId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val isInterested = snapshot.exists() &&
                            snapshot.child("status").getValue(String::class.java) == "interested"
                    attendanceState[eventId] = isInterested
                    updateButtonUI(button, isInterested)
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun toggleAttendance(eventId: String, button: Button, context: Context) {
        val currentlyInterested = attendanceState[eventId] ?: false

        if (currentlyInterested) {
            // Remove attendance
            db.child("eventAttendance").child(eventId).child(currentUserId)
                .removeValue()
                .addOnSuccessListener {
                    attendanceState[eventId] = false
                    updateButtonUI(button, false)
                    Toast.makeText(context, "Attendance removed", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            // Add attendance
            val respondedAt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val attendance = hashMapOf(
                "respondedAt" to respondedAt,
                "status" to "interested"
            )
            db.child("eventAttendance").child(eventId).child(currentUserId)
                .setValue(attendance)
                .addOnSuccessListener {
                    attendanceState[eventId] = true
                    updateButtonUI(button, true)
                    Toast.makeText(context, "Interest recorded!", Toast.LENGTH_SHORT).show()
                    // Reload the page since this event should no longer be shown
                    onAttendanceChanged?.invoke()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateButtonUI(button: Button, isAttending: Boolean) {
        if (isAttending) {
            // User IS attending - show green "Attending" button
            button.text = "Attending ✓"
            button.setBackgroundColor(button.context.getColor(android.R.color.holo_green_dark))
        } else {
            // User is NOT attending - show option to mark interest
            button.text = "Interested?"
            button.setBackgroundColor(button.context.getColor(android.R.color.darker_gray))
        }
    }

    private fun showAttendeesList(context: Context, eventId: String, eventTitle: String) {
        db.child("eventAttendance").child(eventId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val attendeeIds = snapshot.children.mapNotNull { it.key }

                    if (attendeeIds.isEmpty()) {
                        showPopup(context, "Who's Going to $eventTitle", "No one yet")
                        return
                    }

                    // Fetch names for all attendee IDs
                    val names = mutableListOf<String>()
                    var count = 0

                    for (userId in attendeeIds) {
                        db.child("students").child(userId).child("name")
                            .addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(userSnapshot: DataSnapshot) {
                                    val name = userSnapshot.getValue(String::class.java) ?: userId
                                    names.add(name)
                                    count++

                                    // Show popup when all names are fetched
                                    if (count == attendeeIds.size) {
                                        val message = names.joinToString("\n")
                                        showPopup(context, "Who's Going to $eventTitle", message)
                                    }
                                }

                                override fun onCancelled(error: DatabaseError) {
                                    names.add(userId) // Fallback to ID if fetch fails
                                    count++
                                    if (count == attendeeIds.size) {
                                        val message = names.joinToString("\n")
                                        showPopup(context, "Who's Going to $eventTitle", message)
                                    }
                                }
                            })
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun showPopup(context: Context, title: String, fullText: String) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(fullText)
            .setPositiveButton("Close", null)
            .create()
            .show()
    }

    override fun getItemCount() = events.size
}

