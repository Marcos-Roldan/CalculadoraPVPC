//Las cuentas

public class Calculadora {
    public Factura calcular(Entrada e, Precios p) {
        Factura f = new Factura();

        // Energía: hora a hora
        for (int i = 0; i < e.kwh.size(); i++) {
            f.energia += e.kwh.get(i) * e.precio.get(i);
            f.kwhTotal += e.kwh.get(i);
        }

        f.potenciaP1 = e.kwP1 * p.eurKwDiaP1 * e.dias;
        f.potenciaP2 = e.kwP2 * p.eurKwDiaP2 * e.dias;
        f.margen = e.kwP1 * p.margenKwAnio * e.dias / 365.0; // proporcional a los días
        f.bonoSocial = p.bonoSocialDia * e.dias;

        // El impuesto eléctrico se aplica sobre la suma de todo lo anterior
        f.impuestoElectrico = (f.potenciaP1 + f.potenciaP2 + f.margen + f.energia + f.bonoSocial) * p.impuestoElectrico;
        f.alquiler = p.alquilerContador;

        f.baseImponible = f.potenciaP1 + f.potenciaP2 + f.margen + f.energia + f.bonoSocial
                + f.impuestoElectrico + f.alquiler;
        f.iva = f.baseImponible * p.iva;
        f.total = f.baseImponible + f.iva;
        return f;
    }
}