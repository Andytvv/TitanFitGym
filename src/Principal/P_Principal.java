package Principal;

import Modelo.M_Gimnasio;
import Vista.V_Login;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Clase principal del Sistema de Gestión Titan Fit Gym.
 * Usuarios por defecto: admin / admin123  ·  recepcion / recep123
 */
public class P_Principal {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("No se pudo aplicar el estilo: " + e.getMessage());
        }
        M_Gimnasio.iniciar();   // crea la carpeta data/ y carga los archivos
        SwingUtilities.invokeLater(() -> new V_Login().setVisible(true));
    }
}
