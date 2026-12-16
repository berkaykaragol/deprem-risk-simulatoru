package arayuz;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Haritanin altindaki lejant: her simgenin ne anlama geldigini gosterir.
// Simgeleri HaritaPaneli'nin static cizim metotlariyla ciziyoruz -> harita ile birebir ayni gorunur.
public class LejantPaneli extends JPanel {

    public LejantPaneli() {
        setLayout(new GridLayout(3, 5, 10, 2)); // 3 satir: cizgiler / noktalar / deprem simgeleri
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(225, 225, 225)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        ekle("acik", "Açık yol");
        ekle("kapanan", "Kapanan yol");
        ekle("kritik", "Kritik yol");
        ekle("dagitim", "Dağıtım ağı");
        ekle("rota", "Rota");
        ekle("mahalle", "Mahalle");
        ekle("izole", "İzole mahalle");
        ekle("secili", "Seçili mahalle");
        ekle("alan", "Toplanma alanı");
        ekle("depo", "Depo");
        ekle("merkez", "Merkez üssü");
        ekle("olasi", "Olası merkez üssü");
        ekle("etki", "Etki sınırları").setToolTipText("Etki şiddeti sınırları: düz 6.0, kesikli 5.0, noktalı 4.0");
    }

    private JLabel ekle(String sembolTuru, String aciklama) {
        JLabel etiket = new JLabel(aciklama, new SembolIkonu(sembolTuru), JLabel.LEFT);
        etiket.setFont(etiket.getFont().deriveFont(11.5f));
        add(etiket);
        return etiket; // istenirse ipucu (tooltip) eklenebilsin diye geri donduruyoruz
    }

    // Tek bir simgeyi kucuk bir ikon olarak cizer (JLabel'in solunda gorunur)
    private static class SembolIkonu implements Icon {
        private final String tur;

        SembolIkonu(String tur) {
            this.tur = tur;
        }

        @Override
        public int getIconWidth() {
            return 24;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double ortaX = x + 12;
            double ortaY = y + 9;
            switch (tur) {
                case "acik":
                case "kapanan":
                case "kritik":
                case "dagitim":
                case "rota":
                    HaritaPaneli.cizgiStiliAyarla(g2, tur);
                    g2.draw(new Line2D.Double(x + 2, ortaY, x + 22, ortaY));
                    break;
                case "mahalle": HaritaPaneli.mahalleCiz(g2, ortaX, ortaY); break;
                case "izole":   HaritaPaneli.izoleMahalleCiz(g2, ortaX, ortaY); break;
                case "secili":
                    HaritaPaneli.mahalleCiz(g2, ortaX, ortaY);
                    HaritaPaneli.seciliMahalleCiz(g2, ortaX, ortaY);
                    break;
                case "alan":    HaritaPaneli.toplanmaAlaniCiz(g2, ortaX, ortaY); break;
                case "depo":    HaritaPaneli.depoCiz(g2, ortaX, ortaY); break;
                case "merkez":  HaritaPaneli.merkezUssuCiz(g2, ortaX, ortaY); break;
                case "olasi":   HaritaPaneli.olasiMerkezCiz(g2, ortaX, ortaY); break;
                case "etki":    HaritaPaneli.etkiSiniriCiz(g2, ortaX, ortaY, 7, "duz"); break;
            }
            g2.dispose();
        }
    }
}
