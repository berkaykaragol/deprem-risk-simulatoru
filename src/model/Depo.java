package model;

public class Depo {
  private final String id;
  private final String ad;
  private final Dugum dugum;

  public Depo(String id, String ad, Dugum dugum) {
    this.id = id;
    this.ad = ad;
    this.dugum = dugum;
  }

  public String getId() {
    return id;
  }

  public String getAd() {
    return ad;
  }

  public Dugum getDugum() {
    return dugum;
  }
}
