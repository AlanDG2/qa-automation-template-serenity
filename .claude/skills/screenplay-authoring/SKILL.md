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

## 3. Patrones de código (basados en el DEMO que compila)

**Task** — clase con factory estático que devuelve `Performable`. El texto de `Task.where("{0} ...")` es lo que aparece en el reporte (`{0}` = nombre del actor):
```java
public class Add {
    public static Performable theNumbers(int a, int b) {
        return Task.where("{0} suma " + a + " y " + b,
                actor -> actor.abilityTo(UseACalculator.class).add(a, b)
        );
    }
}
```
<!-- EJEMPLO: una Task web real compone interacciones, ej.
     Task.where("{0} busca '" + term + "'",
         Enter.theValue(term).into(SEARCH_FIELD).thenHit(Keys.ENTER)) -->

**Question** — método estático que devuelve `Question<T>` (lambda `actor -> ...`):
```java
public class TheResult {
    public static Question<Integer> value() {
        return actor -> actor.abilityTo(UseACalculator.class).result();
    }
}
```
<!-- EJEMPLO: una Question web lee la UI, ej.
     actor -> Text.of(RESULT_LABEL).answeredBy(actor) -->

**Target** — localizador con label legible (el label sale en el report, desacoplado del selector frágil):
```java
// EJEMPLO de un Target web (no usado en el DEMO sin navegador):
public static final Target SEARCH_FIELD = Target.the("campo de búsqueda").locatedBy("#q");
```

**Ability custom** (el DEMO usa una; lo normal en web es `BrowseTheWeb`):
```java
public class UseACalculator implements Ability {
    public static UseACalculator withAFreshOne() { return new UseACalculator(); }
    // ... métodos del dominio
}
```

## 4. Organización de archivos (como el starter oficial)

- **Por capability, NO por tipo.** Las Tasks/Questions/Targets de una feature viven juntas en su package (`com.proyecto.<capability>/`), no en carpetas `tasks/`, `questions/`, `abilities/`.
- Glue (step definitions) aparte, en `<rootpkg>/stepdefinitions/`.

## 5. Checklist de autoría

```
[ ] LEER el package de la capability completo si ya existe.
[ ] Task = clase con factory estático → Performable (no método de instancia).
[ ] El texto de Task.where("{0} ...") describe la acción de negocio (sale en el report).
[ ] Question = método estático → Question<T>, usualmente lambda actor -> ...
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
