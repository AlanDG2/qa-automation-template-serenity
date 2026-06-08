# Mitad A — Trazabilidad con el plugin nativo de Serenity (Jira)

> Esta mitad NO requiere código: es configuración + tags. Linkea cada scenario a su ticket Jira y genera links bidireccionales en el Serenity report. Lo que el plugin nativo **sí** hace bien.

## Qué da el plugin nativo

1. **Link test → ticket** vía el tag Gherkin `@issue:ABC-123` sobre el scenario → links clicables a Jira en el report.
2. **Push de comentario al ticket** (opcional, solo con `serenity.public.url` seteado) con un link al report publicado.
3. **Transiciones de estado** (opcional, frágil) con `serenity.jira.workflow.active=true`.

## Qué NO hace (por eso existe la Mitad B)

- NO crea Test Executions en Xray con status por run → eso es el importador Cucumber-JSON (`import-to-xray.example.mjs`).
- NO adjunta evidencia por run → el `attachEvidencePerRun()` del importador (criterio DoD 8).
- NO gestiona Defects ni dedup de Tests.

## Configuración

### 1. Dependencias Maven (pom.xml)
```xml
<dependency>
    <groupId>net.serenity-bdd</groupId>
    <artifactId>serenity-jira-requirements-provider</artifactId>
    <scope>test</scope>
</dependency>
```
> ⚠️ Confirmá el groupId/artifactId actual en Maven Central — históricamente aparece como `net.serenity.plugins.jira` y `net.serenity-bdd.plugins.jira` según la versión.

### 2. Config en `serenity.properties` (raíz del proyecto)
```properties
jira.url=https://tu-dominio.atlassian.net
jira.project=ABC
jira.username=tu@correo.com
jira.password=TU_API_TOKEN
# Opcional: habilita el push de comentario al ticket con link al report
# serenity.public.url=https://tu-ci/serenity/report
# Opcional (frágil): transiciones de estado según resultado
# serenity.jira.workflow.active=true
```
> Las credenciales acá son sensibles. Si el proyecto las quiere fuera del archivo versionado, usar variables de entorno / `.env` y NO commitear `serenity.properties` con credenciales reales.

### 3. Tag en el `.feature`
```gherkin
@issue:ABC-123
Escenario: Ingreso con credenciales válidas
  ...
```

## Resultado

Tras `mvn clean verify`, el Serenity report muestra cada scenario con su link a Jira, y (si `serenity.public.url` está) Jira recibe un comentario con link al report. La trazabilidad CA→test queda cubierta sin escribir código.
