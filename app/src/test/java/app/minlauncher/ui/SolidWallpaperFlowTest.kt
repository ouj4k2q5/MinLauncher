package app.minlauncher.ui

import android.graphics.Color
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import app.minlauncher.testing.TestMainActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Pin the Robolectric SDK to targetSdk (36).
// NATIVE graphics are required for the root-node screenshot comparison below.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
@RunWith(RobolectricTestRunner::class)
class SolidWallpaperFlowTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    @After
    fun clearTestAppListProvider() {
        TestMainActivity.testAppListProvider = null
    }

    @Test
    fun `launcher background shows a solid backdrop when the wallpaper setting is on`() {
        launchLauncher(fakeApps("Browser")) {
            firstOpen = false
            solidWallpaper = true
        }.use { scenario ->
            // The default test appTheme is MODE_NIGHT_YES, so the backdrop is
            // the dark scheme's surfaceContainer — the same role the drawer
            // and settings roots paint.
            scenario.assertBackgroundColor { darkColorScheme().surfaceContainer.toArgb() }
        }
    }

    @Test
    fun `launcher background stays transparent when the wallpaper setting is off`() {
        launchLauncher(fakeApps("Browser")) { firstOpen = false }.use { scenario ->
            scenario.assertBackgroundColor { Color.TRANSPARENT }
        }
    }

    @Test
    fun `turning the wallpaper off after on restores the transparent background`() {
        launchLauncher(fakeApps("Browser")) {
            firstOpen = false
        }.use { scenario ->
            openSettings()

            composeRule.onNodeWithTag("settings.wallpaper").performScrollTo().performClick()
            scenario.popToHome()
            scenario.assertBackgroundColor { darkColorScheme().surfaceContainer.toArgb() }

            openSettings()
            composeRule.onNodeWithTag("settings.wallpaper").performScrollTo().performClick()
            assertEquals(false, testPrefs().solidWallpaper)
            scenario.popToHome()
            scenario.assertBackgroundColor { Color.TRANSPARENT }
        }
    }

    @Test
    fun `long press on the wallpaper row forces the theme and turns it off`() {
        launchLauncher(fakeApps("Browser")) {
            firstOpen = false
            solidWallpaper = true
        }.use { scenario ->
            openSettings()

            var activityBeforeLongPress: TestMainActivity? = null
            scenario.onActivity { activityBeforeLongPress = it }
            composeRule.onNodeWithTag("settings.wallpaper").performScrollTo().performTouchInput { longClick() }
            assertEquals(false, testPrefs().solidWallpaper)
            assertEquals(AppCompatDelegate.MODE_NIGHT_YES, testPrefs().appTheme)

            // The forced theme must apply immediately, not only after the next
            // recreation for an unrelated reason: the activity itself is
            // recreated, so its onCreate re-reads prefs and applies the theme.
            scenario.onActivity { activity ->
                assertNotSame(activityBeforeLongPress, activity)
            }
            scenario.popToHome()
            scenario.assertBackgroundColor { Color.TRANSPARENT }
        }
    }

    @Test
    fun `switching the theme while the wallpaper is on repaints the background`() {
        launchLauncher(fakeApps("Browser")) {
            firstOpen = false
            solidWallpaper = true
            appTheme = AppCompatDelegate.MODE_NIGHT_NO
        }.use { scenario ->
            openSettings()

            composeRule.onNodeWithTag("settings.appTheme").performScrollTo().performClick()
            composeRule.onNodeWithTag("settings.theme.dark").performClick()
            assertEquals(AppCompatDelegate.MODE_NIGHT_YES, testPrefs().appTheme)
            // Expect the dark scheme's backdrop, resolved independently of the
            // activity: if setAppTheme's recreate() stopped happening, AppRoot
            // would still hold the light appTheme value and paint the light
            // surfaceContainer instead, so this still catches the bug.
            scenario.popToHome()
            scenario.assertBackgroundColor { darkColorScheme().surfaceContainer.toArgb() }
        }
    }

    private fun ActivityScenario<TestMainActivity>.popToHome() {
        onActivity { activity -> activity.handle!!.collapseToHome() }
    }

    /**
     * The root Box paints the wallpaper behind the navigation content. The
     * corner is always background on the home screen (the clock/date sit below
     * and right of it), so the captured pixel is the root background composited
     * with whatever is behind it — [Color.TRANSPARENT] for no solid wallpaper.
     */
    private fun ActivityScenario<TestMainActivity>.assertBackgroundColor(expected: () -> Int) {
        val expectedColor = expected()
        val corner = composeRule.onNodeWithTag("root").captureToImage().toPixelMap()[0, 0]
        assertEquals(expectedColor, corner.toArgb())
    }
}
