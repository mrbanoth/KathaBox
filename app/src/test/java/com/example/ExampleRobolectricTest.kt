package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.KathaBoxRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("KathaBox", appName)
    }

    @Test
    fun `mock json catalog loads books in INR and readable chapters`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = KathaBoxRepository(context)
        val catalog = repository.loadMockCatalog(simulateInitialLoadMs = 0L)

        assertTrue(catalog.authors.size >= 4)
        assertTrue(catalog.books.size >= 5)
        assertTrue(catalog.books.any { it.priceInr == 99 })
        assertTrue(catalog.books.all { it.chapters.isNotEmpty() && it.chapters.first().contentText.isNotBlank() })
    }
}
