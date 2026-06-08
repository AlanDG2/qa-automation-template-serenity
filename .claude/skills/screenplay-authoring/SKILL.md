---
name: screenplay-authoring
description: Cómo crear o extender clases Screenplay en Serenity — Actors, Tasks, Questions, Targets, Abilities. Regla "extender nunca romper", organización por capability, checklist de autoría (factory estático, labels legibles para el report, componer Performables). Invocar al crear o modificar cualquier Task/Question/Target/Ability.
---

# Autoría de Screenplay (Serenity)

> Cubre la autoría de las clases del patrón **Screenplay** en Serenity/Java. El principio es universal (extender, reutilizar, componer, no duplicar); la mecánica es específica de Screenplay.

> 🔗 Para decidir **si** explorar la pantalla con DevTools o reutilizar Screenplay existente, ver skill `serenity-exploration`. Para las convenciones del `.feature` + glue, ver `gherkin-screenplay-conventions`.

## 1. Regla fundamental: Extender, nunca romper

Antes de crear una Task/Question nueva:
1. **LEER** el package de la capability completo (no asumir que está vacío).
2. **IDENTIFICAR** Tasks/Questions/Targets ya existentes — no duplicarlos.
3. **AGREGAR** solo lo que no existe.
4. **REUTILIZAR** Targets e interacciones existentes.
5. **COMPONER** — una Task nueva se arma con interacciones (`Click`, `Enter`, `Open`) o con otras Tasks, no copiando lógica.

## 2. Los building blocks de Screenplay

| Bloque | Qué es | Forma |
|---|---|---|
| **Actor** | Quien ejecuta. Tiene Abilities. | `theActorCalled("Ana")` / `theActorInTheSpotlight()` |
| **Ability** | Lo que el actor PUEDE hacer | `BrowseTheWeb.with(driver)`, o una custom |
| **Task** | Acción de negocio (compuesta) | clase con **factory estático** que devuelve `Performable` |
| **Interaction** | Acción atómica de bajo nivel | `Click`, `Enter`, `Open` (de `screenplay.actions`) |
| **Question** | Lectura del estado de la app | método estático que devuelve `Question<T>` |
| **Target** | Localizador con label legible | `Target.the("label").locatedBy("css|xpath")` |

## 3. Patrones de código

### Task — CANÓNICO: una operación de negocio que COMPONE Interactions

Una Task de negocio se arma con interacciones atómicas (`Enter`, `Click`, `Open`), NO con clicks sueltos ni lógica disfrazada. El texto de `Task.where("{0} ...")` es lo que aparece en el reporte (`{0}` = nombre del actor). **Ejemplo idiomático (ilustrativo — usa Targets de ejemplo, no compila contra un proyecto real):**
```java
// LogIn.java — Task de negocio "iniciar sesión" compuesta de interacciones.
public class LogIn {
    public static Performable withCredentials(String user, String pass) {
        return Task.where("{0} inicia sesión como '" + user + "'",
                Enter.theValue(user).into(LoginForm.USERNAME_FIELD),
                Enter.theValue(pass).into(LoginForm.PASSWORD_FIELD),
                Click.on(LoginForm.LOGIN_BUTTON)
        );
    }
}
```
Esto es Screenplay idiomático: la Task **compone** `Enter` + `Enter` + `Click` sobre Targets nombrados. El "cómo" (los selectores) vive en los Targets, no en la Task.

> **Composición de orden mayor:** una Task también puede componer **otras Tasks** (ej. `Task.where("{0} se registra y entra", Register.withData(d), LogIn.withCredentials(...))`). Reutilizar > duplicar.

**VARIANTE — Ability custom sin navegador** (el caso del DEMO del template, que **sí compiló**). Cuando la Ability no es web sino del dominio, la Task puede usar una lambda `actor -> ...`:
```java
// Add.java — del DEMO (Ability custom UseACalculator, sin WebDriver). VERIFICADO: compila y corre.
public class Add {
    public static Performable theNumbers(int a, int b) {
        return Task.where("{0} suma " + a + " y " + b,
                actor -> actor.abilityTo(UseACalculator.class).add(a, b)
        );
    }
}
```
Usá esta forma SOLO cuando no compongas interacciones web (Ability custom). El caso normal en E2E web es el canónico de arriba.

### Question — CANÓNICO: lee estado consultable de la UI

Una Question devuelve `Question<T>` con el estado real de la app. **Ejemplo idiomático (ilustrativo):**
```java
// LoginResult.java — lee un texto de la UI.
public class LoginResult {
    public static Question<String> errorMessage() {
        return actor -> Text.of(LoginForm.ERROR_BANNER).answeredBy(actor);
    }
}
```
Se consume con `actor.should(seeThat(LoginResult.errorMessage(), equalTo("Credenciales inválidas")))` o `Ensure.that(LoginResult.errorMessage()).isEqualTo(...)`.

**VARIANTE — del DEMO** (lee estado de la Ability custom, **VERIFICADO: compila y corre**):
```java
public class TheResult {
    public static Question<Integer> value() {
        return actor -> actor.abilityTo(UseACalculator.class).result();
    }
}
```

### Target — localizador con label legible

El label sale en el report, desacoplado del selector frágil:
```java
// Targets de la capability login (ilustrativos).
public static final Target USERNAME_FIELD = Target.the("campo usuario").locatedBy("#username");
public static final Target LOGIN_BUTTON   = Target.the("botón Ingresar").locatedBy("#login-btn");
public static final Target ERROR_BANNER   = Target.the("banner de error").locatedBy(".error-message");
```

### Ability

- **Web (lo normal):** `actor.can(BrowseTheWeb.with(driver))` — habilita Targets/interacciones web.
- **Custom (variante):** una clase que implementa `Ability` para un dominio no-web (como `UseACalculator` del DEMO).

## 4. Organización de archivos (como el starter oficial)

- **Por capability, NO por tipo.** Las Tasks/Questions/Targets de una feature viven juntas en su package (`com.proyecto.<capability>/`), no en carpetas `tasks/`, `questions/`, `abilities/`.
- Glue (step definitions) aparte, en `<rootpkg>/stepdefinitions/`.

## 5. Checklist de autoría

```
[ ] LEER el package de la capability completo si ya existe.
[ ] Task = clase con factory estático → Performable (no método de instancia).
[ ] El texto de Task.where("{0} ...") describe la acción de negocio (sale en el report).
[ ] Question = método estático → Question<T>: una lambda que LEE estado de la UI o del dominio (no cualquier lambda — debe consultar estado real).
[ ] Target con label legible: Target.the("label humana").locatedBy("...").
[ ] Reutilizar Targets/interacciones existentes; NO duplicar selectores.
[ ] Componer Tasks con interacciones (Click/Enter/Open) o con otras Tasks.
[ ] Ability web: BrowseTheWeb.with(driver). Ability custom solo si el dominio lo pide.
[ ] Locators robustos: preferir id/role/label sobre xpath frágil. locatedBy auto-detecta css/xpath (ambiguo → xpath; forzar con "css:"/"xpath:").
[ ] Assertions con Ensure (serenity-ensure) o seeThat(Question, matcher) — no lógica en el glue.
```

## Reglas duras

- NO meter mecánica de Selenium/UI en el glue — vive en Tasks/Interactions.
- NO duplicar un Target que ya existe en la capability.
- El label del Target es para el report (legible); el selector es el detalle frágil — mantenerlos separados.
- Tras crear Tasks/Questions nuevas, correr `mvn clean verify` y revisar el report (`target/site/serenity/index.html`).
