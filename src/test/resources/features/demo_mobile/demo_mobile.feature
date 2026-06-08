# language: es
@demo @mobile @requires-emulator
Característica: DEMO Mobile — login en una app Android (Screenplay + Appium)

  # ⚠️ ILUSTRATIVO — REQUIERE EMULADOR. Este escenario NO corre en `mvn clean verify`
  # por defecto: el runner excluye el tag @requires-emulator (necesita emulador
  # Android booteado + Appium server en :4723 + el APK instalado).
  #
  # Para ejecutarlo de verdad:
  #   1. Arrancar un emulador:  emulator -avd <tu-avd>   (y esperar boot_completed)
  #   2. Arrancar Appium:        appium   (con el driver uiautomator2 instalado)
  #   3. Tener el APK en ~/Downloads/2-sauceLabs.apk (o ajustar la capability).
  #   4. Quitar la exclusión de @requires-emulator en CucumberTestSuite.
  #
  # El código (Targets/Task/Question/glue) compila — solo la EJECUCIÓN necesita
  # el entorno mobile.

  Escenario: Login con credenciales bloqueadas muestra un error
    Dado que Sofía tiene la app instalada en el dispositivo
    Cuando intenta iniciar sesión con "locked_out_user" y "secret_sauce"
    Entonces ve un mensaje de error de login
