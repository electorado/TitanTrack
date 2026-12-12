package com.titantrack;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.titantrack.view.activities.LoginActivity;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

/**
 * Prueba instrumental de interfaz (Espresso) para automatizar y verificar
 * el flujo de autenticación en LoginActivity.
 */
@RunWith(AndroidJUnit4.class)
public class LoginActivityEspressoTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void loginForm_validCredentials_performsAuthenticationFlow() {
        onView(withId(R.id.et_login_email))
                .check(matches(isDisplayed()))
                .perform(typeText("demo@titantrack.com"), closeSoftKeyboard());

        onView(withId(R.id.et_login_password))
                .check(matches(isDisplayed()))
                .perform(typeText("paSSword#123"), closeSoftKeyboard());

        onView(withId(R.id.btn_login_submit))
                .check(matches(isDisplayed()))
                .perform(click());
    }
}
