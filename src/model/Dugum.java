package model;

import yapilar.BagliListe;

public class Dugum {
  private final String id;
  private final double enlem;
  private final double boylam;
  private int indeks; //graf icinde kullanmak icin indeks numaramiz
  private final BagliListe<Yol> komsuYollar;

  public Dugum(String id, double enlem, double boylam) {
    this.id = id;
    this.enlem = enlem;
    this.boylam = boylam;
    this.indeks = -1; //grafa ekledigimizde setIndeks ile indeks atiyoruz eger indeks -1 ise henuz grafa eklenmemistir
    this.komsuYollar = new BagliListe<>();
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

  public int getIndeks() {
    return indeks;
  }

  public void setIndeks(int indeks) {//grafa ekleyince indeks atamak icin kullaniyoruz graf dosyasinda bakabilirsin
    this.indeks = indeks;
  }

  public void komsuYolEkle(Yol yol) {
    komsuYollar.sonaEkle(yol);
  }

  public BagliListe<Yol> getKomsuYollar() {
    return komsuYollar;
  }
}
