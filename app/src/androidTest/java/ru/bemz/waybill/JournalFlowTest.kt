package ru.bemz.waybill

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.bemz.waybill.ui.login.LoginActivity

/** Сквозной тест: вход диспетчера → журнал → отбор по состоянию → поиск → карточка листа. */
@RunWith(AndroidJUnit4::class)
class JournalFlowTest {

    @Before
    fun setUp() = Session.clear()

    @After
    fun tearDown() = Session.clear()

    @Test
    fun dispatcher_findsDraftAndOpensCard() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            onView(withId(R.id.etLogin)).perform(replaceText("disp"))
            onView(withId(R.id.etPassword)).perform(replaceText("Disp123456"), closeSoftKeyboard())
            onView(withId(R.id.btnLogin)).perform(click())

            waitUntil { onView(withId(R.id.rvTrips)).check(matches(isDisplayed())) }
            onView(withId(R.id.chipDraft)).perform(click())
            onView(withId(R.id.etSearch)).perform(replaceText("Супонево"), closeSoftKeyboard())
            waitUntil { onView(withText("ПЛ-2026-000007")).check(matches(isDisplayed())) }
            onView(withText("ПЛ-2026-000001")).check(doesNotExist())

            onView(withText("ПЛ-2026-000007")).perform(click())
            waitUntil { onView(withId(R.id.btnIssue)).check(matches(isDisplayed())) }
            onView(withId(R.id.btnEdit)).check(matches(isDisplayed()))
        }
    }
}
