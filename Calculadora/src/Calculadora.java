//Las cuentas

public class Calculadora {
    public Factura calcular(Entrada e, Precios p) {
        Factura f = new Factura();

        // Energía: hora a hora
        for (int i = 0; i < e.kwh.size(); i++) {
            f.energia += e.kwh.get(i) * e.precio.get(i);
            f.kwhTotal += e.kwh.get(i);
        }

        f.potencia = e.kw * p.eurKwDia * e.dias;
        f.impuestoElectrico = (f.potencia + f.energia) * p.impuestoElectrico;
        f.alquiler = p.alquilerContador;
        f.baseImponible = f.potencia + f.energia + f.impuestoElectrico + f.alquiler;
        f.iva = f.baseImponible * p.iva;
        f.total = f.baseImponible + f.iva;
        return f;
    }
}