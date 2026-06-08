# AGENTS.md — Navegación del template QA

> Mapa neuronal: decision trees, inventario de skills, reglas duras. `CLAUDE.md` es el índice de convenciones; este archivo es la **navegación** (cuándo, dónde, qué usar). **NO se auto-carga** — cuesta 0 tokens hasta referenciarse.

## 🎯 Decision tree por tipo de tarea

### Recibí una HU nueva para automatizar
1. Identificar tipo: **E2E** (UI), **API** (contratos/BD), o **mixta**.
2. Si viene en PDF → convertir con skill `doc-to-markdown` antes de leer.
3. Skill `qa-hu-intake`: guardar HU → recopilar contexto (impedimentos, lecciones, conocimiento, HUs vecinas, Screenplay existente) → analizar gaps → preguntar solo lo necesario.
4. Skill `qa-risk-test-design`: diseñar cuántos/qué casos por riesgo.
5. Skill `serenity-exploration`: explorar con DevTools del navegador antes de codear los Targets/Tasks.
6. Skill `screenplay-authoring` (UI) o `screenplay-rest-authoring` (API): crear/extender Actors/Tasks/Questions (extender-nunca-romper).
7. Skill `gherkin-screenplay-conventions`: escribir el `.feature` Gherkin + glue delgada (Screenplay).
8. Si algo falla → skill `qa-troubleshooting`.
9. Auditar: `qa-coverage-validation` (CA→test) + `qa-testcase-auditor` (gate).
10. Si hay gestor de tickets → cargar casos vía el adaptador activo (con tu OK).
11. Documentar aprendizajes → skill `qa-continuous-learning`.

### Encontré un bug
- Skill `qa-bug-report`: clasificar PASS / ENV_BLOCKED / bug real. Si es real → Defect vía el adaptador. Si es ambiente → impedimentos/bloqueos, no Defect.

### Quiero auditar una HU existente
- `qa-coverage-validation` para cobertura de diseño + el DoD compuesto para el cierre.

### Quiero explorar una pantalla nueva
- NO hay MCP de navegador para Serenity. DevTools del browser (F12) → inspeccionar → validar el selector en la consola → codear el `Target`. Ver `serenity-exploration`.

## 🧩 Inventario de skills

Ver la tabla completa en [`CLAUDE.md`](CLAUDE.md) §"Mapa de skills del cerebro". 15 skills:
- **Universales (cruzan de cualquier template):** `qa-hu-intake`, `qa-risk-test-design`, `qa-continuous-learning`, `doc-to-markdown`, `skill-creator`, `skill-doctor`.
- **Tocan el gestor de tickets (vía interfaz de adaptador):** `qa-coverage-validation`, `qa-testcase-auditor`, `qa-bug-report`.
- **Específicas de Serenity:** `screenplay-authoring` (UI), `screenplay-rest-authoring` (API), `screenplay-mobile-authoring` (mobile), `gherkin-screenplay-conventions`, `serenity-exploration`, `qa-troubleshooting`.

## 🚦 Reglas duras (NO negociables)

1. 🚫 **NUNCA hardcodear URLs.** Usar el bloque `environments {}` de `serenity.conf`.
2. 🚫 **NUNCA hardcodear credenciales.** Usar `.env` / config local.
3. 🚫 **NUNCA duplicar Targets/Tasks** ya existentes en la capability. Leer el package completo antes de extender (extender-nunca-romper).
4. 🚫 **NUNCA depender de seeds estáticos** como objeto del test. Data 100% dinámica (ver `CLAUDE.md`).
5. 🚫 **NUNCA inflar el estado de una HU.** Si falta un criterio DoD → decirlo honesto.
6. 🚫 **NUNCA meter mecánica de Selenium/UI en el glue** (vive en Tasks/Interactions).
7. ✅ **SIEMPRE pedir OK antes de cargar casos al gestor de tickets** (evita duplicados).
8. ✅ **SIEMPRE separar bug de producto vs fallo de ambiente** antes de abrir un Defect.

## 🔌 Gestor de tickets (adaptador)

El template es **agnóstico** del gestor de tickets. La lógica genérica (leer HU, generar casos, formatear bug) vive en `core/lib/`; el conector concreto es un **adaptador enchufable** en `adapters/`.

- **Sin tickets** → adaptador `none` (default). DoD = 5 criterios universales.
- **Con Jira/Xray** → adaptador `serenity-jira-xray` híbrido de ejemplo (plugin nativo `@issue` + importador Cucumber-JSON; rellenar credenciales). DoD = 5 + 3.
- **Otro gestor** → crear `adapters/<tuyo>/` cumpliendo `adapters/ticket-manager.interface.md`.

## 🪝 Hooks

- `.claude/hooks/preflight-check.sh` — inyecta el DoD compuesto (core + adaptador activo) en cada prompt. Versionado (cerebro compartido). Tras clonar, registrarlo en `.claude/settings.json` (config local, no versionada).

## 📁 Estructura

Ver `CLAUDE.md` §"Arquitectura del template". Resumen: `core/` lleno · `adapters/` enchufables · `docs/` + `qa-workspace/` vacíos con plantilla · `src/test/{resources/features, java/<pkg>}` (Gherkin + Screenplay; DEMO incluido) · `pom.xml` + `serenity.conf`.
