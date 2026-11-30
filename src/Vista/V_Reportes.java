package Vista;

import Modelo.M_Gimnasio;
import Modelo.M_Membresia;
import Modelo.M_Socio;
import Modelo.Nodo;
import Modelo.Ordenamiento;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Reportes: vencimientos (ordenamiento por inserción), ingresos por plan
 * (gráfico de barras) e historial de operaciones (pila).
 */
public class V_Reportes extends JDialog {

    public V_Reportes(V_Menu menu, int pestania) {
        super(menu, "Titan Fit Gym - Reportes", true);
        setSize(980, 580);
        setLocationRelativeTo(menu);
        setLayout(new BorderLayout());
        add(Estilo.encabezado("REPORTES"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Estilo.SUBTITULO);
        tabs.addTab("Vencimientos", panelVencimientos());
        tabs.addTab("Ingresos por plan", new GraficoIngresos());
        tabs.addTab("Historial (pila)", panelHistorial());
        tabs.setSelectedIndex(pestania);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel panelVencimientos() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Estilo.FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(Estilo.etiqueta("Socios ordenados por fecha de vencimiento (los más próximos primero)"),
                BorderLayout.NORTH);
        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"DNI", "Socio", "Teléfono", "Plan", "Vence", "Días restantes", "Estado"}, 0);
        M_Socio[] arr = Ordenamiento.aArreglo(M_Gimnasio.getSocios());
        Ordenamiento.insercionPorVencimiento(arr);
        for (M_Socio s : arr) {
            modelo.addRow(new Object[]{s.getDni(), s.getNombreCompleto(), s.getTelefono(), s.getPlan(),
                s.getFechaVencimiento(), s.diasRestantes(), s.getEstado()});
        }
        JTable t = new JTable(modelo);
        Estilo.estilizarTabla(t);
        t.getColumnModel().getColumn(1).setPreferredWidth(190);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        return p;
    }

    private JPanel panelHistorial() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Estilo.FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(Estilo.etiqueta("Últimas operaciones de la sesión (cima de la pila arriba)"), BorderLayout.NORTH);
        DefaultListModel<String> m = new DefaultListModel<>();
        Nodo<String> actual = M_Gimnasio.getHistorial().getCima();
        while (actual != null) {
            m.addElement(actual.getDato());
            actual = actual.getSiguiente();
        }
        JList<String> lista = new JList<>(m);
        lista.setFont(new Font("Monospaced", Font.PLAIN, 13));
        p.add(new JScrollPane(lista), BorderLayout.CENTER);
        return p;
    }

    /**
     * Gráfico de barras dibujado con Graphics2D: recaudación por plan.
     */
    private static class GraficoIngresos extends JPanel {

        GraficoIngresos() {
            setBackground(Estilo.BLANCO);
            setPreferredSize(new Dimension(800, 400));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            M_Membresia[] planes = M_Membresia.PLANES;
            double[] montos = new double[planes.length];
            double max = 1;
            for (int i = 0; i < planes.length; i++) {
                montos[i] = M_Gimnasio.recaudadoPorPlan(planes[i].getNombre());
                max = Math.max(max, montos[i]);
            }
            int x0 = 80, base = getHeight() - 70, alto = getHeight() - 150;
            int ancho = (getWidth() - 160) / planes.length;
            g.setFont(Estilo.SUBTITULO);
            g.setColor(Estilo.NEGRO);
            g.drawString("Recaudación por plan de membresía (S/)", x0, 40);
            g.setColor(new Color(212, 212, 216));
            g.drawLine(x0, base, getWidth() - 80, base);
            for (int i = 0; i < planes.length; i++) {
                int h = (int) (montos[i] / max * alto);
                int x = x0 + i * ancho + ancho / 4;
                g.setColor(Estilo.NARANJA);
                g.fillRoundRect(x, base - h, ancho / 2, h, 6, 6);
                g.setColor(Estilo.NEGRO);
                g.setFont(Estilo.SUBTITULO);
                String monto = String.format("S/ %,.0f", montos[i]);
                g.drawString(monto, x + (ancho / 2 - g.getFontMetrics().stringWidth(monto)) / 2, base - h - 8);
                g.setFont(Estilo.NORMAL);
                String nom = planes[i].getNombre();
                g.drawString(nom, x + (ancho / 2 - g.getFontMetrics().stringWidth(nom)) / 2, base + 22);
            }
        }
    }
}
