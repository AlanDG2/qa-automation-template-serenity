package com.qatemplate;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME;

/**
 * Runner de la suite Cucumber sobre JUnit 5 Platform.
 *
 * Selecciona los .feature de classpath:/features y conecta el reporter de
 * Serenity como plugin de Cucumber (SerenityReporterParallel) — ese es el
 * puente que convierte los eventos Cucumber en datos del reporte Serenity.
 *
 * @requires-emulator se EXCLUYE por defecto: esos escenarios (mobile) necesitan
 * emulador + Appium en runtime; su código compila pero no se ejecuta en un
 * `mvn clean verify` normal. Para correrlos: quitar la exclusión o sobreescribir
 * con -Dcucumber.filter.tags="@mobile".
 *
 * Ejecutar: mvn clean verify   → tests + reporte en target/site/serenity/index.html
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(
        key = PLUGIN_PROPERTY_NAME,
        value = "net.serenitybdd.cucumber.core.plugin.SerenityReporterParallel,pretty,json:target/cucumber.json"
)
@ConfigurationParameter(
        key = FILTER_TAGS_PROPERTY_NAME,
        value = "not @requires-emulator"
)
public class CucumberTestSuite {
    // Sin cuerpo: la anotación @Suite hace todo el trabajo.
    // El json: plugin genera target/cucumber.json (lo consume el adaptador Xray).
}
