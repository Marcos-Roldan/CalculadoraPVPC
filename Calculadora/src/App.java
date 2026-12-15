//Pide los datos, calcula y muestra el resultado

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class App {

    // Pide un número. Si pulsas Enter se queda el valor por defecto. Acepta 3,45 o 3.45
    static double pedir(Scanner sc, String texto, double defecto) {
        while (true) {
            System.out.print(texto + " [" + formato(defecto) + "]: ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) return defecto;
            try {
                return Double.parseDouble(s.replace(",", "."));
            } catch (NumberFormatException ex) {
                System.out.println("  Eso no es un número, prueba otra vez.");
            }
        }
    }

    static String formato(double v) {
        return BigDecimal.valueOf(v).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        Precios p = new Precios();          // de aquí salen los valores por defecto
        Entrada entrada = new Entrada();

        System.out.println("=== Calculadora de factura de la luz (PVPC) ===");

        System.out.print("Ruta del CSV de consumo [consumo.csv]: ");
        String archivo = sc.nextLine().trim();
        if (archivo.isEmpty()) archivo = "consumo.csv";

        String token = System.getenv("ESIOS_TOKEN"); //Si ya está en el entorno no hace falta pedirlo
        if (token == null || token.isBlank()) {
            System.out.print("Token de ESIOS: ");
            token = sc.nextLine().trim();
        }

        System.out.println("--- Datos del contrato ---");
        entrada.kw = pedir(sc, "Potencia contratada (kW)", entrada.kw);
        p.eurKwDia = pedir(sc, "Precio de la potencia (€/kW y día)", p.eurKwDia);
        p.alquilerContador = pedir(sc, "Alquiler del contador (€ al mes)", p.alquilerContador);

        System.out.println("--- Impuestos ---");
        p.impuestoElectrico = pedir(sc, "Impuesto eléctrico (%)", p.impuestoElectrico * 100) / 100;
        p.iva = pedir(sc, "IVA (%)", p.iva * 100) / 100;

        entrada.cargarCsv(archivo);
        System.out.println("Mes detectado: " + entrada.mes + " (" + entrada.dias + " días)");
        entrada.cargarPreciosEsios(token);

        Factura f = new Calculadora().calcular(entrada, p);

        System.out.println();
        System.out.println("=== FACTURA " + entrada.mes + " ===");
        System.out.printf("Horas leídas: %d%n", entrada.kwh.size());
        System.out.printf("Consumo total: %.2f kWh%n", f.kwhTotal);
        System.out.printf("Potencia: %.2f €%n", f.potencia);
        System.out.printf("Energía: %.2f €%n", f.energia);
        System.out.printf("Impuesto eléctrico: %.2f €%n", f.impuestoElectrico);
        System.out.printf("Alquiler contador: %.2f €%n", f.alquiler);
        System.out.printf("IVA: %.2f €%n", f.iva);
        System.out.printf("TOTAL: %.2f €%n", f.total);
    }
}