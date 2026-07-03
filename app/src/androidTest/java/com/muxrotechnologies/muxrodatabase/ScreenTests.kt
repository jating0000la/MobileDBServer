package com.muxrotechnologies.muxrodatabase

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.muxrotechnologies.muxrodatabase.ui.screens.wizard.WizardScreen
import com.muxrotechnologies.muxrodatabase.ui.theme.MobileDBServerTheme
import org.junit.Rule
import org.junit.Test

class WizardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun wizardScreen_displaysWelcomeMessage() {
        composeTestRule.setContent {
            MobileDBServerTheme {
                WizardScreen(onInstallationComplete = {})
            }
        }

        composeTestRule.onNodeWithText("Welcome to MobileDB Server").assertIsDisplayed()
        composeTestRule.onNodeWithText("Get Started").assertIsDisplayed()
    }
}

class DashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dashboardScreen_displaysTitle() {
        composeTestRule.setContent {
            MobileDBServerTheme {
                com.muxrotechnologies.muxrodatabase.ui.screens.dashboard.DashboardScreen()
            }
        }

        composeTestRule.onNodeWithText("MobileDB Server").assertIsDisplayed()
    }
}
