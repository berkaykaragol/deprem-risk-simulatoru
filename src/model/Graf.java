package model;

import yapilar.HashTablosu;
import yapilar.DinamikDizi;

public class Graf {
  private HashTablosu<Dugum> dugumTablosu; // id -> Dugum (hizli arama)
  private DinamikDizi<Dugum> dugumListesi; // tum dugumler (gezmek icin)
  private DinamikDizi<Yol> yollar; // tum yollar

  public Graf() {
    dugumTablosu = new HashTablosu<>();
    dugumListesi = new DinamikDizi<>();
    yollar = new DinamikDizi<>();
  }

  public void dugumEkle(Dugum dugum) {
    dugumTablosu.ekle(dugum.getId(), dugum); // id ile ara
    dugumListesi.ekle(dugum); // gezmek icin
  }

  public Dugum dugumGetir(String id) {
    return dugumTablosu.getir(id);
  }

  public void yolEkle(Yol yol) {
    yollar.ekle(yol);
    yol.getDugum1().komsuYolEkle(yol); // cift yonlu: iki uca da ekle
    yol.getDugum2().komsuYolEkle(yol);
  }

  public DinamikDizi<Dugum> getDugumListesi() {
    return dugumListesi;
  }

  public DinamikDizi<Yol> getYollar() {
    return yollar;
  }
}
