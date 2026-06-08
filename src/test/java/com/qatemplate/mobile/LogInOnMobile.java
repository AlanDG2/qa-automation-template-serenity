package com.qatemplate.mobile;

import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;

/**
 * DEMO Mobile Task — "iniciar sesión" en la app, compuesta de interacciones
 * (Enter + Enter + Click) sobre Targets nombrados. En Serenity/Appium NO existe
 * una interacción "Tap" propia: Click se traduce a tap nativo sobre el AppiumDriver.
 * Mismo patrón Screenplay que UI web; la mecánica nativa la pone Appium.
 *
 * ILUSTRATIVO: requiere emulador + Appium para ejecutar.
 */
public class LogInOnMobile {
    public static Performable withCredentials(String user, String pass) {
        return Task.where("{0} inicia sesión en la app como '" + user + "'",
                Enter.theValue(user).into(LoginScreen.USERNAME),
                Enter.theValue(pass).into(LoginScreen.PASSWORD),
                Click.on(LoginScreen.LOGIN_BTN)
        );
    }
}
