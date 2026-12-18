import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import arayuz.AnaPencere;

public class Main {
    public static void main(String[] args) {
        // Gorunum temasi: Nimbus (Java ile birlikte gelir, varsayilan temadan daha
        // modern)
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // bulunamazsa varsayilan tema ile devam
        }
        // Swing pencereleri "arayuz is parcacigi"nda (EDT) olusturulmali
        SwingUtilities.invokeLater(() -> new AnaPencere().setVisible(true));
    }
}
