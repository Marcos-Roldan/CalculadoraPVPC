//Los precios, calcula y muestra el resultado

public class App {
    public static void main(String[] args) throws Exception {

        Entrada entrada = new Entrada();
        entrada.cargarCsv("agosto.csv");

        Factura f = new Calculadora().calcular(entrada, new Precios());

        System.out.print("Horas leídas: " + entrada.kwh.size());
        System.out.print("Consumo total: " + f.kwhTotal);
        System.out.print("Potencia: " + f.potencia);
        System.out.print("Energía: " + f.energia);
        System.out.print("Impuesto eléctrico: " + f.impuestoElectrico);
        System.out.print("Alquiler contador: " + f.alquiler);
        System.out.print("IVA: " +  f.iva);
        System.out.print("TOTAL: " + f.total);
    }
}