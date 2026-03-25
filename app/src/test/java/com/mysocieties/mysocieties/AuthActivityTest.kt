package com.mysocieties.mysocieties

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.mockk.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AuthActivityTest {

    private lateinit var mockAuth: FirebaseAuth
    private lateinit var mockUser: FirebaseUser

    @Before
    fun setup() {
        mockkStatic(FirebaseAuth::class)
        mockAuth = mockk(relaxed = true)
        mockUser = mockk(relaxed = true)
        every { FirebaseAuth.getInstance() } returns mockAuth
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `when user is already signed in, navigates to MainActivity and finishes`() {
        every { mockAuth.currentUser } returns mockUser

        // Activity lifecycle runs onCreate naturally
        val controller = Robolectric.buildActivity(AuthActivity::class.java).create()
        val activity = controller.get()

        // MainActivity was started
        val startedIntent = shadowOf(activity).nextStartedActivity
        assertEquals(
            MainActivity::class.java.name,
            startedIntent.component?.className
        )

        assert(activity.isFinishing)
    }

    @Test
    fun `when no user is signed in, activity displays auth layout and does not navigate`() {
        every { mockAuth.currentUser } returns null

        // Activity lifecycle runs onCreate naturally
        val controller = Robolectric.buildActivity(AuthActivity::class.java).create()
        val activity = controller.get()

        // No navigation occurred
        val startedIntent = shadowOf(activity).nextStartedActivity
        assertNull(startedIntent)

        assert(!activity.isFinishing)
    }
}