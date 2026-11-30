package Modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Registro de ingreso de un socio al gimnasio.
 */
public class M_Asistencia {

    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String dni;
    private String socio;
    private LocalDateTime fechaHora;
    private String resultado;   // PERMITIDO / DENEGADO

    public M_Asistencia(String dni, String socio, LocalDateTime fechaHora, String resultado) {
        this.dni = dni;
        this.socio = socio;
        this.fechaHora = fechaHora;
        this.resultado = resultado;
    }

    public String toArchivo() {
        return dni + ";" + socio + ";" + fechaHora + ";" + resultado;
    }

    public static M_Asistencia desdeArchivo(String linea) {
        String[] d = linea.split(";");
        return new M_Asistencia(d[0], d[1], LocalDateTime.parse(d[2]), d[3]);
    }

    public String getDni() { return dni; }
    public String getSocio() { return socio; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getFechaHoraTexto() { return fechaHora.format(FORMATO); }
    public String getResultado() { return resultado; }
}
