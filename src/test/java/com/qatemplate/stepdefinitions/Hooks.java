package com.qatemplate.stepdefinitions;

import io.cucumber.java.Before;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.actors.OnlineCast;

/**
 * Hooks de Cucumber. setTheStage prepara el "escenario" de Screenplay antes de
 * cada scenario, para que theActorCalled / theActorInTheSpotlight funcionen.
 */
public class Hooks {

    @Before
    public void setTheStage() {
        OnStage.setTheStage(new OnlineCast());
    }
}
