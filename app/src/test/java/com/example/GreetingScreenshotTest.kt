package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.model.BatteryHealth
import com.example.model.BatteryInfo
import com.example.model.BatteryStatus
import com.example.model.ChargeSpeedCategory
import com.example.model.PlugType
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val sampleBatteryInfo = BatteryInfo(
      currentAmperes = 2.15f,
      rawCurrentMicroAmps = 2150000L,
      voltageVolts = 4.12f,
      temperatureCelsius = 30.5f,
      levelPercent = 78,
      status = BatteryStatus.CHARGING,
      plugType = PlugType.AC,
      health = BatteryHealth.GOOD,
      technology = "Li-ion",
      speedCategory = ChargeSpeedCategory.FAST
    )

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        DashboardScreen(
          batteryInfo = sampleBatteryInfo,
          isMonitoring = true,
          useFahrenheit = false,
          onToggleMonitoring = {},
          onRefresh = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
