package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import com.example.data.model.BuiltInSources
import com.example.data.model.Channel
import com.example.data.model.Source
import com.example.ui.AddSourceFormState
import com.example.ui.BrowserUiState
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.AppStringsTable
import com.example.ui.i18n.LocalStrings
import com.example.ui.components.FloatingLangPicker
import com.example.ui.screens.BrowserScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.theme.BablaTvTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DpadNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `setup screen toggles form on logo click and opens built-in source`() {
        var opened: Source? = null
        composeRule.setContent {
            BablaTvTheme {
                SetupScreen(
                    sources = BuiltInSources.list,
                    isSignedIn = false,
                    installCount = 42L,
                    formState = AddSourceFormState(),
                    onOpenSource = { opened = it },
                    onOpenAuth = {},
                    onAddXtream = { _, _, _, _ -> },
                    onAddM3u = { _, _ -> },
                    onRemoveSource = {},
                    onClearError = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("setup_install_count_badge")
            .assertTextContains("42", substring = false)

        composeRule.onNodeWithTag("setup_developer_credit")
            .assertTextContains("KHALID NAJEM SLEVANAY", substring = true)

        composeRule.onNodeWithTag("setup_logo_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setup_add_source_form").assertExists()

        composeRule.onNodeWithTag("source_item_builtin-sanaz")
            .requestFocus()
            .performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("builtin-sanaz", opened?.id)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `browser screen renders media card and localized category and opens channel via D-pad`() {
        val sampleChannel = Channel(
            id = "ch_rudaw_tv",
            channelNumber = 1,
            name = "Rudaw TV",
            category = "Kürtçe TV",
            streamUrl = "https://live.rudaw.net/hls/rudaw-tv/master.m3u8"
        )
        var openedId: String? = null
        var smartClicked = false

        composeRule.setContent {
            BablaTvTheme {
                CompositionLocalProvider(LocalStrings provides AppStringsTable.forLang(AppLang.EN)) {
                    BrowserScreen(
                        source = BuiltInSources.list.last(),
                        uiState = BrowserUiState(items = listOf(sampleChannel)),
                        currentLang = AppLang.EN,
                        onSelectKind = {},
                        onSelectGroup = {},
                        onSearchChange = {},
                        onOpenItem = { openedId = it.id },
                        onExitSeries = {},
                        onToggleSmartOrganize = { smartClicked = true },
                        onExit = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("category_item_Kürtçe TV")
            .assertTextContains("Kurdish TV")

        composeRule.onNodeWithTag("sidebar_smart_organize").performClick()
        assertTrue(smartClicked)

        composeRule.onNodeWithTag("media_card_ch_rudaw_tv")
            .requestFocus()
            .performKeyInput { pressKey(Key.Enter) }
        composeRule.waitForIdle()
        assertEquals("ch_rudaw_tv", openedId)
    }

    @Test
    fun `unified update and language dock triggers update and switches language`() {
        var updateClicked = false
        var pickedLang: AppLang? = null

        composeRule.setContent {
            BablaTvTheme {
                CompositionLocalProvider(LocalStrings provides AppStringsTable.forLang(AppLang.TR)) {
                    FloatingLangPicker(
                        currentLang = AppLang.TR,
                        onPickLang = { pickedLang = it },
                        onUpdateClick = { updateClicked = true }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("setup_update_button")
            .assertTextContains("Güncelleme")
            .performClick()
        assertTrue(updateClicked)

        composeRule.onNodeWithTag("lang_picker_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lang_picker_menu").assertExists()
        composeRule.onNodeWithTag("lang_option_ku").performClick()
        assertEquals(AppLang.KU, pickedLang)
    }
}
