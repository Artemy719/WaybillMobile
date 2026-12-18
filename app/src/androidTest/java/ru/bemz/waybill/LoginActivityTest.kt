package ru.bemz.waybill

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.bemz.waybill.ui.journal.JournalActivity
import ru.bemz.waybill.ui.login.LoginActivity

/** UI-тесты экрана входа (Espresso). */
@RunWith(AndroidJUnit4::class)
class LoginActivityTest {

    @Before
    fun setUp() {
        Session.clear()
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
        Session.clear()
    }

    private fun enter(login: String, password: String) {
        onView(withId(R.id.etLogin)).perform(replaceText(login))
        onView(withId(R.id.etPassword)).perform(replaceText(password), closeSoftKeyboard())
        onView(withId(R.id.btnLogin)).perform(click())
    }

    @Test
    fun dispatcherLogin_opensJournal() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            enter("disp", "Disp123456")
            waitUntil { intended(hasComponent(JournalActivity::class.java.name)) }
        }
    }

    @Test
    fun wrongPassword_showsMessage() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            enter("disp", "Wrong12345")
            waitUntil {
                onView(withText("Неверный логин или пароль, либо пользователь заблокирован."))
                    .check(matches(isDisplayed()))
            }
            assertFalse(Session.isLoggedIn)
        }
    }

    @Test
    fun observer_isNotAllowed() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            enter("reader", "Reader12345")
            waitUntil {
                onView(withText("Роль «Наблюдатель» не может работать в мобильном приложении."))
                    .check(matches(isDisplayed()))
            }
            assertFalse(Session.isLoggedIn)
        }
    }

    @Test
    fun emptyLogin_showsFieldError() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            enter("", "Disp123456")
            onView(withText("Введите логин")).check(matches(isDisplayed()))
            assertFalse(Session.isLoggedIn)
        }
    }
}
