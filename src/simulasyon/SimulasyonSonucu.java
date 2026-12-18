package simulasyon;

import algoritma.BFS;
import model.Depo;
import model.DepremSonucu;
import model.Mahalle;
import model.OlasiDeprem;
import model.Senaryo;
import model.ToplanmaAlani;
import model.Yol;
import yapilar.DinamikDizi;
import yapilar.HashTablosu;

// Tum depremler bittikten sonra calisir:
//  - Kural 11: risk sayaclari ve Simulasyon Ozeti'nin 10 degeri
//  - Kural 12: guclendirilecek yollar
// Simulasyon'un hash tablosunda sakladigi deprem sonuclarini okur, deprem sonuclarini DEGISTIRMEZ.
public class SimulasyonSonucu {

  private final Senaryo senaryo;
  private final DinamikDizi<OlasiDeprem> depremler;
  private final DinamikDizi<DepremSonucu> sonuclar = new DinamikDizi<>(); // deprem sirasiyla

  // kimlik -> listedeki sira (sayac dizilerine erismek icin)
  private final HashTablosu<Integer> yolSirasi = new HashTablosu<>();
  private final HashTablosu<Integer> mahalleSirasi = new HashTablosu<>();
  private final HashTablosu<Integer> alanSirasi = new HashTablosu<>();

  // Kural 11 risk sayaclari
  private int[] yolKapanma;
  private int[] yolKritik;
  private int[] mahalleIzole;
  private int[] mahalleYerlestirilemedi;
  private int[] alanDolma;

  // her depremde izole kalan mahallelerin toplam NUFUSU (Kural 12'de de kullanilir)
  private int[] depremIzoleNufus;

  // Simulasyon Ozeti'nin 10 degeri
  private int olasiDepremSayisi;
  private long toplamKapanma;
  private long toplamTahliyeNufusu;
  private long toplamYerlestirilemeyenNufus;
  private long toplamIzoleNufus;
  private String enRiskliYol;
  private String enRiskliMahalle;
  private String enCokDolanAlan;
  private String enKotuDeprem;
  private final DinamikDizi<Yol> guclendirilecekYollar = new DinamikDizi<>();

  public SimulasyonSonucu(Simulasyon simulasyon) {
    this.senaryo = simulasyon.getSenaryo();
    this.depremler = simulasyon.getOlasiDepremler();
    for (int i = 0; i < depremler.getBoyut(); i++) {
      sonuclar.ekle(simulasyon.sonucGetir(depremler.getir(i).getDepremNo()));
    }
    siralariHazirla();
    sayaclariHesapla();
    ozetHesapla();
    guclendirmeSec();
  }

  private void siralariHazirla() {
    DinamikDizi<Yol> yollar = senaryo.getGraf().getYollar();
    for (int i = 0; i < yollar.getBoyut(); i++) {
      yolSirasi.ekle(yollar.getir(i).getId(), i);
    }
    for (int i = 0; i < senaryo.getMahalleler().getBoyut(); i++) {
      mahalleSirasi.ekle(senaryo.getMahalleler().getir(i).getId(), i);
    }
    for (int i = 0; i < senaryo.getToplanmaAlanlari().getBoyut(); i++) {
      alanSirasi.ekle(senaryo.getToplanmaAlanlari().getir(i).getId(), i);
    }
  }

  // ---------------- Kural 11: sayaclar ----------------
  private void sayaclariHesapla() {
    int yolSayisi = senaryo.getGraf().getYollar().getBoyut();
    int mahalleSayisi = senaryo.getMahalleler().getBoyut();
    int alanSayisi = senaryo.getToplanmaAlanlari().getBoyut();
    yolKapanma = new int[yolSayisi];
    yolKritik = new int[yolSayisi];
    mahalleIzole = new int[mahalleSayisi];
    mahalleYerlestirilemedi = new int[mahalleSayisi];
    alanDolma = new int[alanSayisi];
    depremIzoleNufus = new int[sonuclar.getBoyut()];

    for (int d = 0; d < sonuclar.getBoyut(); d++) {
      DepremSonucu sonuc = sonuclar.getir(d);

      // kapanan yollar
      DinamikDizi<DepremSonucu.HasarKaydi> hasar = sonuc.getHasarKayitlari();
      for (int i = 0; i < hasar.getBoyut(); i++) {
        yolKapanma[yolSirasi.getir(hasar.getir(i).yol.getId())]++;
      }

      // kritik yollar
      DinamikDizi<Yol> kritikler = sonuc.getKritikYollar();
      for (int i = 0; i < kritikler.getBoyut(); i++) {
        yolKritik[yolSirasi.getir(kritikler.getir(i).getId())]++;
      }

      // izole mahalleler (+ izole kalan nufus: tahliye degil MAHALLE nufusu)
      DinamikDizi<Mahalle> izoleler = sonuc.getIzoleMahalleler();
      for (int i = 0; i < izoleler.getBoyut(); i++) {
        mahalleIzole[mahalleSirasi.getir(izoleler.getir(i).getId())]++;
        depremIzoleNufus[d] += izoleler.getir(i).getNufus();
      }

      // atamalar: yerlestirilemeyen mahalleler + her alana bu depremde yerlesen nufus
      int[] alanaYerlesen = new int[alanSayisi];
      DinamikDizi<DepremSonucu.MahalleAtamaSonucu> atamalar = sonuc.getAtamaSonuclari();
      for (int i = 0; i < atamalar.getBoyut(); i++) {
        DepremSonucu.MahalleAtamaSonucu atama = atamalar.getir(i);
        if (atama.yerlestirildiMi()) {
          alanaYerlesen[alanSirasi.getir(atama.atananAlan.getId())] += atama.tahliyeNufusu;
        } else {
          mahalleYerlestirilemedi[mahalleSirasi.getir(atama.mahalle.getId())]++;
        }
      }

      // alan dolmus mu: yerlesen en az kapasitenin %90'i (tam sayi ile: yerlesen*10 >= kapasite*9)
      for (int a = 0; a < alanSayisi; a++) {
        int kapasite = senaryo.getToplanmaAlanlari().getir(a).getKapasite();
        if (alanaYerlesen[a] > 0 && (long) alanaYerlesen[a] * 10 >= (long) kapasite * 9) {
          alanDolma[a]++;
        }
      }
    }
  }

  // ---------------- Kural 11: Simulasyon Ozeti ----------------
  private void ozetHesapla() {
    olasiDepremSayisi = sonuclar.getBoyut();
    int enKotuDeger = 0;
    int enKotuNo = -1;
    for (int d = 0; d < sonuclar.getBoyut(); d++) {
      DepremSonucu sonuc = sonuclar.getir(d);
      toplamKapanma += sonuc.getKapananYolSayisi();
      toplamTahliyeNufusu += sonuc.getToplamTahliyeNufusu();
      toplamYerlestirilemeyenNufus += sonuc.getYerlestirilemeyenNufus();
      toplamIzoleNufus += depremIzoleNufus[d];

      int deger = sonuc.getYerlestirilemeyenNufus();
      int no = sonuc.getDeprem().getDepremNo();
      if (deger > enKotuDeger || (deger == enKotuDeger && deger > 0 && no < enKotuNo)) {
        enKotuDeger = deger;
        enKotuNo = no;
      }
    }
    enKotuDeprem = (enKotuNo == -1) ? "-" : String.valueOf(enKotuNo);

    DinamikDizi<Yol> yollar = senaryo.getGraf().getYollar();
    String[] yolIdleri = new String[yollar.getBoyut()];
    for (int i = 0; i < yolIdleri.length; i++) yolIdleri[i] = yollar.getir(i).getId();
    enRiskliYol = enBuyukBul(yolKapanma, yolIdleri);

    String[] mahalleIdleri = new String[senaryo.getMahalleler().getBoyut()];
    for (int i = 0; i < mahalleIdleri.length; i++) mahalleIdleri[i] = senaryo.getMahalleler().getir(i).getId();
    enRiskliMahalle = enBuyukBul(mahalleIzole, mahalleIdleri);

    String[] alanIdleri = new String[senaryo.getToplanmaAlanlari().getBoyut()];
    for (int i = 0; i < alanIdleri.length; i++) alanIdleri[i] = senaryo.getToplanmaAlanlari().getir(i).getId();
    enCokDolanAlan = enBuyukBul(alanDolma, alanIdleri);
  }

  // Sayaci en buyuk olanin kimligi; esitlikte kimligi kucuk olan; hepsi 0 ise "-"
  private String enBuyukBul(int[] sayaclar, String[] idler) {
    int enIyi = -1;
    for (int i = 0; i < sayaclar.length; i++) {
      if (sayaclar[i] == 0) continue;
      if (enIyi == -1 || sayaclar[i] > sayaclar[enIyi]
          || (sayaclar[i] == sayaclar[enIyi] && idler[i].compareTo(idler[enIyi]) < 0)) {
        enIyi = i;
      }
    }
    return (enIyi == -1) ? "-" : idler[enIyi];
  }

  // ---------------- Kural 12: guclendirme ----------------
  private void guclendirmeSec() {
    DinamikDizi<Yol> yollar = senaryo.getGraf().getYollar();
    int yolSayisi = yollar.getBoyut();

    // Simulasyondan sonra yollar son depremin durumunda kaldi -> hepsini sifirla
    for (int i = 0; i < yolSayisi; i++) {
      yollar.getir(i).setGuclendirildi(false);
      yollar.getir(i).setKapali(false);
    }

    // her depremde kapanan yollar (hasar kayitlarindan)
    DinamikDizi<DinamikDizi<Yol>> kapananlar = new DinamikDizi<>();
    for (int d = 0; d < sonuclar.getBoyut(); d++) {
      DinamikDizi<Yol> liste = new DinamikDizi<>();
      DinamikDizi<DepremSonucu.HasarKaydi> hasar = sonuclar.getir(d).getHasarKayitlari();
      for (int i = 0; i < hasar.getBoyut(); i++) liste.ekle(hasar.getir(i).yol);
      kapananlar.ekle(liste);
    }

    // her yolun kapandigi depremlerin sirasi (aday denerken sadece bunlar yeniden hesaplanir)
    DinamikDizi<DinamikDizi<Integer>> yolunDepremleri = new DinamikDizi<>();
    for (int i = 0; i < yolSayisi; i++) yolunDepremleri.ekle(new DinamikDizi<>());
    for (int d = 0; d < kapananlar.getBoyut(); d++) {
      DinamikDizi<Yol> liste = kapananlar.getir(d);
      for (int i = 0; i < liste.getBoyut(); i++) {
        yolunDepremleri.getir(yolSirasi.getir(liste.getir(i).getId())).ekle(d);
      }
    }

    int[] guncelIzoleNufus = depremIzoleNufus.clone();
    boolean[] secildi = new boolean[yolSayisi];

    for (int tur = 0; tur < senaryo.getGuclendirmeSayisi(); tur++) {
      int enIyiYol = -1;
      long enIyiAzalma = 0;

      for (int y = 0; y < yolSayisi; y++) {
        if (yolKapanma[y] == 0 || secildi[y]) continue; // hic kapanmayan yol aday degil
        Yol aday = yollar.getir(y);
        aday.setGuclendirildi(true); // gecici olarak dene

        long azalma = 0;
        DinamikDizi<Integer> etkilenen = yolunDepremleri.getir(y);
        for (int k = 0; k < etkilenen.getBoyut(); k++) {
          int d = etkilenen.getir(k);
          if (guncelIzoleNufus[d] == 0) continue; // zaten izole yok, azalamaz
          azalma += guncelIzoleNufus[d] - izoleNufusHesapla(kapananlar.getir(d));
        }
        aday.setGuclendirildi(false); // denemeyi geri al

        // esitlikte kimligi kucuk olan kalir
        if (azalma > enIyiAzalma
            || (azalma == enIyiAzalma && azalma > 0 && aday.getId().compareTo(yollar.getir(enIyiYol).getId()) < 0)) {
          enIyiAzalma = azalma;
          enIyiYol = y;
        }
      }

      if (enIyiYol == -1) break; // hicbir yol izole nufusu azaltmiyor

      Yol secilen = yollar.getir(enIyiYol);
      secilen.setGuclendirildi(true);
      secildi[enIyiYol] = true;
      guclendirilecekYollar.ekle(secilen);

      // secilen yolun kapandigi depremlerin izole nufusunu guncelle
      DinamikDizi<Integer> etkilenen = yolunDepremleri.getir(enIyiYol);
      for (int k = 0; k < etkilenen.getBoyut(); k++) {
        int d = etkilenen.getir(k);
        guncelIzoleNufus[d] = izoleNufusHesapla(kapananlar.getir(d));
      }
    }

    // guclendirme sadece listeyi belirler: yollari eski haline getir
    for (int i = 0; i < yolSayisi; i++) {
      yollar.getir(i).setGuclendirildi(false);
      yollar.getir(i).setKapali(false);
    }
  }

  // Verilen yollar kapaliyken (guclendirilmis olan kapanmaz) depolardan ulasilamayan mahallelerin nufusu
  private int izoleNufusHesapla(DinamikDizi<Yol> kapanan) {
    for (int i = 0; i < kapanan.getBoyut(); i++) kapanan.getir(i).setKapali(true);
    DinamikDizi<Depo> depolar = senaryo.getDepolar();
    boolean[] ulasilabilir = BFS.genislikAramasi(senaryo.getGraf(), depolar);
    int nufus = 0;
    for (int i = 0; i < senaryo.getMahalleler().getBoyut(); i++) {
      Mahalle m = senaryo.getMahalleler().getir(i);
      if (!ulasilabilir[m.getDugum().getIndeks()]) nufus += m.getNufus();
    }
    for (int i = 0; i < kapanan.getBoyut(); i++) kapanan.getir(i).setKapali(false);
    return nufus;
  }

  // ---------------- Getter'lar ----------------
  public int getOlasiDepremSayisi() { return olasiDepremSayisi; }
  public long getToplamKapanma() { return toplamKapanma; }
  public long getToplamTahliyeNufusu() { return toplamTahliyeNufusu; }
  public long getToplamYerlestirilemeyenNufus() { return toplamYerlestirilemeyenNufus; }
  public long getToplamIzoleNufus() { return toplamIzoleNufus; }
  public String getEnRiskliYol() { return enRiskliYol; }
  public String getEnRiskliMahalle() { return enRiskliMahalle; }
  public String getEnCokDolanAlan() { return enCokDolanAlan; }
  public String getEnKotuDeprem() { return enKotuDeprem; }
  public DinamikDizi<Yol> getGuclendirilecekYollar() { return guclendirilecekYollar; }

  // "Y00680,Y01152,..." ya da secilen yol yoksa "-"
  public String guclendirilecekYollarMetni() {
    if (guclendirilecekYollar.getBoyut() == 0) return "-";
    StringBuilder metin = new StringBuilder();
    for (int i = 0; i < guclendirilecekYollar.getBoyut(); i++) {
      if (i > 0) metin.append(',');
      metin.append(guclendirilecekYollar.getir(i).getId());
    }
    return metin.toString();
  }

  // Risk sayaclari (arayuzde yola tiklayinca ve risk_*.txt dosyalari icin)
  public int yolKapanmaSayisi(String yolId) { return yolKapanma[yolSirasi.getir(yolId)]; }
  public int yolKritikSayisi(String yolId) { return yolKritik[yolSirasi.getir(yolId)]; }
  public int mahalleIzoleSayisi(String mahalleId) { return mahalleIzole[mahalleSirasi.getir(mahalleId)]; }
  public int mahalleYerlestirilemediSayisi(String mahalleId) { return mahalleYerlestirilemedi[mahalleSirasi.getir(mahalleId)]; }
  public int alanDolmaSayisi(String alanId) { return alanDolma[alanSirasi.getir(alanId)]; }
}
