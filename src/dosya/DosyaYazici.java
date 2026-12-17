package dosya;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import model.DepremSonucu;
import model.Mahalle;
import model.Yol;
import yapilar.DinamikDizi;

public class DosyaYazici {

  //verilen deprem sonucunu belirtilen cikti klasorune 5 ayri txt dosyasi olarak yazar
  public static void tumRaporlariYaz(String ciktiKlasoru, DepremSonucu sonuc) throws IOException {
    File klasor = new File(ciktiKlasoru);
    if (!klasor.exists()) {
      klasor.mkdirs();
    }

    hasarRaporuYaz(new File(klasor, "hasar_raporu.txt").getPath(), sonuc);
    atamalarYaz(new File(klasor, "atamalar.txt").getPath(), sonuc);
    izoleMahallelerYaz(new File(klasor, "izole_mahalleler.txt").getPath(), sonuc);
    kritikYollarYaz(new File(klasor, "kritik_yollar.txt").getPath(), sonuc);
    dagitimAgiYaz(new File(klasor, "dagitim_agi.txt").getPath(), sonuc);
  }

  private static BufferedWriter ac(String dosyaYolu) throws IOException {
    return new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(dosyaYolu), StandardCharsets.UTF_8)
    );
  }

  private static void hasarRaporuYaz(String dosyaYolu, DepremSonucu sonuc) throws IOException {
    try (BufferedWriter yazici = ac(dosyaYolu)) {
      yazici.write("deprem_no=" + sonuc.getDeprem().getDepremNo());
      yazici.newLine();
      yazici.write("kapanan_yol_sayisi=" + sonuc.getKapananYolSayisi());
      yazici.newLine();
      yazici.write("yol_id;etki_siddeti");
      yazici.newLine();

      DinamikDizi<DepremSonucu.HasarKaydi> kayitlar = sonuc.getHasarKayitlari();
      for (int i = 0; i < kayitlar.getBoyut(); i++) {
        DepremSonucu.HasarKaydi hk = kayitlar.getir(i);
        yazici.write(hk.yol.getId() + ";" + String.format(Locale.US, "%.2f", hk.etkiSiddeti));
        yazici.newLine();
      }
    }
  }

  private static void atamalarYaz(String dosyaYolu, DepremSonucu sonuc) throws IOException {
    try (BufferedWriter yazici = ac(dosyaYolu)) {
      yazici.write("deprem_no=" + sonuc.getDeprem().getDepremNo());
      yazici.newLine();
      yazici.write("toplam_tahliye=" + sonuc.getToplamTahliyeNufusu());
      yazici.newLine();
      yazici.write("yerlestirilen=" + sonuc.getYerlestirilenNufus());
      yazici.newLine();
      yazici.write("yerlestirilemeyen=" + sonuc.getYerlestirilemeyenNufus());
      yazici.newLine();
      yazici.write("toplam_mesafe=" + sonuc.getToplamAtamaMesafesi());
      yazici.newLine();
      yazici.write("mahalle_id;tahliye_nufusu;alan_id;mesafe;rota");
      yazici.newLine();

      DinamikDizi<DepremSonucu.MahalleAtamaSonucu> atamalar = sonuc.getAtamaSonuclari();
      for (int i = 0; i < atamalar.getBoyut(); i++) {
        DepremSonucu.MahalleAtamaSonucu a = atamalar.getir(i);
        String alanId = a.yerlestirildiMi() ? a.atananAlan.getId() : "-";
        String mesafe = a.yerlestirildiMi() ? String.valueOf(a.yolMesafesi) : "-";
        yazici.write(
            a.mahalle.getId() + ";" +
            a.tahliyeNufusu + ";" +
            alanId + ";" +
            mesafe + ";" +
            a.rotaMetni
        );
        yazici.newLine();
      }
    }
  }

  private static void izoleMahallelerYaz(String dosyaYolu, DepremSonucu sonuc) throws IOException {
    try (BufferedWriter yazici = ac(dosyaYolu)) {
      yazici.write("deprem_no=" + sonuc.getDeprem().getDepremNo());
      yazici.newLine();
      yazici.write("izole_mahalle_sayisi=" + sonuc.getIzoleMahalleSayisi());
      yazici.newLine();
      yazici.write("mahalle_id;mahalle_adi;nufus");
      yazici.newLine();

      DinamikDizi<Mahalle> izoleler = sonuc.getIzoleMahalleler();
      for (int i = 0; i < izoleler.getBoyut(); i++) {
        Mahalle m = izoleler.getir(i);
        yazici.write(m.getId() + ";" + m.getAd() + ";" + m.getNufus());
        yazici.newLine();
      }
    }
  }

  private static void kritikYollarYaz(String dosyaYolu, DepremSonucu sonuc) throws IOException {
    try (BufferedWriter yazici = ac(dosyaYolu)) {
      yazici.write("deprem_no=" + sonuc.getDeprem().getDepremNo());
      yazici.newLine();
      yazici.write("kritik_yol_sayisi=" + sonuc.getKritikYolSayisi());
      yazici.newLine();
      yazici.write("yol_id;dugum1;dugum2;uzunluk");
      yazici.newLine();

      DinamikDizi<Yol> kritikler = sonuc.getKritikYollar();
      for (int i = 0; i < kritikler.getBoyut(); i++) {
        Yol y = kritikler.getir(i);
        yazici.write(
            y.getId() + ";" +
            y.getDugum1().getId() + ";" +
            y.getDugum2().getId() + ";" +
            y.getUzunluk()
        );
        yazici.newLine();
      }
    }
  }

  private static void dagitimAgiYaz(String dosyaYolu, DepremSonucu sonuc) throws IOException {
    try (BufferedWriter yazici = ac(dosyaYolu)) {
      yazici.write("deprem_no=" + sonuc.getDeprem().getDepremNo());
      yazici.newLine();
      yazici.write("toplam_uzunluk=" + sonuc.getDagitimToplamUzunluk());
      yazici.newLine();
      yazici.write("agac_sayisi=" + sonuc.getDagitimAgacSayisi());
      yazici.newLine();
      yazici.write("nokta1;nokta2;uzunluk");
      yazici.newLine();

      DinamikDizi<DepremSonucu.DagitimKenari> kenarlar = sonuc.getDagitimAgiKenarlari();
      for (int i = 0; i < kenarlar.getBoyut(); i++) {
        DepremSonucu.DagitimKenari k = kenarlar.getir(i);
        yazici.write(k.nokta1Id + ";" + k.nokta2Id + ";" + k.uzunluk);
        yazici.newLine();
      }
    }
  }
}
