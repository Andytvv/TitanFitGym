package Vista;

import Modelo.M_Asistencia;
import Modelo.M_Gimnasio;
import Modelo.M_Socio;
import Modelo.Nodo;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Control de ingreso con COLA (FIFO): los socios que llegan a recepción
 * se encolan con su DNI y se atienden en orden de llegada. Al atender,
 * el sistema valida si la membresía está vigente.
 */
public class V_Ingreso extends JDialog {

    private final V_Menu menu;
    private final JTextField txtDni = Estilo.campo();
    private final DefaultListModel<String> modeloCola = new DefaultListModel<>();
    private final JLabel lblResultado = new JLabel("Esperando socios...", SwingConstants.CENTER);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Fecha y hora", "DNI", "Socio", "Resultado"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    public V_Ingreso(V_Menu menu) {
        super(menu, "Titan Fit Gym - Control de ingreso", true);
        this.menu = menu;
        setSize(1000, 600);
        setLocationRelativeTo(menu);
        setLayout(new BorderLayout());
        add(Estilo.encabezado("CONTROL DE INGRESO"), BorderLayout.NORTH);

        // ---------- Panel de la cola ----------
        JPanel izq = new JPanel(new BorderLayout(0, 10));
        izq.setBackground(Estilo.BLANCO);
        izq.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        izq.setPreferredSize(new Dimension(340, 0));

        JPanel arriba = new JPanel(new GridLayout(0, 1, 0, 6));
        arriba.setOpaque(false);
        arriba.add(Estilo.etiqueta("DNI del socio que llega"));
        arriba.add(txtDni);
        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.setOpaque(false);
        JButton btnEncolar = Estilo.boton("A LA COLA", Estilo.GRIS_OSCURO);
        JButton btnAtender = Estilo.boton("DAR INGRESO", Estilo.NARANJA);
        botones.add(btnEncolar);
        botones.add(btnAtender);
        arriba.add(botones);
        arriba.add(Estilo.etiqueta("Fila de espera (frente arriba)"));
        izq.add(arriba, BorderLayout.NORTH);

        JList<String> lista = new JList<>(modeloCola);
        lista.setFont(Estilo.NORMAL);
        izq.add(new JScrollPane(lista), BorderLayout.CENTER);

        lblResultado.setOpaque(true);
        lblResultado.setBackground(Estilo.GRIS_OSCURO);
        lblResultado.setForeground(Estilo.BLANCO);
        lblResultado.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblResultado.setPreferredSize(new Dimension(0, 64));
        izq.add(lblResultado, BorderLayout.SOUTH);
        add(izq, BorderLayout.WEST);

        // ---------- Registro de asistencias ----------
        JPanel der = new JPanel(new BorderLayout(0, 8));
        der.setBackground(Estilo.FONDO);
        der.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        der.add(Estilo.etiqueta("Registro de ingresos"), BorderLayout.NORTH);
        JTable tabla = new JTable(modelo);
        Estilo.estilizarTabla(tabla);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(200);
        der.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(der, BorderLayout.CENTER);

        btnEncolar.addActionListener(e -> encolar());
        txtDni.addActionListener(e -> encolar());
        btnAtender.addActionListener(e -> atender());

        refrescarCola();
        cargarAsistencias();
    }

    private void encolar() {
        String error = M_Gimnasio.agregarACola(txtDni.getText().trim());
        if (error != null) {
            JOptionPane.showMessageDialog(this, error);
            return;
        }
        txtDni.setText("");
        refrescarCola();
    }

    private void atender() {
        M_Asistencia a = M_Gimnasio.atenderSiguiente();
        if (a == null) {
            JOptionPane.showMessageDialog(this, "No hay socios en la cola.");
            return;
        }
        boolean ok = a.getResultado().equals("PERMITIDO");
        lblResultado.setText("<html><center>" + a.getSocio() + "<br>"
                + (ok ? "INGRESO PERMITIDO" : "MEMBRESÍA VENCIDA - ACUDIR A CAJA") + "</center></html>");
        lblResultado.setBackground(ok ? Estilo.VERDE : Estilo.ROJO);
        refrescarCola();
        cargarAsistencias();
        menu.actualizarIndicadores();
    }

    // Recorre la cola desde el frente sin desencolar
    private void refrescarCola() {
        modeloCola.clear();
        Nodo<M_Socio> actual = M_Gimnasio.getColaIngreso().getFrente();
        int pos = 1;
        while (actual != null) {
            modeloCola.addElement(pos++ + ". " + actual.getDato().getNombreCompleto()
                    + "  (" + actual.getDato().getDni() + ")");
            actual = actual.getSiguiente();
        }
    }

    // Muestra las asistencias de la más reciente a la más antigua
    private void cargarAsistencias() {
        modelo.setRowCount(0);
        for (M_Asistencia a : M_Gimnasio.getAsistencias()) {
            modelo.insertRow(0, new Object[]{a.getFechaHoraTexto(), a.getDni(), a.getSocio(), a.getResultado()});
        }
    }
}
