package Vista;

import Modelo.M_Gimnasio;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Menú principal con indicadores del día y acceso a los módulos.
 */
public class V_Menu extends JFrame {

    private final JLabel lblSocios = new JLabel();
    private final JLabel lblActivos = new JLabel();
    private final JLabel lblHoy = new JLabel();
    private final JLabel lblCaja = new JLabel();

    public V_Menu(String usuario, String rol) {
        setTitle("Titan Fit Gym - Menú principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(Estilo.encabezado("MENÚ PRINCIPAL  ·  " + usuario + " (" + rol + ")"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 20));
        centro.setBackground(Estilo.FONDO);
        centro.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Tarjetas de indicadores
        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 14, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("Socios registrados", lblSocios, Estilo.GRIS_OSCURO));
        tarjetas.add(tarjeta("Membresías activas", lblActivos, Estilo.VERDE));
        tarjetas.add(tarjeta("Ingresos de hoy", lblHoy, Estilo.NARANJA));
        tarjetas.add(tarjeta("Total recaudado", lblCaja, Estilo.NEGRO));
        centro.add(tarjetas, BorderLayout.NORTH);

        // Botones de módulos
        JPanel modulos = new JPanel(new GridLayout(2, 3, 14, 14));
        modulos.setOpaque(false);
        JButton btnSocios = Estilo.boton("SOCIOS", Estilo.GRIS_OSCURO);
        JButton btnPagos = Estilo.boton("MEMBRESÍAS Y PAGOS", Estilo.GRIS_OSCURO);
        JButton btnIngreso = Estilo.boton("CONTROL DE INGRESO", Estilo.NARANJA);
        JButton btnReportes = Estilo.boton("REPORTES", Estilo.GRIS_OSCURO);
        JButton btnHistorial = Estilo.boton("HISTORIAL", Estilo.GRIS_OSCURO);
        JButton btnSalir = Estilo.boton("CERRAR SESIÓN", Estilo.ROJO);
        modulos.add(btnSocios);
        modulos.add(btnPagos);
        modulos.add(btnIngreso);
        modulos.add(btnReportes);
        modulos.add(btnHistorial);
        modulos.add(btnSalir);
        centro.add(modulos, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        btnSocios.addActionListener(e -> new V_Socios(this).setVisible(true));
        btnPagos.addActionListener(e -> new V_Pagos(this).setVisible(true));
        btnIngreso.addActionListener(e -> new V_Ingreso(this).setVisible(true));
        btnReportes.addActionListener(e -> new V_Reportes(this, 0).setVisible(true));
        btnHistorial.addActionListener(e -> new V_Reportes(this, 2).setVisible(true));
        btnSalir.addActionListener(e -> {
            M_Gimnasio.registrarHistorial("Cierre de sesión de " + usuario);
            new V_Login().setVisible(true);
            dispose();
        });

        actualizarIndicadores();
    }

    private JPanel tarjeta(String titulo, JLabel valor, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(color);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel t = new JLabel(titulo);
        t.setForeground(new Color(255, 255, 255, 200));
        t.setFont(Estilo.NORMAL);
        valor.setForeground(Estilo.BLANCO);
        valor.setFont(Estilo.NUMERO);
        p.add(t, BorderLayout.NORTH);
        p.add(valor, BorderLayout.CENTER);
        return p;
    }

    // Se llama al volver de cualquier módulo para refrescar los números
    public final void actualizarIndicadores() {
        lblSocios.setText(String.valueOf(M_Gimnasio.getSocios().getTamanio()));
        lblActivos.setText(String.valueOf(M_Gimnasio.sociosActivos()));
        lblHoy.setText(String.valueOf(M_Gimnasio.asistenciasDeHoy()));
        lblCaja.setText(String.format("S/ %,.2f", M_Gimnasio.totalRecaudado()));
    }
}
