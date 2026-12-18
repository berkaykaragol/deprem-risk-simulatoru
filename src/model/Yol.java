package model;

public class Yol {
  private final String id;
  private final Dugum dugum1;
  private final Dugum dugum2;
  private final int uzunluk;
  private final double dayaniklilik;

  //duruma gore degisecek flaglerimiz
  private boolean kapali;
  private boolean guclendirildi;

  public Yol(String id, Dugum dugum1, Dugum dugum2, int uzunluk, double dayaniklilik) {
    this.id = id;
    this.dugum1 = dugum1;
    this.dugum2 = dugum2;
    this.uzunluk = uzunluk;
    this.dayaniklilik = dayaniklilik;
    this.kapali = false;
    this.guclendirildi = false;  
  }

  public String getId() {
    return id;
  }

  public Dugum getDugum1() {
    return dugum1;
  }

  public Dugum getDugum2() {
    return dugum2;
  }

  public int getUzunluk() {
    return uzunluk;
  }

  public double getDayaniklilik() {
    return dayaniklilik;
  }

  public boolean isKapali() {
    return kapali;
  }

  public void setKapali(boolean kapali) {
    // Kural 12: guclendirilmis yol hicbir depremde kapanmaz, once bu kontrol edilir
    if (this.guclendirildi) {
      this.kapali = false;
    } else {
      this.kapali = kapali;
    }
  }

  public boolean isGuclendirildi() {
    return guclendirildi;
  }

  public void setGuclendirildi(boolean guclendirildi) {
    this.guclendirildi = guclendirildi;
    if (guclendirildi) {
      this.kapali = false; // guclendirilmis yol her zaman acik kalir
    }
  }

  //bir ucundaki dugumu verdiginde karsi ucundaki dugumu dondurur
  public Dugum digerUc(Dugum dugum) {
    if (dugum == dugum1) {
      return dugum2;
    }
    return dugum1;
  }
}
