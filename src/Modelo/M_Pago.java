package Modelo;

import java.time.LocalDate;

/**
 * Pago de una membresía (boleta de venta).
 */
public class M_Pago {

    private String nroBoleta;
    private String dni;
    private String socio;
    private String plan;
    private double monto;
    private String metodo;     // Efectivo, Yape, Tarjeta
    private LocalDate fecha;

    public M_Pago(String nroBoleta, String dni, String socio, String plan, double monto,
            String metodo, LocalDate fecha) {
        this.nroBoleta = nroBoleta;
        this.dni = dni;
        this.socio = socio;
        this.plan = plan;
        this.monto = monto;
        this.metodo = metodo;
        this.fecha = fecha;
    }

    public String toArchivo() {
        return nroBoleta + ";" + dni + ";" + socio + ";" + plan + ";" + monto + ";" + metodo + ";" + fecha;
    }

    public static M_Pago desdeArchivo(String linea) {
        String[] d = linea.split(";");
        return new M_Pago(d[0], d[1], d[2], d[3], Double.parseDouble(d[4]), d[5], LocalDate.parse(d[6]));
    }

    public String getNroBoleta() { return nroBoleta; }
    public String getDni() { return dni; }
    public String getSocio() { return socio; }
    public String getPlan() { return plan; }
    public double getMonto() { return monto; }
    public String getMetodo() { return metodo; }
    public LocalDate getFecha() { return fecha; }
}
