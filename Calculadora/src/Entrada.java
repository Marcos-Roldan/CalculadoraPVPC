//Los datos de tu factura: días, kW contratados, consumo (CSV) y precios (ESIOS)

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Entrada {
    int dias = 31;
    double kwP1 = 3.45; //Potencia punta
    double kwP2 = 3.45; //Potencia valle
    YearMonth mes; //El mes se saca solo de la primera fecha del CSV
    List<OffsetDateTime> horas = new ArrayList<>(); //La fecha y hora de cada consumo
    List<Double> kwh = new ArrayList<>(); //Creamos una lista vacia para guardar el consumo de cada hora
    List<Double> precio = new ArrayList<>(); //Creamos una lista vacia para guardar el precio PVPC

    // CSV con cabecera: fecha_hora,consumo_kwh   (ej: 2026-01-01T00:00:00+01:00,0.21)
    public void cargarCsv(String archivo) throws Exception {
        List<String> lineas = Files.readAllLines(Path.of(archivo));
        String separador = lineas.get(0).contains(";") ? ";" : ","; //Vale con , o con ;
        for (int i = 1; i < lineas.size(); i++) {
            if (lineas.get(i).isBlank()) continue;
            String[] c = lineas.get(i).split(separador);
            horas.add(OffsetDateTime.parse(c[0].trim()));
            kwh.add(Double.parseDouble(c[1].trim().replace(",", ".")));
        }
        if (horas.isEmpty()) throw new IllegalStateException("El CSV no tiene datos");
        mes = YearMonth.from(horas.get(0));
        dias = mes.lengthOfMonth();
    }

    public void cargarPreciosEsios(String token) throws Exception { //El precio viene de la API
        asignarPrecios(new ClienteESIOS(token).preciosMes(mes));
    }

    // Emparejamos cada hora del CSV con su precio de ESIOS
    void asignarPrecios(Map<Instant, Double> precios) {
        precio = new ArrayList<>();
        for (OffsetDateTime h : horas) {
            Double p = precios.get(h.toInstant());
            if (p == null) {
                throw new IllegalStateException("ESIOS no tiene precio para " + h + " (recibidos: " + precios.size() + ")");
            }
            precio.add(p);
        }
    }
}