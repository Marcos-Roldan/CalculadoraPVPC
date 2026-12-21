# AGENTS.md — Calculadora de factura de la luz 

## Objetivo
Mantener y mejorar una aplicación de consola en Java que calcula la factura de luz mensual mediante un CSV y de los precios horarios obtenidos de la API de ESIOS.

## Entorno
- Lenguaje: Java. El proyecto está configurado en IntelliJ (JDK 24).
- Compilación directa desde el main (APP) del proyecto de IntelliJ.
- Datos de entrada: `consumo.csv` (consumo horario). Formato: todos los datos por hora de consumo.
- API externa: ESIOS/REE (`https://api.esios.ree.es/indicators/1001`) para precios PVPC horarios. Requiere token personal (`ESIOS_TOKEN` o entrada por consola).

## Estructura relevante
- `Calculadora/src/App.java`: punto de entrada, interacción por consola y salida del resultado.
- `Calculadora/src/Entrada.java`: carga del CSV y asociación de precios por hora.
- `Calculadora/src/ClienteESIOS.java`: petición HTTP a ESIOS y parseo de la respuesta JSON.
- `Calculadora/src/Precios.java`: valores por defecto de tarifas e impuestos.
- `Calculadora/src/Calculadora.java`: lógica de cálculo.
- `Calculadora/src/Factura.java`: resultado del cálculo.

## Cómo ejecutar
Desde IntelliJ, ejecutando `App.main`. O por consola (desde la raíz del proyecto), compilando las fuentes de `Calculadora/src` y ejecutando `App`, asegurando que el CSV esté accesible por la ruta indicada (por defecto `consumo.csv` en el directorio de trabajo).

Ejemplo (PowerShell, desde la raíz del proyecto):
```powershell
javac -d out Calculadora/src/*.java
java -cp out App
```

## Reglas de trabajo
- Mantener los cambios pequeños y coherentes con el estilo actual (código sencillo, clases cortas, sin frameworks).
- No añadir dependencias externas salvo que se pida explícitamente; el parseo JSON actual se hace con regex a propósito.
- No hardcodear el token de ESIOS en el código ni en ficheros versionados; usar `ESIOS_TOKEN` o entrada por consola.
- Si se modifica el cálculo, revisar que el desglose siga cuadrando: energía hora a hora, potencia por días, margen prorrateado (`días/365`), impuesto eléctrico sobre la base previa, IVA sobre la base imponible final.
- Si se cambia el formato del CSV o el indicador/zona de ESIOS, actualizar también `CONTEXT.md` y este archivo.
- Ante dudas o contradicciones entre la documentación y el código, preguntar antes de asumir y dejar constancia del cambio.

## Permisos / límites
- Puede leer y modificar el código fuente de `Calculadora/src/` y la documentación (`README.md`, `CONTEXT.md`, `AGENTS.md`).
- Puede leer `consumo.csv` como dato de prueba.
- No debe exponer ni registrar tokens/credenciales. No debe modificar `out/` salvo para compilación local.