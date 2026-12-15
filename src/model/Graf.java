package model;

import yapilar.HashTablosu;
import yapilar.DinamikDizi;

public class Graf {
    private HashTablosu<Dugum> dugumTablosu; // dugume id atama hizli arama icin
    private DinamikDizi<Dugum> dugumListesi; // tum dugumler dizisi indeksle ve donguyle gezmek icin
    private DinamikDizi<Yol> yollar; // tum yollar dizisi
    private HashTablosu<Yol> yolTablosu;

    public Graf() {
        dugumTablosu = new HashTablosu<>();
        dugumListesi = new DinamikDizi<>();
        yollar = new DinamikDizi<>();
        yolTablosu = new HashTablosu<>();
    }

    public void dugumEkle(Dugum dugum) {
        // dugum listeye eklenmeden onceki boyut dugumun indeksi oluyo 0 1 2 3 diye
        // gitsin diye
        dugum.setIndeks(dugumListesi.getBoyut());
        dugumTablosu.ekle(dugum.getId(), dugum);
        dugumListesi.ekle(dugum);
    }

    public Dugum dugumGetir(String id) {// direk id ile dugumu getirebiliyon
        return dugumTablosu.getir(id);
    }

    public void yolEkle(Yol yol) {
        yollar.ekle(yol);
        yol.getDugum1().komsuYolEkle(yol); // iki uca da ekler
        yol.getDugum2().komsuYolEkle(yol);
        yolTablosu.ekle(yol.getId(), yol);
    }

    public int getDugumSayisi() {
        return dugumListesi.getBoyut();
    }

    public DinamikDizi<Dugum> getDugumListesi() {
        return dugumListesi;
    }

    public DinamikDizi<Yol> getYollar() {
        return yollar;
    }

    public Yol yolGetir(String id) {
        return yolTablosu.getir(id);
    }
}
