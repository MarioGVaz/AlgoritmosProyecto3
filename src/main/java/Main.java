import frontend.VentanaPrincipal;
import javax.swing.*;

/**
 * Clase principal de entrada al sistema.
 * Lanza la interfaz gráfica de la red de carreteras de San Luis Potosí
 * 
 */
public class Main {
    public static void main(String[] args) {
        try {
            // Lineas de codigo para mejorar el diseño de la ventana
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(VentanaPrincipal::new);
    }
}