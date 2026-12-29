package com.andreysales.happybirthday

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class BirthdayCardTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val greeting get() = composeRule.onNodeWithText(text(R.string.happy_birthday_andrey))
    private val signature get() = composeRule.onNodeWithText(text(R.string.from_father))
    private val cupcake get() = composeRule.onNodeWithContentDescription(text(R.string.cupcake_description))

    @Test
    @Config(qualifiers = "w411dp-h891dp-port-xhdpi")
    fun fitsPhone() = assertStacked()

    @Test
    @Config(qualifiers = "w320dp-h568dp-port-xhdpi")
    fun fitsSmallPhone() = assertStacked()

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port-xhdpi")
    fun fitsTablet() = assertStacked()

    @Test
    @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun fitsLandscapePhone() = assertSideBySide()

    @Test
    @Config(qualifiers = "w568dp-h320dp-land-xhdpi")
    fun fitsSmallLandscapePhone() = assertSideBySide()

    private fun assertStacked() {
        assertEverythingOnScreen()
        val stage = cupcake.getUnclippedBoundsInRoot()
        assertTrue(greeting.getUnclippedBoundsInRoot().bottom <= stage.top)
        assertTrue(stage.bottom <= signature.getUnclippedBoundsInRoot().top)
    }

    private fun assertSideBySide() {
        assertEverythingOnScreen()
        val stage = cupcake.getUnclippedBoundsInRoot()
        assertTrue(greeting.getUnclippedBoundsInRoot().right <= stage.left)
        assertTrue(stage.right <= signature.getUnclippedBoundsInRoot().left)
    }

    private fun assertEverythingOnScreen() {
        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        for (node in listOf(greeting, cupcake, signature)) {
            node.assertIsDisplayed()
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue(bounds.left >= 0.dp && bounds.top >= 0.dp)
            assertTrue(bounds.right <= screen.right && bounds.bottom <= screen.bottom)
        }
        val stage = cupcake.getUnclippedBoundsInRoot()
        assertTrue(stage.width >= 150.dp && stage.height >= 200.dp)
        composeRule.onNode(hasScrollAction()).assertDoesNotExist()
    }

    private fun text(id: Int) = composeRule.activity.getString(id)
}
