package model;

public class Mahalle {
  private final String id;
  private final String ad;
  private final int nüfus;
  private final Dugum dugum;

  public Mahalle(String id, String ad, int nüfus, Dugum dugum) {
    this.id = id;
    this.ad = ad;
    this.nüfus = nüfus;
    this.dugum = dugum;
  }

  public String getId() {
    return id;
  }

  public String getAd() {
    return ad;
  }

  public int getNüfus() {
    return nüfus;
  }

  public Dugum getDugum() {
    return dugum;
  }
}
