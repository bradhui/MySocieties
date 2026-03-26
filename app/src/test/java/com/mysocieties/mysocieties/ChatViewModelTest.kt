package com.mysocieties.mysocieties

import android.os.Looper
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import io.mockk.*
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ChatViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: ChatViewModel
    private val database = mockk<FirebaseDatabase>(relaxed = true)
    private val dbRef = mockk<DatabaseReference>(relaxed = true)

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        mockkStatic(Looper::class)
        val mainLooper = mockk<Looper>(relaxed = true)
        every { Looper.getMainLooper() } returns mainLooper

        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns database
        every { database.getReference(any()) } returns dbRef
        every { dbRef.child(any()) } returns dbRef

        // Default behavior for push().key
        every { dbRef.push().key } returns "mock_id"

        viewModel = ChatViewModel()
    }

    @Test
    fun `initChat hits null message branch`() {
        val captor = slot<ValueEventListener>()
        every { dbRef.orderByChild(any()).limitToLast(any()).addValueEventListener(capture(captor)) } returns mockk()

        viewModel.initChat("test_id")

        val snapshot = mockk<DataSnapshot>()
        val childValid = mockk<DataSnapshot>()
        val childNull = mockk<DataSnapshot>()

        every { snapshot.children } returns listOf(childValid, childNull)
        every { childValid.getValue(Message::class.java) } returns Message(text = "Valid")
        every { childNull.getValue(Message::class.java) } returns null // Hits the 'else' of if(message != null)

        captor.captured.onDataChange(snapshot)
        assertEquals(1, viewModel.messages.value?.size)
    }

    @Test
    fun `sendMessage hits null key branch`() {
        val pushMock = mockk<DatabaseReference>(relaxed = true)
        // Ensure every child call returns our main dbRef so we can track it
        every { dbRef.child(any()) } returns dbRef
        every { dbRef.push() } returns pushMock
        every { pushMock.key } returns null // The trigger for the "return" branch

        viewModel.initChat("chat_id")
        viewModel.sendMessage("Hi", "u1", "N")

        // We verify that setValue was NEVER called on the database
        verify(exactly = 0) { dbRef.setValue(any()) }
        verify(exactly = 0) { pushMock.setValue(any()) }

        // Also verify that we didn't try to create a child of the pushMock
        verify(exactly = 0) { pushMock.child(any()) }
    }

    @Test
    fun `trimOldMessages hits false branch when size is small`() {
        viewModel.initChat("id")
        val captor = slot<ValueEventListener>()
        every { dbRef.orderByChild(any()).limitToFirst(any()).addListenerForSingleValueEvent(capture(captor)) } returns mockk()
        viewModel.trimOldMessages()
        val snapshot = mockk<DataSnapshot>()
        val mockChildren = List(20) { mockk<DataSnapshot>(relaxed = true) }
        every { snapshot.children } returns mockChildren
        captor.captured.onDataChange(snapshot)
        verify(exactly = 0) { dbRef.removeValue() }
    }

    @Test
    fun `trimOldMessages hits true branch and deletes`() {
        viewModel.initChat("id")
        val captor = slot<ValueEventListener>()
        every { dbRef.orderByChild(any()).limitToFirst(any()).addListenerForSingleValueEvent(capture(captor)) } returns mockk()

        viewModel.trimOldMessages()

        val snapshot = mockk<DataSnapshot>()
        val mockChildren = List(35) {
            val child = mockk<DataSnapshot>(relaxed = true)
            every { child.ref } returns dbRef
            child
        }
        every { snapshot.children } returns mockChildren

        captor.captured.onDataChange(snapshot)
        verify(exactly = 5) { dbRef.removeValue() }
    }

    @Test
    fun `onCancelled and uninitialized coverage`() {
        val freshVm = ChatViewModel()
        freshVm.sendMessage("text", "id", "name")
        val captor = slot<ValueEventListener>()
        every { dbRef.orderByChild(any()).limitToLast(any()).addValueEventListener(capture(captor)) } returns mockk()
        viewModel.initChat("id")
        captor.captured.onCancelled(mockk(relaxed = true))
    }
}