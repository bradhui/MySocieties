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
    private fun injectSocieties(list: List<Society>) {
        val field = viewModel.javaClass.getDeclaredField("_societies")
        field.isAccessible = true
        (field.get(viewModel) as androidx.lifecycle.MutableLiveData<List<Society>>).value = list
    }

    @Test
    fun `loadSocieties only includes societies user is a member of`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef  = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies")       } returns societiesRef

        viewModel.loadSocieties()

        // User is member of soc_1 only
        val memCaptor = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        val memberNode = mockk<DataSnapshot>(relaxed = true).also {
            every { it.key } returns "soc_1"
            every { it.hasChild("test_user_id") } returns true
        }
        val memSnap = mockk<DataSnapshot>(relaxed = true)
        every { memSnap.children } returns listOf(memberNode)
        memCaptor.captured.onDataChange(memSnap)

        // Societies snapshot has soc_1 (member → included) and soc_2 (not member → excluded)
        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        val soc1Node = mockk<DataSnapshot>(relaxed = true).also {
            every { it.key } returns "soc_1"
            every { it.getValue(Society::class.java) } returns Society(name = "Coding Club", category = "Tech")
        }
        val soc2Node = mockk<DataSnapshot>(relaxed = true).also {
            every { it.key } returns "soc_2"
            every { it.getValue(Society::class.java) } returns Society(name = "Drama Club", category = "Arts")
        }
        val socSnap = mockk<DataSnapshot>(relaxed = true)
        every { socSnap.children } returns listOf(soc1Node, soc2Node)
        socCaptor.captured.onDataChange(socSnap)

        val result = viewModel.societies.value!!
        assertEquals(1, result.size)
        assertEquals("Coding Club", result[0].name)
        assertTrue(result[0].isMember)
        assertEquals(true, viewModel.isEmptyMessage.value == false)
    }

    @Test
    fun `loadSocieties skips null key and null getValue nodes`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef  = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies")       } returns societiesRef

        viewModel.loadSocieties()

        // Null key in membership loop → ?: continue
        val memCaptor = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(memCaptor)) }
        val nullKeyNode = mockk<DataSnapshot>(relaxed = true).also { every { it.key } returns null }
        val memSnap = mockk<DataSnapshot>(relaxed = true)
        every { memSnap.children } returns listOf(nullKeyNode)
        memCaptor.captured.onDataChange(memSnap)

        // Null key and null getValue in societies loop → both ?: continue
        val socCaptor = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(socCaptor)) }
        val nullValNode = mockk<DataSnapshot>(relaxed = true).also {
            every { it.key } returns "soc_x"
            every { it.getValue(Society::class.java) } returns null
        }
        val socSnap = mockk<DataSnapshot>(relaxed = true)
        every { socSnap.children } returns listOf(nullKeyNode, nullValNode)
        socCaptor.captured.onDataChange(socSnap)

        assertEquals(0, viewModel.societies.value!!.size)
        assertEquals(true, viewModel.isEmptyMessage.value)
    }

    @Test
    fun `loadSocieties onCancelled at membership level sets errorMessage`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies")       } returns mockk(relaxed = true)

        viewModel.loadSocieties()

        val c1 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(c1)) }
        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "mem error"
        c1.captured.onCancelled(error)

        assertTrue(viewModel.errorMessage.value!!.contains("mem error"))
    }

    @Test
    fun `loadSocieties onCancelled at societies level sets errorMessage`() {
        val membershipRef = mockk<DatabaseReference>(relaxed = true)
        val societiesRef  = mockk<DatabaseReference>(relaxed = true)
        every { database.child("socMemberships") } returns membershipRef
        every { database.child("societies")       } returns societiesRef

        viewModel.loadSocieties()

        val c1 = slot<ValueEventListener>()
        verify { membershipRef.addListenerForSingleValueEvent(capture(c1)) }
        c1.captured.onDataChange(mockk<DataSnapshot>(relaxed = true).also {
            every { it.children } returns emptyList()
        })

        val c2 = slot<ValueEventListener>()
        verify { societiesRef.addListenerForSingleValueEvent(capture(c2)) }
        val error = mockk<DatabaseError>(relaxed = true)
        every { error.message } returns "soc error"
        c2.captured.onCancelled(error)

        assertTrue(viewModel.errorMessage.value!!.contains("soc error"))
    }

    @Test
    fun `filterSocieties returns empty when LiveData is null`() {
        assertEquals(0, viewModel.filterSocieties("anything").size)
    }

    @Test
    fun `applyFilter returns empty when LiveData is null and filters by both fields`() {
        // Null LiveData
        assertEquals(0, viewModel.applyFilter("Any", "Any").size)

        // Both category and name filters active simultaneously
        injectSocieties(listOf(
            Society(name = "Alpha", category = "Tech"),
            Society(name = "Alpha", category = "Arts"),
            Society(name = "Beta",  category = "Tech")
        ))
        val result = viewModel.applyFilter("Tech", "Alpha")
        assertEquals(1, result.size)
        assertEquals("Tech", result[0].category)
        assertEquals("Alpha", result[0].name)
    }
}