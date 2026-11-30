package app.minlauncher.ui.home

import android.view.Gravity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.minlauncher.data.Constants
import app.minlauncher.ui.theme.MinLauncherTheme
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

// The settled state the previews render: two named slots, one unset (the
// "App" hint), the clock and date on. Everything conditional (tips, the
// set-as-default line, screen time) stays off so both previews show the
// steady state.
private val previewState =
    HomeUiState(
        slots =
            listOf(
                HomeSlotState(1, "Browser"),
                HomeSlotState(2, "Camera"),
                HomeSlotState(3, ""),
            ),
        homeAppAlignment = Gravity.START,
        homeBottomAlignment = false,
        dateTimeVisibility = Constants.DateTime.ON,
        showStatusBar = true,
        showFirstRunTips = false,
        showSetDefaultLauncher = false,
        screenTime = null,
        lockModeOn = false,
    )

private val previewCallbacks =
    HomeCallbacks(
        onSwipeLeft = {},
        onSwipeRight = {},
        onSwipeUp = {},
        onSwipeDown = {},
        onBackgroundLongPress = {},
        onBackgroundDoubleTap = {},
        onSlotTap = {},
        onSlotLongPress = {},
        onClockTap = {},
        onDateTap = {},
        onScreenTimeTap = {},
        onSetDefaultLauncherTap = {},
        onSetDefaultLauncherLongPress = {},
    )

// Pinned so the two previews render the same time instead of the wall clock.
private val previewClock = Clock.fixed(Instant.parse("2026-11-30T09:00:00Z"), ZoneId.of("Asia/Tokyo"))

@Preview
@Composable
private fun HomeScreenLightPreview() {
    MinLauncherTheme(appTheme = AppCompatDelegate.MODE_NIGHT_NO) {
        HomeScreen(state = previewState, clock = previewClock, callbacks = previewCallbacks)
    }
}

@Preview
@Composable
private fun HomeScreenDarkPreview() {
    MinLauncherTheme(appTheme = AppCompatDelegate.MODE_NIGHT_YES) {
        HomeScreen(state = previewState, clock = previewClock, callbacks = previewCallbacks)
    }
}
