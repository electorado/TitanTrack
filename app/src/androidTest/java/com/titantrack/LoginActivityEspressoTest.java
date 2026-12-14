package com.titantrack;

import android.content.Context;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.titantrack.utils.SessionManager;
import com.titantrack.view.activities.LoginActivity;
import org.junit.Before;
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

    @Before
    public void clearSessionBeforeTest() {
        Context context = ApplicationProvider.getApplicationContext();
        new SessionManager(context).logoutUser();
    }

    @Test
    public void loginForm_validCredentials_performsAuthenticationFlow() {
        try (ActivityScenario<LoginActivity> ignored = ActivityScenario.launch(LoginActivity.class)) {
            onView(withId(R.id.et_login_email))
                    .perform(typeText("demo@titantrack.com"), closeSoftKeyboard());

            onView(withId(R.id.et_login_password))
                    .perform(typeText("paSSword#123"), closeSoftKeyboard());

            onView(withId(R.id.btn_login_submit))
                    .check(matches(isDisplayed()))
                    .perform(click());
        }
    }
}
