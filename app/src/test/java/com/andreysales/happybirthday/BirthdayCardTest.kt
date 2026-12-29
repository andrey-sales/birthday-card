package com.andreysales.happybirthday

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BirthdayCardTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun showsGreetingAndSignature() {
        val activity = composeRule.activity
        composeRule.onNodeWithText(activity.getString(R.string.happy_birthday_andrey)).assertIsDisplayed()
        composeRule.onNodeWithText(activity.getString(R.string.from_father)).assertIsDisplayed()
    }
}
