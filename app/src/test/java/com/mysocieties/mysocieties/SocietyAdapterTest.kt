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
class SocietyAdapterTest {

    private val memberSociety = Society(name = "Chess Club", category = "Sport", description = "A chess society", members = 10, links = "", societyId = "soc_1", isMember = true)
    private val nonMemberSociety = Society(name = "Film Society", category = "Arts", description = "A film society", members = 25, links = "", societyId = "soc_2", isMember = false)

    private lateinit var recyclerView: RecyclerView
    private lateinit var mockChild: DatabaseReference
    private lateinit var mockTask: Task<Void>

    @Before
    fun setup() {
        mockkStatic(FirebaseDatabase::class)
        mockkObject(SessionManager)
        every { SessionManager.userId } returns "user_1"

        val mockFirebase = mockk<FirebaseDatabase>(relaxed = true)
        mockChild = mockk(relaxed = true)
        mockTask = mockk(relaxed = true)

        every { FirebaseDatabase.getInstance() } returns mockFirebase
        every { mockFirebase.reference } returns mockChild
        every { mockChild.child(any()) } returns mockChild
        every { mockChild.removeValue() } returns mockTask
        every { mockChild.setValue(any()) } returns mockTask
        every { mockTask.addOnSuccessListener(any<OnSuccessListener<Void>>()) } returns mockTask
        every { mockTask.addOnFailureListener(any()) } returns mockTask

        val activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        recyclerView = RecyclerView(activity).apply { layoutManager = LinearLayoutManager(activity) }
    }

    private fun bindHolder(society: Society, onChanged: (() -> Unit)? = null): SocietyAdapter.SocietyViewHolder {
        val adapter = SocietyAdapter(listOf(society), onChanged)
        recyclerView.adapter = adapter
        return adapter.onCreateViewHolder(recyclerView, 0).also { adapter.onBindViewHolder(it, 0) }
    }

    @Test
    fun `bind sets correct button text and fields for member and non-member`() {
        val memberHolder = bindHolder(memberSociety)
        assertEquals("Leave", memberHolder.itemView.findViewById<Button>(R.id.button1).text)
        assertEquals("Chess Club", memberHolder.itemView.findViewById<TextView>(R.id.society_name).text)

        val nonMemberHolder = bindHolder(nonMemberSociety)
        assertEquals("Join", nonMemberHolder.itemView.findViewById<Button>(R.id.button1).text)

        assertEquals(1, SocietyAdapter(listOf(memberSociety)).itemCount)
        assertEquals(0, SocietyAdapter(emptyList()).itemCount)
    }

    @Test
    fun `join button click calls setValue and updates state on success`() {
        var callbackFired = false
        val holder = bindHolder(nonMemberSociety.copy(isMember = false), onChanged = { callbackFired = true })

        val successSlot = slot<OnSuccessListener<Void>>()
        every { mockTask.addOnSuccessListener(capture(successSlot)) } returns mockTask

        holder.itemView.findViewById<Button>(R.id.button1).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        verify { mockChild.setValue(any()) }

        successSlot.captured.onSuccess(null)
        assertTrue(callbackFired)
    }

    @Test
    fun `join button click handles failure`() {
        val holder = bindHolder(nonMemberSociety.copy(isMember = false))

        val failureSlot = slot<OnFailureListener>()
        every { mockTask.addOnFailureListener(capture(failureSlot)) } returns mockTask

        holder.itemView.findViewById<Button>(R.id.button1).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

        failureSlot.captured.onFailure(Exception("Network error"))
    }

    @Test
    fun `leave button click calls removeValue and updates state on success`() {
        var callbackFired = false
        val holder = bindHolder(memberSociety.copy(isMember = true), onChanged = { callbackFired = true })

        val successSlot = slot<OnSuccessListener<Void>>()
        every { mockTask.addOnSuccessListener(capture(successSlot)) } returns mockTask

        holder.itemView.findViewById<Button>(R.id.button1).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
        verify { mockChild.removeValue() }

        successSlot.captured.onSuccess(null)
        assertTrue(callbackFired)
    }

    @Test
    fun `leave button click handles failure`() {
        val holder = bindHolder(memberSociety.copy(isMember = true))

        val failureSlot = slot<OnFailureListener>()
        every { mockTask.addOnFailureListener(capture(failureSlot)) } returns mockTask

        holder.itemView.findViewById<Button>(R.id.button1).performClick()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

        failureSlot.captured.onFailure(Exception("Network error"))
    }
}