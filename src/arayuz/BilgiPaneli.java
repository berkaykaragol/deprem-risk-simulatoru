package arayuz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Sag taraftaki bilgi kutusu: bir baslik + altinda "etiket ... deger" satirlari.
// Simulasyon Ozeti, Deprem Ozeti ve Secili Mahalle panelleri bu sinifin birer nesnesi.
public class BilgiPaneli extends JPanel {

    private final JLabel baslikEtiketi;
    private final JLabel[] degerEtiketleri; // her satirin sagindaki deger yazisi

    public BilgiPaneli(String baslik, String[] satirAdlari) {
        setLayout(new BorderLayout(0, 6));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 225, 225)), // alt cizgi
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));                     // ic bosluk

        baslikEtiketi = new JLabel(baslik);
        baslikEtiketi.setFont(baslikEtiketi.getFont().deriveFont(Font.BOLD, 14f));
        add(baslikEtiketi, BorderLayout.NORTH);

        // satirlar: sol sutunda ad, sag sutunda deger
        JPanel govde = new JPanel(new GridBagLayout());
        govde.setOpaque(false);
        degerEtiketleri = new JLabel[satirAdlari.length];

        GridBagConstraints konum = new GridBagConstraints();
        konum.insets = new Insets(2, 0, 2, 0);
        for (int i = 0; i < satirAdlari.length; i++) {
            konum.gridy = i;

            konum.gridx = 0;
            konum.weightx = 1;                        // sol sutun kalan genisligi alsin
            konum.anchor = GridBagConstraints.WEST;
            JLabel adEtiketi = new JLabel(satirAdlari[i]);
            adEtiketi.setForeground(new Color(90, 90, 90));
            govde.add(adEtiketi, konum);

            konum.gridx = 1;
            konum.weightx = 0;
            konum.anchor = GridBagConstraints.EAST;
            degerEtiketleri[i] = new JLabel("–");
            degerEtiketleri[i].setFont(degerEtiketleri[i].getFont().deriveFont(Font.BOLD));
            govde.add(degerEtiketleri[i], konum);
        }
        add(govde, BorderLayout.CENTER);
    }

    public void baslikAyarla(String baslik) {
        baslikEtiketi.setText(baslik);
    }

    public void degerAyarla(int satir, String deger) {
        degerEtiketleri[satir].setText(gosterilecekMetin(deger));
        degerEtiketleri[satir].setToolTipText(deger); // uzun deger kesilirse fareyle tam hali gorunur
    }

    // Uzun deger paneli tasirmasin:
    //  - virgullu liste ise (guclendirilecek yollar) her satira 2 oge gelecek sekilde alt alta yazilir
    //  - degilse kisaltilir; tamami fareyle uzerine gelince (ipucu) gorunur
    private String gosterilecekMetin(String deger) {
        if (deger.length() <= 16) {
            return deger;
        }
        if (deger.contains(",")) {
            String[] ogeler = deger.split(",");
            StringBuilder html = new StringBuilder("<html><div style='text-align:right'>");
            for (int i = 0; i < ogeler.length; i++) {
                html.append(ogeler[i]);
                if (i < ogeler.length - 1) {
                    html.append((i % 2 == 1) ? ",<br>" : ", "); // her 2 ogede bir alt satir
                }
            }
            return html.append("</div></html>").toString();
        }
        return deger.substring(0, 15) + "…";
    }

    public void temizle() {
        for (int i = 0; i < degerEtiketleri.length; i++) {
            degerAyarla(i, "–");
        }
    }

    // Dikey dizilimde (BoxLayout) panel gereksiz yere uzamasin: yukseklik = ihtiyac kadar
    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
