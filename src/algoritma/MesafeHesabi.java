package algoritma;

import model.Dugum;
import model.OlasiDeprem;
import yapilar.DinamikDizi;

// Kural 1-3: kus ucusu mesafe (Haversine), etki siddeti, tahliye yuzdesi ve olasi depremlerin uretimi
public class MesafeHesabi {
  private static final double DUNYA_YARICAPI_KM = 6371.0;

  //haversine formulu ile iki koordinat arasi kus ucusu km mesafeyi hesaplar 
  public static double kusUcusuMesafeKm(double enlem1, double boylam1, double enlem2, double boylam2) {
    double phi1 = Math.toRadians(enlem1);
    double phi2 = Math.toRadians(enlem2);
    double deltaPhi = Math.toRadians(enlem2 - enlem1);
    double deltaLambda = Math.toRadians(boylam2 - boylam1);

    double a = Math.sin(deltaPhi / 2.0) * Math.sin(deltaPhi / 2.0)
             + Math.cos(phi1) * Math.cos(phi2)
             * Math.sin(deltaLambda / 2.0) * Math.sin(deltaLambda / 2.0);

    double c = 2.0 * Math.asin(Math.sqrt(a));
    return DUNYA_YARICAPI_KM * c;
  }

  //merkez ussune d km uzakliktaki etki siddetini dondurur
  public static double etkiSiddetiHesapla(double buyukluk, double mesafeKm) {
    double log2Degeri = Math.log(1.0 + mesafeKm) / Math.log(2.0);
    return buyukluk - log2Degeri;
  }

  //etki siddetine gore tahliye yuzdesi
  public static int tahliyeYuzdesiGetir(double etkiSiddeti) {
    if (etkiSiddeti >= 6.0) {
      return 100;
    } else if (etkiSiddeti >= 5.0) {
      return 60;
    } else if (etkiSiddeti >= 4.0) {
      return 30;
    } else {
      return 0;
    }
  }

  //dugum sinirlarina gore izgara uzerinde tum olasi depremleri uretir
  public static DinamikDizi<OlasiDeprem> olasiDepremleriUret(
      DinamikDizi<Dugum> dugumler, int izgaraBoyutu, double[] riskBuyuklukleri) {

    DinamikDizi<OlasiDeprem> depremler = new DinamikDizi<>();
    if (dugumler.bosMu()) {
      return depremler;
    }

    //en kucuk ve en buyuk enlem boylam sinirlarini bul
    double enlemMin = dugumler.getir(0).getEnlem();
    double enlemMax = enlemMin;//once ikisini de ayni yerden baslatiriz
    double boylamMin = dugumler.getir(0).getBoylam();
    double boylamMax = boylamMin;

    for (int idx = 1; idx < dugumler.getBoyut(); idx++) {//butun dugumleri dolan
      Dugum d = dugumler.getir(idx);//o indeksteki dugumu d olarak aliriz
      if (d.getEnlem() < enlemMin) enlemMin = d.getEnlem();//d nin enlemi minden kucukse enlemMin d nin enlemi oldu
      if (d.getEnlem() > enlemMax) enlemMax = d.getEnlem();//d nin enlemi maxtan buyukse enlemMax d nin enlemi oldu
      if (d.getBoylam() < boylamMin) boylamMin = d.getBoylam();//ustte yazdiklarim boylam icin de yapildi
      if (d.getBoylam() > boylamMax) boylamMax = d.getBoylam();
    }

    int n = izgaraBoyutu;
    int b = riskBuyuklukleri.length;
    //olasi depremleri numaralandirir noktasini bulur ve depremler dinamik dizisine ekler
    for (int i = 0; i < n; i++) {
      double enlem = enlemMin + (enlemMax - enlemMin) * ((n == 1) ? 0 : (double) i / (n - 1));
      for (int j = 0; j < n; j++) {
        double boylam = boylamMin + (boylamMax - boylamMin) * ((n == 1) ? 0 : (double) j / (n - 1));
        for (int k = 0; k < b; k++) {
          int depremNo = (i * n + j) * b + k + 1;
          double buyukluk = riskBuyuklukleri[k];
          depremler.ekle(new OlasiDeprem(depremNo, enlem, boylam, buyukluk, i, j));
        }
      }
    }
    //depremler dinamik dizisini cevirir
    return depremler;
  }
}
