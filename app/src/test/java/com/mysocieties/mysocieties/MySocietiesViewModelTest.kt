@file:Suppress("UNCHECKED_CAST")
package com.mysocieties.mysocieties

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.firebase.database.*
import io.mockk.*
import io.mockk.impl.annotations.MockK
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MySocietiesViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var viewModel: MySocietiesViewModel

    @MockK(relaxed = true)
    lateinit var database: DatabaseReference

    @MockK(relaxed = true)
    lateinit var firebaseDatabase: FirebaseDatabase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        mockkStatic(FirebaseDatabase::class)
        every { FirebaseDatabase.getInstance() } returns firebaseDatabase
        every { firebaseDatabase.reference } returns database

        mockkObject(SessionManager)
        every { SessionManager.userId } returns "test_user_id"

        viewModel = MySocietiesViewModel()
    }

    // Firebase Logic Tests

    @Test
    fun `loadSocieties success path covers all listeners`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef = mockk<DatabaseReference>(relaxed = true)
        val snapshot = mockk<DataSnapshot>(relaxed = true)

        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies") } returns societiesRef

        viewModel.loadSocieties()

        // Memberships
        val captor1 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(captor1)) }
        captor1.captured.onDataChange(snapshot)

        // Societies
        val captor2 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(captor2)) }
        captor2.captured.onDataChange(snapshot)

        assertNotNull(viewModel.societies.value)
    }

    // Filter & Logic Tests

    @Test
    fun `filterSocieties returns correct matches`() {
        val list = listOf(
            Society(name = "Debate Club", category = "Academic"),
            Society(name = "Rock Climbing", category = "Sports")
        )
        injectSocieties(list)

        val results = viewModel.filterSocieties("Debate")
        assertEquals(1, results.size)
        assertEquals("Debate Club", results[0].name)

        // Test empty query branch
        assertEquals(2, viewModel.filterSocieties("").size)
    }

    @Test
    fun `applyFilter handles Any and specific selections`() {
        val list = listOf(
            Society(name = "Soc1", category = "CatA"),
            Society(name = "Soc2", category = "CatB")
        )
        injectSocieties(list)

        // Test specific category
        val res1 = viewModel.applyFilter("CatA", "Any")
        assertEquals(1, res1.size)
        assertEquals("Soc1", res1[0].name)

        // Test specific name
        val res2 = viewModel.applyFilter("Any", "Soc2")
        assertEquals(1, res2.size)
        assertEquals("CatB", res2[0].category)
    }

    @Test
    fun `getFilterOptions returns sorted distinct values`() {
        val list = listOf(
            Society(name = "B", category = "Z"),
            Society(name = "A", category = "Z")
        )
        injectSocieties(list)

        val options = viewModel.getFilterOptions()
        assertNotNull(options)
        assertEquals(listOf("A", "B"), options?.names)
        assertEquals(listOf("Z"), options?.categories)
    }

    @Test
    fun `helper methods clear LiveData`() {
        viewModel.clearError()
        assertNull(viewModel.errorMessage.value)

        viewModel.clearIsEmptyMessage()
        assertFalse(viewModel.isEmptyMessage.value!!)
    }

    // Helper to bypass Firebase for logic tests
    private fun injectSocieties(list: List<Society>) {
        val field = viewModel.javaClass.getDeclaredField("_societies")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Society>>).value = list
    }
}