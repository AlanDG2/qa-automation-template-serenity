package com.qatemplate.api;

import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Get;

/**
 * DEMO API Task — operación de negocio "obtener un post por id", compuesta de
 * la interacción REST Get (de serenity-screenplay-rest). Mismo patrón Screenplay
 * que las Tasks de UI: factory estático → Performable, compone una Interaction.
 *
 * <!-- EJEMPLO: una Task POST real sería
 *      Task.where("{0} crea un post", Post.to("/posts").with(req -> req.body(json))) -->
 */
public class GetPost {
    public static Performable withId(int id) {
        return Task.where("{0} obtiene el post #" + id,
                Get.resource("/posts/" + id)
        );
    }
}
