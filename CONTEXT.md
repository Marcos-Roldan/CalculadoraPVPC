# CONTEXT — Calculadora de factura de la luz (PVPC)

## Qué es
Aplicación de consola en Java que calcula el importe de una factura eléctrica de tarifa PVPC 2.0TD para un mes completo. Parte de un CSV con el consumo horario y obtiene los precios horarios reales desde la API pública de ESIOS (REE).

## Cómo funciona
1. `App` (main) pide por consola:
   - Ruta del CSV de consumo (por defecto `consumo.csv`).
   - Token de ESIOS (si no está definido en la variable de entorno `ESIOS_TOKEN`).
   - Datos del contrato (potencia P1/P2) y parámetros de precio/impuestos. Todos tienen valor por defecto (los de `Entrada` y `Precios`) y se aceptan pulsando Enter.
2. `Entrada.cargarCsv(archivo)` lee el CSV (`fecha_hora,consumo_kwh`, separador `,` o `;`). Cada fila guarda una hora (`OffsetDateTime`) y su consumo en kWh. El mes y el número de días se deducen de la primera fecha del CSV.
3. `Entrada.cargarPreciosEsios(token)` crea un `ClienteESIOS` y pide los precios del mes detectado.
4. `ClienteESIOS.preciosMes(mes)` consulta el indicador `1001` (término de energía PVPC 2.0TD), zona Península (`geo_id=8741`), tramo horario, en `https://api.esios.ree.es/indicators/`. La API devuelve precios en €/MWh; el cliente los convierte a €/kWh. El JSON se parsea con expresiones regulares (sin librerías externas).
5. `Entrada.asignarPrecios(...)` empareja cada hora del CSV con su precio por `Instant`. Si falta el precio de alguna hora, lanza un error.
6. `Calculadora.calcular(entrada, precios)` calcula el desglose y devuelve una `Factura`.
7. `App` imprime por pantalla el desglose y el total.

## Cálculo
- **Energía**: suma hora a hora de `kwh_i * precio_hora_i` (€/kWh). También acumula el consumo total.
- **Potencia punta (P1)**: `kW_P1 * eurKwDiaP1 * días`.
- **Potencia valle (P2)**: `kW_P2 * eurKwDiaP2 * días`.
- **Margen de comercialización**: `kW_P1 * margenKwAnio * días / 365` (prorrateado por días).
- **Bono social**: `bonoSocialDia * días`.
- **Impuesto eléctrico**: `(potenciaP1 + potenciaP2 + margen + energía + bonoSocial) * impuestoElectrico`.
- **Alquiler contador**: cuota mensual fija.
- **Base imponible**: potenciaP1 + potenciaP2 + margen + energía + bonoSocial + impuestoElectrico + alquiler.
- **IVA**: `baseImponible * iva`.
- **Total**: `baseImponible + iva`.

## Estructura del proyecto
```
Sostenibilidad_Factura_Luz_Calculadora/
├── consumo.csv                  # Ejemplo de consumo horario (enero 2026)
├── README.md
├── CONTEXT.md
├── AGENTS.md
├── Calculadora/
│   └── src/
│       ├── App.java             # Punto de entrada: pide datos, orquesta y muestra la factura
│       ├── Entrada.java         # Carga el CSV y los precios ESIOS; datos del contrato/mes
│       ├── ClienteESIOS.java    # Cliente HTTP a la API de ESIOS (indicador 1001)
│       ├── Precios.java         # Tarifas e impuestos por defecto
│       ├── Calculadora.java     # Lógica de cálculo de la factura
│       └── Factura.java         # Estructura con el resultado del cálculo
└── out/                         # Salida compilada (IntelliJ)
```

## Formato del CSV de consumo
Cabecera y una fila por hora:
```csv
fecha_hora,consumo_kwh
2026-01-01T00:00:00+01:00,0.21
2026-01-01T01:00:00+01:00,0.16
```
- `fecha_hora`: fecha/hora en ISO-8601 con offset (parseada con `OffsetDateTime`).
- `consumo_kwh`: consumo de esa hora en kWh (admite `.` o `,` como decimal).
- Separador admitido: coma (`,`) o punto y coma (`;`).

## Requisitos
- Java 11 o superior (usa `java.net.http.HttpClient`). El proyecto IntelliJ incluye configuración para JDK 24.
- Sin dependencias externas.
- Token personal de la API de ESIOS (REE). Puede pasarse por la variable de entorno `ESIOS_TOKEN` o introducirse por consola.
- Conexión a Internet para consultar los precios horarios.

## Notas y limitaciones conocidas
- El indicador (`1001`, PVPC 2.0TD) y la zona geográfica (`8741`, Península) están fijos en `ClienteESIOS`.
- El margen de comercialización se calcula sobre la potencia P1 y se prorratea por los días del mes (`días/365`).
- Si la API no devuelve precio para alguna hora presente en el CSV, el programa se detiene con un error indicando la hora y el número de precios recibidos.
- Las clases del modelo (`Factura`, `Entrada`, `Precios`) usan campos con visibilidad de paquete, sin getters/setters.
- El proyecto contiene una carpeta `Calculadora/` anidada con su propio `.iml` (estructura generada por IntelliJ); la raíz también tiene `.iml` y `out/`.
