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
        return BigDecimal.valueOf(v).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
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
        entrada.kwP1 = pedir(sc, "Potencia punta P1 (kW)", entrada.kwP1);
        entrada.kwP2 = pedir(sc, "Potencia valle P2 (kW)", entrada.kwP2);
        p.eurKwDiaP1 = pedir(sc, "Precio potencia punta (€/kW y día)", p.eurKwDiaP1);
        p.eurKwDiaP2 = pedir(sc, "Precio potencia valle (€/kW y día)", p.eurKwDiaP2);
        p.margenKwAnio = pedir(sc, "Margen de comercialización (€/kW y año)", p.margenKwAnio);
        p.bonoSocialDia = pedir(sc, "Bono social (€ al día)", p.bonoSocialDia);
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
        System.out.printf("Potencia punta (P1): %.2f €%n", f.potenciaP1);
        System.out.printf("Potencia valle (P2): %.2f €%n", f.potenciaP2);
        System.out.printf("Margen de comercialización: %.2f €%n", f.margen);
        System.out.printf("Energía: %.2f €%n", f.energia);
        System.out.printf("Bono social: %.2f €%n", f.bonoSocial);
        System.out.printf("Impuesto eléctrico: %.2f €%n", f.impuestoElectrico);
        System.out.printf("Alquiler contador: %.2f €%n", f.alquiler);
        System.out.printf("IVA: %.2f €%n", f.iva);
        System.out.printf("TOTAL: %.2f €%n", f.total);
    }
}