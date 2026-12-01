//Los datos de tu factura: días, kW contratados

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Entrada {
    int dias = 31;
    double kw = 3.45;
    List<Double> kwh = new ArrayList<>(); //Creamos una lista vacia para guardar el consumo de cada hora
    List<Double> precio = new ArrayList<>(); //Creamos una lista vacia para guardar el precio PVPC

    public void cargarCsv(String archivo) throws Exception { //Recibimos el nombre del archivo que nos de el cliente
        List<String> lineas = Files.readAllLines(Path.of(archivo)); //Simplemente guardamos las lineas
        for (int i = 1; i < lineas.size(); i++) {
            String[] c = lineas.get(i).split(";"); //La corta por cada ; que aparezca
            kwh.add(Double.parseDouble(c[2].replace(",", "."))); //Lo guardamos cada dato en cada "Casilla"
            precio.add(Double.parseDouble(c[3].replace(",", ".")));
        }
    }
}