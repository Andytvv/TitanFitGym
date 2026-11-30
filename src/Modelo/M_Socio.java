package Modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Representa a un socio (cliente) del gimnasio Titan Fit Gym.
 */
public class M_Socio {

    private String dni;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;
    private String genero;
    private String plan;              // Mensual, Trimestral, Semestral, Anual
    private LocalDate fechaInicio;
    private LocalDate fechaVencimiento;

    public M_Socio() {
    }

    public M_Socio(String dni, String nombres, String apellidos, String telefono, String correo,
            String genero, String plan, LocalDate fechaInicio, LocalDate fechaVencimiento) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
        this.genero = genero;
        this.plan = plan;
        this.fechaInicio = fechaInicio;
        this.fechaVencimiento = fechaVencimiento;
    }

    // Una membresía está activa si su fecha de vencimiento no ha pasado
    public boolean membresiaActiva() {
        return fechaVencimiento != null && !LocalDate.now().isAfter(fechaVencimiento);
    }

    public long diasRestantes() {
        if (fechaVencimiento == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    public String getEstado() {
        if (!membresiaActiva()) {
            return "VENCIDO";
        }
        return diasRestantes() <= 5 ? "POR VENCER" : "ACTIVO";
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    // Convierte el objeto en una línea para el archivo socios.txt
    public String toArchivo() {
        return dni + ";" + nombres + ";" + apellidos + ";" + telefono + ";" + correo + ";"
                + genero + ";" + plan + ";" + fechaInicio + ";" + fechaVencimiento;
    }

    // Reconstruye un socio a partir de una línea del archivo
    public static M_Socio desdeArchivo(String linea) {
        String[] d = linea.split(";");
        return new M_Socio(d[0], d[1], d[2], d[3], d[4], d[5], d[6],
                LocalDate.parse(d[7]), LocalDate.parse(d[8]));
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof M_Socio)) {
            return false;
        }
        return dni.equals(((M_Socio) obj).getDni());
    }

    @Override
    public int hashCode() {
        return dni.hashCode();
    }

    @Override
    public String toString() {
        return dni + " - " + getNombreCompleto();
    }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getPlan() { return plan; }
    public void setPlan(String plan) { this.plan = plan; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
}
