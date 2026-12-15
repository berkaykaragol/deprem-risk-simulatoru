package model;

public class ToplanmaAlani {
    private final String id;
    private final Dugum dugum;
    private final int kapasite;
    private final String ad;
    private int kalanKapasite;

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

    public int getKapasite() {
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

    public boolean dolduMu() {
        int yerlesen = kapasite - kalanKapasite;
        return yerlesen * 10 >= kapasite * 9; // Kural 7: en az %90 dolu
    }
}
