package com.qatemplate.mobile;

import io.appium.java_client.AppiumBy;
import net.serenitybdd.screenplay.targets.Target;

/**
 * DEMO Mobile — Targets de la pantalla de login de la SauceLabs demo app
 * (accessibility ids reales de esa app). ILUSTRATIVO: el escenario que los usa
 * requiere emulador + Appium para ejecutar (ver demo_mobile.feature, @requires-emulator).
 *
 * <!-- EJEMPLO: reemplazá por los Targets de tu app (accessibility id / resource-id). -->
 */
public class LoginScreen {
    public static final Target USERNAME = Target.the("campo usuario")
            .located(AppiumBy.accessibilityId("test-Username"));
    public static final Target PASSWORD = Target.the("campo contraseña")
            .located(AppiumBy.accessibilityId("test-Password"));
    public static final Target LOGIN_BTN = Target.the("botón LOGIN")
            .located(AppiumBy.accessibilityId("test-LOGIN"));
    public static final Target ERROR = Target.the("mensaje de error")
            .located(AppiumBy.accessibilityId("test-Error message"));
}
