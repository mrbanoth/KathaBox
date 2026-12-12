package com.example

import com.example.data.model.CatalogResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {
    @Test
    fun `mock json catalog parses cleanly with INR pricing and readable chapters`() {
        val jsonFile = listOf(
            File("src/main/assets/mock_data/kathabox_catalog.json"),
            File("app/src/main/assets/mock_data/kathabox_catalog.json")
        ).first { it.exists() }

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val adapter = moshi.adapter(CatalogResponse::class.java)
        val catalog = adapter.fromJson(jsonFile.readText())

        assertNotNull(catalog)
        val data = catalog!!
        assertEquals("Arjun Mehta", data.userProfile.name)
        assertTrue(data.authors.size >= 4)
        assertTrue(data.books.size >= 5)
        assertTrue(data.books.any { it.priceInr == 99 })
        assertTrue(data.books.all { book ->
            book.chapters.isNotEmpty() &&
                book.chapters.any { it.isPreviewFree } &&
                book.chapters.all { it.contentText.isNotBlank() }
        })
    }
}
