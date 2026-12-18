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
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import dosya.DosyaOkuyucu;
import dosya.DosyaYazici;
import model.DepremSonucu;
import model.Mahalle;
import model.OlasiDeprem;
import model.Senaryo;
import model.Yol;
import simulasyon.Simulasyon;
import simulasyon.SimulasyonSonucu;
import yapilar.DinamikDizi;

// Uygulamanin ana penceresi.
// Yerlesim:  UST = butonlar + secimler | ORTA = harita + lejant | SAG = bilgi panelleri | ALT = durum cubugu
public class AnaPencere extends JFrame {

    private Senaryo senaryo; // yuklu senaryo (yoksa null)
    private String senaryoKlasoru; // Kaydet'te cikti klasorunu bulmak icin

    // simulasyon bitince dolar (bitmeden null)
    private Simulasyon simulasyon;
    private SimulasyonSonucu simulasyonSonucu;

    // secimler
    private DepremSonucu seciliDeprem;
    private Mahalle seciliMahalle;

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
            "Mahalle", "Ad", "Tahliye nüfusu", "Atandığı alan", "Yol mesafesi (m)", "İzole" });

    private final BilgiPaneli seciliYolPaneli = new BilgiPaneli("Seçili Yol", new String[] {
            "Yol", "Kapanma sayısı", "Kritik olma sayısı" });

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
        simulasyonDugmesi.addActionListener(e -> simulasyonuBaslat());
        enKotuDepremDugmesi.addActionListener(e -> enKotuDepremiSec());
        kaydetDugmesi.addActionListener(e -> kaydet());
        depremNoAlani.addActionListener(e -> depremNoGirildi()); // Enter'a basilinca

        // haritadaki tiklamalar
        haritaPaneli.tiklamaDinleyiciAyarla(new HaritaPaneli.TiklamaDinleyici() {
            @Override
            public void merkezTiklandi(int depremNo) {
                depremSec(depremNo);
            }

            @Override
            public void mahalleTiklandi(Mahalle mahalle) {
                mahalleSec(mahalle);
            }

            @Override
            public void yolTiklandi(Yol yol) {
                yolGoster(yol);
            }
        });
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
        sag.add(seciliYolPaneli);
        sag.add(Box.createVerticalGlue()); // kalan bosluk en alta

        JScrollPane kaydirma = new JScrollPane(sag,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.setPreferredSize(new Dimension(360, 0)); // sabit genislik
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
        simulasyonDugmesi.setToolTipText("Önce bir senaryo seçin");
        enKotuDepremDugmesi.setToolTipText("Önce simülasyonu başlatın");
        kaydetDugmesi.setToolTipText("Önce simülasyonu başlatın");
        depremNoAlani.setToolTipText("Deprem numarasını yazıp Enter'a basın");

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
        senaryoKlasoru = klasorYolu;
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

        // yeni senaryo: eski simulasyon ve secimler gecersiz
        simulasyon = null;
        simulasyonSonucu = null;
        seciliMahalle = null;
        simulasyonOzetiPaneli.temizle();
        depremGoster(null); // eski senaryodan kalan deprem secimi temizlensin
        depremNoAlani.setText("");
        seciliMahallePaneli.temizle();
        seciliYolPaneli.temizle();

        simulasyonDugmesi.setEnabled(true);
        simulasyonDugmesi.setToolTipText(null);
        enKotuDepremDugmesi.setEnabled(false);
        kaydetDugmesi.setEnabled(false);
        depremNoAlani.setEnabled(false);

        durumEtiketi.setText(senaryo.getGraf().getDugumSayisi() + " düğüm, "
                + senaryo.getGraf().getYollar().getBoyut() + " yol, "
                + senaryo.getMahalleler().getBoyut() + " mahalle, "
                + senaryo.getToplanmaAlanlari().getBoyut() + " toplanma alanı, "
                + senaryo.getDepolar().getBoyut() + " depo yüklendi.");
    }

    // Bir deprem secildiginde: Deprem Ozeti paneli + harita katmanlari.
    // Simulasyon baglaninca deprem no alani, merkez ussune tiklama ve "En Kotu Deprem" bunu cagiracak.
    public void depremGoster(DepremSonucu sonuc) {
        seciliDeprem = sonuc;
        haritaPaneli.depremSonucuAyarla(sonuc);
        if (seciliMahalle != null) {
            mahalleSec(seciliMahalle); // secili mahalle kalir, bilgisi yeni depreme gore guncellenir
        }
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

    // ================= Simulasyon (arka planda) =================

    private void simulasyonuBaslat() {
        if (senaryo == null) {
            return;
        }
        // calisirken tekrar basilmasin, senaryo degistirilmesin
        senaryoSecDugmesi.setEnabled(false);
        simulasyonDugmesi.setEnabled(false);
        enKotuDepremDugmesi.setEnabled(false);
        kaydetDugmesi.setEnabled(false);
        depremNoAlani.setEnabled(false);
        durumEtiketi.setText("Simülasyon çalışıyor...");
        long baslangic = System.nanoTime();

        // SwingWorker: doInBackground AYRI bir is parcacigindadir (arayuz donmaz),
        // done ise arayuz is parcacigindadir (Swing bilesenleri yalnizca orada degistirilir)
        SwingWorker<Void, Void> isci = new SwingWorker<Void, Void>() {
            private Simulasyon yeniSimulasyon;
            private SimulasyonSonucu yeniSonuc;

            @Override
            protected Void doInBackground() {
                yeniSimulasyon = new Simulasyon(senaryo);
                // her deprem bitince: ilerleme cubugunu ARAYUZ is parcaciginda guncelle (invokeLater)
                yeniSimulasyon.tumDepremleriCalistir((islenen, toplam) ->
                        SwingUtilities.invokeLater(() -> ilerlemeGoster(islenen, toplam)));
                yeniSonuc = new SimulasyonSonucu(yeniSimulasyon); // Kural 11 + Kural 12
                return null;
            }

            @Override
            protected void done() {
                senaryoSecDugmesi.setEnabled(true);
                simulasyonDugmesi.setEnabled(true);
                try {
                    get(); // doInBackground'da hata olduysa burada yakalanir
                } catch (Exception hata) {
                    JOptionPane.showMessageDialog(AnaPencere.this, "Simülasyon hatası:\n" + hata.getMessage(),
                            "Hata", JOptionPane.ERROR_MESSAGE);
                    durumEtiketi.setText("Simülasyon tamamlanamadı.");
                    return;
                }
                double sure = (System.nanoTime() - baslangic) / 1e9;
                simulasyonBitti(yeniSimulasyon, yeniSonuc, sure);
            }
        };
        isci.execute();
    }

    private void ilerlemeGoster(int islenen, int toplam) {
        ilerlemeCubugu.setMaximum(toplam);
        ilerlemeCubugu.setValue(islenen);
        ilerlemeCubugu.setString(islenen + " / " + toplam + " olası deprem");
    }

    private void simulasyonBitti(Simulasyon yeniSimulasyon, SimulasyonSonucu yeniSonuc, double sureSaniye) {
        simulasyon = yeniSimulasyon;
        simulasyonSonucu = yeniSonuc;

        simulasyonOzetiPaneli.degerAyarla(0, String.valueOf(yeniSonuc.getOlasiDepremSayisi()));
        simulasyonOzetiPaneli.degerAyarla(1, String.valueOf(yeniSonuc.getToplamKapanma()));
        simulasyonOzetiPaneli.degerAyarla(2, String.valueOf(yeniSonuc.getToplamTahliyeNufusu()));
        simulasyonOzetiPaneli.degerAyarla(3, String.valueOf(yeniSonuc.getToplamYerlestirilemeyenNufus()));
        simulasyonOzetiPaneli.degerAyarla(4, String.valueOf(yeniSonuc.getToplamIzoleNufus()));
        simulasyonOzetiPaneli.degerAyarla(5, yeniSonuc.getEnRiskliYol());
        simulasyonOzetiPaneli.degerAyarla(6, yeniSonuc.getEnRiskliMahalle());
        simulasyonOzetiPaneli.degerAyarla(7, yeniSonuc.getEnCokDolanAlan());
        simulasyonOzetiPaneli.degerAyarla(8, yeniSonuc.getEnKotuDeprem());
        simulasyonOzetiPaneli.degerAyarla(9, yeniSonuc.guclendirilecekYollarMetni());

        int toplam = yeniSonuc.getOlasiDepremSayisi();
        ilerlemeCubugu.setMaximum(Math.max(toplam, 1));
        ilerlemeCubugu.setValue(toplam);
        ilerlemeCubugu.setString(toplam + " / " + toplam + " olası deprem");

        enKotuDepremDugmesi.setEnabled(true);
        enKotuDepremDugmesi.setToolTipText(null);
        kaydetDugmesi.setEnabled(true);
        kaydetDugmesi.setToolTipText(null);
        depremNoAlani.setEnabled(true);
        depremGoster(null); // eski secim artik gecersiz
        depremNoAlani.setText("");
        double yuvarlanmis = Math.round(sureSaniye * 10) / 10.0; // 1 basamak
        durumEtiketi.setText("Simülasyon tamamlandı (" + yuvarlanmis + " s). "
                + "Bir merkez üssüne tıklayın veya deprem numarası girin.");
    }

    // ================= Deprem secimi =================

    // Kayitli sonuctan gosterir, yeniden hesaplama yok (Ister 7)
    private void depremSec(int depremNo) {
        if (simulasyon == null) {
            durumEtiketi.setText("Deprem seçmek için önce simülasyonu başlatın.");
            return;
        }
        DepremSonucu sonuc = simulasyon.sonucGetir(depremNo);
        if (sonuc == null) {
            JOptionPane.showMessageDialog(this, depremNo + " numaralı olası deprem yok.\n"
                    + "Geçerli numaralar: 1 – " + simulasyonSonucu.getOlasiDepremSayisi(),
                    "Deprem bulunamadı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        depremGoster(sonuc);
        durumEtiketi.setText("Deprem " + depremNo + " seçildi.");
    }

    private void depremNoGirildi() {
        String yazi = depremNoAlani.getText().trim();
        try {
            depremSec(Integer.parseInt(yazi));
        } catch (NumberFormatException hata) {
            JOptionPane.showMessageDialog(this, "Lütfen bir tam sayı girin.", "Geçersiz numara",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void enKotuDepremiSec() {
        if (simulasyonSonucu == null) {
            return;
        }
        String enKotu = simulasyonSonucu.getEnKotuDeprem();
        if (enKotu.equals("-")) {
            JOptionPane.showMessageDialog(this, "Hiçbir depremde yerleştirilemeyen nüfus yok.",
                    "En Kötü Deprem", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        depremSec(Integer.parseInt(enKotu));
    }

    // ================= Mahalle ve yol tiklama =================

    private void mahalleSec(Mahalle mahalle) {
        seciliMahalle = mahalle;
        seciliMahallePaneli.degerAyarla(0, mahalle.getId());
        seciliMahallePaneli.degerAyarla(1, mahalle.getAd());

        if (seciliDeprem == null) { // deprem secili degilse yalnizca kimlik ve ad
            for (int satir = 2; satir <= 5; satir++) {
                seciliMahallePaneli.degerAyarla(satir, "–");
            }
            haritaPaneli.seciliMahalleAyarla(mahalle, null);
            return;
        }

        // bu mahallenin bu depremdeki atama kaydi (tahliye 0 ise kayit yoktur)
        DepremSonucu.MahalleAtamaSonucu atama = null;
        DinamikDizi<DepremSonucu.MahalleAtamaSonucu> atamalar = seciliDeprem.getAtamaSonuclari();
        for (int i = 0; i < atamalar.getBoyut(); i++) {
            if (atamalar.getir(i).mahalle.getId().equals(mahalle.getId())) {
                atama = atamalar.getir(i);
                break;
            }
        }

        boolean izole = false;
        DinamikDizi<Mahalle> izoleler = seciliDeprem.getIzoleMahalleler();
        for (int i = 0; i < izoleler.getBoyut(); i++) {
            if (izoleler.getir(i).getId().equals(mahalle.getId())) {
                izole = true;
                break;
            }
        }

        if (atama == null) {
            seciliMahallePaneli.degerAyarla(2, "0");
            seciliMahallePaneli.degerAyarla(3, "– (tahliye yok)");
            seciliMahallePaneli.degerAyarla(4, "–");
        } else if (atama.yerlestirildiMi()) {
            seciliMahallePaneli.degerAyarla(2, String.valueOf(atama.tahliyeNufusu));
            seciliMahallePaneli.degerAyarla(3, atama.atananAlan.getId());
            seciliMahallePaneli.degerAyarla(4, String.valueOf(atama.yolMesafesi));
        } else {
            seciliMahallePaneli.degerAyarla(2, String.valueOf(atama.tahliyeNufusu));
            seciliMahallePaneli.degerAyarla(3, "Yerleştirilemedi");
            seciliMahallePaneli.degerAyarla(4, "–");
        }
        seciliMahallePaneli.degerAyarla(5, izole ? "Evet" : "Hayır");
        haritaPaneli.seciliMahalleAyarla(mahalle, atama); // rota yalnizca Atama katmani aciksa cizilir
    }

    private void yolGoster(Yol yol) {
        seciliYolPaneli.degerAyarla(0, yol.getId() + " (" + yol.getUzunluk() + " m)");
        if (simulasyonSonucu == null) { // sayaclar simulasyondan sonra belli olur
            seciliYolPaneli.degerAyarla(1, "–");
            seciliYolPaneli.degerAyarla(2, "–");
        } else {
            seciliYolPaneli.degerAyarla(1, String.valueOf(simulasyonSonucu.yolKapanmaSayisi(yol.getId())));
            seciliYolPaneli.degerAyarla(2, String.valueOf(simulasyonSonucu.yolKritikSayisi(yol.getId())));
        }
    }

    // ================= Kaydet =================

    // Senaryo klasorunun yaninda "senaryo_adi_cikti"; deprem seciliyse icinde "deprem_N" alt klasoru
    private void kaydet() {
        if (simulasyon == null) {
            return;
        }
        File klasor = DosyaYazici.ciktiKlasoru(senaryoKlasoru, senaryo.getSenaryoAdi());
        try {
            DosyaYazici.simulasyonDosyalariniYaz(klasor, simulasyon, simulasyonSonucu);
            String mesaj = "Simülasyon dosyaları kaydedildi:\n" + klasor.getPath();
            if (seciliDeprem != null) {
                File depremKlasoru = new File(klasor, "deprem_" + seciliDeprem.getDeprem().getDepremNo());
                DosyaYazici.depremDosyalariniYaz(depremKlasoru, seciliDeprem);
                mesaj += "\n\nSeçili deprem dosyaları:\n" + depremKlasoru.getPath();
            }
            JOptionPane.showMessageDialog(this, mesaj, "Kaydedildi", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception hata) {
            JOptionPane.showMessageDialog(this, "Kaydedilemedi:\n" + hata.getMessage(), "Hata",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
