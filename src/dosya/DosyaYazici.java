package dosya;

import algoritma.Siralama;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import model.DepremSonucu;
import model.Mahalle;
import model.OlasiDeprem;
import model.Senaryo;
import model.ToplanmaAlani;
import model.Yol;
import simulasyon.Simulasyon;
import simulasyon.SimulasyonSonucu;
import yapilar.DinamikDizi;

// PDF "Cikti Dosyalari" bolumundeki formatla yazar:
//  - alanlar noktali virgulle ayrilir, satir basinda/sonunda bosluk yok
//  - bos kalan dosyaya tek satirda "-" yazilir
//  - ondalik sayilar Locale.US ile (Turkce sistemde 4,62 yazmasin diye)
public class DosyaYazici {

    // Senaryo klasorunun YANINDA "senaryo_adi_cikti" klasoru (ornek:
    // .../ornek_cikti)
    public static File ciktiKlasoru(String senaryoKlasoru, String senaryoAdi) {
        File senaryo = new File(senaryoKlasoru).getAbsoluteFile();
        return new File(senaryo.getParentFile(), senaryoAdi + "_cikti");
    }

    // ================= Simulasyon dosyalari =================

    public static void simulasyonDosyalariniYaz(File klasor, Simulasyon simulasyon, SimulasyonSonucu ozet)
            throws IOException {
        klasor.mkdirs();
        Senaryo senaryo = simulasyon.getSenaryo();

        // simulasyon_ozeti.txt (tablodaki sira)
        DinamikDizi<String> satirlar = new DinamikDizi<>();
        satirlar.ekle("OLASI_DEPREM_SAYISI;" + ozet.getOlasiDepremSayisi());
        satirlar.ekle("TOPLAM_KAPANMA;" + ozet.getToplamKapanma());
        satirlar.ekle("TOPLAM_TAHLIYE_NUFUSU;" + ozet.getToplamTahliyeNufusu());
        satirlar.ekle("TOPLAM_YERLESTIRILEMEYEN_NUFUS;" + ozet.getToplamYerlestirilemeyenNufus());
        satirlar.ekle("TOPLAM_IZOLE_NUFUS;" + ozet.getToplamIzoleNufus());
        satirlar.ekle("EN_RISKLI_YOL;" + ozet.getEnRiskliYol());
        satirlar.ekle("EN_RISKLI_MAHALLE;" + ozet.getEnRiskliMahalle());
        satirlar.ekle("EN_COK_DOLAN_ALAN;" + ozet.getEnCokDolanAlan());
        satirlar.ekle("EN_KOTU_DEPREM;" + ozet.getEnKotuDeprem());
        satirlar.ekle("GUCLENDIRILECEK_YOLLAR;" + ozet.guclendirilecekYollarMetni());
        dosyaYaz(new File(klasor, "simulasyon_ozeti.txt"), satirlar);

        // depremler.txt (deprem_no artan)
        DinamikDizi<OlasiDeprem> depremler = simulasyon.getOlasiDepremler();
        long[] noAnahtar = new long[depremler.getBoyut()];
        Object[] siraliDepremler = new Object[depremler.getBoyut()];
        for (int i = 0; i < depremler.getBoyut(); i++) {
            noAnahtar[i] = depremler.getir(i).getDepremNo();
            siraliDepremler[i] = depremler.getir(i);
        }
        Siralama.sirala(noAnahtar, siraliDepremler);
        satirlar = new DinamikDizi<>();
        for (int i = 0; i < siraliDepremler.length; i++) {
            OlasiDeprem d = (OlasiDeprem) siraliDepremler[i];
            DepremSonucu s = simulasyon.sonucGetir(d.getDepremNo());
            satirlar.ekle(d.getDepremNo() + ";"
                    + String.format(Locale.US, "%.6f", d.getEnlem()) + ";"
                    + String.format(Locale.US, "%.6f", d.getBoylam()) + ";"
                    + String.format(Locale.US, "%.1f", d.getBuyukluk()) + ";"
                    + s.getKapananYolSayisi() + ";"
                    + s.getToplamTahliyeNufusu() + ";"
                    + s.getYerlestirilemeyenNufus() + ";"
                    + s.getIzoleMahalleSayisi() + ";"
                    + s.getKritikYolSayisi() + ";"
                    + s.getDagitimToplamUzunluk() + ";"
                    + s.getDagitimAgacSayisi());
        }
        dosyaYaz(new File(klasor, "depremler.txt"), satirlar);

        // risk_yollar.txt (yol_id artan)
        DinamikDizi<Yol> yollar = senaryo.getGraf().getYollar();
        Object[] siraliYollar = kimligeGoreSirala(yollar.getBoyut(), i -> yollar.getir(i),
                i -> yollar.getir(i).getId());
        satirlar = new DinamikDizi<>();
        for (Object o : siraliYollar) {
            Yol y = (Yol) o;
            satirlar.ekle(y.getId() + ";" + ozet.yolKapanmaSayisi(y.getId()) + ";" + ozet.yolKritikSayisi(y.getId()));
        }
        dosyaYaz(new File(klasor, "risk_yollar.txt"), satirlar);

        // risk_mahalleler.txt (mahalle_id artan)
        DinamikDizi<Mahalle> mahalleler = senaryo.getMahalleler();
        Object[] siraliMahalleler = kimligeGoreSirala(mahalleler.getBoyut(), i -> mahalleler.getir(i),
                i -> mahalleler.getir(i).getId());
        satirlar = new DinamikDizi<>();
        for (Object o : siraliMahalleler) {
            Mahalle m = (Mahalle) o;
            satirlar.ekle(m.getId() + ";" + ozet.mahalleIzoleSayisi(m.getId()) + ";"
                    + ozet.mahalleYerlestirilemediSayisi(m.getId()));
        }
        dosyaYaz(new File(klasor, "risk_mahalleler.txt"), satirlar);

        // risk_alanlar.txt (alan_id artan)
        DinamikDizi<ToplanmaAlani> alanlar = senaryo.getToplanmaAlanlari();
        Object[] siraliAlanlar = kimligeGoreSirala(alanlar.getBoyut(), i -> alanlar.getir(i),
                i -> alanlar.getir(i).getId());
        satirlar = new DinamikDizi<>();
        for (Object o : siraliAlanlar) {
            ToplanmaAlani a = (ToplanmaAlani) o;
            satirlar.ekle(a.getId() + ";" + ozet.alanDolmaSayisi(a.getId()));
        }
        dosyaYaz(new File(klasor, "risk_alanlar.txt"), satirlar);
    }

    // ================= Secili deprem dosyalari (deprem_N klasoru)
    // =================

    public static void depremDosyalariniYaz(File klasor, DepremSonucu sonuc) throws IOException {
        klasor.mkdirs();

        // deprem_ozeti.txt (tablodaki sira)
        DinamikDizi<String> satirlar = new DinamikDizi<>();
        satirlar.ekle("KAPANAN_YOL_SAYISI;" + sonuc.getKapananYolSayisi());
        satirlar.ekle("TOPLAM_TAHLIYE_NUFUSU;" + sonuc.getToplamTahliyeNufusu());
        satirlar.ekle("YERLESTIRILEN_NUFUS;" + sonuc.getYerlestirilenNufus());
        satirlar.ekle("YERLESTIRILEMEYEN_NUFUS;" + sonuc.getYerlestirilemeyenNufus());
        satirlar.ekle("TOPLAM_ATAMA_MESAFESI_M;" + sonuc.getToplamAtamaMesafesi());
        satirlar.ekle("IZOLE_MAHALLE_SAYISI;" + sonuc.getIzoleMahalleSayisi());
        satirlar.ekle("KRITIK_YOL_SAYISI;" + sonuc.getKritikYolSayisi());
        satirlar.ekle("DAGITIM_TOPLAM_UZUNLUK_M;" + sonuc.getDagitimToplamUzunluk());
        satirlar.ekle("DAGITIM_AGAC_SAYISI;" + sonuc.getDagitimAgacSayisi());
        dosyaYaz(new File(klasor, "deprem_ozeti.txt"), satirlar);

        // hasar_raporu.txt: yol_id;etki_siddeti;dayaniklilik (yol_id artan)
        DinamikDizi<DepremSonucu.HasarKaydi> hasar = sonuc.getHasarKayitlari();
        Object[] siraliHasar = kimligeGoreSirala(hasar.getBoyut(), i -> hasar.getir(i),
                i -> hasar.getir(i).yol.getId());
        satirlar = new DinamikDizi<>();
        for (Object o : siraliHasar) {
            DepremSonucu.HasarKaydi k = (DepremSonucu.HasarKaydi) o;
            satirlar.ekle(k.yol.getId() + ";"
                    + String.format(Locale.US, "%.2f", k.etkiSiddeti) + ";"
                    + String.format(Locale.US, "%.1f", k.yol.getDayaniklilik()));
        }
        dosyaYaz(new File(klasor, "hasar_raporu.txt"), satirlar);

        // atamalar.txt: Kural 7'deki islem sirasi (simulasyon zaten bu sirayla ekledi)
        DinamikDizi<DepremSonucu.MahalleAtamaSonucu> atamalar = sonuc.getAtamaSonuclari();
        satirlar = new DinamikDizi<>();
        for (int i = 0; i < atamalar.getBoyut(); i++) {
            DepremSonucu.MahalleAtamaSonucu a = atamalar.getir(i);
            if (a.yerlestirildiMi()) {
                satirlar.ekle(a.mahalle.getId() + ";" + a.tahliyeNufusu + ";" + a.atananAlan.getId() + ";"
                        + a.yolMesafesi + ";" + a.rotaMetni);
            } else {
                satirlar.ekle(a.mahalle.getId() + ";" + a.tahliyeNufusu + ";YERLESTIRILEMEDI;-;-");
            }
        }
        dosyaYaz(new File(klasor, "atamalar.txt"), satirlar);

        // izole_mahalleler.txt: mahalle_id (artan)
        DinamikDizi<Mahalle> izoleler = sonuc.getIzoleMahalleler();
        Object[] siraliIzole = kimligeGoreSirala(izoleler.getBoyut(), i -> izoleler.getir(i),
                i -> izoleler.getir(i).getId());
        satirlar = new DinamikDizi<>();
        for (Object o : siraliIzole) {
            satirlar.ekle(((Mahalle) o).getId());
        }
        dosyaYaz(new File(klasor, "izole_mahalleler.txt"), satirlar);

        // kritik_yollar.txt: yol_id (artan)
        DinamikDizi<Yol> kritikler = sonuc.getKritikYollar();
        Object[] siraliKritik = kimligeGoreSirala(kritikler.getBoyut(), i -> kritikler.getir(i),
                i -> kritikler.getir(i).getId());
        satirlar = new DinamikDizi<>();
        for (Object o : siraliKritik) {
            satirlar.ekle(((Yol) o).getId());
        }
        dosyaYaz(new File(klasor, "kritik_yollar.txt"), satirlar);

        // dagitim_agi.txt: nokta1;nokta2;uzunluk (nokta1, sonra nokta2 artan)
        // Kararli siralama: once nokta2'ye gore, sonra nokta1'e gore -> nokta1 esitse
        // nokta2 sirasi korunur
        DinamikDizi<DepremSonucu.DagitimKenari> kenarlar = sonuc.getDagitimAgiKenarlari();
        Object[] siraliKenar = kimligeGoreSirala(kenarlar.getBoyut(), i -> kenarlar.getir(i),
                i -> kenarlar.getir(i).nokta2Id);
        long[] anahtar1 = new long[siraliKenar.length];
        for (int i = 0; i < siraliKenar.length; i++) {
            anahtar1[i] = kimlikAnahtari(((DepremSonucu.DagitimKenari) siraliKenar[i]).nokta1Id);
        }
        Siralama.sirala(anahtar1, siraliKenar);
        satirlar = new DinamikDizi<>();
        for (Object o : siraliKenar) {
            DepremSonucu.DagitimKenari k = (DepremSonucu.DagitimKenari) o;
            satirlar.ekle(k.nokta1Id + ";" + k.nokta2Id + ";" + k.uzunluk);
        }
        dosyaYaz(new File(klasor, "dagitim_agi.txt"), satirlar);
    }

    // Ali'nin konsol testi bu ismi kullaniyor, bozulmasin diye duruyor
    public static void tumRaporlariYaz(String ciktiKlasoru, DepremSonucu sonuc) throws IOException {
        depremDosyalariniYaz(new File(ciktiKlasoru), sonuc);
    }

    // ================= Yardimcilar =================

    // Satirlari yazar; liste bossa tek satir "-" yazar. Satir sonu "\n".
    private static void dosyaYaz(File dosya, DinamikDizi<String> satirlar) throws IOException {
        try (BufferedWriter yazici = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dosya), StandardCharsets.UTF_8))) {
            if (satirlar.getBoyut() == 0) {
                yazici.write("-\n");
                return;
            }
            for (int i = 0; i < satirlar.getBoyut(); i++) {
                yazici.write(satirlar.getir(i));
                yazici.write("\n");
            }
        }
    }

    // Kimlik metnini, metin (alfabetik) sirasini koruyan bir sayiya cevirir.
    // Her karakter 7 bit (ASCII), en fazla 9 karakter; kisa kimlik sagdan 0 ile
    // doldurulur.
    // Boylece "DP01" < "TA001" ve "Y00054" < "Y00100" sayilarda da ayni sirada
    // olur.
    static long kimlikAnahtari(String kimlik) {
        long anahtar = 0;
        for (int i = 0; i < 9; i++) {
            int karakter = (i < kimlik.length()) ? (kimlik.charAt(i) & 0x7F) : 0;
            anahtar = anahtar * 128 + karakter;
        }
        return anahtar;
    }

    // Kucuk yardimci arayuzler: "i. nesneyi ver" ve "i. nesnenin kimligini ver"
    private interface NesneGetir {
        Object getir(int i);
    }

    private interface KimlikGetir {
        String getir(int i);
    }

    // n nesneyi kimliklerine gore artan siralar (projenin kendi merge sort'u ile)
    private static Object[] kimligeGoreSirala(int n, NesneGetir nesne, KimlikGetir kimlik) {
        long[] anahtarlar = new long[n];
        Object[] nesneler = new Object[n];
        for (int i = 0; i < n; i++) {
            anahtarlar[i] = kimlikAnahtari(kimlik.getir(i));
            nesneler[i] = nesne.getir(i);
        }
        Siralama.sirala(anahtarlar, nesneler);
        return nesneler;
    }
}
