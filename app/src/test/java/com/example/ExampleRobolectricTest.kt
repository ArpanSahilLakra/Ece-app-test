package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.viewmodel.EceViewModel
import com.example.viewmodel.GurujiMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ECE Saathi", appName)
  }

  @Test
  fun `guruji messages have unique monotonic keys and exam timer ticks do not mutate session state`() {
    val msg1 = GurujiMessage(sender = "Student", text = "What is Zener breakdown?")
    val msg2 = GurujiMessage(sender = "Guruji", text = "Avalanche vs Zener")
    assertNotEquals(msg1.id, msg2.id)
    assertTrue(msg2.id > msg1.id)

    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = EceViewModel(app)
    vm.startJutExam()
    var waits = 0
    while (!vm.examSessionState.value.examStarted && waits < 120) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(50)
      waits++
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Exam did not start after ${waits * 50}ms", vm.examSessionState.value.examStarted)

    val sessionSnapshot = vm.examSessionState.value
    val initialSeconds = vm.examRemainingSeconds.value
    vm.tickExamTimerOneSecond()
    assertEquals(initialSeconds - 1, vm.examRemainingSeconds.value)
    assertSame(sessionSnapshot, vm.examSessionState.value)
  }
}
