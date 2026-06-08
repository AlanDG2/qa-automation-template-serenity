# QA Automation Template — Serenity BDD + Java + Screenplay + Cucumber

Template para arrancar un proyecto de QA automation con un "cerebro" de skills ya afinado y un gestor de tickets **agnóstico/enchufable**. Stack: **Serenity BDD, Java 17, Maven, Screenplay, Gherkin/Cucumber**.

## Qué incluye

- **13 skills** de Claude Code: análisis de HU, diseño por riesgo (NIST/ISTQB), autoría de Screenplay (Actors/Tasks/Questions), convenciones Gherkin, troubleshooting, auditoría de cobertura, reporte de bugs, aprendizaje continuo, conversión de PDFs, y meta-skills (crear/auditar skills).
- **DoD dividido**: 5 criterios universales (siempre) + criterios de ticket del adaptador (solo si enchufás uno).
- **Adaptador de tickets enchufable**: `none` por defecto (funciona sin configurar nada), `serenity-jira-xray` híbrido de ejemplo.
- **Pipeline genérico** (Python): leer HU → generar casos → formatear bug.
- **Estructura Serenity lista**: `pom.xml`, `serenity.conf`, runner JUnit5 + un DEMO que compila y corre.

## Setup

```bash
# Prerrequisitos: Java 17+ (bajar a 11/8 en pom.xml si un cliente lo exige), Maven 3.9+, (opcional) Python 3 para el pipeline.

# 1. Usar este repo como template en GitHub ("Use this template") → tu nuevo repo.
git clone <tu-repo>
cd <tu-repo>

# 2. Verificar que compila y corre el DEMO
mvn clean verify
#    → BUILD SUCCESS, reporte en target/site/serenity/index.html

# 3. Completar SETUP.md (idioma, prefijo de keys, URLs en serenity.conf, gestor de tickets).

# 4. Reemplazar el DEMO por tus features:
#    - src/test/resources/features/<capability>/*.feature
#    - src/test/java/<rootpkg>/<capability>/  (Tasks/Questions/Targets)
#    - src/test/java/<rootpkg>/stepdefinitions/  (glue)
```

## Comandos

```bash
mvn clean verify                          # compila + corre Cucumber + genera reporte Serenity
mvn clean verify -Dtags="@smoke"          # solo tests con tag @smoke
mvn clean verify -Denvironment=staging    # ambiente (bloque environments{} de serenity.conf)
mvn serenity:aggregate                    # regenerar el reporte desde resultados existentes
```

## Gestor de tickets

Agnóstico. Recién clonado usa el adaptador `none` (sin tickets, DoD = 5 criterios). Para Jira/Xray, activar `adapters/serenity-jira-xray/` (híbrido: plugin nativo `@issue` + importador Cucumber-JSON). Otro gestor → crear `adapters/<tuyo>/` cumpliendo `adapters/ticket-manager.interface.md`.

## Cómo trabajar una HU

El cerebro (`.claude/skills/`) guía el flujo: `qa-hu-intake` → `qa-risk-test-design` → `serenity-exploration` → `screenplay-authoring` → `gherkin-screenplay-conventions` → `qa-coverage-validation` / `qa-testcase-auditor`. Ver `AGENTS.md` para el decision tree.

## Seguridad

Cero credenciales versionadas. El `import-to-xray.mjs` real de un adaptador y el `.env` están gitignored; solo se versiona el stub `.example.mjs` con placeholders.
