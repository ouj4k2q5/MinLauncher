package app.minlauncher.ui.settings

import android.view.Gravity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.minlauncher.data.Constants
import app.minlauncher.ui.theme.MinLauncherTheme

// The settled state the previews render: the follow-system theme with every
// toggle on its default, no swipe targets chosen and the accessibility
// overlay closed.
private val previewState =
    SettingsUiState(
        homeAppsNum = 8,
        dateTimeVisibility = Constants.DateTime.DATE_ONLY,
        homeAlignment = Gravity.START,
        homeBottomAlignment = false,
        statusBarOn = true,
        screenTimeOn = true,
        isDefaultLauncher = true,
        autoShowKeyboard = true,
        solidWallpaper = true,
        showThemeRow = false,
        appTheme = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
        boldFont = false,
        textSizeLabel = "1.0",
        swipeLeftAppName = "",
        swipeRightAppName = "",
        swipeLeftEnabled = false,
        swipeRightEnabled = false,
        lockModeOn = false,
        accessibilityServiceEnabled = false,
        accessibilityOverlayVisible = false,
    )

private val previewCallbacks =
    SettingsCallbacks(
        onOpenHiddenApps = {},
        onOpenAppInfo = {},
        onRequestResetLauncher = {},
        onToggleScreenTime = {},
        onSelectHomeAppsNum = {},
        onSelectDateTime = {},
        onSelectAlignment = {},
        onToggleBottomAlignment = {},
        onLongPressAlignment = {},
        onToggleStatusBar = {},
        onToggleAutoShowKeyboard = {},
        onToggleSolidWallpaper = {},
        onLongPressSolidWallpaper = {},
        onSelectTheme = {},
        onToggleBoldFont = {},
        onAdjustTextSize = {},
        onFinalizeTextSize = {},
        onSwipeAppClick = {},
        onSwipeAppLongPress = {},
        onToggleLockMode = {},
        onLongPressLockMode = {},
        onOpenAccessibilitySettings = {},
        onCloseAccessibility = {},
    )

@Preview
@Composable
private fun SettingsScreenLightPreview() {
    MinLauncherTheme(appTheme = AppCompatDelegate.MODE_NIGHT_NO) {
        SettingsScreen(state = previewState, callbacks = previewCallbacks)
    }
}

@Preview
@Composable
private fun SettingsScreenDarkPreview() {
    MinLauncherTheme(appTheme = AppCompatDelegate.MODE_NIGHT_YES) {
        SettingsScreen(state = previewState, callbacks = previewCallbacks)
    }
}
