package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Aurora Launcher Prerelease", appName)
    }

    @Test
    fun `main activity launches cleanly`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        assertNotNull(activity)
    }

    @Test
    fun `config view intent resolves to ConfigImportActivity and not MainActivity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse("content://com.example.provider/Work.config"), "*/*")
        }
        val resolved = context.packageManager.resolveActivity(viewIntent, 0)
        assertNotNull(resolved)
        assertEquals(ConfigImportActivity::class.java.name, resolved?.activityInfo?.name)
    }

    @Test
    fun `first time setup opens on first launch and stays closed after completion`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm1 = com.example.viewmodel.LauncherViewModel(app)
        org.junit.Assert.assertTrue(vm1.uiState.value.isSetupOpen)

        vm1.completeSetup()
        org.junit.Assert.assertFalse(vm1.uiState.value.isSetupOpen)

        val vm2 = com.example.viewmodel.LauncherViewModel(app)
        org.junit.Assert.assertFalse(vm2.uiState.value.isSetupOpen)
    }
}
