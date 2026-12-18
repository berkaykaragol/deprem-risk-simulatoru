package arayuz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import javax.swing.JPanel;

import algoritma.MesafeHesabi;
import model.Depo;
import model.DepremSonucu;
import model.Dugum;
import model.Mahalle;
import model.OlasiDeprem;
import model.Senaryo;
import model.ToplanmaAlani;
import model.Yol;
import yapilar.DinamikDizi;
import yapilar.HashTablosu;

// Haritayi cizen panel: yol agi, mahalleler, toplanma alanlari, depolar, olasi merkez usleri.
// Fare tekerlegi ile yakinlastirma, surukleyerek kaydirma, cift tikla haritayi sigdirma.
public class HaritaPaneli extends JPanel {

    // ---- Renkler: PDF "Harita gosterimi" tablosuna gore ----
    public static final Color ACIK_YOL_RENK = new Color(175, 175, 175); // ince gri
    public static final Color KAPANAN_YOL_RENK = new Color(220, 40, 40); // kirmizi kesikli
    public static final Color KRITIK_YOL_RENK = new Color(245, 150, 30); // kalin turuncu
    public static final Color DAGITIM_RENK = new Color(35, 140, 65); // kalin yesil
    public static final Color ROTA_RENK = new Color(30, 100, 220); // kalin mavi
    public static final Color MAHALLE_RENK = new Color(35, 90, 200); // mavi nokta
    public static final Color IZOLE_RENK = new Color(240, 80, 150); // pembe nokta, siyah kenar
    public static final Color ALAN_RENK = new Color(40, 150, 70); // yesil kare
    public static final Color DEPO_RENK = new Color(125, 60, 185); // mor ucgen
    public static final Color MERKEZ_RENK = new Color(220, 30, 30); // kirmizi yildiz
    public static final Color OLASI_MERKEZ_RENK = new Color(150, 150, 150); // gri arti
    public static final Color ETKI_RENK = new Color(150, 95, 45); // kahverengi daire

    // ---- Cizgi kalinliklari / stilleri ----
    private static final BasicStroke INCE_CIZGI = new BasicStroke(1f);
    private static final BasicStroke KALIN_CIZGI = new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final BasicStroke KESIKLI_CIZGI = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
            10f, new float[] { 6f, 4f }, 0f);
    private static final BasicStroke NOKTALI_CIZGI = new BasicStroke(1.5f, BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND, 10f, new float[] { 1f, 4f }, 0f);

    private static final double KENAR_BOSLUGU = 30; // harita ile panel kenari arasi bosluk (piksel)
    // 1 derece enlem kac km: 2 * pi * R / 360 (R = 6371 km, Kural 1 ile ayni
    // yaricap)
    private static final double KM_PER_DERECE = 6371.0 * Math.PI / 180.0;

    private Senaryo senaryo; // null ise henuz senaryo yuklenmedi
    private DinamikDizi<OlasiDeprem> olasiDepremler; // Kural 3'e gore uretilen tum olasi depremler
    private int seciliBuyuklukIndeksi = -1; // -1 = "Tumu"

    // secili depremin sonucu (null ise yalnizca temel harita cizilir)
    private DepremSonucu depremSonucu;
    // "bu yol kapali mi / bu mahalle izole mi" sorusunu hizli cevaplamak icin kendi
    // hash tablolarimiz
    private HashTablosu<Yol> kapananYolTablosu;
    private HashTablosu<Mahalle> izoleMahalleTablosu;

    // secili mahalle (mavi halka) ve o depremdeki atama kaydi (mavi rota) - Atama katmani
    private Mahalle seciliMahalle;
    private DepremSonucu.MahalleAtamaSonucu seciliAtama; // yerlestirilmediyse ya da tahliye yoksa null

    // haritadaki tiklamalari AnaPencere'ye bildirmek icin
    private TiklamaDinleyici tiklamaDinleyici;

    // Haritada neye tiklandigini AnaPencere'ye haber veren arayuz
    public interface TiklamaDinleyici {
        void merkezTiklandi(int depremNo);   // olasi merkez ussu -> secilecek depremin numarasi
        void mahalleTiklandi(Mahalle mahalle);
        void yolTiklandi(Yol yol);
    }

    // senaryonun sinir kutusu: tum dugumlerin en kucuk / en buyuk enlem-boylami
    private double minEnlem, maxEnlem, minBoylam, maxBoylam;
    // boylam derecesi kuzeye cikildikca kisalir; harita basik gorunmesin diye
    // cos(ortalama enlem) ile duzeltiyoruz
    private double boylamDuzeltme;

    // gorunum durumu (yakinlastirma + kaydirma)
    private double olcek; // 1 "dunya birimi" (derece) kac piksel
    private double sigdirmaOlcegi; // haritanin panele tam sigdigi olcek (yakinlastirma sinirlari icin)
    private double kaydirmaX, kaydirmaY; // dunya koordinatindaki (0,0) noktasinin ekrandaki yeri
    private boolean sigdirmaGerekli = true;

    // katmanlar: uygulama acildiginda hepsi acik olmali (PDF)
    private boolean hasarAcik = true;
    private boolean atamaAcik = true;
    private boolean izoleAcik = true;
    private boolean kritikAcik = true;
    private boolean dagitimAcik = true;

    // surukleme icin farenin son konumu
    private int sonFareX, sonFareY;

    public HaritaPaneli() {
        setBackground(new Color(252, 252, 250));

        FareDinleyici dinleyici = new FareDinleyici();
        addMouseListener(dinleyici); // tiklama, basma
        addMouseMotionListener(dinleyici); // surukleme
        addMouseWheelListener(dinleyici); // tekerlek

        // pencere boyutu degisince haritayi yeniden sigdir
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                sigdirmaGerekli = true;
                repaint();
            }
        });
    }

    // ================= Disaridan cagrilan metotlar =================

    // Yeni senaryo yuklenince AnaPencere bunu cagirir
    public void senaryoAyarla(Senaryo senaryo) {
        this.senaryo = senaryo;
        sinirlariHesapla();

        // olasi depremleri Ali'nin MesafeHesabi sinifi uretiyor (Kural 3) -> ayni
        // kurali ikinci kez yazmiyoruz
        double[] buyuklukler = senaryo.getRiskBuyuklukleri();
        if (buyuklukler == null) {
            buyuklukler = new double[0];
        }
        olasiDepremler = MesafeHesabi.olasiDepremleriUret(
                senaryo.getGraf().getDugumListesi(), senaryo.getIzgaraBoyutu(), buyuklukler);
        seciliBuyuklukIndeksi = -1;
        seciliMahalle = null;
        seciliAtama = null;
        depremSonucuAyarla(null); // yeni senaryoda secili deprem yok

        sigdirmaGerekli = true;
        repaint();
    }

    // Bir deprem secilince AnaPencere bunu cagirir; katmanlar bu sonuca gore
    // cizilir.
    // Not: yol.isKapali()'ye BAKMIYORUZ, o bayrak simulasyonda en son islenen
    // depremi gosterir.
    public void depremSonucuAyarla(DepremSonucu sonuc) {
        depremSonucu = sonuc;
        kapananYolTablosu = new HashTablosu<>();
        izoleMahalleTablosu = new HashTablosu<>();
        if (sonuc != null) {
            DinamikDizi<DepremSonucu.HasarKaydi> hasar = sonuc.getHasarKayitlari();
            for (int i = 0; i < hasar.getBoyut(); i++) {
                Yol yol = hasar.getir(i).yol;
                kapananYolTablosu.ekle(yol.getId(), yol);
            }
            DinamikDizi<Mahalle> izoleler = sonuc.getIzoleMahalleler();
            for (int i = 0; i < izoleler.getBoyut(); i++) {
                izoleMahalleTablosu.ekle(izoleler.getir(i).getId(), izoleler.getir(i));
            }
        }
        repaint();
    }

    public void tiklamaDinleyiciAyarla(TiklamaDinleyici dinleyici) {
        tiklamaDinleyici = dinleyici;
    }

    // Mahalle secilince AnaPencere cagirir: halka + (Atama katmani aciksa) rota cizilir
    public void seciliMahalleAyarla(Mahalle mahalle, DepremSonucu.MahalleAtamaSonucu atama) {
        seciliMahalle = mahalle;
        seciliAtama = atama;
        repaint();
    }

    // Buyukluk seciciden gelir: haritada yalnizca o buyuklukteki olasi merkez
    // usleri gosterilir (PDF)
    public void seciliBuyuklukAyarla(int indeks) {
        seciliBuyuklukIndeksi = indeks;
        repaint();
    }

    // Katman ac/kapa: yalnizca gorunum degisir, yeniden hesaplama yapilmaz (PDF)
    public void katmanAyarla(String katman, boolean acik) {
        switch (katman) {
            case "hasar":
                hasarAcik = acik;
                break;
            case "atama":
                atamaAcik = acik;
                break;
            case "izole":
                izoleAcik = acik;
                break;
            case "kritik":
                kritikAcik = acik;
                break;
            case "dagitim":
                dagitimAcik = acik;
                break;
        }
        repaint();
    }

    // ================= Koordinat donusumleri =================

    private void sinirlariHesapla() {
        DinamikDizi<Dugum> dugumler = senaryo.getGraf().getDugumListesi();
        if (dugumler.getBoyut() == 0) {
            minEnlem = maxEnlem = minBoylam = maxBoylam = 0;
            boylamDuzeltme = 1;
            return;
        }
        minEnlem = Double.MAX_VALUE;
        maxEnlem = -Double.MAX_VALUE;
        minBoylam = Double.MAX_VALUE;
        maxBoylam = -Double.MAX_VALUE;
        for (int i = 0; i < dugumler.getBoyut(); i++) {
            Dugum d = dugumler.getir(i);
            if (d.getEnlem() < minEnlem)
                minEnlem = d.getEnlem();
            if (d.getEnlem() > maxEnlem)
                maxEnlem = d.getEnlem();
            if (d.getBoylam() < minBoylam)
                minBoylam = d.getBoylam();
            if (d.getBoylam() > maxBoylam)
                maxBoylam = d.getBoylam();
        }
        double ortalamaEnlem = (minEnlem + maxEnlem) / 2;
        boylamDuzeltme = Math.cos(Math.toRadians(ortalamaEnlem));
    }

    // enlem/boylam -> "dunya" koordinati (derece cinsinden, sol ust kose 0,0)
    private double dunyaX(double boylam) {
        return (boylam - minBoylam) * boylamDuzeltme;
    }

    private double dunyaY(double enlem) {
        return maxEnlem - enlem; // ekranda y asagi dogru artar, kuzey yukarida kalsin diye ters
    }

    // dunya koordinati -> ekran pikseli (yakinlastirma + kaydirma uygulanmis)
    private double ekranX(double boylam) {
        return kaydirmaX + dunyaX(boylam) * olcek;
    }

    private double ekranY(double enlem) {
        return kaydirmaY + dunyaY(enlem) * olcek;
    }

    // Haritayi panelin ortasina, tamamen gorunecek sekilde yerlestirir
    private void haritayiSigdir() {
        double dunyaGenislik = Math.max((maxBoylam - minBoylam) * boylamDuzeltme, 1e-9);
        double dunyaYukseklik = Math.max(maxEnlem - minEnlem, 1e-9);
        double kullanilabilirGenislik = Math.max(getWidth() - 2 * KENAR_BOSLUGU, 10);
        double kullanilabilirYukseklik = Math.max(getHeight() - 2 * KENAR_BOSLUGU, 10);

        olcek = Math.min(kullanilabilirGenislik / dunyaGenislik, kullanilabilirYukseklik / dunyaYukseklik);
        sigdirmaOlcegi = olcek;
        kaydirmaX = (getWidth() - dunyaGenislik * olcek) / 2;
        kaydirmaY = (getHeight() - dunyaYukseklik * olcek) / 2;
        sigdirmaGerekli = false;
    }

    // ================= Cizim =================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create(); // kopya: ayarlarimiz panelin disina tasmasin
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        if (senaryo == null) {
            bosMesajCiz(g2);
            g2.dispose();
            return;
        }
        if (sigdirmaGerekli && getWidth() > 0 && getHeight() > 0) {
            haritayiSigdir();
        }

        // Cizim sirasi onemli: once alttaki cizgiler, sonra ustteki noktalar
        yollariCiz(g2); // acik yollar (her zaman gorunur)
        if (depremSonucu != null) {
            if (dagitimAcik)
                dagitimAginiCiz(g2);
            if (kritikAcik)
                kritikYollariCiz(g2);
            if (hasarAcik)
                kapananYollariCiz(g2);
            if (hasarAcik)
                etkiSinirlariniCiz(g2);
            if (atamaAcik && seciliAtama != null && seciliAtama.yerlestirildiMi()) {
                cizgiStiliAyarla(g2, "rota"); // kalin mavi
                rotaCiz(g2, seciliAtama.rota);
            }
        }
        olasiMerkezleriCiz(g2);
        if (depremSonucu != null && hasarAcik) {
            OlasiDeprem d = depremSonucu.getDeprem();
            merkezUssuCiz(g2, ekranX(d.getBoylam()), ekranY(d.getEnlem())); // + isaretinin ustune yildiz
        }
        mahalleleriCiz(g2);
        toplanmaAlanlariniCiz(g2);
        depolariCiz(g2);
        if (atamaAcik && seciliMahalle != null) { // secili mahalle: mavi halka (Atama katmani)
            Dugum d = seciliMahalle.getDugum();
            seciliMahalleCiz(g2, ekranX(d.getBoylam()), ekranY(d.getEnlem()));
        }

        baslikCiz(g2);
        g2.dispose();
    }

    private void yollariCiz(Graphics2D g2) {
        cizgiStiliAyarla(g2, "acik");
        DinamikDizi<Yol> yollar = senaryo.getGraf().getYollar();
        for (int i = 0; i < yollar.getBoyut(); i++) {
            Yol yol = yollar.getir(i);
            if (kapananYolTablosu != null && kapananYolTablosu.iceriyorMu(yol.getId())) {
                continue; // kapanan yol "acik yol" degil; Hasar katmaninda kirmizi kesikli cizilir
            }
            yolCiz(g2, yol);
        }
    }

    // Olasi merkez usleri: secili buyukluktekiler cizilir.
    // "Tumu" seciliyken ayni noktada her buyukluk icin bir deprem var; noktayi bir
    // kez cizmek icin ilk buyukluk yeterli.
    private void olasiMerkezleriCiz(Graphics2D g2) {
        double[] buyuklukler = senaryo.getRiskBuyuklukleri();
        if (olasiDepremler == null || buyuklukler == null || buyuklukler.length == 0) {
            return;
        }
        double cizilecekBuyukluk = (seciliBuyuklukIndeksi == -1)
                ? buyuklukler[0]
                : buyuklukler[seciliBuyuklukIndeksi];

        for (int i = 0; i < olasiDepremler.getBoyut(); i++) {
            OlasiDeprem deprem = olasiDepremler.getir(i);
            if (deprem.getBuyukluk() == cizilecekBuyukluk) {
                olasiMerkezCiz(g2, ekranX(deprem.getBoylam()), ekranY(deprem.getEnlem()));
            }
        }
    }

    private void mahalleleriCiz(Graphics2D g2) {
        DinamikDizi<Mahalle> mahalleler = senaryo.getMahalleler();
        for (int i = 0; i < mahalleler.getBoyut(); i++) {
            Mahalle mahalle = mahalleler.getir(i);
            Dugum d = mahalle.getDugum();
            boolean izole = izoleAcik && izoleMahalleTablosu != null
                    && izoleMahalleTablosu.iceriyorMu(mahalle.getId());
            if (izole) {
                izoleMahalleCiz(g2, ekranX(d.getBoylam()), ekranY(d.getEnlem()));
            } else {
                mahalleCiz(g2, ekranX(d.getBoylam()), ekranY(d.getEnlem())); // katman kapaliyken normal mahalle
            }
        }
    }

    private void toplanmaAlanlariniCiz(Graphics2D g2) {
        DinamikDizi<ToplanmaAlani> alanlar = senaryo.getToplanmaAlanlari();
        for (int i = 0; i < alanlar.getBoyut(); i++) {
            Dugum d = alanlar.getir(i).getDugum();
            toplanmaAlaniCiz(g2, ekranX(d.getBoylam()), ekranY(d.getEnlem()));
        }
    }

    private void depolariCiz(Graphics2D g2) {
        DinamikDizi<Depo> depolar = senaryo.getDepolar();
        for (int i = 0; i < depolar.getBoyut(); i++) {
            Dugum d = depolar.getir(i).getDugum();
            depoCiz(g2, ekranX(d.getBoylam()), ekranY(d.getEnlem()));
        }
    }

    // ---- Katmanlar ----

    private void kapananYollariCiz(Graphics2D g2) {
        cizgiStiliAyarla(g2, "kapanan");
        DinamikDizi<DepremSonucu.HasarKaydi> hasar = depremSonucu.getHasarKayitlari();
        for (int i = 0; i < hasar.getBoyut(); i++) {
            yolCiz(g2, hasar.getir(i).yol);
        }
    }

    private void kritikYollariCiz(Graphics2D g2) {
        cizgiStiliAyarla(g2, "kritik");
        DinamikDizi<Yol> kritikler = depremSonucu.getKritikYollar();
        for (int i = 0; i < kritikler.getBoyut(); i++) {
            yolCiz(g2, kritikler.getir(i));
        }
    }

    // Dagitim agi: her baglanti, iki nokta arasindaki gercek en kisa yol uzerinden
    // cizilir
    private void dagitimAginiCiz(Graphics2D g2) {
        cizgiStiliAyarla(g2, "dagitim");
        DinamikDizi<DepremSonucu.DagitimKenari> kenarlar = depremSonucu.getDagitimAgiKenarlari();
        for (int i = 0; i < kenarlar.getBoyut(); i++) {
            rotaCiz(g2, kenarlar.getir(i).rota);
        }
    }

    // Etki siniri: I = M - log2(1 + d) => d = 2^(M - I) - 1 (km)
    private void etkiSinirlariniCiz(Graphics2D g2) {
        OlasiDeprem d = depremSonucu.getDeprem();
        double x = ekranX(d.getBoylam());
        double y = ekranY(d.getEnlem());
        double[] siddetler = { 6.0, 5.0, 4.0 };
        String[] stiller = { "duz", "kesikli", "noktali" };
        for (int k = 0; k < siddetler.length; k++) {
            double yaricapKm = Math.pow(2, d.getBuyukluk() - siddetler[k]) - 1;
            if (yaricapKm <= 0) {
                continue; // bu depremde o siddete hic ulasilmiyor
            }
            double yaricapPiksel = (yaricapKm / KM_PER_DERECE) * olcek; // km -> derece -> piksel
            etkiSiniriCiz(g2, x, y, yaricapPiksel, stiller[k]);
        }
    }

    // Tek bir yolu iki ucu arasinda duz cizgi olarak cizer (stil onceden ayarlanmis
    // olmali)
    private void yolCiz(Graphics2D g2, Yol yol) {
        Dugum d1 = yol.getDugum1();
        Dugum d2 = yol.getDugum2();
        g2.draw(new Line2D.Double(
                ekranX(d1.getBoylam()), ekranY(d1.getEnlem()),
                ekranX(d2.getBoylam()), ekranY(d2.getEnlem())));
    }

    // Dugum sirasini takip eden kirik cizgi (dagitim agi ve ileride atama rotasi
    // icin)
    private void rotaCiz(Graphics2D g2, DinamikDizi<Dugum> rota) {
        if (rota == null || rota.getBoyut() < 2) {
            return;
        }
        Path2D cizgi = new Path2D.Double();
        for (int i = 0; i < rota.getBoyut(); i++) {
            Dugum d = rota.getir(i);
            if (i == 0)
                cizgi.moveTo(ekranX(d.getBoylam()), ekranY(d.getEnlem()));
            else
                cizgi.lineTo(ekranX(d.getBoylam()), ekranY(d.getEnlem()));
        }
        g2.draw(cizgi);
    }

    private void baslikCiz(Graphics2D g2) {
        String baslik;
        if (depremSonucu != null) { // PDF ornegindeki gibi: "Harita – Deprem 170 (M = 6.5)"
            OlasiDeprem d = depremSonucu.getDeprem();
            baslik = "Harita – Deprem " + d.getDepremNo() + " (M = " + d.getBuyukluk() + ")";
        } else {
            String ad = senaryo.getSenaryoAdi();
            baslik = "Harita – " + (ad == null ? "" : ad);
        }
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g2.setColor(new Color(60, 60, 60));
        g2.drawString(baslik, 12, 22);

        String ipucu = "Tekerlek: yakınlaştır   •   Sürükle: kaydır   •   Çift tık: sığdır";
        g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        g2.setColor(new Color(150, 150, 150));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(ipucu, getWidth() - fm.stringWidth(ipucu) - 12, getHeight() - 10);
    }

    private void bosMesajCiz(Graphics2D g2) {
        String mesaj = "Başlamak için \"Senaryo Seç\" ile bir senaryo klasörü seçin.";
        g2.setFont(getFont().deriveFont(Font.PLAIN, 15f));
        g2.setColor(new Color(130, 130, 130));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(mesaj, (getWidth() - fm.stringWidth(mesaj)) / 2, getHeight() / 2);
    }

    // ================= Simge cizim yardimcilari =================
    // static: hem harita hem lejant (LejantPaneli) ayni simgeleri kullansin diye

    public static void cizgiStiliAyarla(Graphics2D g2, String tur) {
        switch (tur) {
            case "acik":
                g2.setColor(ACIK_YOL_RENK);
                g2.setStroke(INCE_CIZGI);
                break;
            case "kapanan":
                g2.setColor(KAPANAN_YOL_RENK);
                g2.setStroke(KESIKLI_CIZGI);
                break;
            case "kritik":
                g2.setColor(KRITIK_YOL_RENK);
                g2.setStroke(KALIN_CIZGI);
                break;
            case "dagitim":
                g2.setColor(DAGITIM_RENK);
                g2.setStroke(KALIN_CIZGI);
                break;
            case "rota":
                g2.setColor(ROTA_RENK);
                g2.setStroke(KALIN_CIZGI);
                break;
            default:
                g2.setColor(Color.BLACK);
                g2.setStroke(INCE_CIZGI);
        }
    }

    public static void mahalleCiz(Graphics2D g2, double x, double y) {
        double r = 4;
        g2.setColor(MAHALLE_RENK);
        g2.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    public static void izoleMahalleCiz(Graphics2D g2, double x, double y) {
        double r = 5.5;
        Ellipse2D daire = new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r);
        g2.setColor(IZOLE_RENK);
        g2.fill(daire);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(daire);
    }

    public static void seciliMahalleCiz(Graphics2D g2, double x, double y) {
        double r = 8;
        g2.setColor(ROTA_RENK);
        g2.setStroke(new BasicStroke(2.2f));
        g2.draw(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    public static void toplanmaAlaniCiz(Graphics2D g2, double x, double y) {
        double kenar = 9;
        g2.setColor(ALAN_RENK);
        g2.fill(new Rectangle2D.Double(x - kenar / 2, y - kenar / 2, kenar, kenar));
    }

    public static void depoCiz(Graphics2D g2, double x, double y) {
        Path2D ucgen = new Path2D.Double();
        ucgen.moveTo(x, y - 7);
        ucgen.lineTo(x - 7, y + 6);
        ucgen.lineTo(x + 7, y + 6);
        ucgen.closePath();
        g2.setColor(DEPO_RENK);
        g2.fill(ucgen);
    }

    public static void olasiMerkezCiz(Graphics2D g2, double x, double y) {
        double k = 4;
        g2.setColor(OLASI_MERKEZ_RENK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new Line2D.Double(x - k, y, x + k, y));
        g2.draw(new Line2D.Double(x, y - k, x, y + k));
    }

    // 5 koseli yildiz: 10 noktayi sirayla dis/ic yaricapta dolasiyoruz
    public static void merkezUssuCiz(Graphics2D g2, double x, double y) {
        double disYaricap = 8, icYaricap = 3.4;
        Path2D yildiz = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? disYaricap : icYaricap;
            double aci = Math.toRadians(-90 + i * 36);
            double px = x + r * Math.cos(aci);
            double py = y + r * Math.sin(aci);
            if (i == 0)
                yildiz.moveTo(px, py);
            else
                yildiz.lineTo(px, py);
        }
        yildiz.closePath();
        g2.setColor(MERKEZ_RENK);
        g2.fill(yildiz);
    }

    // Etki siniri dairesi. stil: "duz" (I=6.0), "kesikli" (I=5.0), "noktali"
    // (I=4.0)
    public static void etkiSiniriCiz(Graphics2D g2, double x, double y, double yaricapPiksel, String stil) {
        g2.setColor(ETKI_RENK);
        if (stil.equals("kesikli")) {
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f,
                    new float[] { 6f, 4f }, 0f));
        } else if (stil.equals("noktali")) {
            g2.setStroke(NOKTALI_CIZGI);
        } else {
            g2.setStroke(new BasicStroke(1.5f));
        }
        g2.draw(new Ellipse2D.Double(x - yaricapPiksel, y - yaricapPiksel, 2 * yaricapPiksel, 2 * yaricapPiksel));
    }

    // ================= Fare: yakinlastirma + kaydirma =================

    // ---- Tiklama yardimcilari: ekranda en yakin oge (piksel cinsinden) ----

    private static final double TIKLAMA_YARICAPI = 8; // nokta ogeler icin piksel
    private static final double YOL_TIKLAMA_MESAFESI = 5; // cizgiler icin piksel

    private Mahalle yakindakiMahalle(int fareX, int fareY) {
        Mahalle enYakin = null;
        double enKucuk = TIKLAMA_YARICAPI;
        DinamikDizi<Mahalle> mahalleler = senaryo.getMahalleler();
        for (int i = 0; i < mahalleler.getBoyut(); i++) {
            Dugum d = mahalleler.getir(i).getDugum();
            double mesafe = Math.hypot(ekranX(d.getBoylam()) - fareX, ekranY(d.getEnlem()) - fareY);
            if (mesafe <= enKucuk) {
                enKucuk = mesafe;
                enYakin = mahalleler.getir(i);
            }
        }
        return enYakin;
    }

    // Tiklanan + isaretinin depremi: secili buyuklukteki, "Tumu" seciliyse en buyuk buyuklukteki (PDF)
    private int yakindakiMerkez(int fareX, int fareY) {
        double[] buyuklukler = senaryo.getRiskBuyuklukleri();
        if (olasiDepremler == null || buyuklukler == null || buyuklukler.length == 0) {
            return -1;
        }
        OlasiDeprem enYakin = null;
        double enKucuk = TIKLAMA_YARICAPI;
        for (int i = 0; i < olasiDepremler.getBoyut(); i++) {
            OlasiDeprem d = olasiDepremler.getir(i);
            double mesafe = Math.hypot(ekranX(d.getBoylam()) - fareX, ekranY(d.getEnlem()) - fareY);
            if (mesafe <= enKucuk) {
                enKucuk = mesafe;
                enYakin = d;
            }
        }
        if (enYakin == null) {
            return -1;
        }
        // ayni izgara noktasindaki depremlerden dogru buyuklugu sec
        OlasiDeprem secilen = null;
        for (int i = 0; i < olasiDepremler.getBoyut(); i++) {
            OlasiDeprem d = olasiDepremler.getir(i);
            if (d.getSatirIndeks() != enYakin.getSatirIndeks() || d.getSutunIndeks() != enYakin.getSutunIndeks()) {
                continue;
            }
            if (seciliBuyuklukIndeksi != -1) {
                if (d.getBuyukluk() == buyuklukler[seciliBuyuklukIndeksi]) {
                    secilen = d;
                }
            } else if (secilen == null || d.getBuyukluk() > secilen.getBuyukluk()) {
                secilen = d;
            }
        }
        return (secilen == null) ? -1 : secilen.getDepremNo();
    }

    private Yol yakindakiYol(int fareX, int fareY) {
        Yol enYakin = null;
        double enKucuk = YOL_TIKLAMA_MESAFESI;
        DinamikDizi<Yol> yollar = senaryo.getGraf().getYollar();
        for (int i = 0; i < yollar.getBoyut(); i++) {
            Yol yol = yollar.getir(i);
            Dugum d1 = yol.getDugum1();
            Dugum d2 = yol.getDugum2();
            double mesafe = Line2D.ptSegDist(ekranX(d1.getBoylam()), ekranY(d1.getEnlem()),
                    ekranX(d2.getBoylam()), ekranY(d2.getEnlem()), fareX, fareY); // noktanin dogru parcasina uzakligi
            if (mesafe <= enKucuk) {
                enKucuk = mesafe;
                enYakin = yol;
            }
        }
        return enYakin;
    }

    private class FareDinleyici extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            sonFareX = e.getX();
            sonFareY = e.getY();
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (senaryo == null)
                return;
            kaydirmaX += e.getX() - sonFareX; // fare ne kadar kaydiysa harita da o kadar kaysin
            kaydirmaY += e.getY() - sonFareY;
            sonFareX = e.getX();
            sonFareY = e.getY();
            repaint();
        }

        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {
            if (senaryo == null)
                return;
            double donus = e.getPreciseWheelRotation(); // touchpad'de kucuk degerler de gelir
            if (donus == 0)
                return;
            double carpan = Math.pow(1.15, -donus); // yukari tekerlek = yakinlas
            double yeniOlcek = olcek * carpan;
            if (yeniOlcek < sigdirmaOlcegi * 0.5 || yeniOlcek > sigdirmaOlcegi * 60)
                return; // sinir
            // fare imlecinin altindaki nokta yerinde kalsin diye kaydirmayi da ayni oranda
            // olcekliyoruz
            kaydirmaX = e.getX() - (e.getX() - kaydirmaX) * carpan;
            kaydirmaY = e.getY() - (e.getY() - kaydirmaY) * carpan;
            olcek = yeniOlcek;
            repaint();
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 2) { // cift tik: haritayi bastaki haline getir
                sigdirmaGerekli = true;
                repaint();
                return;
            }
            if (senaryo == null || tiklamaDinleyici == null) {
                return;
            }
            // oncelik: mahalle > olasi merkez ussu > yol (ust uste binerse ustte cizilen kazanir)
            Mahalle mahalle = yakindakiMahalle(e.getX(), e.getY());
            if (mahalle != null) {
                tiklamaDinleyici.mahalleTiklandi(mahalle);
                return;
            }
            int depremNo = yakindakiMerkez(e.getX(), e.getY());
            if (depremNo != -1) {
                tiklamaDinleyici.merkezTiklandi(depremNo);
                return;
            }
            Yol yol = yakindakiYol(e.getX(), e.getY());
            if (yol != null) {
                tiklamaDinleyici.yolTiklandi(yol);
            }
        }
    }
}
