package com.qatemplate;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Runner de la suite Cucumber sobre JUnit 5 Platform.
 *
 * Selecciona los .feature de classpath:/features y conecta el reporter de
 * Serenity como plugin de Cucumber (SerenityReporterParallel) — ese es el
 * puente que convierte los eventos Cucumber en datos del reporte Serenity.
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
public class CucumberTestSuite {
    // Sin cuerpo: la anotación @Suite hace todo el trabajo.
    // El json: plugin genera target/cucumber.json (lo consume el adaptador Xray).
}
