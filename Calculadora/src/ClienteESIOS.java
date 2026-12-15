import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ClienteESIOS {
    static final String URL_BASE = "https://api.esios.ree.es/indicators/";
    static final int INDICADOR_PVPC_2_0TD = 1001; // Término de energía activa PVPC 2.0TD (€/MWh)
    static final int GEO_PENINSULA = 8741;        // 8742 Canarias, 8743 Baleares, 8744 Ceuta, 8745 Melilla
    static final ZoneId MADRID = ZoneId.of("Europe/Madrid");

    private final String token;

    public ClienteESIOS(String token) {
        this.token = token;
    }

    // Devuelve el precio de cada hora del mes en €/kWh (ESIOS lo da en €/MWh), indexado por instante
    public Map<Instant, Double> preciosMes(YearMonth mes) throws Exception {
        String inicio = codificar(mes.atDay(1).atStartOfDay(MADRID));
        String fin = codificar(mes.atEndOfMonth().atTime(23, 59, 59).atZone(MADRID));

        String url = URL_BASE + INDICADOR_PVPC_2_0TD
                + "?start_date=" + inicio
                + "&end_date=" + fin
                + "&time_trunc=hour";

        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .header("Accept", "application/json; application/vnd.esios-api-v1+json")
                .header("Content-Type", "application/json")
                .header("x-api-key", token) // el token personal de ESIOS
                .GET()
                .build();

        HttpResponse<String> respuesta = HttpClient.newHttpClient()
                .send(peticion, HttpResponse.BodyHandlers.ofString());

        if (respuesta.statusCode() != 200) {
            throw new RuntimeException("ESIOS devolvió HTTP " + respuesta.statusCode() + ": " + respuesta.body());
        }
        return extraerPrecios(respuesta.body());
    }

    private static String codificar(ZonedDateTime fecha) {
        return URLEncoder.encode(fecha.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), StandardCharsets.UTF_8);
    }

    // Sin librerías externas: buscamos cada objeto {...} que tenga "value" y "datetime" y sea de la Península
    static Map<Instant, Double> extraerPrecios(String json) {
        Map<Instant, Double> precios = new HashMap<>();
        Matcher objeto = Pattern.compile("\\{[^{}]*\\}").matcher(json);
        Pattern valor = Pattern.compile("\"value\"\\s*:\\s*(-?[0-9.eE+-]+)");
        Pattern fecha = Pattern.compile("\"datetime\"\\s*:\\s*\"([^\"]+)\"");
        Pattern geo = Pattern.compile("\"geo_id\"\\s*:\\s*" + GEO_PENINSULA + "\\b");
        while (objeto.find()) {
            String o = objeto.group();
            Matcher v = valor.matcher(o);
            Matcher d = fecha.matcher(o);
            if (v.find() && d.find() && geo.matcher(o).find()) {
                Instant hora = OffsetDateTime.parse(d.group(1)).toInstant();
                precios.put(hora, Double.parseDouble(v.group(1)) / 1000.0); // €/MWh -> €/kWh
            }
        }
        return precios;
    }
}