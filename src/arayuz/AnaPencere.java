package arayuz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

import dosya.DosyaOkuyucu;
import model.DepremSonucu;
import model.OlasiDeprem;
import model.Senaryo;

// Uygulamanin ana penceresi.
// Yerlesim:  UST = butonlar + secimler | ORTA = harita + lejant | SAG = bilgi panelleri | ALT = durum cubugu
public class AnaPencere extends JFrame {

    private Senaryo senaryo; // yuklu senaryo (yoksa null)

    // ---- ust cubuk ----
    private final JButton senaryoSecDugmesi = new JButton("Senaryo Seç");
    private final JButton simulasyonDugmesi = new JButton("Simülasyonu Başlat");
    private final JButton enKotuDepremDugmesi = new JButton("En Kötü Deprem");
    private final JButton kaydetDugmesi = new JButton("Kaydet");
    private final JPanel buyuklukPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    private final JTextField depremNoAlani = new JTextField(6);
    private int seciliBuyuklukIndeksi = -1; // -1 = "Tumu"

    // ---- orta + sag ----
    private final HaritaPaneli haritaPaneli = new HaritaPaneli();

    private final BilgiPaneli simulasyonOzetiPaneli = new BilgiPaneli("Simülasyon Özeti", new String[] {
            "Olası deprem sayısı", "Toplam kapanma", "Toplam tahliye nüfusu",
            "Toplam yerleştirilemeyen nüfus", "Toplam izole nüfus", "En riskli yol",
            "En riskli mahalle", "En çok dolan alan", "En kötü deprem", "Güçlendirilecek yollar" });

    private final BilgiPaneli depremOzetiPaneli = new BilgiPaneli("Deprem Özeti", new String[] {
            "Kapanan yol", "Tahliye nüfusu", "Yerleştirilen", "Yerleştirilemeyen",
            "Toplam atama mesafesi (m)", "İzole mahalle", "Kritik yol",
            "Dağıtım ağı uzunluğu (m)", "Dağıtım ağı ağaç sayısı" });

    private final BilgiPaneli seciliMahallePaneli = new BilgiPaneli("Seçili Mahalle", new String[] {
            "Mahalle", "Tahliye nüfusu", "Atandığı alan", "Yol mesafesi", "İzole" });

    // ---- alt durum cubugu ----
    private final JLabel senaryoEtiketi = new JLabel("Senaryo: –");
    private final JProgressBar ilerlemeCubugu = new JProgressBar();
    private final JLabel durumEtiketi = new JLabel();

    public AnaPencere() {
        super("Deprem Risk Simülatörü");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 860);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null); // ekranin ortasinda ac

        setLayout(new BorderLayout());
        add(ustCubuguOlustur(), BorderLayout.NORTH);
        add(haritaAlaniniOlustur(), BorderLayout.CENTER);
        add(sagPaneliOlustur(), BorderLayout.EAST);
        add(durumCubugunuOlustur(), BorderLayout.SOUTH);

        senaryoSecDugmesi.addActionListener(e -> senaryoSec()); // tiklaninca senaryoSec() calissin
        senaryoYokDurumu();
    }

    // ================= Yerlesim =================

    private JPanel ustCubuguOlustur() {
        // 1. satir: ana dugmeler
        JPanel dugmeSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        dugmeSatiri.add(senaryoSecDugmesi);
        dugmeSatiri.add(simulasyonDugmesi);
        dugmeSatiri.add(enKotuDepremDugmesi);
        dugmeSatiri.add(kaydetDugmesi);

        // 2. satir: buyukluk secici + deprem no + katmanlar
        JPanel secimSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        secimSatiri.add(buyuklukPaneli);
        secimSatiri.add(Box.createHorizontalStrut(20));
        secimSatiri.add(new JLabel("Deprem no:"));
        secimSatiri.add(depremNoAlani);
        secimSatiri.add(Box.createHorizontalStrut(20));
        secimSatiri.add(new JLabel("Katmanlar:"));
        secimSatiri.add(katmanKutusu("Hasar", "hasar"));
        secimSatiri.add(katmanKutusu("Atama", "atama"));
        secimSatiri.add(katmanKutusu("İzole", "izole"));
        secimSatiri.add(katmanKutusu("Kritik", "kritik"));
        secimSatiri.add(katmanKutusu("Dağıtım", "dagitim"));

        JPanel ust = new JPanel(new GridLayout(2, 1));
        ust.add(dugmeSatiri);
        ust.add(secimSatiri);
        ust.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
        return ust;
    }

    // Katman onay kutusu: degisince haritaya haber verir (acilista isaretli - PDF)
    private JCheckBox katmanKutusu(String yazi, String katmanAdi) {
        JCheckBox kutu = new JCheckBox(yazi, true);
        kutu.addActionListener(e -> haritaPaneli.katmanAyarla(katmanAdi, kutu.isSelected()));
        return kutu;
    }

    private JPanel haritaAlaniniOlustur() {
        JPanel alan = new JPanel(new BorderLayout());
        alan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 4),
                BorderFactory.createLineBorder(new Color(210, 210, 210))));
        alan.add(haritaPaneli, BorderLayout.CENTER);
        alan.add(new LejantPaneli(), BorderLayout.SOUTH);
        return alan;
    }

    private JScrollPane sagPaneliOlustur() {
        JPanel sag = new JPanel();
        sag.setLayout(new BoxLayout(sag, BoxLayout.Y_AXIS)); // paneller alt alta
        sag.setBackground(Color.WHITE);
        sag.add(simulasyonOzetiPaneli);
        sag.add(depremOzetiPaneli);
        sag.add(seciliMahallePaneli);
        sag.add(Box.createVerticalGlue()); // kalan bosluk en alta

        JScrollPane kaydirma = new JScrollPane(sag,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.setPreferredSize(new Dimension(330, 0)); // sabit genislik
        kaydirma.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 4, 8, 8),
                BorderFactory.createLineBorder(new Color(210, 210, 210))));
        return kaydirma;
    }

    private JPanel durumCubugunuOlustur() {
        JPanel cubuk = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        cubuk.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));
        ilerlemeCubugu.setStringPainted(true); // cubugun ustunde "0 / 300 olasi deprem" yazsin
        ilerlemeCubugu.setPreferredSize(new Dimension(260, 18));
        cubuk.add(senaryoEtiketi);
        cubuk.add(new JLabel("|"));
        cubuk.add(new JLabel("Simülasyon:"));
        cubuk.add(ilerlemeCubugu);
        cubuk.add(new JLabel("|"));
        cubuk.add(durumEtiketi);
        return cubuk;
    }

    // ================= Durumlar =================

    // Acilis: senaryo yok, simulasyonla ilgili her sey pasif
    private void senaryoYokDurumu() {
        simulasyonDugmesi.setEnabled(false);
        enKotuDepremDugmesi.setEnabled(false);
        kaydetDugmesi.setEnabled(false);
        depremNoAlani.setEnabled(false);
        String bekliyor = "Simülasyon modülü bağlanınca etkinleşecek";
        simulasyonDugmesi.setToolTipText(bekliyor);
        enKotuDepremDugmesi.setToolTipText(bekliyor);
        kaydetDugmesi.setToolTipText(bekliyor);

        buyuklukPaneli.removeAll();
        buyuklukPaneli.add(new JLabel("Büyüklük: –"));

        ilerlemeCubugu.setMaximum(1);
        ilerlemeCubugu.setValue(0);
        ilerlemeCubugu.setString("0 / 0 olası deprem");
        durumEtiketi.setText("Başlamak için bir senaryo klasörü seçin.");
    }

    // ================= Senaryo secimi =================

    private void senaryoSec() {
        JFileChooser secici = new JFileChooser(new File(".")); // calisilan klasorden baslasin
        secici.setDialogTitle("Senaryo klasörünü seçin");
        secici.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); // dosya degil KLASOR secilsin
        if (secici.showOpenDialog(this) != JFileChooser.APPROVE_OPTION || secici.getSelectedFile() == null) {
            return; // kullanici vazgecti ya da bir sey secmedi
        }

        try {
            senaryoYukle(secici.getSelectedFile().getAbsolutePath());
        } catch (Exception hata) {
            // IOException (dosya yok) ya da NumberFormatException (bozuk satir) vb. -> program cokmesin
            JOptionPane.showMessageDialog(this,
                    "Senaryo okunamadı:\n" + hata.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Verilen klasordeki senaryoyu okuyup pencereye yukler (okuma hatasinda Exception firlatir)
    public void senaryoYukle(String klasorYolu) throws Exception {
        Senaryo yeniSenaryo = new DosyaOkuyucu().oku(klasorYolu);
        senaryoYuklendi(yeniSenaryo, new File(klasorYolu).getName());
    }

    public Senaryo getSenaryo() {
        return senaryo;
    }

    private void senaryoYuklendi(Senaryo yeniSenaryo, String klasorAdi) {
        senaryo = yeniSenaryo;
        haritaPaneli.senaryoAyarla(senaryo);

        String ad = (senaryo.getSenaryoAdi() != null) ? senaryo.getSenaryoAdi() : klasorAdi;
        setTitle("Deprem Risk Simülatörü – " + ad);
        senaryoEtiketi.setText("Senaryo: " + ad);

        double[] buyuklukler = senaryo.getRiskBuyuklukleri();
        if (buyuklukler == null) {
            buyuklukler = new double[0]; // senaryo.txt'de yoksa bos kabul et
        }
        buyuklukSeciciyiKur(buyuklukler);

        // Kural 3: olasi deprem sayisi = n * n * (buyukluk sayisi)
        int n = senaryo.getIzgaraBoyutu();
        int olasiDepremSayisi = n * n * buyuklukler.length;
        ilerlemeCubugu.setMaximum(Math.max(olasiDepremSayisi, 1));
        ilerlemeCubugu.setValue(0);
        ilerlemeCubugu.setString("0 / " + olasiDepremSayisi + " olası deprem");

        simulasyonOzetiPaneli.temizle();
        depremGoster(null); // eski senaryodan kalan deprem secimi temizlensin
        depremNoAlani.setText("");
        seciliMahallePaneli.temizle();

        durumEtiketi.setText(senaryo.getGraf().getDugumSayisi() + " düğüm, "
                + senaryo.getGraf().getYollar().getBoyut() + " yol, "
                + senaryo.getMahalleler().getBoyut() + " mahalle, "
                + senaryo.getToplanmaAlanlari().getBoyut() + " toplanma alanı, "
                + senaryo.getDepolar().getBoyut() + " depo yüklendi.");
    }

    // Bir deprem secildiginde: Deprem Ozeti paneli + harita katmanlari.
    // Simulasyon baglaninca deprem no alani, merkez ussune tiklama ve "En Kotu Deprem" bunu cagiracak.
    public void depremGoster(DepremSonucu sonuc) {
        haritaPaneli.depremSonucuAyarla(sonuc);
        if (sonuc == null) {
            depremOzetiPaneli.baslikAyarla("Deprem Özeti");
            depremOzetiPaneli.temizle();
            return;
        }
        OlasiDeprem d = sonuc.getDeprem();
        depremOzetiPaneli.baslikAyarla("Deprem Özeti – " + d.getDepremNo() + " (M = " + d.getBuyukluk() + ")");
        depremOzetiPaneli.degerAyarla(0, String.valueOf(sonuc.getKapananYolSayisi()));
        depremOzetiPaneli.degerAyarla(1, String.valueOf(sonuc.getToplamTahliyeNufusu()));
        depremOzetiPaneli.degerAyarla(2, String.valueOf(sonuc.getYerlestirilenNufus()));
        depremOzetiPaneli.degerAyarla(3, String.valueOf(sonuc.getYerlestirilemeyenNufus()));
        depremOzetiPaneli.degerAyarla(4, String.valueOf(sonuc.getToplamAtamaMesafesi()));
        depremOzetiPaneli.degerAyarla(5, String.valueOf(sonuc.getIzoleMahalleSayisi()));
        depremOzetiPaneli.degerAyarla(6, String.valueOf(sonuc.getKritikYolSayisi()));
        depremOzetiPaneli.degerAyarla(7, String.valueOf(sonuc.getDagitimToplamUzunluk()));
        depremOzetiPaneli.degerAyarla(8, String.valueOf(sonuc.getDagitimAgacSayisi()));
        depremNoAlani.setText(String.valueOf(d.getDepremNo()));
    }

    // Senaryodaki her buyukluk icin bir dugme + "Tumu" dugmesi
    private void buyuklukSeciciyiKur(double[] buyuklukler) {
        buyuklukPaneli.removeAll();
        buyuklukPaneli.add(new JLabel("Büyüklük:"));

        ButtonGroup grup = new ButtonGroup(); // gruptaki dugmelerden ayni anda yalnizca biri secili olur
        for (int i = 0; i < buyuklukler.length; i++) {
            final int indeks = i; // lambda icinde kullanilacak -> degismeyen bir kopya lazim
            JToggleButton dugme = new JToggleButton(String.valueOf(buyuklukler[i]));
            dugme.addActionListener(e -> buyuklukSecildi(indeks));
            grup.add(dugme);
            buyuklukPaneli.add(dugme);
        }
        JToggleButton tumuDugmesi = new JToggleButton("Tümü");
        tumuDugmesi.addActionListener(e -> buyuklukSecildi(-1));
        grup.add(tumuDugmesi);
        buyuklukPaneli.add(tumuDugmesi);
        tumuDugmesi.setSelected(true);
        seciliBuyuklukIndeksi = -1;

        buyuklukPaneli.revalidate(); // icerik degisti, yerlesimi yeniden hesapla
        buyuklukPaneli.repaint();
    }

    private void buyuklukSecildi(int indeks) {
        seciliBuyuklukIndeksi = indeks;               // ILERIDE: merkez ussune tiklayinca bu buyuklukteki deprem secilecek
        haritaPaneli.seciliBuyuklukAyarla(indeks);    // haritada yalnizca bu buyuklukteki merkez usleri
    }
}
