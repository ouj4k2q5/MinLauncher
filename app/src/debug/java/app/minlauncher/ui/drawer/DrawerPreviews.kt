package app.minlauncher.ui.drawer

import android.os.Process
import android.view.Gravity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import app.minlauncher.data.AppModel
import app.minlauncher.data.Constants
import app.minlauncher.ui.theme.MinLauncherTheme

private fun previewApp(label: String): AppModel.App =
    AppModel.App(
        appLabel = label,
        key = null,
        appPackage = "app.minlauncher.preview.${label.lowercase()}",
        activityClassName = "app.minlauncher.preview.${label.lowercase()}.MainActivity",
        user = Process.myUserHandle(),
    )

// The settled state the previews render: the plain launch-app drawer with a
// full list, the "Search apps" search hint and no keyboard.
private val previewApps =
    listOf("Browser", "Camera", "Mail", "Chat", "Maps", "Music", "Notes", "Files").map(::previewApp)

private val previewState =
    DrawerUiState(
        apps = previewApps,
        flag = Constants.FLAG_LAUNCH_APP,
        searchHint = "Search apps",
        canRename = false,
        appLabelAlignment = Gravity.START,
        autoShowKeyboard = false,
        showKeyboardSignal = 0,
    )

private val previewCallbacks =
    DrawerCallbacks(
        onAppClick = {},
        onAppInfo = {},
        onAppDelete = {},
        onAppHide = {},
        onAppRename = { _, _ -> },
        onRenameHomeSlot = { false },
        onPrivateSpaceToggle = {},
        onPrivateSpaceSettings = {},
        onExitDrawer = {},
        onBangSearch = {},
        onOpenSearch = {},
        isCjkKeyboard = { false },
    )

@Preview
@Composable
private fun DrawerScreenLightPreview() {
    MinLauncherTheme(appTheme = AppCompatDelegate.MODE_NIGHT_NO) {
        DrawerScreen(state = previewState, callbacks = previewCallbacks)
    }
}

@Preview
@Composable
private fun DrawerScreenDarkPreview() {
    MinLauncherTheme(appTheme = AppCompatDelegate.MODE_NIGHT_YES) {
        DrawerScreen(state = previewState, callbacks = previewCallbacks)
    }
}
