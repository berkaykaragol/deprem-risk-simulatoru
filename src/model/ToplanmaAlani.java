package model;

public class ToplanmaAlani {
  private final String id;
  private final Dugum dugum;
  private final int kapasite;
  private final String ad;
  // buraya dinamik kalan kapasite değişkeni gelecek const ve getter ıle beraber

  public ToplanmaAlani(String id, Dugum dugum, int kapasite, String ad) {
    this.id = id;
    this.dugum = dugum;
    this.kapasite = kapasite;
    this.ad = ad;
  }

  public String getId() {
    return id;
  }

  public Dugum getDugum() {
    return dugum;
  }

  public double getKapasite() {
    return kapasite;
  }

  public String getAd() {
    return ad;
  }
}
