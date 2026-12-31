package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read TNCF branding strings from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("TNCF", context.getString(R.string.app_name))
        assertEquals("The Nottingham Christian Fellowship", context.getString(R.string.fellowship_full_name))
        assertEquals("We preach Christ the Crucified", context.getString(R.string.fellowship_motto))
    }
}
