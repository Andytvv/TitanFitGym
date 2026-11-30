package Vista;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Colores, fuentes y componentes reutilizables de la interfaz.
 */
public class Estilo {

    public static final Color NEGRO = new Color(24, 24, 27);
    public static final Color GRIS_OSCURO = new Color(39, 39, 42);
    public static final Color GRIS = new Color(113, 113, 122);
    public static final Color FONDO = new Color(244, 244, 245);
    public static final Color NARANJA = new Color(249, 115, 22);
    public static final Color VERDE = new Color(22, 163, 74);
    public static final Color ROJO = new Color(220, 38, 38);
    public static final Color AMBAR = new Color(217, 119, 6);
    public static final Color BLANCO = Color.WHITE;

    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 22);
    public static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font NUMERO = new Font("SansSerif", Font.BOLD, 26);

    public static JButton boton(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(BLANCO);
        b.setFont(SUBTITULO);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 36));
        return b;
    }

    public static JTextField campo() {
        JTextField t = new JTextField();
        t.setFont(NORMAL);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(212, 212, 216)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return t;
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(SUBTITULO);
        l.setForeground(GRIS_OSCURO);
        return l;
    }

    // Barra superior oscura con el título de la ventana
    public static JPanel encabezado(String titulo) {
        JPanel p = new JPanel(new java.awt.BorderLayout());
        p.setBackground(NEGRO);
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel l = new JLabel(titulo);
        l.setFont(TITULO);
        l.setForeground(BLANCO);
        JLabel marca = new JLabel("TITAN FIT GYM");
        marca.setFont(SUBTITULO);
        marca.setForeground(NARANJA);
        p.add(l, java.awt.BorderLayout.WEST);
        p.add(marca, java.awt.BorderLayout.EAST);
        return p;
    }

    public static void estilizarTabla(JTable t) {
        t.setFont(NORMAL);
        t.setRowHeight(26);
        t.setGridColor(new Color(228, 228, 231));
        t.setSelectionBackground(new Color(254, 215, 170));
        t.setSelectionForeground(NEGRO);
        JTableHeader h = t.getTableHeader();
        h.setFont(SUBTITULO);
        h.setBackground(GRIS_OSCURO);
        h.setForeground(BLANCO);
        h.setPreferredSize(new Dimension(0, 30));
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(JLabel.CENTER);
        t.setDefaultRenderer(Object.class, centro);
    }

    public static ImageIcon icono(String nombre, int ancho, int alto) {
        java.net.URL url = Estilo.class.getResource("/Imagenes/" + nombre);
        if (url == null) {
            return null;
        }
        Image img = new ImageIcon(url).getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }
}
