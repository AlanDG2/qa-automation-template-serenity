---
name: qa-troubleshooting
description: Qué hacer cuando algo falla durante automatización QA en Serenity — árbol de decisión completo (auto-healing de Targets/selectores → protocolo de bloqueo → ciclo de impedimentos IMP-XXX). Invocar cuando un test falla, un Target no resuelve, un flujo no funciona como la HU describe, o aparece un bloqueo estructural.
---

# QA Troubleshooting — algo falló durante la automatización (Serenity)

> Convención de troubleshooting: §Auto-Healing de Targets, §Protocolo de Bloqueo, §Ciclo de impedimentos.

## Árbol de decisión (cómo usar esta skill)

```
Algo falló
   │
   ├─ ¿Es SOLO un Target/selector que cambió? (NoSuchElement / timeout / 0 elementos)
   │     └─ SÍ → Sección 1 (AUTO-HEALING): reparar el Target
   │
   ├─ ¿Es un bloqueo puntual? (flujo, credenciales, datos, ambigüedad de CA,
   │   una Task que no hace lo que su nombre dice)
   │     └─ SÍ → Sección 2 (PROTOCOLO DE BLOQUEO): detener + preguntar
   │
   └─ ¿Es estructural? (afecta 2+ tests / no accionable por QA / setup-teardown
       / feature no implementado / no se resuelve en la sesión)
             └─ SÍ → Sección 3 (CICLO DE IMPEDIMENTOS): registrar IMP-XXX
```

> ✅ **Fuente única del criterio "estructural vs puntual"**: la **Sección 3** ("Criterio: cuándo registrar un IMP", 4 puntos). La Sección 2 (paso 7) la **referencia** en vez de duplicarla.

---

# SECCIÓN 1 — Auto-Healing de Targets (Serenity)

Cuando un test falla durante mantenimiento/regresión, puede ser SOLO que un **Target/selector** cambió (no la lógica). En ese caso se repara el Target.

## Flujo

### 1. Correr el test y leer el fallo
```bash
mvn clean verify
# o un feature puntual:  mvn clean verify -Dcucumber.filter.tags="@capability-login"
```

**Fallos que califican para auto-heal** (selector roto, no lógica):
- `org.openqa.selenium.NoSuchElementException`
- `TimeoutException` esperando un elemento
- El Serenity report muestra el step fallando en la interacción con un Target

**Fallos que NO califican** (no es selector):
- Assertion de negocio fallida (el valor esperado cambió → ¿cambió la regla?)
- El flujo cambió (un paso nuevo intermedio)
- Varios tests de capabilities distintas fallan (cambio global)

### 2. Identificar el Target que falló
- El **Serenity report** (`target/site/serenity/index.html`) muestra el step que falló + screenshot (con `take.screenshots = FOR_FAILURES`).
- Ubicar el `Target` en el package de la capability:
```
NoSuchElementException: Unable to locate element: #login-btn
→ Target BOTON_INGRESAR = Target.the("botón Ingresar").locatedBy("#login-btn");
```
<!-- EJEMPLO: el error real de tu runner + el Target concreto que falló -->

### 3. Encontrar el nuevo selector (DevTools — ver skill serenity-exploration)
1. Abrir la app en el navegador, en la pantalla del fallo.
2. Inspeccionar (F12) el elemento; encontrar el selector nuevo.
3. **Validarlo en la consola** (`document.querySelector(...)` / `$x("//...")`) antes de codearlo.

### 4. Validar que es el candidato correcto
- [ ] Mismo elemento funcional (mismo botón/campo/link).
- [ ] Misma capability/pantalla.
- [ ] El label del Target sigue describiendo lo mismo.
- [ ] Un solo candidato claro (sin ambigüedad).
- [ ] El flujo no cambió (los steps antes/después son los mismos).

Si alguno falla → NO auto-heal, escalar a Sección 2 (bloqueo).

### 5. Proponer el cambio al usuario

```
"El scenario '<descripción>' falló: el Target 'botón Ingresar' ya no resuelve.

SELECTOR ANTERIOR:  Target.the("botón Ingresar").locatedBy("#login-btn")
ELEMENTO NO ENCONTRADO. En DevTools encontré:
SELECTOR NUEVO:     Target.the("botón Ingresar").locatedBy("#btn-login")

¿Actualizar el Target con este nuevo selector?"
```
Opciones: Sí actualizar / No investigar más / El elemento ya no existe (funcionalidad cambió).

### 6. Actualizar el Target (si el usuario aprueba)
```java
// ANTES
public static final Target BOTON_INGRESAR = Target.the("botón Ingresar").locatedBy("#login-btn");

// DESPUÉS (con comentario del cambio)
// Actualizado YYYY-MM-DD: el id del botón cambió de #login-btn a #btn-login
public static final Target BOTON_INGRESAR = Target.the("botón Ingresar").locatedBy("#btn-login");
```
El **label** del Target NO cambia (es legible, para el report); solo el selector.

### 7. Documentar y re-ejecutar
- Entrada en `docs/lecciones-aprendidas.md` (selector cambió, fecha, capability).
- `mvn clean verify` → confirmar verde en el report.
- Si falla de nuevo NO era solo el selector → escalar a Sección 2.

## Límites del auto-healing
- **>3 Targets fallan en la misma capability** → refactor grande, análisis manual.
- **Tests de capabilities distintas fallan** → cambio global de UI.
- **El elemento no existe en DevTools** → funcionalidad removida.
- **2+ candidatos** → ambigüedad, decisión del usuario.
- **Falla en assertion, no en el Target** → cambió la regla de negocio.

En estos casos: documentar, preguntar, NO adivinar.

# SECCIÓN 2 — Protocolo de Bloqueo Durante Automatización

Si en **CUALQUIER momento** encuentro:

- ❌ Un locator que no existe o cambió
- ❌ Un flujo que no funciona como se describió
- ❌ Credenciales que no funcionan
- ❌ Datos de test que no cumplen validaciones
- ❌ Timeouts o errores inesperados
- ❌ Ambigüedad en los criterios de aceptación
- ❌ Diferencias entre lo esperado y lo real (snapshots, comportamiento UI)
- ❌ Una Task/Question que NO hace lo que su nombre sugiere

## DEBO:

1. **DETENER** la automatización inmediatamente
2. **NO adivinar**, NO inventar soluciones, NO skipear validaciones
3. **DOCUMENTAR** el bloqueo:
   - Qué esperaba según la HU
   - Qué encontré en la realidad (código, UI, respuesta API)
   - En qué paso del proceso estoy
4. **USAR `AskUserQuestion`** con:
   - Descripción clara del problema
   - Contexto (URL, paso del flujo, elemento específico, línea de código)
   - Captura/snapshot si es relevante
   - Pregunta específica sobre cómo proceder
5. **ESPERAR** respuesta antes de continuar
6. **DESPUÉS DE RESOLVER**: Documentar en `docs/lecciones-aprendidas.md`:
   - Usar la plantilla del documento
   - Categorizar correctamente
   - Incluir la solución completa
   - Marcar qué documentos necesitan actualizarse
   - Actualizar estadísticas al final del documento
7. **SI EL BLOQUEO ES ESTRUCTURAL** → escalar a impedimento (`IMP-XXX`).
   - **Cuándo es estructural vs puntual**: aplicar el "Criterio: cuándo registrar un IMP" de la **Sección 3** (fuente única, 4 puntos). No se repite aquí para no duplicar.
   - Si cae en un `IMP-XXX` existente → actualizar ese IMP (Sección 3 → "Al descubrir impedimento").
   - Si es nuevo → crear `IMP-XXX+1` y marcar el `test.skip` con `// SKIP [IMP-XXX]: razón resumida` (Sección 3).
   - Diferencia con `lecciones-aprendidas.md`: lecciones = histórico de aprendizajes técnicos; impedimentos = lo que BLOQUEA tests HOY.

## Ejemplos de bloqueos comunes:

<!-- EJEMPLO: bloqueos reales de tu dominio. Reemplazá estos tres por casos concretos del proyecto cuando aparezcan -->

**Bloqueo 1** (una Task que no hace lo que la HU pide): "La Task `Submit.theForm()` hace click en 'Guardar' al final, pero la HU dice que debo validar que el botón esté deshabilitado si falta un campo. ¿Debo crear una Task nueva para este caso o modificar la existente?"

**Bloqueo 2** (texto UI no coincide con la HU): "La HU dice 'toast rojo: <texto esperado en la HU>', pero en el ambiente QA veo '<texto real observado>'. ¿Cuál es el texto correcto?"

**Bloqueo 3** (datos/usuario insuficiente): "El spec usa el usuario `<usuario>`, pero ese usuario no tiene <entidad> en el estado requerido en QA. ¿Qué usuario debo usar?"

---

# SECCIÓN 3 — Ciclo de vida de impedimentos (docs/impedimentos-bloqueos.md)

El documento `docs/impedimentos-bloqueos.md` es **vivo**: se actualiza con cada HU automatizada y con cada impedimento resuelto. Refleja lo que BLOQUEA tests HOY, no histórico.

## Criterio: cuándo registrar un IMP

Un bloqueo califica como impedimento (`IMP-XXX`) si cumple **alguno**:

1. Afecta a **2+ tests** (o tiene alta probabilidad de hacerlo en HUs futuras del mismo módulo).
2. **No es accionable por QA directamente** — depende de dev frontend, backend o DevOps.
3. Es **estructural** (setup/teardown, datos seed, feature no implementado), no un bug puntual en una Task o en un asserter.
4. **No se resolverá en la misma sesión** — requiere planificación o acción externa.

Si es bloqueo de 1 test, corregible en el momento, que NO se repetirá → solo lecciones-aprendidas.

## Al descubrir impedimento (durante automatización)

1. Buscar en `docs/impedimentos-bloqueos.md` palabras clave del bloqueo.
2. **Si cae en `IMP-XXX` existente**: añadir los specs/tests nuevos a la tabla "Tests bloqueados" del IMP. Actualizar conteo.
3. **Si es nuevo**: copiar plantilla, asignar siguiente ID libre, completar todos los campos. Actualizar el "Índice de impedimentos abiertos".
4. **En el `test.skip`**: el comentario empieza con `// SKIP [IMP-XXX]: razón resumida.`

## Al resolver un impedimento

1. Confirmar que todos los tests del IMP pasan sin `.skip`.
2. Remover `.skip` y tag `[IMP-XXX]` de los comentarios.
3. Mover la sección del IMP al `## Histórico de resueltos` del documento:
   - Cambiar `🔴 Abierto` → `🟢 Resuelto`.
   - Añadir `**Resuelto**: YYYY-MM-DD`.
   - Añadir sub-sección `### Cómo se resolvió` con nota breve.
4. Quitar el IMP del "Índice de impedimentos abiertos" (actualizar tabla y conteo).
5. **IDs NUNCA se reusan** — si `IMP-003` se resolvió, el próximo IMP nuevo es `IMP-009`, no `IMP-003`.
6. Si la solución introdujo patrón reusable → documentar en `lecciones-aprendidas.md`.
7. Actualizar `coverage-register.md` con nuevos estados (pasa/skip por spec).

## Cómo se ve un test skip con referencia a IMP

```typescript
test.skip('CA17: <descripción del CA bloqueado>', async () => {
  // SKIP [IMP-002]: <razón resumida: acción que dispara efecto real sin teardown,
  // dependencia externa, feature no implementado…>. Ver docs/impedimentos-bloqueos.md.
});
```

Así, cualquier QA que vea el test sabe inmediatamente a qué IMP referirse y qué se necesita.
