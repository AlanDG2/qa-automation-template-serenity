---
name: screenplay-rest-authoring
description: Cómo crear Tasks y Questions de API REST en Serenity con el patrón Screenplay (serenity-screenplay-rest + RestAssured) — Ability CallAnApi, Tasks Get/Post/Put/Delete, Questions que leen el response (status, body, campo JSON). Mismo patrón que el UI, no una capa aparte. Invocar al automatizar una HU de API o un endpoint.
---

# Autoría de API REST con Screenplay (Serenity + RestAssured)

> API testing **con el mismo patrón Screenplay** que la UI, no como capa separada. El actor tiene la Ability `CallAnApi`, ejecuta Tasks (`Get`, `Post`...) y responde Questions sobre el response. La mecánica HTTP la pone `serenity-screenplay-rest` (RestAssured por debajo).

> 🔗 Para las convenciones del `.feature` + glue, ver `gherkin-screenplay-conventions` (aplica igual: feature de negocio, glue delgada). Para Screenplay de UI, ver `screenplay-authoring`.

## Building blocks de API

| Bloque | Qué es | Forma |
|---|---|---|
| **Ability** | Poder llamar a una API base | `CallAnApi.at("https://api.base")` |
| **Task** | Operación de negocio sobre el API | factory estático → `Performable`, compone una interacción REST |
| **Interaction REST** | El verbo HTTP | `Get.resource(path)`, `Post.to(path)`, `Put.to(path)`, `Delete.from(path)` (de `screenplay.rest.interactions`) |
| **Question** | Lee el último response | `LastResponse.received().answeredBy(actor)` → status, body, jsonPath |

## Patrones de código (basados en el DEMO API que compila y pega a un endpoint real)

### Dar la Ability (en el glue, `@Dado`)
```java
actor.whoCan(CallAnApi.at("https://jsonplaceholder.typicode.com"));
// En proyecto real: la base URL va en serenity.conf (environments{}), no hardcodeada.
```

### Task — CANÓNICO: operación de negocio que compone una interacción REST
```java
// GetPost.java — VERIFICADO: compila y pega al endpoint real.
public class GetPost {
    public static Performable withId(int id) {
        return Task.where("{0} obtiene el post #" + id,
                Get.resource("/posts/" + id)
        );
    }
}
```
El texto de `Task.where("{0} ...")` sale en el report. La Task describe la **acción de negocio** ("obtiene el post"), no el verbo HTTP crudo.

**POST con body (ilustrativo):**
```java
public class CreatePost {
    public static Performable withBody(String json) {
        return Task.where("{0} crea un post",
                Post.to("/posts").with(request -> request.header("Content-Type", "application/json").body(json))
        );
    }
}
```

### Question — CANÓNICO: lee estado real del response
```java
// TheResponse.java — VERIFICADO: lee el último response real.
public class TheResponse {
    public static Question<Integer> statusCode() {
        return actor -> LastResponse.received().answeredBy(actor).statusCode();
    }
    public static Question<String> field(String jsonPath) {
        return actor -> LastResponse.received().answeredBy(actor)
                .jsonPath().getString(jsonPath);
    }
}
```
Cada Question **lee estado consultable** del response (status, un campo del body por jsonPath) — no es una lambda cualquiera.

### Consumir en el glue (delgado)
```java
actor.attemptsTo(GetPost.withId(1));
actor.should(
    seeThat("el status", TheResponse.statusCode(), equalTo(200)),
    seeThat("el id", TheResponse.field("id"), equalTo("1"))
);
// o con Ensure:  actor.attemptsTo(Ensure.that(TheResponse.statusCode()).isEqualTo(200));
```

## Validaciones típicas de API (qué cubrir)

- **Status code** (200/201/400/401/403/404/409...).
- **Campos del body** (jsonPath: presencia, valor, tipo).
- **Schema** del response (si el contrato lo define).
- **Negativos**: recurso inexistente → 404; payload inválido → 400 + error oracle; sin auth → 401; sin permiso → 403.
- **Side effects** (si aplica): tras un POST/PUT, un GET confirma el estado persistido.

> El **diseño** de cuántos/qué casos por riesgo lo guía `qa-risk-test-design` (igual que para UI). Esta skill cubre el CÓMO en Screenplay-REST.

## Organización

- Por capability, junto a la UI si comparten dominio: `com.proyecto.<capability>/` con las Tasks/Questions de API.
- Glue de API en `stepdefinitions/`, igual que el de UI.

## Reglas duras

- NO meter llamadas RestAssured crudas en el glue — viven en Tasks (`Get`/`Post`) y Questions (`LastResponse`).
- NO hardcodear la base URL — `serenity.conf` (`environments{}`).
- Questions que LEEN el response (status/body), no lógica suelta.
- Negativos con error oracle (código + mensaje/campo), no solo "status != 200".
- Tras crear Tasks/Questions, correr `mvn clean verify` y revisar el report.
