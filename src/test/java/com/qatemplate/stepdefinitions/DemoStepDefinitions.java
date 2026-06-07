package com.qatemplate.stepdefinitions;

import com.qatemplate.search.Add;
import com.qatemplate.search.TheResult;
import com.qatemplate.search.UseACalculator;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Glue del DEMO — conecta el .feature (Gherkin español) con Screenplay.
 *
 * REGLA (gherkin-screenplay-conventions): el glue es DELGADO. Solo
 * actor.attemptsTo(Task...) y actor.should(seeThat(Question...)). Cero
 * mecánica de UI/cálculo acá — eso vive en las Tasks/Questions.
 */
public class DemoStepDefinitions {

    @Dado("que {} quiere usar la calculadora")
    public void quiereUsarLaCalculadora(String actorName) {
        Actor actor = OnStage.theActorCalled(actorName);
        actor.can(UseACalculator.withAFreshOne());
    }

    @Cuando("suma {int} y {int}")
    public void suma(int a, int b) {
        OnStage.theActorInTheSpotlight().attemptsTo(Add.theNumbers(a, b));
    }

    @Entonces("el resultado debe ser {int}")
    public void elResultadoDebeSer(int esperado) {
        OnStage.theActorInTheSpotlight().should(
                seeThat("el resultado", TheResult.value(), equalTo(esperado))
        );
    }
}
