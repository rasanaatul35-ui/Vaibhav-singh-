package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OfflineGuideCatalog
import com.example.data.repository.DisasterShieldRepository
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
    fun `app name matches Disaster Shield`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Disaster Shield", appName)
    }

    @Test
    fun `offline catalog includes 112 and all disaster guides`() {
        assertTrue(OfflineGuideCatalog.emergencyNumbers.any { it.number == "112" })
        assertEquals(6, OfflineGuideCatalog.disasterGuides.size)
        assertTrue(OfflineGuideCatalog.firstAidTopics.size >= 8)
    }

    @Test
    fun `haversine distance calculates positive km accurately`() {
        val dist = DisasterShieldRepository.haversineKm(28.6139, 77.2090, 28.6239, 77.2190)
        assertTrue(dist in 1.2..1.6)
    }
}
