package model;

public class Yol {
  private final String id;
  private final Dugum dugum1;
  private final Dugum dugum2;
  private final double uzunluk;
  private final double dayaniklilik;

  public Yol(String id, Dugum dugum1, Dugum dugum2, double uzunluk, double dayaniklilik) {
    this.id = id;
    this.dugum1 = dugum1;
    this.dugum2 = dugum2;
    this.uzunluk = uzunluk;
    this.dayaniklilik = dayaniklilik;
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

  public double getUzunluk() {
    return uzunluk;
  }

  public double getDayaniklilik() {
    return dayaniklilik;
  }

  public Dugum digerUc(Dugum dugum) {
    if (dugum == dugum1)
      return dugum2;
    return dugum1;
  }
}
