---
name: screenplay-mobile-authoring
description: Cómo automatizar apps móviles (Android/iOS) con Serenity + Appium vía el patrón Screenplay — Ability con el driver Appium, Tasks con Click/Enter (Click se traduce a tap nativo), Targets con locators móviles (accessibility id, id, uiautomator), Questions que leen la UI. Mismo patrón que UI web y API. Invocar al automatizar una HU sobre una app móvil.
---

# Autoría Mobile con Screenplay (Serenity + Appium)

> Mobile testing **con el mismo patrón Screenplay** que la UI web y el API. El actor maneja un driver Appium (vía `BrowseTheWeb` con un `AppiumDriver`, que es un `WebDriver`), ejecuta Tasks con interacciones (`Click`, `Enter`) sobre Targets con locators móviles, y responde Questions sobre la pantalla. La mecánica nativa la pone Appium + UiAutomator2 (Android) / XCUITest (iOS).
>
> ⚠️ **En Serenity NO existe una interacción `Tap` propia** — se usa `Click`, que el AppiumDriver traduce a tap nativo. Para gestos (swipe, long-press) se usa `PerformActions` (W3C Actions).

> 🔗 Convenciones del `.feature` + glue: `gherkin-screenplay-conventions` (igual). Screenplay de UI web: `screenplay-authoring`. API: `screenplay-rest-authoring`.

## Diferencias clave vs UI web

| Aspecto | Web | Mobile |
|---|---|---|
| Driver | ChromeDriver, etc. | `AppiumDriver` (apunta a un Appium server) |
| Ability | `BrowseTheWeb.with(webDriver)` | `BrowseTheWeb.with(appiumDriver)` — Appium**Driver es un WebDriver |
| Locators | css / xpath | `accessibility id`, `id` (resource-id), `-android uiautomator`, `xpath` |
| Interacciones | `Click`, `Enter` | `Click`, `Enter` (Serenity las soporta sobre el AppiumDriver; `Click` = tap nativo) |
| Config | `webdriver.driver` | capabilities Appium (platformName, deviceName, app, automationName) |

## Setup (capabilities)

Las capabilities Appium se definen en `serenity.conf` (bloque dedicado) o se construyen en el glue/setup. Lo mínimo para Android + UiAutomator2:
```
appium {
  hub = "http://127.0.0.1:4723"   # Appium server
}
# Capabilities (ejemplo Android):
#   platformName = Android
#   appium:automationName = UiAutomator2
#   appium:app = /ruta/a/tu-app.apk     (o appPackage + appActivity si ya está instalada)
#   appium:deviceName = emulator-5554
```
> Requiere: Appium server corriendo (`appium`), driver `uiautomator2` instalado, y un emulador/dispositivo conectado (`adb devices`).

## Patrones de código

### Ability — dar el driver Appium al actor (en el setup/glue)
```java
// AppiumDriver es un WebDriver → la Ability BrowseTheWeb lo acepta.
AppiumDriver driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), capabilities);
actor.can(BrowseTheWeb.with(driver));
```

### Target — locator móvil con label legible
```java
import static org.openqa.selenium.By.*;
import io.appium.java_client.AppiumBy;

public class LoginScreen {
    // accessibility id (el más estable en mobile):
    public static final Target USERNAME = Target.the("campo usuario")
            .located(AppiumBy.accessibilityId("username"));
    public static final Target PASSWORD = Target.the("campo contraseña")
            .located(AppiumBy.accessibilityId("password"));
    public static final Target LOGIN_BTN = Target.the("botón login")
            .located(AppiumBy.accessibilityId("login-button"));
    public static final Target ERROR = Target.the("mensaje de error")
            .located(AppiumBy.accessibilityId("generic-error-message"));
}
```

### Task — CANÓNICO: operación de negocio que compone interacciones móviles
```java
public class LogIn {
    public static Performable withCredentials(String user, String pass) {
        return Task.where("{0} inicia sesión como '" + user + "'",
                Enter.theValue(user).into(LoginScreen.USERNAME),
                Enter.theValue(pass).into(LoginScreen.PASSWORD),
                Click.on(LoginScreen.LOGIN_BTN)
        );
    }
}
```
Igual que en web: la Task **compone** interacciones (`Enter` + `Enter` + `Click`) sobre Targets nombrados. El "cómo" (el locator Appium) vive en el Target.

### Question — CANÓNICO: lee estado de la pantalla
```java
public class TheError {
    public static Question<String> message() {
        return actor -> Text.of(LoginScreen.ERROR).answeredBy(actor);
    }
}
```

### Consumir en el glue (delgado)
```java
actor.attemptsTo(LogIn.withCredentials("bob", "12345"));
actor.should(seeThat("el error", TheError.message(), containsString("not match")));
```

## Validaciones típicas mobile

- Elemento visible / texto correcto tras una acción.
- Navegación entre pantallas (la pantalla destino tiene su Target ancla).
- Estados: login OK → pantalla de productos; login inválido → mensaje de error.
- Gestos si aplica (swipe, scroll) — Serenity/Appium los soporta como interacciones.

## Reglas duras

- NO meter llamadas Appium crudas (`driver.findElement`) en el glue — viven en Tasks/Targets.
- Locators: preferir **accessibility id** > resource-id (`id`) > uiautomator > xpath frágil.
- NO hardcodear capabilities/rutas de APK — `serenity.conf` o config.
- Questions que LEEN la pantalla, no lógica suelta.
- El emulador/dispositivo y el Appium server son precondición de runtime (no del código): documentarlos en SETUP, no asumir que están vivos.
