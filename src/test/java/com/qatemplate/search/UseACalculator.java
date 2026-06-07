package com.qatemplate.search;

import net.serenitybdd.screenplay.Ability;

/**
 * DEMO Ability — una habilidad simple (calculadora en memoria) para probar el
 * patrón Screenplay sin navegador. En un proyecto real, la Ability típica es
 * BrowseTheWeb.with(driver) de serenity-screenplay-webdriver.
 *
 * <!-- EJEMPLO: reemplazá esto por las Abilities reales de tu proyecto
 *      (BrowseTheWeb, CallAnApi, etc.) -->
 */
public class UseACalculator implements Ability {
    private int accumulator = 0;

    public static UseACalculator withAFreshOne() {
        return new UseACalculator();
    }

    public void add(int a, int b) {
        this.accumulator = a + b;
    }

    public int result() {
        return accumulator;
    }
}
