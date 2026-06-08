# SETUP — checklist para arrancar un proyecto nuevo

Completá esto tras clonar el template. Cada casilla es algo "rellenar por proyecto".

## 1. Identidad del proyecto
- [ ] Renombrar el rootpkg `com.qatemplate` → tu paquete (ej. `com.miempresa.miproyecto`) en `pom.xml`, `src/test/java/`, `junit-platform.properties` (`cucumber.glue`).
- [ ] `pom.xml` → `groupId` / `artifactId` / `version`.
- [ ] `serenity.conf` → `serenity.project.name`.
- [ ] Idioma de los tests (default español, `# language: es` en los `.feature`).
- [ ] Prefijo de keys de ticket (ej. `ABC-`) si usás gestor — el schema acepta `^[A-Z]+-[0-9]+$`.

## 2. Java / Maven
- [ ] Java: default **17** (`maven.compiler.release` en `pom.xml`). Bajar a `11` u `8` SOLO si un cliente/CI lo exige (una línea).
- [ ] Verificar versiones pineadas (serenity/cucumber/junit-platform) contra Maven Central si actualizás.
- [ ] `mvn clean verify` corre verde con el DEMO antes de tocar nada.

## 3. Ambientes y config
- [ ] `serenity.conf` → bloque `environments {}` con las URLs reales de tu app (default/dev/staging/prod).
- [ ] `webdriver.driver` (chrome/firefox/edge) y `headless.mode` según tu CI.
- [ ] `webdriver.autodownload = true` (no commitear binarios de driver).

## 4. Gestor de tickets (adaptador)
- [ ] **Sin tickets** → dejar `adapters/none` activo (default). DoD = 5 criterios. Listo.
- [ ] **Con Jira/Xray** → activar `adapters/serenity-jira-xray`:
  - [ ] Mitad A: seguir `adapters/serenity-jira-xray/jira-plugin-setup.md` (dependencia + `serenity.properties` + tags `@issue`).
  - [ ] Mitad B: `cp import-to-xray.example.mjs import-to-xray.mjs`, rellenar `// TODO`, credenciales en `.env`.
  - [ ] Decidir el criterio DoD 8: implementar `attachEvidencePerRun()` (estricto) o aceptar "evidencia en report + link" (ver `dod-ticket.md`).
  - [ ] `adapter.config.json` → `"active": true`; `none` → `false`.
- [ ] **Otro gestor** → crear `adapters/<tuyo>/` cumpliendo `adapters/ticket-manager.interface.md`.

## 5. Cerebro (Claude Code)
- [ ] Registrar el hook: en `.claude/settings.json` (local, no versionado):
  ```json
  { "hooks": { "UserPromptSubmit": [ { "hooks": [ { "type": "command", "command": "bash .claude/hooks/preflight-check.sh" } ] } ] } }
  ```
- [ ] (Opcional) `pip install` nada — el pipeline `core/lib` es Python stdlib puro.

## 6. Primer flujo
- [ ] Borrar el DEMO (`features/demo/`, las clases `search/`, `DemoStepDefinitions`, `Hooks` si no lo usás) cuando tengas tu primer feature.
- [ ] Procesar tu primera HU con la skill `qa-hu-intake`.
