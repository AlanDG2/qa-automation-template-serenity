# Criterios de DoD del adaptador serenity-jira-xray

> Se **suman** a los 5 universales de `core/dod/dod-core.md` cuando este adaptador está activo → DoD final de 8 criterios.

## Criterios de cierre adicionales (gestor de tickets)

6. **0 Defects activos vinculados** — todos en estado final (Finalizada/Done). Si hay un defect abierto vinculado, la HU NO cierra.
7. **1 sola Test Execution activa** — la de la sesión de cierre. El importador (`import-to-xray.mjs`) debe reusar UNA Test Execution por corrida, no duplicar.
8. **Runs PASSED con evidencia en cada run.**
   - El status PASSED/FAILED por scenario sale del **Cucumber JSON** (`target/cucumber.json`) importado a Xray.
   - ⚠️ **GAP HONESTO:** adjuntar la **evidencia (screenshot/HTML del Serenity report) a CADA run individual en Xray NO sale del import JSON.** Requiere un segundo paso: `attachEvidencePerRun()` vía Xray GraphQL (`addEvidenceToTestRun`). En el stub está como **`// TODO` explícito**, no implementado.
   - **Dos caminos para el proyecto que active el adaptador:**
     - (a) Implementar `attachEvidencePerRun()` → cumple el criterio 8 **estricto** (evidencia adjunta por run, como en un proyecto Xray maduro).
     - (b) No implementarlo → el criterio 8 queda como **"evidencia en el Serenity report + link en Xray"**, menos estricto. Documentarlo como decisión.
   - **NUNCA** declarar el criterio 8 cumplido fingiendo que el import JSON solo ya adjunta evidencia por run. No lo hace.

## Mitad A vs Mitad B (recordatorio)

- **Trazabilidad** (CA→test, links): plugin nativo Serenity vía tag `@issue:ABC-123` → ver `jira-plugin-setup.md`. No requiere el importador.
- **Resultados** (Test Execution, PASSED por run): importador `import-to-xray.mjs` (Cucumber JSON → Xray REST).
- **Evidencia por run** (criterio 8 estricto): `attachEvidencePerRun()` — el TODO.

## Orden de validación (con este adaptador activo)

1. Validar defects vinculados → retestear → finalizar (NUNCA desvincular).
2. Desvincular ejecuciones viejas + duplicados (queda solo la de hoy).
3. Validar los 5 universales (core) + estos 3.
4. `mvn clean verify` → `target/cucumber.json`.
5. `import-to-xray.mjs` → Test Execution con resultados.
6. (Criterio 8 estricto) `attachEvidencePerRun()` → evidencia por run.
7. `checkClosable()` confirma 6-8 en vivo. Si no puede consultar → "no verificado", no asumir.
8. Recién entonces reportar "HU al 100%".
