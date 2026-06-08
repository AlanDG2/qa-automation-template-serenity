---
name: serenity-exploration
description: Cómo explorar una pantalla nueva y encontrar selectores para Screenplay en Serenity, sin un MCP de navegador — DevTools del browser, validar el selector en consola, decidir entre explorar vs reutilizar Screenplay existente. Invocar al abordar una pantalla nueva o parcialmente cubierta antes de escribir Tasks/Targets.
---

# Exploración en Serenity (sin MCP de navegador)

> **No hay equivalente de un MCP de navegador (snapshot automático) para Serenity.** Serenity maneja Selenium WebDriver por debajo; la exploración es **manual con DevTools** — human-in-the-loop. El principio "explorar antes de codear + reutilizar lo existente" se mantiene; la herramienta cambia.

## Decisión: ¿explorar o reutilizar?

### Reutilizar Screenplay existente (leer el código) cuando:
✅ Ya hay un package de la capability con Tasks/Questions/Targets → leerlo completo antes de agregar nada (ver `screenplay-authoring`).
✅ Entender cómo se resolvió un flujo similar.
✅ Identificar Targets/Tasks reutilizables → evitar duplicar selectores.

### Explorar con DevTools cuando:
✅ Pantalla nueva sin Screenplay que la cubra.
✅ Necesitás el selector real de un elemento (no documentado).
✅ Validar un comportamiento dinámico (qué aparece tras un click, un mensaje de error).

## Flujo de exploración (manual, con DevTools)

1. **Abrir la app manualmente** en el navegador, en el estado/pantalla a cubrir.
2. **Inspeccionar el elemento** (F12 → click derecho → Inspect). Identificar un selector estable: preferir `id`, `name`, `data-testid`, role/label por sobre xpath frágil por jerarquía.
3. **Validar el selector en la consola de DevTools** ANTES de codearlo:
   - CSS: `document.querySelector("#mi-selector")` → debe devolver el elemento, no null.
   - XPath: `$x("//button[text()='Ingresar']")` → debe devolver exactamente 1.
4. **Codear el Target** con un label legible (el label sale en el report):
   ```java
   public static final Target BOTON_INGRESAR = Target.the("botón Ingresar").locatedBy("#login-btn");
   ```
   `locatedBy` auto-detecta css/xpath; forzar con prefijo `"css:"` / `"xpath:"` si hay ambigüedad.
5. **Escribir la Task/Question** que usa ese Target (ver `screenplay-authoring`).
6. **Correr `mvn clean verify`** y leer el **Serenity report** (`target/site/serenity/index.html`): con `take.screenshots = FOR_FAILURES`, el report captura screenshots por step en los fallos — es el feedback visual más cercano a un snapshot interactivo.

## Atajos útiles

- **El label del Target** (`Target.the("...")`) es lo que ves en el report. Hacelo descriptivo y desacoplado del selector frágil.
- **PageObjects** con `@DefaultUrl` siguen sirviendo para navegación: `Open.browserOn().the(LoginPage.class)`.
- **Selenium 4 DevTools (CDP)** está disponible vía Screenplay para necesidades avanzadas (red, consola), pero NO es un buscador de selectores.

## Reglas duras

- NO codear un selector sin validarlo antes en la consola de DevTools (evita el `NoSuchElement` en runtime).
- NO usar xpath frágil por posición (`//div[3]/span[2]`) si hay un id/label estable.
- Reutilizar Targets existentes de la capability antes de crear uno nuevo.
- El report de Serenity (screenshots por step) es tu confirmación de que el Target/Task hace lo esperado.
