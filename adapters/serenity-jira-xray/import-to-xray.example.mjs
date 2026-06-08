// ─────────────────────────────────────────────────────────────────────────────
// adapters/serenity-jira-xray/import-to-xray.example.mjs
//
// STUB / MOLDE del importador de resultados Serenity-Cucumber → Xray.
// Es la MITAD B del adaptador híbrido (resultados). La MITAD A (trazabilidad)
// la hace el plugin nativo de Serenity vía tags @issue — ver jira-plugin-setup.md.
//
// Implementa la interfaz adapters/ticket-manager.interface.md contra Jira+Xray.
// NO es una integración lista — esqueleto con llamadas marcadas // TODO.
//
// ⚠️ CERO credenciales/endpoints reales. Todo desde .env (gitignored):
//      JIRA_BASE_URL, JIRA_EMAIL, JIRA_API_TOKEN, JIRA_PROJECT_KEY
//      XRAY_CLIENT_ID, XRAY_CLIENT_SECRET, XRAY_BASE_URL
//
// Activar: copiar a import-to-xray.mjs (gitignored), rellenar los // TODO,
//   poner credenciales en .env, marcar el adaptador activo.
//
// Flujo típico:
//   1. mvn clean verify          → genera target/cucumber.json
//   2. node import-to-xray.mjs    → importa ese JSON como Test Execution en Xray
// ─────────────────────────────────────────────────────────────────────────────

const CONFIG = {
  jiraBaseUrl: process.env.JIRA_BASE_URL,        // ej. https://tu-dominio.atlassian.net
  jiraEmail: process.env.JIRA_EMAIL,
  jiraToken: process.env.JIRA_API_TOKEN,
  projectKey: process.env.JIRA_PROJECT_KEY,      // ej. ABC
  xrayClientId: process.env.XRAY_CLIENT_ID,
  xrayClientSecret: process.env.XRAY_CLIENT_SECRET,
  xrayBaseUrl: process.env.XRAY_BASE_URL || 'https://xray.cloud.getxray.app',
  cucumberJson: 'target/cucumber.json',          // lo genera mvn verify (plugin json: del runner)
};

function assertConfigured() {
  if (!CONFIG.jiraBaseUrl || !CONFIG.xrayClientId) {
    throw new Error('serenity-jira-xray no configurado. Completá .env (JIRA_* y XRAY_*).');
  }
}

// ── Operación: importTests / importResults (MITAD B) ─────────────────────────
// Importa target/cucumber.json como una Test Execution en Xray.
export async function importResults() {
  assertConfigured();
  // TODO 1: autenticar Xray Cloud → POST {XRAY_BASE_URL}/api/v2/authenticate
  //         con {client_id, client_secret} → devuelve un bearer token.
  // TODO 2: POST {XRAY_BASE_URL}/api/v2/import/execution/cucumber con el body =
  //         contenido de target/cucumber.json + Authorization: Bearer <token>.
  //         Xray crea/actualiza una Test Execution con un Test por scenario,
  //         status PASSED/FAILED tomado del JSON.
  // TODO 3: controlar que se reuse UNA sola Test Execution por corrida (no
  //         duplicar) — pasar el testExecKey si ya existe (criterio DoD 7).
  throw new Error('STUB: implementá importResults con tu Xray REST import.');
}

// ── ⚠️ Criterio DoD 8 — evidencia POR RUN (NO sale gratis del import JSON) ───
// El import Cucumber-JSON registra PASSED/FAILED por test, pero NO adjunta la
// evidencia (screenshot/video del Serenity report) a CADA run individual en Xray.
// Eso requiere un segundo paso por cada test run, vía Xray GraphQL.
export async function attachEvidencePerRun(testExecKey) {
  assertConfigured();
  // TODO (criterio DoD 8): por cada test run de la Test Execution:
  //   - obtener el run id (Xray GraphQL getTestExecution(issueId){ testRuns })
  //   - addEvidenceToTestRun(id, evidence:[{filename, mimeType, data:base64}])
  //     con el screenshot/HTML del Serenity report (target/site/serenity/).
  // SIN este paso, el criterio 8 queda "evidencia en el Serenity report + link
  // en Xray", NO "adjunta en cada run". Es una decisión consciente del proyecto:
  // implementar este TODO para cumplir el criterio 8 estricto, o aceptar la
  // versión con link al report. NO fingir que el import JSON solo ya lo cubre.
  throw new Error('STUB: criterio DoD 8 — implementá attachEvidencePerRun con Xray GraphQL.');
}

// ── Operación: listLinkedTests (para qa-coverage-validation / checkClosable) ─
export async function listLinkedTests(huKey) {
  assertConfigured();
  // TODO: Jira/Xray → tests vinculados a la HU (vía @issue / requirement).
  //       Estado real, no asumido: si no se puede consultar en vivo, devolver
  //       { error: 'NO_VERIFICADO_EN_VIVO' }.
  throw new Error('STUB: implementá listLinkedTests con tu Jira/Xray.');
}

// ── Operación: createDefect (para qa-bug-report) ─────────────────────────────
export async function createDefect(bug) {
  assertConfigured();
  // ⚠️ Pedir OK explícito antes de crear. Issuetype = Defect (no Story).
  // TODO: POST {JIRA_BASE_URL}/rest/api/3/issue con el payload del bug.
  throw new Error('STUB: implementá createDefect con tu Jira REST.');
}

// ── Operación: getDoDTicketCriteria ──────────────────────────────────────────
export async function getDoDTicketCriteria() {
  return 'Ver adapters/serenity-jira-xray/dod-ticket.md (criterios 6-8; el 8 requiere attachEvidencePerRun).';
}

// ── Operación: checkClosable (criterios 6-8 contra Jira/Xray) ────────────────
export async function checkClosable(huKey) {
  assertConfigured();
  // TODO: verificar en vivo:
  //   6. 0 Defects activos vinculados (todos en estado final).
  //   7. 1 sola Test Execution activa.
  //   8. runs PASSED + evidencia por run (ver attachEvidencePerRun).
  // Devolver { closable: bool, missing: [criterios que faltan] }.
  throw new Error('STUB: implementá checkClosable con tu Jira/Xray.');
}
