# AGENTS.md — Calculadora de factura de la luz 

## Objetivo
Mantener y mejorar una aplicación de consola en Java que calcula la factura de luz mensual mediante un CSV y de los precios horarios obtenidos de la API de ESIOS.

## Entorno
- Lenguaje: Java. El proyecto está configurado en IntelliJ (JDK 24).
- Compilación directa desde el main (APP) del proyecto de IntelliJ.
- Datos de entrada: `consumo.csv` (consumo horario). Formato: todos los datos por hora de consumo.
- API externa: ESIOS para precios PVPC horarios. Necesitamos token personal (`ESIOS_TOKEN=TokenQueTengas`cada token es distinto para cada uno, en la configuración de la conexión).

## Estructura relevante
- `Calculadora/src/App.java`: main donde te pregunta los datos y saca los resultados en base a los datos puestos por el usuario.
- `Calculadora/src/Entrada.java`: carga del CSV y lo asocio a los precios por hora.
- `Calculadora/src/ClienteESIOS.java`: petición HTTP a ESIOS (TOKEN que necesitamos) y interpretación de la respuesta JSON.
- `Calculadora/src/Precios.java`: valores por defecto de tarifas e impuestos.
- `Calculadora/src/Calculadora.java`: lógica de cálculo.
- `Calculadora/src/Factura.java`: resultado del cálculo.

## Cómo ejecutar
Desde IntelliJ, ejecutando `App.main`.

## Reglas de trabajo
- Mantener los cambios pequeños y coherentes con el estilo actual (código sencillo, clases cortas).
- No añadir dependencias externas salvo que se pida explícitamente.
- Usar `ESIOS_TOKEN` o entrada por consola.
- Si se modifica el cálculo, revisar que el desglose siga cuadrando: energía hora a hora, potencia por días, impuesto eléctrico, IVA, ...
- Si se cambia el formato del CSV o el indicador de ESIOS, actualizar también `CONTEXT.md` y este archivo.
- Ante dudas o contradicciones entre la documentación y el código, preguntar por el cambio que se haya hecho.

## Permisos 
- Puede leer y modificar el código de `Calculadora/src/` y la documentación (`README.md`, `CONTEXT.md`, `AGENTS.md`).
- Puede leer `consumo.csv` como dato de prueba.
- No debe exponer ni registrar tokens/credenciales. No debe modificar `out/` salvo para compilación local.