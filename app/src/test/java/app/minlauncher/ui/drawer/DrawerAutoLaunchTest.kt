package app.minlauncher.ui.drawer

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import app.minlauncher.data.AppModel
import app.minlauncher.data.Constants
import app.minlauncher.testing.TestMainActivity
import app.minlauncher.ui.fakeApps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Pin the Robolectric SDK to targetSdk (36).
@Config(sdk = [36])
@RunWith(RobolectricTestRunner::class)
class DrawerAutoLaunchTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private class Harness(
        val scenario: ActivityScenario<TestMainActivity>,
        val query: TextFieldState,
        val filtered: MutableState<List<AppModel>>,
        val userEdited: MutableState<Boolean>,
        val launched: MutableList<AppModel>,
    ) : AutoCloseable {
        override fun close() = scenario.close()
    }

    /**
     * The auto-launch effect in isolation, hosted in a ComposeView on the test
     * activity (this rule launches no activity of its own). The query lives in
     * a real [TextFieldState], the filtered list and the user-edited gate are
     * snapshot state owned by the test, so it can restore a non-empty query
     * into a fresh composition, type into it afterwards, or simulate the
     * async arrival of the app list. With [withField] the query state is also
     * wired to a real BasicTextField through the search field's
     * [SearchQueryTransformation], so typing can be driven the way the IME
     * does.
     */
    private fun launchHarness(
        initialQuery: String,
        initialFiltered: List<AppModel>,
        withField: Boolean = false,
    ): Harness {
        val query = TextFieldState(initialQuery)
        val filtered = mutableStateOf(initialFiltered)
        val userEdited = mutableStateOf(false)
        val launched = mutableListOf<AppModel>()
        val scenario = ActivityScenario.launch(TestMainActivity::class.java)
        scenario.onActivity { activity ->
            activity.setContentView(
                ComposeView(activity).apply {
                    setContent {
                        if (withField) {
                            BasicTextField(
                                state = query,
                                inputTransformation = SearchQueryTransformation { userEdited.value = true },
                                modifier = Modifier.testTag("drawer.search"),
                            )
                        }
                        AutoLaunchOnSingleResult(
                            filtered = filtered.value,
                            query = query,
                            userEditedQuery = userEdited.value,
                            flag = Constants.FLAG_LAUNCH_APP,
                            callbacks = drawerCallbacks { launched += it },
                        )
                    }
                },
            )
        }
        composeRule.waitForIdle()
        return Harness(scenario, query, filtered, userEdited, launched)
    }

    private fun drawerCallbacks(onAppClick: (AppModel) -> Unit): DrawerCallbacks =
        DrawerCallbacks(
            onAppClick = onAppClick,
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

    // A non-empty query at the first composition can only come from
    // rememberSaveable restore (rotation / process death); it must not launch.
    @Test
    fun `a restored query does not auto-launch on the first run`() {
        launchHarness(initialQuery = "map", initialFiltered = fakeApps("Maps")).use { harness ->
            assertTrue(
                "a restored query must not auto-launch, launched=${harness.launched}",
                harness.launched.isEmpty(),
            )
        }
    }

    @Test
    fun `typing a sole match after an empty initial query auto-launches`() {
        launchHarness(initialQuery = "", initialFiltered = emptyList()).use { harness ->
            composeRule.runOnIdle {
                harness.userEdited.value = true
                harness.query.setTextAndPlaceCursorAtEnd("maps")
                harness.filtered.value = fakeApps("Maps")
            }
            composeRule.waitForIdle()

            assertEquals(listOf("Maps"), harness.launched.map { it.appLabel })
        }
    }

    @Test
    fun `a list arriving after restore does not auto-launch`() {
        launchHarness(initialQuery = "map", initialFiltered = emptyList()).use { harness ->
            // Process death: the first composition sees an empty list (the app list
            // loads asynchronously) and only then the sole match arrives.
            composeRule.runOnIdle { harness.filtered.value = fakeApps("Maps") }
            composeRule.waitForIdle()

            assertTrue(
                "an asynchronously arriving list must not auto-launch a restored query, launched=${harness.launched}",
                harness.launched.isEmpty(),
            )
        }
    }

    @Test
    fun `narrowing a restored query to one result does not auto-launch`() {
        launchHarness(initialQuery = "map", initialFiltered = fakeApps("Maps", "Mail")).use { harness ->
            assertTrue(
                "the restored query's first run must not launch, launched=${harness.launched}",
                harness.launched.isEmpty(),
            )

            composeRule.runOnIdle { harness.filtered.value = fakeApps("Maps") }
            composeRule.waitForIdle()

            // A package-update-like list change must not launch a restored query:
            // the old View-based SearchView lost the query on rotation, so there
            // is no old behavior to preserve here, and launching would re-open
            // the process-death hole.
            assertTrue(
                "a restored query must not launch on a later list change, launched=${harness.launched}",
                harness.launched.isEmpty(),
            )
        }
    }

    // Typing after a restore re-enables auto-launch: the gate is the user's
    // edit during this composition, not the restored text. The narrowed list is
    // what makes the effect run again (it keys on the filtered list).
    @Test
    fun `typing after restore re-enables auto-launch`() {
        launchHarness(initialQuery = "map", initialFiltered = fakeApps("Maps", "Mail")).use { harness ->
            composeRule.runOnIdle {
                harness.userEdited.value = true
                harness.query.setTextAndPlaceCursorAtEnd("maps")
                harness.filtered.value = fakeApps("Maps")
            }
            composeRule.waitForIdle()

            assertEquals(listOf("Maps"), harness.launched.map { it.appLabel })
        }
    }

    // The user-edit gate is wired through the search field's InputTransformation:
    // IME input runs the transformation, programmatic edits (like a Saver restore
    // or an app-side edit) do not. These two pin that wiring end to end through a
    // real BasicTextField.
    @Test
    fun `typing through a real search field auto-launches the sole match`() {
        launchHarness(initialQuery = "", initialFiltered = emptyList(), withField = true).use { harness ->
            composeRule.onNodeWithTag("drawer.search").performTextInput("maps")
            composeRule.runOnIdle { harness.filtered.value = fakeApps("Maps") }
            composeRule.waitForIdle()

            assertEquals(listOf("Maps"), harness.launched.map { it.appLabel })
        }
    }

    @Test
    fun `a programmatic edit does not re-arm auto-launch`() {
        launchHarness(initialQuery = "", initialFiltered = emptyList(), withField = true).use { harness ->
            composeRule.runOnIdle { harness.query.setTextAndPlaceCursorAtEnd("maps") }
            composeRule.runOnIdle { harness.filtered.value = fakeApps("Maps") }
            composeRule.waitForIdle()

            assertTrue(
                "a programmatic edit must not auto-launch, launched=${harness.launched}",
                harness.launched.isEmpty(),
            )
        }
    }
}
