package model;

import yapilar.BagliListe;

public class Dugum {
  private final String id;
  private final double enlem;
  private final double boylam;

  public Dugum(String id, double enlem, double boylam) {
    this.id = id;
    this.enlem = enlem;
    this.boylam = boylam;
  }

  public String getId() {
    return id;
  }

  public double getEnlem() {
    return enlem;
  }

  public double getBoylam() {
    return boylam;
  }

  private final BagliListe<Yol> komsuYollar = new BagliListe<>();

  public void komsuYolEkle(Yol yol) {
    komsuYollar.sonaEkle(yol);
  }

  public BagliListe<Yol> getKomsuYollar() {
    return komsuYollar;
  }

}
