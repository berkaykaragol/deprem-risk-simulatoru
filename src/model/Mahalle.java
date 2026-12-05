package model;

public class Mahalle {
  private final String id;
  private final String ad;
  private final int nufus;
  private final Dugum dugum;

  public Mahalle(String id, String ad, int nufus, Dugum dugum) {
    this.id = id;
    this.ad = ad;
    this.nufus = nufus;
    this.dugum = dugum;
  }

  public String getId() {
    return id;
  }

  public String getAd() {
    return ad;
  }

  public int getNufus() {
    return nufus;
  }

  public Dugum getDugum() {
    return dugum;
  }
}
