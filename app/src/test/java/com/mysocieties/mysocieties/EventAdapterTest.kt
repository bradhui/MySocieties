package com.mysocieties.mysocieties

import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.database.*
import io.mockk.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class EventsAdapterTest {

    private val currentUserId = "user_1"
    private val eventWithId = Event(eventId = "evt_1", eventTitle = "Quiz Night", society = "Chess Club", eventDate = "2025-06-01", eventLocation = "Room 101", eventInfo = "Bring your brain")
    private val eventNoId = Event(eventId = "", eventTitle = "Mystery Event", society = "Unknown", eventDate = "", eventLocation = "", eventInfo = "")

    private lateinit var recyclerView: RecyclerView
    private lateinit var mockDb: DatabaseReference
    private lateinit var mockChild: DatabaseReference
    private lateinit var mockTask: Task<Void>
    private lateinit var activity: MainActivity

    @Before
    fun setup() {
        mockkStatic(FirebaseDatabase::class)
        val mockFirebase = mockk<FirebaseDatabase>(relaxed = true)
        mockDb = mockk(relaxed = true)
        mockChild = mockk(relaxed = true)
        mockTask = mockk(relaxed = true)

        every { FirebaseDatabase.getInstance() } returns mockFirebase
        every { mockFirebase.reference } returns mockDb
        every { mockDb.child(any()) } returns mockChild
        every { mockChild.child(any()) } returns mockChild
        every { mockChild.addListenerForSingleValueEvent(any()) } just Runs
        every { mockChild.removeValue() } returns mockTask
        every { mockChild.setValue(any()) } returns mockTask
        every { mockTask.addOnSuccessListener(any<OnSuccessListener<Void>>()) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        recyclerView = RecyclerView(activity).apply { layoutManager = LinearLayoutManager(activity) }
    }

    private fun makeAdapter(events: List<Event> = listOf(eventWithId), onChanged: (() -> Unit)? = null) =
        EventsAdapter(events, currentUserId, onChanged)

    private fun bindHolder(adapter: EventsAdapter, position: Int = 0): EventsAdapter.EventViewHolder {
        recyclerView.adapter = adapter
        return adapter.onCreateViewHolder(recyclerView, 0).also { adapter.onBindViewHolder(it, position) }
    }

    private fun captureListener(): ValueEventListener {
        val slot = slot<ValueEventListener>()
        verify { mockChild.addListenerForSingleValueEvent(capture(slot)) }
        return slot.captured
    }

    private fun fakeSnapshot(exists: Boolean, status: String? = null) = mockk<DataSnapshot>(relaxed = true).also {
        every { it.exists() } returns exists
        every { it.child("status").getValue(String::class.java) } returns status
    }

    // Covers: itemCount, bind fields, Firebase load triggered, attending UI, not-attending UI
    @Test
    fun `bind populates fields and load state sets attending or not attending`() {
        val adapter = makeAdapter(listOf(eventWithId, eventNoId))
        val holder = bindHolder(adapter)

        assertEquals(2, adapter.itemCount)
        assertEquals("Quiz Night", holder.itemView.findViewById<TextView>(R.id.event_title).text)

        val slot = slot<ValueEventListener>()
        verify { mockChild.addListenerForSingleValueEvent(capture(slot)) }

        slot.captured.onDataChange(fakeSnapshot(exists = true, status = "interested"))
        assertEquals("Attending ✓", holder.itemView.findViewById<Button>(R.id.attendance_button).text)

        slot.captured.onDataChange(fakeSnapshot(exists = false))
        assertEquals("Interested?", holder.itemView.findViewById<Button>(R.id.attendance_button).text)
    }

    // Covers: empty eventId skips Firebase, attendance click on empty id does nothing
    @Test
    fun `empty eventId skips Firebase load and attendance click does nothing`() {
        val holder = bindHolder(makeAdapter(listOf(eventNoId)))
        verify(exactly = 0) { mockChild.addListenerForSingleValueEvent(any()) }
        holder.itemView.findViewById<Button>(R.id.attendance_button).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        verify(exactly = 0) { mockChild.setValue(any()) }
    }

    // Covers: toggle add path, setValue called, success → attending UI, onAttendanceChanged fired
    @Test
    fun `attendance click when not attending records interest and fires callback on success`() {
        var callbackFired = false
        val holder = bindHolder(makeAdapter(onChanged = { callbackFired = true }))
        captureListener().onDataChange(fakeSnapshot(exists = false))

        val successSlot = slot<OnSuccessListener<Void>>()
        every { mockTask.addOnSuccessListener(capture(successSlot)) } returns mockTask

        holder.itemView.findViewById<Button>(R.id.attendance_button).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        successSlot.captured.onSuccess(null)

        assertEquals("Attending ✓", holder.itemView.findViewById<Button>(R.id.attendance_button).text)
        assertTrue(callbackFired)
    }

    // Covers: toggle remove path, removeValue called, success → not-attending UI, failure handled
    @Test
    fun `attendance click when attending removes interest and handles success and failure`() {
        val holder = bindHolder(makeAdapter())
        captureListener().onDataChange(fakeSnapshot(exists = true, status = "interested"))

        val successSlot = slot<OnSuccessListener<Void>>()
        val failureSlot = slot<OnFailureListener>()
        every { mockTask.addOnSuccessListener(capture(successSlot)) } returns mockTask
        every { mockTask.addOnFailureListener(capture(failureSlot)) } returns mockTask

        holder.itemView.findViewById<Button>(R.id.attendance_button).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

        successSlot.captured.onSuccess(null)
        assertEquals("Interested?", holder.itemView.findViewById<Button>(R.id.attendance_button).text)

        failureSlot.captured.onFailure(Exception("error"))
    }

    // Covers: showAttendeesList empty, non-empty with name fetch success and onCancelled fallback
    @Test
    fun `whosGoing handles empty attendees then fetches names with success and cancellation`() {
        val holder = bindHolder(makeAdapter())
        val whosGoing = holder.itemView.findViewById<Button>(R.id.whos_going_button)

        val listSlot = slot<ValueEventListener>()
        every { mockChild.addListenerForSingleValueEvent(capture(listSlot)) } just Runs

        // Empty attendees branch
        whosGoing.performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        listSlot.captured.onDataChange(mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns emptyList<DataSnapshot>().asIterable()
        })

        // Non-empty: name fetch success
        val child1 = mockk<DataSnapshot>(relaxed = true).also { every { it.key } returns "user_2" }
        val child2 = mockk<DataSnapshot>(relaxed = true).also { every { it.key } returns "user_3" }
        val nameSlot = slot<ValueEventListener>()
        every { mockChild.addListenerForSingleValueEvent(capture(nameSlot)) } just Runs

        whosGoing.performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        listSlot.captured.onDataChange(mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns listOf(child1, child2).asIterable()
        })

        nameSlot.captured.onDataChange(mockk<DataSnapshot>(relaxed = true).also {
            every { it.getValue(String::class.java) } returns "Alice"
        })
        // onCancelled fallback branch
        nameSlot.captured.onCancelled(mockk(relaxed = true))
    }
}