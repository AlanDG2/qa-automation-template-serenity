package com.qatemplate.search;

import net.serenitybdd.screenplay.Question;

/**
 * DEMO Question — patrón canónico: método estático que devuelve Question<T>,
 * usualmente una lambda {@code actor -> ...} que lee estado de la app.
 *
 * <!-- EJEMPLO: una Question real lee la UI/API; ej.
 *      actor -> TextContent.of(TARGET).viewedBy(actor).asString() -->
 */
public class TheResult {
    public static Question<Integer> value() {
        return actor -> actor.abilityTo(UseACalculator.class).result();
    }
}
