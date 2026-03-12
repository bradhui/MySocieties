/*package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.database.*
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MyChatsViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: MyChatsViewModel

    @MockK(relaxed = true)
    lateinit var database: DatabaseReference

    @MockK
    lateinit var firebaseDatabase: FirebaseDatabase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database

        // Mock SessionManager
        mockkObject(SessionManager)
        every { SessionManager.userId } returns "test_user_123"

        // Keep the database reference chain alive
        every { database.child(any()) } returns database

        viewModel = MyChatsViewModel()
    }

    // Failed Test

    @Test
    fun `loadSocieties filters only joined societies`() {
        // Create specific mocks for the two different database paths
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef = mockk<DatabaseReference>(relaxed = true)

        val membershipSnapshot = mockk<DataSnapshot>(relaxed = true)
        val societySnapshot = mockk<DataSnapshot>(relaxed = true)
        val membershipChild = mockk<DataSnapshot>(relaxed = true)
        val societyChild = mockk<DataSnapshot>(relaxed = true)

        // Map specific children to specific references
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies") } returns societiesRef

        // Mock Membership logic
        every { membershipSnapshot.children } returns listOf(membershipChild)
        every { membershipChild.key } returns "soc_joined"
        every { membershipChild.hasChild("test_user_123") } returns true

        // Mock Society logic
        val joinedSocietyObject = Society(name = "Joined Soc", category = "Academic")
        every { societySnapshot.children } returns listOf(societyChild)
        every { societyChild.key } returns "soc_joined"
        every { societyChild.getValue(Society::class.java) } returns joinedSocietyObject

        val membershipCaptor = slot<ValueEventListener>()
        val societiesCaptor = slot<ValueEventListener>()

        // Execution
        viewModel.loadSocieties()

        // Trigger First Listener on the Membership Reference
        verify { membershipRef.addListenerForSingleValueEvent(capture(membershipCaptor)) }
        membershipCaptor.captured.onDataChange(membershipSnapshot)

        // Trigger Second Listener on the Societies Reference
        verify { societiesRef.addListenerForSingleValueEvent(capture(societiesCaptor)) }
        societiesCaptor.captured.onDataChange(societySnapshot)

        // Assertions
        val result = viewModel.societies.value
        assertNotNull("Societies list should not be null", result)
        assertEquals(1, result?.size)
        assertEquals("Joined Soc", result?.get(0)?.name)
    }


    @Test
    fun `filterSocieties returns correct results based on query`() {
        // Manually inject data into the private LiveData using reflection
        val societies = listOf(
            Society(name = "Coding Society", category = "Tech"),
            Society(name = "Music Club", category = "Arts")
        )
        val field = viewModel.javaClass.getDeclaredField("_societies")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Society>>).value = societies

        // Test name search
        val resultName = viewModel.filterSocieties("Coding")
        assertEquals(1, resultName.size)

        // Test category search
        val resultCat = viewModel.filterSocieties("Arts")
        assertEquals(1, resultCat.size)

        // Test empty query
        val resultEmpty = viewModel.filterSocieties("")
        assertEquals(2, resultEmpty.size)
    }

    @Test
    fun `clear methods update LiveData`() {
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)

        viewModel.clearIsEmptyMessage()
        assertFalse(viewModel.isEmptyMessage.value!!)
    }
}
*/