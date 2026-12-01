import javax.swing.*;

/**
 * Punto de entrada del juego.
 * Lanza la interfaz gráfica Swing en el Event Dispatch Thread (EDT).
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(BackgammonGUI::new);
    }
}
