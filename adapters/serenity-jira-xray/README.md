# Adaptador serenity-jira-xray (híbrido, ejemplo)

Implementación de ejemplo de la [interfaz de ticket-manager](../ticket-manager.interface.md) para **Jira + Xray Cloud** en un proyecto Serenity.

> ⚠️ Es un **stub/molde**, no una integración lista. Es **híbrido** porque ninguna sola pieza cubre el DoD completo de Serenity:

| Mitad | Qué cubre | Cómo |
|---|---|---|
| **A — Trazabilidad** | link CA→test + links en el report | plugin nativo de Serenity + tag `@issue` → [`jira-plugin-setup.md`](jira-plugin-setup.md). **Sin código.** |
| **B — Resultados** | Test Execution + PASSED por run | importador Cucumber-JSON → Xray REST → [`import-to-xray.example.mjs`](import-to-xray.example.mjs). **Stub con TODOs.** |

## Por qué híbrido (honesto)

El plugin nativo de Serenity hace bien la **trazabilidad** (tags `@issue`, links en el report), pero **NO** crea Test Executions en Xray con status por run ni adjunta evidencia por run. Eso lo hace Xray por su lado, importando el **Cucumber JSON** que genera `mvn verify`. Por eso el adaptador combina las dos.

## Cómo activarlo

1. **Mitad A (trazabilidad):** seguir [`jira-plugin-setup.md`](jira-plugin-setup.md) — dependencia Maven + `serenity.properties` + tags `@issue` en los `.feature`.
2. **Mitad B (resultados):** `cp import-to-xray.example.mjs import-to-xray.mjs` (el `.mjs` real queda gitignored), rellenar los `// TODO`, credenciales en `.env`.
3. **Activar:** `adapter.config.json` → `"active": true`, y `../none/adapter.config.json` → `"active": false`.

## El criterio DoD 8 (evidencia por run) — TODO explícito

⚠️ Adjuntar evidencia (screenshot/HTML del Serenity report) a **cada run individual en Xray** NO sale del import Cucumber-JSON. Requiere `attachEvidencePerRun()` (Xray GraphQL `addEvidenceToTestRun`), que en el stub está como `// TODO`. Ver [`dod-ticket.md`](dod-ticket.md): el proyecto decide implementarlo (criterio 8 estricto) o aceptar la versión "evidencia en el report + link en Xray". **No fingir que el import JSON solo lo cubre.**

## Reglas que el stub ya recuerda (comentadas)

- Reusar UNA Test Execution por corrida (no duplicar — criterio 7).
- OK explícito del usuario antes de escribir (importar, crear defect).
- Defect, no Story; evidencia técnica en el Defect.
- Estado real, no asumido: si no hay consulta en vivo → "no verificado".

> Otro gestor (Linear, Azure DevOps, etc.)? No edites este adaptador: creá `adapters/<tu-gestor>/` cumpliendo la misma interfaz.
