package Vista;

import Modelo.M_Gimnasio;
import Modelo.M_Membresia;
import Modelo.M_Pago;
import Modelo.M_Socio;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Renovación de membresías, emisión de boletas y listado de pagos.
 */
public class V_Pagos extends JDialog {

    private final V_Menu menu;
    private final JTextField txtDni = Estilo.campo();
    private final JLabel lblSocio = new JLabel("—");
    private final JLabel lblEstado = new JLabel("—");
    private final JComboBox<String> cboPlan = new JComboBox<>(M_Membresia.nombresPlanes());
    private final JComboBox<String> cboMetodo = new JComboBox<>(new String[]{"Efectivo", "Yape", "Plin", "Tarjeta"});
    private final JLabel lblPrecio = new JLabel();
    private final JTextArea txtBoleta = new JTextArea();
    private final JLabel lblTotal = new JLabel();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Boleta", "Fecha", "DNI", "Socio", "Plan", "Método", "Monto (S/)"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private M_Socio socioActual;

    public V_Pagos(V_Menu menu) {
        super(menu, "Titan Fit Gym - Membresías y pagos", true);
        this.menu = menu;
        setSize(1120, 700);
        setLocationRelativeTo(menu);
        setLayout(new BorderLayout());
        add(Estilo.encabezado("MEMBRESÍAS Y PAGOS"), BorderLayout.NORTH);

        // ---------- Formulario de renovación ----------
        JPanel izq = new JPanel(new BorderLayout(0, 10));
        izq.setBackground(Estilo.BLANCO);
        izq.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        izq.setPreferredSize(new Dimension(330, 0));

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.setOpaque(false);
        form.add(Estilo.etiqueta("DNI del socio"));
        JPanel filaDni = new JPanel(new BorderLayout(6, 0));
        filaDni.setOpaque(false);
        JButton btnBuscar = Estilo.boton("BUSCAR", Estilo.GRIS_OSCURO);
        btnBuscar.setPreferredSize(new Dimension(100, 32));
        filaDni.add(txtDni, BorderLayout.CENTER);
        filaDni.add(btnBuscar, BorderLayout.EAST);
        form.add(filaDni);
        lblSocio.setFont(Estilo.NORMAL);
        lblEstado.setFont(Estilo.SUBTITULO);
        form.add(lblSocio);
        form.add(lblEstado);
        form.add(Estilo.etiqueta("Plan a pagar"));
        form.add(cboPlan);
        form.add(Estilo.etiqueta("Método de pago"));
        form.add(cboMetodo);
        lblPrecio.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblPrecio.setForeground(Estilo.NARANJA);
        form.add(lblPrecio);
        JButton btnPagar = Estilo.boton("REGISTRAR PAGO", Estilo.NARANJA);
        form.add(btnPagar);
        izq.add(form, BorderLayout.NORTH);

        txtBoleta.setEditable(false);
        txtBoleta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtBoleta.setBorder(BorderFactory.createTitledBorder("Boleta emitida"));
        izq.add(new JScrollPane(txtBoleta), BorderLayout.CENTER);
        add(izq, BorderLayout.WEST);

        // ---------- Tabla de pagos ----------
        JPanel der = new JPanel(new BorderLayout(0, 10));
        der.setBackground(Estilo.FONDO);
        der.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JTable tabla = new JTable(modelo);
        Estilo.estilizarTabla(tabla);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(170);
        der.add(new JScrollPane(tabla), BorderLayout.CENTER);
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotal.setForeground(Estilo.NEGRO);
        der.add(lblTotal, BorderLayout.SOUTH);
        add(der, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> buscar());
        txtDni.addActionListener(e -> buscar());
        cboPlan.addActionListener(e -> mostrarPrecio());
        btnPagar.addActionListener(e -> pagar());

        mostrarPrecio();
        cargarPagos();
    }

    private void buscar() {
        socioActual = M_Gimnasio.buscarSocio(txtDni.getText().trim());
        if (socioActual == null) {
            lblSocio.setText("Socio no encontrado");
            lblEstado.setText("—");
            return;
        }
        lblSocio.setText(socioActual.getNombreCompleto() + " · " + socioActual.getPlan());
        lblEstado.setText(socioActual.getEstado() + " (vence " + socioActual.getFechaVencimiento() + ")");
        lblEstado.setForeground(socioActual.membresiaActiva() ? Estilo.VERDE : Estilo.ROJO);
    }

    private void mostrarPrecio() {
        M_Membresia m = M_Membresia.buscarPlan((String) cboPlan.getSelectedItem());
        lblPrecio.setText("Total: S/ " + String.format("%.2f", m.getPrecio()));
    }

    private void pagar() {
        if (socioActual == null) {
            JOptionPane.showMessageDialog(this, "Primero busque un socio válido por DNI.");
            return;
        }
        M_Membresia plan = M_Membresia.buscarPlan((String) cboPlan.getSelectedItem());
        M_Pago p = M_Gimnasio.registrarPago(socioActual, plan, (String) cboMetodo.getSelectedItem(), true);
        txtBoleta.setText(
                "        TITAN FIT GYM\n"
                + "   Av. Los Deportes 123 - Lima\n"
                + "--------------------------------\n"
                + "BOLETA : " + p.getNroBoleta() + "\n"
                + "FECHA  : " + p.getFecha() + "\n"
                + "SOCIO  : " + p.getSocio() + "\n"
                + "DNI    : " + p.getDni() + "\n"
                + "PLAN   : " + p.getPlan() + "\n"
                + "MÉTODO : " + p.getMetodo() + "\n"
                + "--------------------------------\n"
                + "TOTAL  : S/ " + String.format("%.2f", p.getMonto()) + "\n"
                + "NUEVO VENCIMIENTO: " + socioActual.getFechaVencimiento() + "\n"
                + "--------------------------------\n"
                + "   ¡Gracias por entrenar con\n          nosotros!");
        buscar();
        cargarPagos();
        menu.actualizarIndicadores();
    }

    private void cargarPagos() {
        modelo.setRowCount(0);
        for (M_Pago p : M_Gimnasio.getPagos()) {
            modelo.addRow(new Object[]{p.getNroBoleta(), p.getFecha(), p.getDni(), p.getSocio(),
                p.getPlan(), p.getMetodo(), String.format("%.2f", p.getMonto())});
        }
        lblTotal.setText("Total recaudado: S/ " + String.format("%,.2f", M_Gimnasio.totalRecaudado())
                + "   ·   " + M_Gimnasio.getPagos().getTamanio() + " boletas");
    }
}
