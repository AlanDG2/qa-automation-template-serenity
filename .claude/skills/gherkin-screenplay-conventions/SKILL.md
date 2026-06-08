---
name: gherkin-screenplay-conventions
description: Convenciones para los .feature (Gherkin/Cucumber) y su glue Screenplay en Serenity — las 3 reglas (feature en lenguaje de negocio, glue delgada, nada hardcodeado), organización por capability, estructura del glue, tags. Invocar al escribir, editar o revisar cualquier .feature o step definition.
---

# Convenciones Gherkin + Screenplay (Serenity)

> Equivale a las "convenciones de specs" de otros stacks. El `.feature` cuenta la historia de negocio; el glue es un puente delgado; toda la mecánica vive en Screenplay.

## Las 3 reglas

1. **El `.feature` es lenguaje de negocio puro.** Dado/Cuando/Entonces describen QUÉ hace el usuario y qué espera, nunca CÓMO (sin selectores, sin clicks, sin pasos de UI). Si un step dice "hace click en el botón con id #x", está mal — debe decir "ingresa al sistema". El "cómo" vive en las Tasks.

2. **Glue delgada.** El step definition solo traduce el step a Screenplay:
   ```java
   @Cuando("{actor} ingresa con {string} y {string}")
   public void ingresa(Actor actor, String email, String pass) {
       actor.attemptsTo(LogIn.withCredentials(email, pass));   // ← una Task, nada más
   }
   @Entonces("{actor} ve su panel")
   public void veSuPanel(Actor actor) {
       actor.attemptsTo(Ensure.that(Dashboard.isVisible()).isTrue());   // ← Ensure DSL (recomendado)
   }
   ```
   Las dos formas válidas de aserción Screenplay (ambas idiomáticas, elegir una):
   ```java
   // a) should + seeThat + Question + matcher Hamcrest (forma clásica):
   actor.should(seeThat(LoginResult.errorMessage(), equalTo("Credenciales inválidas")));

   // b) Ensure DSL (serenity-ensure, más legible y recomendado por Serenity):
   actor.attemptsTo(Ensure.that(LoginResult.errorMessage()).isEqualTo("Credenciales inválidas"));
   ```
   **Prohibido en el glue:** WebDriver directo, lógica condicional, selectores, `Thread.sleep`, assertions sueltas. Solo `actor.attemptsTo(Task...)` / `actor.should(seeThat(Question..., matcher))` / `Ensure.that(...)`.

3. **Nada hardcodeado.** URLs → bloque `environments {}` de `serenity.conf` (no en el código). Datos de prueba → `Examples` de Scenario Outline o data dinámica (ver regla de data dinámica en `CLAUDE.md`). Textos/selectores → Targets nombrados, no literales repartidos.

## Estructura de un `.feature` (con el header de idioma)

```gherkin
# language: es
@regression @capability-login
Característica: Inicio de sesión

  Escenario: Ingreso con credenciales válidas
    Dado que Ana está en la página de login
    Cuando ingresa con "ana@mail.com" y "secreta"
    Entonces ve su panel

  Esquema del escenario: Validación de credenciales inválidas
    Cuando Ana ingresa con "<email>" y "<pass>"
    Entonces ve el mensaje "<mensaje>"
    Ejemplos:
      | email        | pass    | mensaje                 |
      | ana@mail.com | malo    | Credenciales inválidas  |
      |              | secreta | El email es obligatorio |
```

> `# language: es` permite Gherkin en español (Dado/Cuando/Entonces, Característica, Escenario, Esquema del escenario, Ejemplos). El glue usa las anotaciones `@Dado`/`@Cuando`/`@Entonces` de `io.cucumber.java.es`.

## Organización por capability

- Un folder por capability bajo `src/test/resources/features/<capability>/`; un `.feature` por comportamiento.
- **Serenity usa la jerarquía de folders como el árbol de requisitos del reporte** → los nombres de carpeta son significativos, no cosméticos.

## Estilo de actor recomendado

- **`{actor}` parameter type** (recomendado): Cucumber inyecta un `Actor` directo. Más limpio.
- **OnStage / spotlight** (`theActorCalled` / `theActorInTheSpotlight`): requiere `OnStage.setTheStage(new OnlineCast())` en un `@Before`. (El DEMO del template usa este estilo.)

## Tags

- `@smoke`, `@regression` → filtran con `mvn clean verify -Dtags="@smoke"`.
- `@issue:ABC-123` → linkea el scenario a su ticket (lo usa el adaptador `serenity-jira-xray` para trazabilidad).

## Por qué estas reglas

- **Legibilidad:** un `.feature` lo lee un PO/QA no técnico. Si tiene mecánica, deja de ser comunicación.
- **Mantenibilidad:** cuando la UI cambia, se toca el Target/Task en UN lugar, no N `.feature`.
- **Reuso:** las Tasks se reusan entre scenarios; un glue con lógica no.
- **Trazabilidad:** el report de Serenity refleja los steps de negocio + screenshots; un glue limpio produce un report limpio.
