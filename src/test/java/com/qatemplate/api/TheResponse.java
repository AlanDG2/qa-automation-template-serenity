package com.qatemplate.api;

import net.serenitybdd.screenplay.Question;
import net.serenitybdd.screenplay.rest.questions.LastResponse;

/**
 * DEMO API Questions — leen estado real del último response HTTP.
 * LastResponse.received().answeredBy(actor) devuelve el Response de RestAssured;
 * de ahí se consulta status code o un campo del body JSON (jsonPath).
 *
 * Son Questions idiomáticas: cada una LEE estado consultable (no cualquier lambda).
 */
public class TheResponse {

    /** Status code HTTP del último response. */
    public static Question<Integer> statusCode() {
        return actor -> LastResponse.received().answeredBy(actor).statusCode();
    }

    /** Un campo del body JSON por su jsonPath (ej. "title", "userId"). */
    public static Question<String> field(String jsonPath) {
        return actor -> LastResponse.received().answeredBy(actor)
                .jsonPath().getString(jsonPath);
    }

    /** El id (numérico) del body JSON. */
    public static Question<Integer> id() {
        return actor -> LastResponse.received().answeredBy(actor)
                .jsonPath().getInt("id");
    }
}
