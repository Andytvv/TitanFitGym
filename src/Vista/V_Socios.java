package Vista;

import Modelo.M_Gimnasio;
import Modelo.M_Membresia;
import Modelo.M_Socio;
import Modelo.Ordenamiento;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Gestión de socios: registrar, buscar (ABB por DNI), eliminar,
 * ordenar por apellido (QuickSort) y buscar por apellido (búsqueda binaria).
 */
public class V_Socios extends JDialog {

    private final V_Menu menu;
    private final JTextField txtDni = Estilo.campo();
    private final JTextField txtNombres = Estilo.campo();
    private final JTextField txtApellidos = Estilo.campo();
    private final JTextField txtTelefono = Estilo.campo();
    private final JTextField txtCorreo = Estilo.campo();
    private final JComboBox<String> cboGenero = new JComboBox<>(new String[]{"Masculino", "Femenino", "Otro"});
    private final JComboBox<String> cboPlan = new JComboBox<>(M_Membresia.nombresPlanes());
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"DNI", "Socio", "Teléfono", "Plan", "Vence", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public V_Socios(V_Menu menu) {
        super(menu, "Titan Fit Gym - Socios", true);
        this.menu = menu;
        setSize(1180, 620);
        setLocationRelativeTo(menu);
        setLayout(new BorderLayout());
        add(Estilo.encabezado("GESTIÓN DE SOCIOS"), BorderLayout.NORTH);

        // ---------- Formulario ----------
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.setBackground(Estilo.BLANCO);
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        form.setPreferredSize(new Dimension(300, 0));
        form.add(Estilo.etiqueta("DNI"));
        form.add(txtDni);
        form.add(Estilo.etiqueta("Nombres"));
        form.add(txtNombres);
        form.add(Estilo.etiqueta("Apellidos"));
        form.add(txtApellidos);
        form.add(Estilo.etiqueta("Teléfono"));
        form.add(txtTelefono);
        form.add(Estilo.etiqueta("Correo"));
        form.add(txtCorreo);
        form.add(Estilo.etiqueta("Género"));
        form.add(cboGenero);
        form.add(Estilo.etiqueta("Plan de membresía"));
        form.add(cboPlan);

        JPanel botonesForm = new JPanel(new GridLayout(1, 2, 8, 0));
        botonesForm.setOpaque(false);
        JButton btnRegistrar = Estilo.boton("REGISTRAR", Estilo.NARANJA);
        JButton btnLimpiar = Estilo.boton("LIMPIAR", Estilo.GRIS);
        botonesForm.add(btnRegistrar);
        botonesForm.add(btnLimpiar);
        form.add(new JLabel(" "));
        form.add(botonesForm);
        add(form, BorderLayout.WEST);

        // ---------- Tabla y acciones ----------
        JPanel derecha = new JPanel(new BorderLayout(0, 10));
        derecha.setBackground(Estilo.FONDO);
        derecha.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        JButton btnBuscar = Estilo.boton("BUSCAR DNI", Estilo.GRIS_OSCURO);
        JButton btnApellido = Estilo.boton("BUSCAR APELLIDO", Estilo.GRIS_OSCURO);
        JButton btnOrdenar = Estilo.boton("ORDENAR A-Z", Estilo.GRIS_OSCURO);
        JButton btnTodos = Estilo.boton("VER TODOS", Estilo.GRIS_OSCURO);
        JButton btnEliminar = Estilo.boton("ELIMINAR", Estilo.ROJO);
        btnApellido.setPreferredSize(new Dimension(170, 36));
        btnBuscar.setPreferredSize(new Dimension(130, 36));
        btnOrdenar.setPreferredSize(new Dimension(140, 36));
        btnTodos.setPreferredSize(new Dimension(130, 36));
        btnEliminar.setPreferredSize(new Dimension(120, 36));
        acciones.add(btnBuscar);
        acciones.add(btnApellido);
        acciones.add(btnOrdenar);
        acciones.add(btnTodos);
        acciones.add(btnEliminar);
        derecha.add(acciones, BorderLayout.NORTH);

        Estilo.estilizarTabla(tabla);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(200);
        derecha.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(derecha, BorderLayout.CENTER);

        // ---------- Eventos ----------
        btnRegistrar.addActionListener(e -> registrar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnBuscar.addActionListener(e -> buscarPorDni());
        btnApellido.addActionListener(e -> buscarPorApellido());
        btnOrdenar.addActionListener(e -> ordenarPorApellido());
        btnTodos.addActionListener(e -> cargarTabla(M_Gimnasio.getSocios()));
        btnEliminar.addActionListener(e -> eliminar());

        cargarTabla(M_Gimnasio.getSocios());
    }

    private void registrar() {
        if (txtDni.getText().trim().isEmpty() || txtNombres.getText().trim().isEmpty()
                || txtApellidos.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "DNI, nombres y apellidos son obligatorios.");
            return;
        }
        M_Membresia plan = M_Membresia.buscarPlan((String) cboPlan.getSelectedItem());
        LocalDate hoy = LocalDate.now();
        M_Socio s = new M_Socio(txtDni.getText().trim(), txtNombres.getText().trim(),
                txtApellidos.getText().trim(), txtTelefono.getText().trim(), txtCorreo.getText().trim(),
                (String) cboGenero.getSelectedItem(), plan.getNombre(), hoy, hoy.plusMonths(plan.getMeses()));
        String error = M_Gimnasio.registrarSocio(s);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Socio registrado. Se emitió la boleta del plan "
                + plan.getNombre() + " (S/ " + String.format("%.2f", plan.getPrecio()) + ").");
        limpiar();
        cargarTabla(M_Gimnasio.getSocios());
        menu.actualizarIndicadores();
    }

    private void buscarPorDni() {
        String dni = JOptionPane.showInputDialog(this, "Ingrese el DNI del socio:");
        if (dni == null || dni.trim().isEmpty()) {
            return;
        }
        M_Socio s = M_Gimnasio.buscarSocio(dni.trim());   // búsqueda en el ABB
        if (s == null) {
            JOptionPane.showMessageDialog(this, "No se encontró el DNI " + dni + ".");
            return;
        }
        modelo.setRowCount(0);
        agregarFila(s);
        txtDni.setText(s.getDni());
        txtNombres.setText(s.getNombres());
        txtApellidos.setText(s.getApellidos());
        txtTelefono.setText(s.getTelefono());
        txtCorreo.setText(s.getCorreo());
        cboGenero.setSelectedItem(s.getGenero());
        cboPlan.setSelectedItem(s.getPlan());
    }

    private void ordenarPorApellido() {
        M_Socio[] arr = Ordenamiento.aArreglo(M_Gimnasio.getSocios());
        Ordenamiento.quickSortPorApellido(arr, 0, arr.length - 1);
        modelo.setRowCount(0);
        for (M_Socio s : arr) {
            agregarFila(s);
        }
    }

    private void buscarPorApellido() {
        String ape = JOptionPane.showInputDialog(this, "Ingrese los apellidos exactos:");
        if (ape == null || ape.trim().isEmpty()) {
            return;
        }
        M_Socio[] arr = Ordenamiento.aArreglo(M_Gimnasio.getSocios());
        Ordenamiento.quickSortPorApellido(arr, 0, arr.length - 1);   // requisito de la búsqueda binaria
        int pos = Ordenamiento.busquedaBinariaApellido(arr, ape.trim());
        if (pos == -1) {
            JOptionPane.showMessageDialog(this, "No hay socios con apellidos \"" + ape + "\".");
            return;
        }
        modelo.setRowCount(0);
        agregarFila(arr[pos]);
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un socio de la tabla.");
            return;
        }
        String dni = (String) modelo.getValueAt(fila, 0);
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar al socio con DNI " + dni + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION && M_Gimnasio.eliminarSocio(dni)) {
            cargarTabla(M_Gimnasio.getSocios());
            menu.actualizarIndicadores();
        }
    }

    private void cargarTabla(Iterable<M_Socio> lista) {
        modelo.setRowCount(0);
        for (M_Socio s : lista) {
            agregarFila(s);
        }
    }

    private void agregarFila(M_Socio s) {
        modelo.addRow(new Object[]{s.getDni(), s.getNombreCompleto(), s.getTelefono(), s.getPlan(),
            s.getFechaVencimiento(), s.getEstado()});
    }

    private void limpiar() {
        txtDni.setText("");
        txtNombres.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        cboGenero.setSelectedIndex(0);
        cboPlan.setSelectedIndex(0);
    }
}
