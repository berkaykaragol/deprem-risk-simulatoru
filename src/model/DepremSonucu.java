package model;

import yapilar.DinamikDizi;

public class DepremSonucu {

    // her mahallenin ele alinan depremdeki tahliye ve atama kaydini tutan ic sinif
    // atamalar.txt ve harita rotasi icin
    public static class MahalleAtamaSonucu {
        public final Mahalle mahalle;
        public final int tahliyeNufusu;
        public final ToplanmaAlani atananAlan; // yerlestirilmediyse null
        public final int yolMesafesi; // yerlestirilmediyse -1
        public final DinamikDizi<Dugum> rota; // haritada mavi cizgi cizmek icin dugum sirasi
        public final String rotaMetni;// atamalar.txt icin

        public MahalleAtamaSonucu(Mahalle mahalle, int tahliyeNufusu, ToplanmaAlani atananAlan, int yolMesafesi,
                DinamikDizi<Dugum> rota, String rotaMetni) {
            this.mahalle = mahalle;
            this.tahliyeNufusu = tahliyeNufusu;
            this.atananAlan = atananAlan;
            this.yolMesafesi = yolMesafesi;
            this.rota = rota;
            this.rotaMetni = rotaMetni;
        }

        public boolean yerlestirildiMi() {
            return atananAlan != null;
        }
    }

    // yardim dagitim agindaki her MST kenarini tutan ic sinif dagitim_agi.txt ve
    // yesil cizgi icin
    public static class DagitimKenari {
        public final String nokta1Id;
        public final String nokta2Id;
        public final int uzunluk;
        public final DinamikDizi<Dugum> rota;

        public DagitimKenari(String nokta1Id, String nokta2Id, int uzunluk, DinamikDizi<Dugum> rota) {
            // her zaman nokta1 < nokta 2 olmali
            if (nokta1Id.compareTo(nokta2Id) <= 0) {
                this.nokta1Id = nokta1Id;
                this.nokta2Id = nokta2Id;
            } else {
                this.nokta1Id = nokta2Id;
                this.nokta2Id = nokta1Id;
            }
            this.uzunluk = uzunluk;
            this.rota = rota;
        }
    }

    // kapanan yol ve o anki etki siddetini kaydeder hasar_raporu.txt icin
    public static class HasarKaydi {
        public final Yol yol;
        public final double etkiSiddeti;

        public HasarKaydi(Yol yol, double etkiSiddeti) {
            this.yol = yol;
            this.etkiSiddeti = etkiSiddeti;
        }
    }

    private final OlasiDeprem deprem;

    // deprem ozeti panelinde olcak 9 deger

    private int kapananYolSayisi;
    private int toplamTahliyeNufusu;
    private int yerlestirilenNufus;
    private int yerlestirilemeyenNufus;
    private int toplamAtamaMesafesi;
    private int izoleMahalleSayisi;
    private int kritikYolSayisi;
    private int dagitimToplamUzunluk;
    private int dagitimAgacSayisi;

    // harita katmanlari ve cikti dosyalari icin detay listeleri
    private final DinamikDizi<HasarKaydi> hasarKayitlari;
    private final DinamikDizi<MahalleAtamaSonucu> atamaSonuclari;
    private final DinamikDizi<Mahalle> izoleMahalleler;
    private final DinamikDizi<Yol> kritikYollar;
    private final DinamikDizi<DagitimKenari> dagitimAgiKenarlari;

    public DepremSonucu(OlasiDeprem deprem) {
        this.deprem = deprem;
        this.hasarKayitlari = new DinamikDizi<>();
        this.atamaSonuclari = new DinamikDizi<>();
        this.izoleMahalleler = new DinamikDizi<>();
        this.kritikYollar = new DinamikDizi<>();
        this.dagitimAgiKenarlari = new DinamikDizi<>();
    }

    public OlasiDeprem getDeprem() {
        return deprem;
    }

    public int getKapananYolSayisi() {
        return kapananYolSayisi;
    }

    public void setKapananYolSayisi(int kapananYolSayisi) {
        this.kapananYolSayisi = kapananYolSayisi;
    }

    public int getToplamTahliyeNufusu() {
        return toplamTahliyeNufusu;
    }

    public void setToplamTahliyeNufusu(int toplamTahliyeNufusu) {
        this.toplamTahliyeNufusu = toplamTahliyeNufusu;
    }

    public int getYerlestirilenNufus() {
        return yerlestirilenNufus;
    }

    public void setYerlestirilenNufus(int yerlestirilenNufus) {
        this.yerlestirilenNufus = yerlestirilenNufus;
    }

    public int getYerlestirilemeyenNufus() {
        return yerlestirilemeyenNufus;
    }

    public void setYerlestirilemeyenNufus(int yerlestirilemeyenNufus) {
        this.yerlestirilemeyenNufus = yerlestirilemeyenNufus;
    }

    public int getToplamAtamaMesafesi() {
        return toplamAtamaMesafesi;
    }

    public void setToplamAtamaMesafesi(int toplamAtamaMesafesi) {
        this.toplamAtamaMesafesi = toplamAtamaMesafesi;
    }

    public int getIzoleMahalleSayisi() {
        return izoleMahalleSayisi;
    }

    public void setIzoleMahalleSayisi(int izoleMahalleSayisi) {
        this.izoleMahalleSayisi = izoleMahalleSayisi;
    }

    public int getKritikYolSayisi() {
        return kritikYolSayisi;
    }

    public void setKritikYolSayisi(int kritikYolSayisi) {
        this.kritikYolSayisi = kritikYolSayisi;
    }

    public int getDagitimToplamUzunluk() {
        return dagitimToplamUzunluk;
    }

    public void setDagitimToplamUzunluk(int dagitimToplamUzunluk) {
        this.dagitimToplamUzunluk = dagitimToplamUzunluk;
    }

    public int getDagitimAgacSayisi() {
        return dagitimAgacSayisi;
    }

    public void setDagitimAgacSayisi(int dagitimAgacSayisi) {
        this.dagitimAgacSayisi = dagitimAgacSayisi;
    }

    public DinamikDizi<HasarKaydi> getHasarKayitlari() {
        return hasarKayitlari;
    }

    public DinamikDizi<MahalleAtamaSonucu> getAtamaSonuclari() {
        return atamaSonuclari;
    }

    public DinamikDizi<Mahalle> getIzoleMahalleler() {
        return izoleMahalleler;
    }

    public DinamikDizi<Yol> getKritikYollar() {
        return kritikYollar;
    }

    public DinamikDizi<DagitimKenari> getDagitimAgiKenarlari() {
        return dagitimAgiKenarlari;
    }

}
