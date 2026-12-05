package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.firebase.ensureFirebaseInitialized
import com.example.data.firebase.getGoogleServicesString
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `verify firebase resources and initialization`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("Otodidak Kuasai Bahasa Jepang", context.getString(R.string.app_name))
    val webClientId = context.getGoogleServicesString("default_web_client_id")
    assertNotNull("default_web_client_id should be present when google-services.json exists", webClientId)
    val googleAppId = context.getGoogleServicesString("google_app_id")
    assertNotNull("google_app_id should be present when google-services.json exists", googleAppId)

    val opts = FirebaseOptions.fromResource(context)
    assertNotNull("FirebaseOptions.fromResource(context) returned null!", opts)

    assertTrue("ensureFirebaseInitialized should succeed", ensureFirebaseInitialized(context))
    assertTrue("FirebaseApp.getApps(context) is empty!", FirebaseApp.getApps(context).isNotEmpty())
  }

  @Test
  fun `main activity launches without crashing and shows google sign in`() {
    composeTestRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
  }
}
