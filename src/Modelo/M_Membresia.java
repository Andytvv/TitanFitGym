package Modelo;

/**
 * Catálogo de planes de membresía que ofrece el gimnasio.
 */
public class M_Membresia {

    private final String nombre;
    private final int meses;
    private final double precio;

    // Arreglo estático con los planes disponibles
    public static final M_Membresia[] PLANES = {
        new M_Membresia("Mensual", 1, 120.00),
        new M_Membresia("Trimestral", 3, 320.00),
        new M_Membresia("Semestral", 6, 600.00),
        new M_Membresia("Anual", 12, 1100.00)
    };

    public M_Membresia(String nombre, int meses, double precio) {
        this.nombre = nombre;
        this.meses = meses;
        this.precio = precio;
    }

    // Búsqueda secuencial en el arreglo de planes
    public static M_Membresia buscarPlan(String nombre) {
        for (M_Membresia m : PLANES) {
            if (m.getNombre().equalsIgnoreCase(nombre)) {
                return m;
            }
        }
        return null;
    }

    public static String[] nombresPlanes() {
        String[] nombres = new String[PLANES.length];
        for (int i = 0; i < PLANES.length; i++) {
            nombres[i] = PLANES[i].getNombre();
        }
        return nombres;
    }

    public String getNombre() { return nombre; }
    public int getMeses() { return meses; }
    public double getPrecio() { return precio; }

    @Override
    public String toString() {
        return nombre + " - S/ " + String.format("%.2f", precio);
    }
}
