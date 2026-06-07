# AGENTS.md — Navegación del template QA

> Mapa neuronal: decision trees, inventario de skills, reglas duras. `CLAUDE.md` es el índice de convenciones; este archivo es la **navegación** (cuándo, dónde, qué usar). **NO se auto-carga** — cuesta 0 tokens hasta referenciarse.

## 🎯 Decision tree por tipo de tarea

### Recibí una HU nueva para automatizar
1. Identificar tipo: **E2E** (UI), **API** (contratos/BD), o **mixta**.
2. Si viene en PDF → convertir con skill `doc-to-markdown` antes de leer.
3. Skill `qa-hu-intake`: guardar HU → recopilar contexto (impedimentos, lecciones, conocimiento, HUs vecinas, Screenplay existente) → analizar gaps → preguntar solo lo necesario.
4. Skill `qa-risk-test-design`: diseñar cuántos/qué casos por riesgo.
5. Skill `serenity-exploration` *(en construcción)*: explorar con DevTools del navegador antes de codear los Targets/Tasks.
6. Skill `screenplay-authoring` *(en construcción)*: crear/extender Actors/Tasks/Questions (extender-nunca-romper).
7. Skill `gherkin-screenplay-conventions` *(en construcción)*: escribir el `.feature` Gherkin + glue delgada (Screenplay).
8. Si algo falla → skill `qa-troubleshooting` *(en construcción)*.
9. Auditar: `qa-coverage-validation` (CA→test) + `qa-testcase-auditor` (gate).
10. Si hay gestor de tickets → cargar casos vía el adaptador activo (con tu OK).
11. Documentar aprendizajes → skill `qa-continuous-learning`.

### Encontré un bug
- Skill `qa-bug-report`: clasificar PASS / ENV_BLOCKED / bug real. Si es real → Defect vía el adaptador. Si es ambiente → impedimentos/bloqueos, no Defect.

### Quiero auditar una HU existente
- `qa-coverage-validation` para cobertura de diseño + el DoD compuesto para el cierre.

### Quiero explorar una pantalla nueva
- NO hay MCP de navegador para Serenity. DevTools del browser (F12) → inspeccionar → validar el selector en la consola → codear el `Target`. Ver `serenity-exploration` *(en construcción)*.

## 🧩 Inventario de skills

Ver la tabla en [`CLAUDE.md`](CLAUDE.md) §"Mapa de skills del cerebro" — lista **solo las skills ya presentes** (el template se construye por tandas; el mapa crece en sync con `.claude/skills/`).

Destino final (13 skills cuando el template esté completo):
- **Universales (cruzan de cualquier template):** `qa-hu-intake`, `qa-risk-test-design`, `qa-continuous-learning`, `doc-to-markdown`, `skill-creator`, `skill-doctor`.
- **Tocan el gestor de tickets (vía interfaz de adaptador):** `qa-coverage-validation`, `qa-testcase-auditor`, `qa-bug-report`.
- **Específicas de Serenity** *(en construcción, Tanda 3):* `screenplay-authoring`, `gherkin-screenplay-conventions`, `serenity-exploration`, `qa-troubleshooting`.

## 🚦 Reglas duras (NO negociables)

1. 🚫 **NUNCA hardcodear URLs.** Usar la config de ambiente (`config/urls.ts`, leído de env).
2. 🚫 **NUNCA hardcodear credenciales.** Usar fixtures.
3. 🚫 **NUNCA duplicar locators** ya existentes en un POM. Leer el POM completo antes de extender (extender-nunca-romper).
4. 🚫 **NUNCA depender de seeds estáticos** como objeto del test. Data 100% dinámica (ver `CLAUDE.md`).
5. 🚫 **NUNCA inflar el estado de una HU.** Si falta un criterio DoD → decirlo honesto.
6. 🚫 **NUNCA escribir mutaciones destructivas vía MCP de BD** (solo lectura).
7. ✅ **SIEMPRE pedir OK antes de cargar casos al gestor de tickets** (evita duplicados).
8. ✅ **SIEMPRE separar bug de producto vs fallo de ambiente** antes de abrir un Defect.

## 🔌 Gestor de tickets (adaptador)

El template es **agnóstico** del gestor de tickets. La lógica genérica (leer HU, generar casos, formatear bug) vive en `core/lib/`; el conector concreto es un **adaptador enchufable** en `adapters/`.

- **Sin tickets** → adaptador `none` (default). DoD = 5 criterios universales.
- **Con Jira/Xray** → adaptador `jira-xray` de ejemplo (rellenar credenciales). DoD = 5 + 3.
- **Otro gestor** → crear `adapters/<tuyo>/` cumpliendo `adapters/ticket-manager.interface.md`.

## 🪝 Hooks

- `.claude/hooks/preflight-check.sh` — inyecta el DoD compuesto (core + adaptador activo) en cada prompt. Versionado (cerebro compartido). Tras clonar, registrarlo en `.claude/settings.json` (config local, no versionada).

## 📁 Estructura

Ver `CLAUDE.md` §"Arquitectura del template". Resumen: `core/` lleno · `adapters/` enchufables · `docs/` + `qa-workspace/` vacíos con plantilla · `src/test/{resources/features, java/<pkg>}` (Gherkin + Screenplay; DEMO incluido) · `pom.xml` + `serenity.conf`.
