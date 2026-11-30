package Modelo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Clase controladora del sistema. Centraliza las estructuras de datos
 * y la persistencia en archivos de texto (.txt).
 *
 *  - ListaEnlazada<M_Socio>      : padrón de socios (orden de registro)
 *  - ArbolSocios (ABB por DNI)   : búsqueda rápida en recepción
 *  - ColaIngreso<M_Socio>        : fila de socios esperando ingresar
 *  - ListaEnlazada<M_Pago>       : pagos / boletas emitidas
 *  - ListaEnlazada<M_Asistencia> : registro de ingresos
 *  - PilaHistorial<String>       : últimas operaciones realizadas
 */
public class M_Gimnasio {

    public static final String CARPETA = "data";
    public static final String ARCH_SOCIOS = CARPETA + "/socios.txt";
    public static final String ARCH_PAGOS = CARPETA + "/pagos.txt";
    public static final String ARCH_ASISTENCIAS = CARPETA + "/asistencias.txt";
    public static final String ARCH_USUARIOS = CARPETA + "/usuarios.txt";

    private static final ListaEnlazada<M_Socio> socios = new ListaEnlazada<>();
    private static final ArbolSocios arbol = new ArbolSocios();
    private static final ColaIngreso<M_Socio> colaIngreso = new ColaIngreso<>();
    private static final ListaEnlazada<M_Pago> pagos = new ListaEnlazada<>();
    private static final ListaEnlazada<M_Asistencia> asistencias = new ListaEnlazada<>();
    private static final PilaHistorial<String> historial = new PilaHistorial<>();

    private static String usuarioActual = "";

    // ===================== CARGA INICIAL =====================
    public static void iniciar() {
        new File(CARPETA).mkdirs();
        if (!new File(ARCH_USUARIOS).exists()) {
            escribirLinea(ARCH_USUARIOS, "admin;admin123;Administrador", false);
            escribirLinea(ARCH_USUARIOS, "recepcion;recep123;Recepcionista", true);
        }
        if (!new File(ARCH_SOCIOS).exists()) {
            cargarDatosDemo();
        }
        cargarSocios();
        cargarPagos();
        cargarAsistencias();
    }

    private static void cargarSocios() {
        socios.limpiar();
        arbol.limpiar();
        for (String linea : leerArchivo(ARCH_SOCIOS)) {
            M_Socio s = M_Socio.desdeArchivo(linea);
            socios.agregar(s);
            arbol.insertar(s);
        }
    }

    private static void cargarPagos() {
        pagos.limpiar();
        for (String linea : leerArchivo(ARCH_PAGOS)) {
            pagos.agregar(M_Pago.desdeArchivo(linea));
        }
    }

    private static void cargarAsistencias() {
        asistencias.limpiar();
        for (String linea : leerArchivo(ARCH_ASISTENCIAS)) {
            asistencias.agregar(M_Asistencia.desdeArchivo(linea));
        }
    }

    // ===================== LOGIN =====================
    public static String validarLogin(String usuario, String clave) {
        for (String linea : leerArchivo(ARCH_USUARIOS)) {
            String[] d = linea.split(";");
            if (d[0].equals(usuario) && d[1].equals(clave)) {
                usuarioActual = usuario;
                registrarHistorial("Inicio de sesión de " + usuario);
                return d[2]; // rol
            }
        }
        return null;
    }

    // ===================== SOCIOS =====================
    public static String registrarSocio(M_Socio s) {
        if (!s.getDni().matches("\\d{8}")) {
            return "El DNI debe tener 8 dígitos.";
        }
        if (arbol.buscar(s.getDni()) != null) {
            return "Ya existe un socio con el DNI " + s.getDni() + ".";
        }
        socios.agregar(s);
        arbol.insertar(s);
        escribirLinea(ARCH_SOCIOS, s.toArchivo(), true);
        // Al registrarse, el socio paga su primera membresía
        M_Membresia plan = M_Membresia.buscarPlan(s.getPlan());
        registrarPago(s, plan, "Efectivo", false);
        registrarHistorial("Registro de socio " + s.getNombreCompleto());
        return null;
    }

    public static M_Socio buscarSocio(String dni) {
        return arbol.buscar(dni);
    }

    public static boolean eliminarSocio(String dni) {
        M_Socio s = arbol.buscar(dni);
        if (s == null) {
            return false;
        }
        socios.eliminar(s);
        arbol.eliminar(dni);
        guardarSocios();
        registrarHistorial("Eliminación de socio " + s.getNombreCompleto());
        return true;
    }

    public static void guardarSocios() {
        new File(ARCH_SOCIOS).delete();
        Nodo<M_Socio> actual = socios.getPrimero();
        while (actual != null) {
            escribirLinea(ARCH_SOCIOS, actual.getDato().toArchivo(), true);
            actual = actual.getSiguiente();
        }
    }

    // ===================== PAGOS / MEMBRESÍAS =====================
    public static M_Pago registrarPago(M_Socio s, M_Membresia plan, String metodo, boolean esRenovacion) {
        if (esRenovacion) {
            // Si la membresía sigue activa, se suma al vencimiento; si no, inicia hoy
            LocalDate base = s.membresiaActiva() ? s.getFechaVencimiento() : LocalDate.now();
            if (!s.membresiaActiva()) {
                s.setFechaInicio(LocalDate.now());
            }
            s.setFechaVencimiento(base.plusMonths(plan.getMeses()));
            s.setPlan(plan.getNombre());
            guardarSocios();
            registrarHistorial("Renovación " + plan.getNombre() + " de " + s.getNombreCompleto());
        }
        String boleta = String.format("B001-%06d", pagos.getTamanio() + 1);
        M_Pago p = new M_Pago(boleta, s.getDni(), s.getNombreCompleto(), plan.getNombre(),
                plan.getPrecio(), metodo, LocalDate.now());
        pagos.agregar(p);
        escribirLinea(ARCH_PAGOS, p.toArchivo(), true);
        return p;
    }

    public static double totalRecaudado() {
        double total = 0;
        Nodo<M_Pago> actual = pagos.getPrimero();
        while (actual != null) {
            total += actual.getDato().getMonto();
            actual = actual.getSiguiente();
        }
        return total;
    }

    public static double recaudadoPorPlan(String plan) {
        double total = 0;
        Nodo<M_Pago> actual = pagos.getPrimero();
        while (actual != null) {
            if (actual.getDato().getPlan().equals(plan)) {
                total += actual.getDato().getMonto();
            }
            actual = actual.getSiguiente();
        }
        return total;
    }

    // ===================== COLA DE INGRESO =====================
    public static String agregarACola(String dni) {
        M_Socio s = arbol.buscar(dni);
        if (s == null) {
            return "No existe un socio con DNI " + dni + ".";
        }
        colaIngreso.encolar(s);
        return null;
    }

    // Atiende al primero de la cola y valida su membresía
    public static M_Asistencia atenderSiguiente() {
        M_Socio s = colaIngreso.desencolar();
        if (s == null) {
            return null;
        }
        String resultado = s.membresiaActiva() ? "PERMITIDO" : "DENEGADO";
        M_Asistencia a = new M_Asistencia(s.getDni(), s.getNombreCompleto(), LocalDateTime.now(), resultado);
        asistencias.agregar(a);
        escribirLinea(ARCH_ASISTENCIAS, a.toArchivo(), true);
        registrarHistorial("Ingreso " + resultado.toLowerCase() + ": " + s.getNombreCompleto());
        return a;
    }

    public static int asistenciasDeHoy() {
        int c = 0;
        Nodo<M_Asistencia> actual = asistencias.getPrimero();
        while (actual != null) {
            M_Asistencia a = actual.getDato();
            if (a.getFechaHora().toLocalDate().equals(LocalDate.now()) && a.getResultado().equals("PERMITIDO")) {
                c++;
            }
            actual = actual.getSiguiente();
        }
        return c;
    }

    public static int sociosActivos() {
        int c = 0;
        Nodo<M_Socio> actual = socios.getPrimero();
        while (actual != null) {
            if (actual.getDato().membresiaActiva()) {
                c++;
            }
            actual = actual.getSiguiente();
        }
        return c;
    }

    // ===================== HISTORIAL (PILA) =====================
    public static void registrarHistorial(String accion) {
        String hora = LocalDateTime.now().format(M_Asistencia.FORMATO);
        historial.apilar("[" + hora + "] " + accion);
    }

    // ===================== ARCHIVOS =====================
    private static ListaEnlazada<String> leerArchivo(String ruta) {
        ListaEnlazada<String> lineas = new ListaEnlazada<>();
        File f = new File(ruta);
        if (!f.exists()) {
            return lineas;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    lineas.agregar(linea);
                }
            }
        } catch (IOException e) {
            System.out.println("Error al leer " + ruta + ": " + e.getMessage());
        }
        return lineas;
    }

    private static void escribirLinea(String ruta, String linea, boolean anexar) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ruta, anexar))) {
            pw.println(linea);
        } catch (IOException e) {
            System.out.println("Error al escribir " + ruta + ": " + e.getMessage());
        }
    }

    // Datos de ejemplo para la primera ejecución
    private static void cargarDatosDemo() {
        LocalDate hoy = LocalDate.now();
        String[][] demo = {
            {"72458136", "Carlos", "Ramírez Soto", "987654321", "carlos.rs@gmail.com", "Masculino", "Mensual", "-10"},
            {"70125874", "Lucía", "Fernández Paz", "956321478", "lucia.fp@gmail.com", "Femenino", "Trimestral", "-40"},
            {"46892315", "Jorge", "Huamán Quispe", "912457896", "jorge.hq@hotmail.com", "Masculino", "Mensual", "-28"},
            {"75321469", "Valeria", "Torres Rojas", "934125678", "vale.tr@gmail.com", "Femenino", "Anual", "-100"},
            {"48216957", "Miguel", "Castillo León", "945781236", "miguel.cl@gmail.com", "Masculino", "Mensual", "-35"},
            {"71598346", "Andrea", "Mendoza Ríos", "978451236", "andrea.mr@gmail.com", "Femenino", "Semestral", "-20"},
            {"43987125", "Diego", "Salazar Vega", "921478563", "diego.sv@outlook.com", "Masculino", "Trimestral", "-85"},
            {"76254318", "Camila", "Paredes Luna", "963258741", "cami.pl@gmail.com", "Femenino", "Mensual", "-3"}
        };
        int nro = 1;
        for (String[] d : demo) {
            M_Membresia plan = M_Membresia.buscarPlan(d[6]);
            LocalDate inicio = hoy.plusDays(Integer.parseInt(d[7]));
            M_Socio s = new M_Socio(d[0], d[1], d[2], d[3], d[4], d[5], d[6], inicio, inicio.plusMonths(plan.getMeses()));
            escribirLinea(ARCH_SOCIOS, s.toArchivo(), true);
            String boleta = String.format("B001-%06d", nro++);
            M_Pago p = new M_Pago(boleta, s.getDni(), s.getNombreCompleto(), plan.getNombre(),
                    plan.getPrecio(), nro % 2 == 0 ? "Yape" : "Efectivo", inicio);
            escribirLinea(ARCH_PAGOS, p.toArchivo(), true);
        }
    }

    // ===================== GETTERS =====================
    public static ListaEnlazada<M_Socio> getSocios() { return socios; }
    public static ArbolSocios getArbol() { return arbol; }
    public static ColaIngreso<M_Socio> getColaIngreso() { return colaIngreso; }
    public static ListaEnlazada<M_Pago> getPagos() { return pagos; }
    public static ListaEnlazada<M_Asistencia> getAsistencias() { return asistencias; }
    public static PilaHistorial<String> getHistorial() { return historial; }
    public static String getUsuarioActual() { return usuarioActual; }
}
