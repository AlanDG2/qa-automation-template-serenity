package com.qatemplate.mobile;

import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.questions.Text;

/**
 * DEMO Mobile Question — lee el texto del mensaje de error de la pantalla.
 * Question idiomática: LEE estado real de la UI (no una lambda cualquiera).
 *
 * ILUSTRATIVO: requiere emulador + Appium para ejecutar.
 */
public class TheLoginError {
    public static Question<String> message() {
        return actor -> Text.of(LoginScreen.ERROR).answeredBy(actor);
    }
}
