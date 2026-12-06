package model;

public class ToplanmaAlani {
  private final String id;
  private final Dugum dugum;
  private final int kapasite;
  private final String ad;
  private int kalanKapasite;

  // buraya dinamik kalan kapasite değişkeni gelecek const ve getter ıle beraber

  public ToplanmaAlani(String id, String ad, Dugum dugum, int kapasite) {
    this.id = id;
    this.ad = ad;
    this.dugum = dugum;
    this.kapasite = kapasite;
    this.kalanKapasite = kapasite;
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

  public int getKalanKapasite() {
    return kalanKapasite;
  }

  public void kapasiteAzalt(int miktar) {
    kalanKapasite -= miktar;
  }

  public void kapasiteSifirla() {
    kalanKapasite = kapasite;
  }
}
