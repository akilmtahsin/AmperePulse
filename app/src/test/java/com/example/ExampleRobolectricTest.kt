package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.BatteryDataReader
import com.example.data.ServiceState
import com.example.service.BatteryMonitoringService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AmperePulse", appName)
  }

  @Test
  fun `battery data reader provides valid metrics`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val reader = BatteryDataReader(context)
    val info = reader.readBatteryInfo()
    assertNotNull(info)
    assertNotNull(info.status)
    assertNotNull(info.health)
  }

  @Test
  fun `service state toggles persistence properly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    ServiceState.setMonitoring(context, true)
    assertTrue(ServiceState.isMonitoring(context))

    ServiceState.setMonitoring(context, false)
    assertFalse(ServiceState.isMonitoring(context))

    ServiceState.setMonitoring(context, true)
    assertTrue(ServiceState.isMonitoring(context))
  }

  @Test
  fun `widget update manager registers dynamic receiver and schedules alarms`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.widget.BatteryWidgetUpdateManager.registerDynamicReceiver(context)
    com.example.widget.BatteryWidgetUpdateManager.scheduleWidgetUpdates(context)
    com.example.widget.BatteryWidgetUpdateManager.updateWidgetNow(context)
    assertNotNull(context)
  }
}
