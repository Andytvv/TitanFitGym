package Vista;

import Modelo.M_Gimnasio;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Ventana de inicio de sesión.
 */
public class V_Login extends JFrame {

    private final JTextField txtUsuario = Estilo.campo();
    private final JPasswordField txtClave = new JPasswordField();
    private int intentos = 0;

    public V_Login() {
        setTitle("Titan Fit Gym - Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(780, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Panel izquierdo con la ilustración (generada en Canva)
        JLabel imagen = new JLabel(Estilo.icono("login.png", 340, 452));
        imagen.setPreferredSize(new Dimension(340, 452));
        imagen.setOpaque(true);
        imagen.setBackground(Estilo.NEGRO);
        add(imagen, BorderLayout.WEST);

        // Panel derecho con el formulario
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Estilo.BLANCO);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.weightx = 1;
        g.insets = new Insets(6, 0, 6, 0);

        JLabel logo = new JLabel(Estilo.icono("logo.png", 110, 110), SwingConstants.CENTER);
        g.gridy = 0;
        form.add(logo, g);

        JLabel bienvenida = new JLabel("BIENVENIDO", SwingConstants.CENTER);
        bienvenida.setFont(Estilo.TITULO);
        bienvenida.setForeground(Estilo.NEGRO);
        g.gridy = 1;
        form.add(bienvenida, g);

        g.gridy = 2;
        form.add(Estilo.etiqueta("Usuario"), g);
        g.gridy = 3;
        txtUsuario.setPreferredSize(new Dimension(250, 34));
        form.add(txtUsuario, g);

        g.gridy = 4;
        form.add(Estilo.etiqueta("Contraseña"), g);
        g.gridy = 5;
        txtClave.setPreferredSize(new Dimension(250, 34));
        txtClave.setFont(Estilo.NORMAL);
        form.add(txtClave, g);

        JButton btnIngresar = Estilo.boton("INGRESAR", Estilo.NARANJA);
        g.gridy = 6;
        g.insets = new Insets(18, 0, 6, 0);
        form.add(btnIngresar, g);

        add(form, BorderLayout.CENTER);

        btnIngresar.addActionListener(e -> ingresar());
        txtClave.addActionListener(e -> ingresar());
        getRootPane().setDefaultButton(btnIngresar);
    }

    private void ingresar() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());
        if (usuario.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese usuario y contraseña.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rol = M_Gimnasio.validarLogin(usuario, clave);
        if (rol != null) {
            new V_Menu(usuario, rol).setVisible(true);
            dispose();
        } else {
            intentos++;
            if (intentos >= 3) {
                JOptionPane.showMessageDialog(this, "Demasiados intentos fallidos. El sistema se cerrará.",
                        "Acceso bloqueado", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos. Intento " + intentos + " de 3.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public JTextField getTxtUsuario() { return txtUsuario; }
    public JPasswordField getTxtClave() { return txtClave; }
}
