package ecocycle;

/**
 * Launches the whole EcoCycle app by opening the main menu.
 */
public class EcoCycleApp {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new MainMenuFrame().setVisible(true));
    }
}
