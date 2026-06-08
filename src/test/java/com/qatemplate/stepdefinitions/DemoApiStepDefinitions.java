package com.qatemplate.stepdefinitions;

import com.qatemplate.api.GetPost;
import com.qatemplate.api.TheResponse;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.rest.abilities.CallAnApi;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.isEmptyOrNullString;

/**
 * Glue del DEMO API — conecta el .feature con Screenplay + RestAssured.
 *
 * Glue delgada (regla gherkin-screenplay-conventions): el step solo da la
 * Ability y hace actor.attemptsTo(Task) / actor.should(seeThat(Question)).
 * La mecánica HTTP vive en las Tasks (Get.resource) y Questions (LastResponse).
 */
public class DemoApiStepDefinitions {

    // En un proyecto real, la base URL va en serenity.conf (environments{}) y se
    // lee con EnvironmentSpecificConfiguration; acá explícita para que el DEMO
    // sea autocontenido. <!-- EJEMPLO: reemplazá por la URL de tu API -->
    private static final String API_BASE_URL = "https://jsonplaceholder.typicode.com";

    @Dado("que {} puede consultar la API de posts")
    public void puedeConsultarLaApi(String actorName) {
        Actor actor = OnStage.theActorCalled(actorName);
        actor.whoCan(CallAnApi.at(API_BASE_URL));
    }

    @Cuando("obtiene el post con id {int}")
    public void obtieneElPost(int id) {
        OnStage.theActorInTheSpotlight().attemptsTo(GetPost.withId(id));
    }

    @Entonces("el status de la respuesta es {int}")
    public void elStatusEs(int esperado) {
        OnStage.theActorInTheSpotlight().should(
                seeThat("el status code", TheResponse.statusCode(), equalTo(esperado))
        );
    }

    @Y("el campo {string} de la respuesta es {int}")
    public void elCampoNumericoEs(String campo, int esperado) {
        OnStage.theActorInTheSpotlight().should(
                seeThat("el campo " + campo, TheResponse.id(), equalTo(esperado))
        );
    }

    @Y("el campo {string} de la respuesta no está vacío")
    public void elCampoNoEstaVacio(String campo) {
        OnStage.theActorInTheSpotlight().should(
                seeThat("el campo " + campo, TheResponse.field(campo), not(isEmptyOrNullString()))
        );
    }
}
