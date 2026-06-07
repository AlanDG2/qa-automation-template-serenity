package com.qatemplate.search;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;

/**
 * DEMO Task — patrón canónico de Screenplay: clase con factory estático que
 * devuelve un Performable. El texto de {@code Task.where("{0} ...")} es lo que
 * aparece en el reporte Serenity ({0} = nombre del actor).
 *
 * <!-- EJEMPLO: una Task real compone interacciones (Click, Enter, Open...)
 *      de serenity-screenplay; ej. Task.where("{0} busca", Enter.theValue(t).into(FIELD)) -->
 */
public class Add {
    public static Performable theNumbers(int a, int b) {
        return Task.where("{0} suma " + a + " y " + b,
                actor -> actor.abilityTo(UseACalculator.class).add(a, b)
        );
    }
}
