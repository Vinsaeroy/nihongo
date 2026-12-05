package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `verify firebase resources and initialization`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Otodidak Kuasai Bahasa Jepang", context.getString(R.string.app_name))
    val webClientId = context.getString(R.string.default_web_client_id)
    assertTrue("default_web_client_id should not be blank", webClientId.isNotBlank())
    val googleAppId = context.getString(R.string.google_app_id)
    assertTrue("google_app_id should not be blank", googleAppId.isNotBlank())

    val opts = FirebaseOptions.fromResource(context)
    assertNotNull("FirebaseOptions.fromResource(context) returned null!", opts)

    if (FirebaseApp.getApps(context).isEmpty()) {
      FirebaseApp.initializeApp(context)
    }
    assertTrue("FirebaseApp.getApps(context) is empty!", FirebaseApp.getApps(context).isNotEmpty())
  }
}
