package dosya;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import model.*;
import java.nio.charset.StandardCharsets;

public class DosyaOkuyucu {

    public static void dugumleriOku(String dosyaYolu, Graf graf) throws IOException {
        BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu, StandardCharsets.UTF_8));
        okuyucu.readLine(); // ilk satir baslik, atla

        String satir;
        while ((satir = okuyucu.readLine()) != null) {
            if (satir.trim().isEmpty())
                continue; // bos satir atla
            String[] p = satir.split(";"); // ; ile bol
            String id = p[0].trim();
            double enlem = Double.parseDouble(p[1].trim());
            double boylam = Double.parseDouble(p[2].trim());
            graf.dugumEkle(new Dugum(id, enlem, boylam));
        }
        okuyucu.close();
    }

    public static void yollariOku(String dosyaYolu, Graf graf) throws IOException {
        BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu, StandardCharsets.UTF_8));
        okuyucu.readLine(); // baslik
        String satir;
        while ((satir = okuyucu.readLine()) != null) {
            if (satir.trim().isEmpty())
                continue;
            String[] p = satir.split(";");
            String id = p[0].trim();
            Dugum d1 = graf.dugumGetir(p[1].trim()); // id -> gercek Dugum nesnesi
            Dugum d2 = graf.dugumGetir(p[2].trim());
            int uzunluk = Integer.parseInt(p[3].trim());
            double dayaniklilik = Double.parseDouble(p[4].trim());
            graf.yolEkle(new Yol(id, d1, d2, uzunluk, dayaniklilik));
        }
        okuyucu.close();
    }

    public static void mahalleleriOku(String dosyaYolu, Senaryo senaryo) throws IOException {
        BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu, StandardCharsets.UTF_8));
        okuyucu.readLine();
        String satir;
        while ((satir = okuyucu.readLine()) != null) {
            if (satir.trim().isEmpty())
                continue;
            String[] p = satir.split(";");
            String id = p[0].trim();
            String ad = p[1].trim();
            int nufus = Integer.parseInt(p[2].trim());
            Dugum dugum = senaryo.getGraf().dugumGetir(p[3].trim());
            senaryo.mahalleEkle(new Mahalle(id, ad, nufus, dugum));
        }
        okuyucu.close();
    }

    public static void toplanmaAlaniOku(String dosyaYolu, Senaryo senaryo) throws IOException {
        BufferedReader okuyucu = new BufferedReader(new FileReader(dosyaYolu, StandardCharsets.UTF_8));
        okuyucu.readLine();
        String satir;
        while ((satir = okuyucu.readLine()) != null) {
            if (satir.trim().isEmpty())
                continue;
            String[] p = satir.split(";");
            String id = p[0].trim();
            String ad = p[1].trim();
            int kapasite = Integer.parseInt(p[2].trim());
            Dugum dugum = senaryo.getGraf().dugumGetir(p[3].trim());
            senaryo.toplanmaAlaniEkle(new ToplanmaAlani(id, ad, dugum, kapasite));
        }
        okuyucu.close();
    }

    public void depolariOku(String yol, Senaryo senaryo) throws IOException {
        BufferedReader okuyucu = new BufferedReader(
                new FileReader(yol, StandardCharsets.UTF_8));

        okuyucu.readLine(); // baslik satirini atla

        String satir;
        while ((satir = okuyucu.readLine()) != null) {
            satir = satir.trim();
            if (satir.isEmpty()) {
                continue;
            }

            String[] parcalar = satir.split(";");

            String id = parcalar[0];
            String ad = parcalar[1];
            String dugumId = parcalar[2];

            Dugum dugum = senaryo.getGraf().dugumGetir(dugumId);

            senaryo.depoEkle(new Depo(id, ad, dugum));
        }

        okuyucu.close();
    }

    public void senaryoAyarlariniOku(String yol, Senaryo senaryo) throws IOException {
        BufferedReader okuyucu = new BufferedReader(new FileReader(yol, StandardCharsets.UTF_8));

        String satir;
        while ((satir = okuyucu.readLine()) != null) {
            satir = satir.trim();
            if (satir.isEmpty()) {
                continue;
            }

            String[] parcalar = satir.split("=");
            String anahtar = parcalar[0].trim();
            String deger = parcalar[1].trim();

            switch (anahtar) {
                case "senaryo_adi":
                    senaryo.setSenaryoAdi(deger);
                    break;
                case "izgara_boyutu":
                    senaryo.setIzgaraBoyutu(Integer.parseInt(deger));
                    break;
                case "guclendirme_sayisi":
                    senaryo.setGuclendirmeSayisi(Integer.parseInt(deger));
                    break;
                case "risk_buyuklukleri":
                    String[] sayilar = deger.split(",");
                    double[] buyuklukler = new double[sayilar.length];
                    for (int i = 0; i < sayilar.length; i++) {
                        buyuklukler[i] = Double.parseDouble(sayilar[i]);
                    }
                    senaryo.setRiskBuyuklukleri(buyuklukler);
                    break;
            }
        }

        okuyucu.close();
    }

    public Senaryo oku(String klasorYolu) throws IOException {
        Senaryo senaryo = new Senaryo();
        Graf graf = senaryo.getGraf();

        dugumleriOku(klasorYolu + "/dugumler.csv", graf);
        yollariOku(klasorYolu + "/yollar.csv", graf);
        mahalleleriOku(klasorYolu + "/mahalleler.csv", senaryo);
        toplanmaAlaniOku(klasorYolu + "/toplanma_alanlari.csv", senaryo);
        depolariOku(klasorYolu + "/depolar.csv", senaryo);
        senaryoAyarlariniOku(klasorYolu + "/senaryo.txt", senaryo);

        return senaryo;
    }
}
