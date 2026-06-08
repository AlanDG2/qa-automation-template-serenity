# Descripción del repo (para GitHub)

> Texto listo para la página del repo. Copiá lo que necesites al crear el repo.

## Descripción corta (campo "Description")

```
Template de QA automation con Serenity BDD + Java + Screenplay + Cucumber. Cerebro de 13 skills afinado, gestor de tickets agnóstico/enchufable (none por defecto, Jira/Xray híbrido de ejemplo). Compila y corre de entrada con "Use this template".
```

## Topics sugeridos

```
serenity-bdd  java  screenplay-pattern  cucumber  gherkin  bdd  qa-automation  e2e-testing  test-automation  claude-code  template  maven  jira  xray
```

## Configuración del repo

- ✅ Marcar **"Template repository"** en Settings.
- Visibilidad: público o privado. **No hay secretos** — seguro en cualquiera.

## About (versión larga)

**QA Automation Template (Serenity BDD + Java + Screenplay + Cucumber)**

Template para arrancar un proyecto de QA automation con un "cerebro" de skills ya afinado y un gestor de tickets **agnóstico y enchufable**. Hermano del template Playwright/TS — comparte el cerebro universal, cambia el cuerpo (Serenity en vez de Playwright).

### Qué incluye
- **13 skills** de Claude Code: las universales del cerebro (intake de HU, diseño por riesgo, cobertura, bug-report, aprendizaje continuo, doc-to-markdown, meta-skills crear/auditar) + las específicas de Serenity (`screenplay-authoring`, `gherkin-screenplay-conventions`, `serenity-exploration`, troubleshooting de Targets).
- **DoD dividido**: 5 criterios universales + criterios de ticket del adaptador.
- **Adaptador híbrido Jira/Xray**: plugin nativo de Serenity (`@issue`) para trazabilidad + importador Cucumber-JSON para resultados. El criterio de evidencia-por-run viene como TODO explícito, no fingido.
- **Estructura Serenity completa**: `pom.xml` (Java 17), `serenity.conf`, runner JUnit5 y un DEMO Screenplay **que compila y corre** (`mvn clean verify` → BUILD SUCCESS).

### Usable de entrada
Recién clonado, `mvn clean verify` compila y corre el DEMO sin configurar nada (adaptador `none`, DoD = 5 criterios). Enchufar Jira/Xray es opcional y por adaptador, sin tocar las skills.

### Cómo empezar
Ver [`README.md`](README.md) y [`SETUP.md`](SETUP.md).

### Seguridad
Cero credenciales versionadas. El cliente real de un adaptador y el `.env` están gitignored; solo se versiona el stub `.example.mjs` con placeholders.
