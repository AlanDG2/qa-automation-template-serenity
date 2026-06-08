package com.qatemplate.stepdefinitions;

import com.qatemplate.mobile.LogInOnMobile;
import com.qatemplate.mobile.TheLoginError;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.actors.OnStage;

import java.net.URL;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.isEmptyOrNullString;

/**
 * Glue del DEMO Mobile — ILUSTRATIVO. Requiere emulador Android + Appium server
 * corriendo para EJECUTAR (el .feature lleva @requires-emulator y el runner lo
 * excluye, así que este código compila pero NO se ejecuta en mvn verify por
 * defecto). Para correrlo de verdad: arrancar emulador + `appium`, instalar el
 * APK, y quitar la exclusión del tag en el runner.
 *
 * El patrón es idéntico a UI web: Ability con el driver (Appium), actor.attemptsTo
 * (Task), actor.should(seeThat(Question)). La mecánica nativa la pone Appium.
 */
public class DemoMobileStepDefinitions {

    @Dado("que {} tiene la app instalada en el dispositivo")
    public void tieneLaAppInstalada(String actorName) throws Exception {
        // <!-- EJEMPLO: capabilities de tu app. Acá la SauceLabs demo app. -->
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName("emulator-5554")
                .setApp(System.getProperty("user.home") + "/Downloads/2-sauceLabs.apk");
        AndroidDriver driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), options);

        Actor actor = OnStage.theActorCalled(actorName);
        actor.can(BrowseTheWeb.with(driver));
    }

    @Cuando("intenta iniciar sesión con {string} y {string}")
    public void intentaIniciarSesion(String user, String pass) {
        OnStage.theActorInTheSpotlight().attemptsTo(LogInOnMobile.withCredentials(user, pass));
    }

    @Entonces("ve un mensaje de error de login")
    public void veUnMensajeDeError() {
        OnStage.theActorInTheSpotlight().should(
                seeThat("el mensaje de error", TheLoginError.message(), not(isEmptyOrNullString()))
        );
    }
}
