package dev.starter.app

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.platform.app.InstrumentationRegistry
import dev.starter.app.domain.*
import dev.starter.app.ui.*
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class StarterTest {
    @get:Rule val ui = createComposeRule()

    @Test fun tourSurvivesRedrawAndCanBeReplayed() {
        var data by mutableStateOf(Snapshot())
        ui.setContent {
            StarterTheme(data.appearance) {
                Root(State(data), { data = data.copy(total = nextTotal(data.total, it)) },
                    { data = data.copy(appearance = it) }, { data = data.copy(introduced = true) }, {})
            }
        }
        ui.runOnIdle { data = data.copy(appearance = Appearance.Dark) }
        ui.onNodeWithTag("done").assertIsDisplayed().performClick()
        ui.onNodeWithTag("undo").assertIsNotEnabled()
        ui.onNodeWithTag("add").performClick()
        ui.runOnIdle { check(data.total == 1) }
        ui.onNodeWithTag("settings").performClick()
        ui.onNodeWithTag("replay").performScrollTo().performClick()
        ui.onNodeWithTag("done").performClick()
        ui.onNodeWithTag("replay").assertIsDisplayed()
    }

    @Test fun localizedScreens() {
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        var rtl by mutableStateOf(false)
        var mode by mutableStateOf(Appearance.Light)
        ui.setContent {
            val config = Configuration(app.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(if (rtl) "fa" else "en"))
            }
            val localized = app.createConfigurationContext(config)
            CompositionLocalProvider(
                LocalContext provides localized,
                LocalConfiguration provides config,
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                StarterTheme(mode) { Root(State(Snapshot(42, mode, true)), {}, {}, {}, {}) }
            }
        }
        for (fa in listOf(false, true)) for (appearance in listOf(Appearance.Light, Appearance.Dark)) {
            ui.runOnIdle { rtl = fa; mode = appearance }
            ui.onNodeWithTag("total").assertTextEquals(if (fa) "۴۲" else "42")
            ui.onNodeWithTag("add").performScrollTo().assertIsDisplayed()
            val locale = if (fa) "fa" else "en"
            val bitmap = ui.onRoot().captureToImage().asAndroidBitmap()
            app.cacheDir.resolve("$locale-${appearance.key}.png").outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
