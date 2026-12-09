package model;

import algoritma.MesafeHesabi;
import yapilar.DinamikDizi;

//her olasi depremin verilerini tutan model sinifimiz ve MesafeHesabi.java dosyasinda olasi depremler hesaplanir
public class OlasiDeprem {
  private final int depremNo;
  private final double enlem;
  private final double boylam;
  private final double buyukluk;
  private final int satirIndeks;
  private final int sutunIndeks;

  public OlasiDeprem(int depremNo, double enlem, double boylam, double buyukluk, int satirIndeks, int sutunIndeks) {
    this.depremNo = depremNo;
    this.enlem = enlem;
    this.boylam = boylam;
    this.buyukluk = buyukluk;
    this.satirIndeks = satirIndeks;
    this.sutunIndeks = sutunIndeks;
  }

  //yolun orta noktasindaki etki siddetini hesaplar
  public double yolEtkiSiddetiHesapla(Yol yol) {
    double ortaEnlem = (yol.getDugum1().getEnlem() + yol.getDugum2().getEnlem()) / 2.0;
    double ortaBoylam = (yol.getDugum1().getBoylam() + yol.getDugum2().getBoylam()) / 2.0;
    double mesafeKm = MesafeHesabi.kusUcusuMesafeKm(this.enlem, this.boylam, ortaEnlem, ortaBoylam);
    return MesafeHesabi.etkiSiddetiHesapla(this.buyukluk, mesafeKm);
  }

  //mahallenin bagli oldugu dugumdeki etki siddetini hesaplar
  public double dugumEtkiSiddetiHesapla(Dugum dugum) {
    double mesafeKm = MesafeHesabi.kusUcusuMesafeKm(this.enlem, this.boylam, dugum.getEnlem(), dugum.getBoylam());
    return MesafeHesabi.etkiSiddetiHesapla(this.buyukluk, mesafeKm);
  }

  //Graftaki tum yollari kontrol edip hasar alanlari kapatir ve kapanan yollari dondurur
  public DinamikDizi<Yol> hasarTespitiYap(DinamikDizi<Yol> tumYollar) {
    DinamikDizi<Yol> kapananYollar = new DinamikDizi<>();

    for (int i = 0; i < tumYollar.getBoyut(); i++) {
      Yol yol = tumYollar.getir(i);
      double etki = yolEtkiSiddetiHesapla(yol);

      if (etki >= yol.getDayaniklilik()) {
        yol.setKapali(true);
        //eger yol guclendirilmisse setKapali(true) onu kapatmaz sadece gercekten kapananlari listeye ekle
        if (yol.isKapali()) {
          kapananYollar.ekle(yol);
        }
      } else {
        yol.setKapali(false);
      }
    }

    return kapananYollar;
  }

  public int getDepremNo() { return depremNo; }
  public double getEnlem() { return enlem; }
  public double getBoylam() { return boylam; }
  public double getBuyukluk() { return buyukluk; }
  public int getSatirIndeks() { return satirIndeks; }
  public int getSutunIndeks() { return sutunIndeks; }
}
