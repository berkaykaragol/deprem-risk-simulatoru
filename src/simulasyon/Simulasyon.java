package simulasyon;

import algoritma.BFS;
import algoritma.DFS;
import algoritma.Dijkstra;
import algoritma.MST;
import algoritma.MesafeHesabi;
import algoritma.Siralama;
import model.Depo;
import model.DepremSonucu;
import model.Dugum;
import model.Graf;
import model.Mahalle;
import model.OlasiDeprem;
import model.Senaryo;
import model.ToplanmaAlani;
import model.Yol;
import yapilar.DinamikDizi;
import yapilar.HashTablosu;

public class Simulasyon {

    private final Senaryo senaryo;
    private final DinamikDizi<OlasiDeprem> olasiDepremler;
    private final HashTablosu<DepremSonucu> sonuclar;

    public Simulasyon(Senaryo senaryo) {// klasik const
        this.senaryo = senaryo;
        this.olasiDepremler = MesafeHesabi.olasiDepremleriUret(senaryo.getGraf().getDugumListesi(),
                senaryo.getIzgaraBoyutu(), senaryo.getRiskBuyuklukleri());
        this.sonuclar = new HashTablosu<>();
    }

    public void tumDepremleriCalistir() {
        tumDepremleriCalistir(null);
    }

    public void tumDepremleriCalistir(IlerlemeDinleyici dinleyici) {
        for (int i = 0; i < olasiDepremler.getBoyut(); i++) {
            OlasiDeprem deprem = olasiDepremler.getir(i);
            DepremSonucu sonuc = tekDepremSimuleEt(deprem);
            sonuclar.ekle(String.valueOf(deprem.getDepremNo()), sonuc);
            if (dinleyici != null) {
                dinleyici.ilerledi(i + 1, olasiDepremler.getBoyut()); // her depremden sonra haber ver
            }
        }
    }

    public DepremSonucu tekDepremSimuleEt(OlasiDeprem deprem) {
        Graf graf = senaryo.getGraf();
        DinamikDizi<Yol> tumYollar = graf.getYollar();
        DinamikDizi<Mahalle> mahalleler = senaryo.getMahalleler();
        DinamikDizi<ToplanmaAlani> alanlar = senaryo.getToplanmaAlanlari();
        DinamikDizi<Depo> depolar = senaryo.getDepolar();
        DinamikDizi<Dugum> tumDugumler = graf.getDugumListesi();

        DepremSonucu sonuc = new DepremSonucu(deprem);

        // toplanma alanlarinin kapasitelerini sifirlar
        for (int i = 0; i < alanlar.getBoyut(); i++) {
            alanlar.getir(i).kapasiteSifirla();
        }

        // hasar tespiti
        int kapananSayisi = 0;
        for (int i = 0; i < tumYollar.getBoyut(); i++) {
            Yol yol = tumYollar.getir(i);
            double etki = deprem.yolEtkiSiddetiHesapla(yol);
            if (etki >= yol.getDayaniklilik()) {
                yol.setKapali(true);
                if (yol.isKapali()) {// guclendirilmis yol degil ise setKapalidan sonra isKapali true hale gelir
                    kapananSayisi++;
                    sonuc.getHasarKayitlari().ekle(new DepremSonucu.HasarKaydi(yol, etki));// hasar kaydi ekler
                }
            } else {
                yol.setKapali(false);
            }
        }
        sonuc.setKapananYolSayisi(kapananSayisi);

        // mahalle tahliye nufuslarini hesaplar
        int mahalleSayisi = mahalleler.getBoyut();
        MahalleTahliye[] tahliyeDizi = new MahalleTahliye[mahalleSayisi];
        int toplamTahliye = 0;

        for (int i = 0; i < mahalleSayisi; i++) {
            Mahalle m = mahalleler.getir(i);
            double etki = deprem.dugumEtkiSiddetiHesapla(m.getDugum());
            int yuzde = MesafeHesabi.tahliyeYuzdesiGetir(etki);
            int tahliyeNufusu = (m.getNufus() * yuzde) / 100;
            toplamTahliye += tahliyeNufusu;
            tahliyeDizi[i] = new MahalleTahliye(m, tahliyeNufusu);
        }
        sonuc.setToplamTahliyeNufusu(toplamTahliye);

        // once mahalle IDsine gore kucukten buyuge sonra -tahliyeNufusu ile buyukten
        // kucuge sirala esit nufuslarda ID sirasi korunur
        long[] idAnahtar = new long[mahalleSayisi];
        for (int i = 0; i < mahalleSayisi; i++) {
            idAnahtar[i] = idSayiyaCevir(tahliyeDizi[i].mahalle.getId());
        }
        Siralama.sirala(idAnahtar, tahliyeDizi);

        long[] nufusAnahtar = new long[mahalleSayisi];
        for (int i = 0; i < mahalleSayisi; i++) {
            nufusAnahtar[i] = -tahliyeDizi[i].tahliyeNufusu;
        }
        Siralama.sirala(nufusAnahtar, tahliyeDizi);

        // toplanma alani atamalari
        int yerlestirilen = 0;
        int yerlestirilemeyen = 0;
        int toplamMesafe = 0;
        boolean[] alanKullanildi = new boolean[alanlar.getBoyut()];

        for (int i = 0; i < mahalleSayisi; i++) {
            MahalleTahliye mt = tahliyeDizi[i];
            if (mt.tahliyeNufusu == 0) {
                continue;
            }

            Dijkstra.DijkstraSonucu dSonuc = Dijkstra.enKisaYollar(graf, mt.mahalle.getDugum());

            ToplanmaAlani secilenAlan = null;
            int secilenAlanIndeks = -1;
            int enKisaMesafe = Dijkstra.SONSUZ;

            for (int j = 0; j < alanlar.getBoyut(); j++) {
                ToplanmaAlani alan = alanlar.getir(j);
                if (alan.getKalanKapasite() < mt.tahliyeNufusu) {
                    continue;
                }
                int mesafe = dSonuc.mesafe[alan.getDugum().getIndeks()];
                if (mesafe == Dijkstra.SONSUZ) {
                    continue;
                }
                if (mesafe < enKisaMesafe
                        || (mesafe == enKisaMesafe
                                && (secilenAlan == null || alan.getId().compareTo(secilenAlan.getId()) < 0))) {
                    enKisaMesafe = mesafe;
                    secilenAlan = alan;
                    secilenAlanIndeks = j;
                }
            }

            if (secilenAlan != null) {
                secilenAlan.kapasiteAzalt(mt.tahliyeNufusu);
                alanKullanildi[secilenAlanIndeks] = true;
                yerlestirilen += mt.tahliyeNufusu;
                toplamMesafe += enKisaMesafe;

                int[] yolIndeksleri = Dijkstra.yolCikar(dSonuc.onceki, secilenAlan.getDugum().getIndeks());
                DinamikDizi<Dugum> rotaDugumleri = new DinamikDizi<>();
                StringBuilder rotaMetni = new StringBuilder();
                for (int r = 0; r < yolIndeksleri.length; r++) {
                    Dugum d = tumDugumler.getir(yolIndeksleri[r]);
                    rotaDugumleri.ekle(d);
                    if (r > 0)
                        rotaMetni.append(",");
                    rotaMetni.append(d.getId());
                }

                sonuc.getAtamaSonuclari().ekle(
                        new DepremSonucu.MahalleAtamaSonucu(
                                mt.mahalle, mt.tahliyeNufusu, secilenAlan, enKisaMesafe, rotaDugumleri,
                                rotaMetni.toString()));
            } else {
                yerlestirilemeyen += mt.tahliyeNufusu;
                sonuc.getAtamaSonuclari().ekle(
                        new DepremSonucu.MahalleAtamaSonucu(
                                mt.mahalle, mt.tahliyeNufusu, null, -1, new DinamikDizi<>(), "-"));
            }
        }

        sonuc.setYerlestirilenNufus(yerlestirilen);
        sonuc.setYerlestirilemeyenNufus(yerlestirilemeyen);
        sonuc.setToplamAtamaMesafesi(toplamMesafe);

        // izole mahalleler
        boolean[] ulasilabilir = BFS.genislikAramasi(graf, depolar);
        int izoleSayisi = 0;
        for (int i = 0; i < mahalleSayisi; i++) {
            Mahalle m = mahalleler.getir(i);
            if (!ulasilabilir[m.getDugum().getIndeks()]) {
                sonuc.getIzoleMahalleler().ekle(m);
                izoleSayisi++;
            }
        }
        sonuc.setIzoleMahalleSayisi(izoleSayisi);

        // kritik yollar kopru kenarlar
        DinamikDizi<Yol> kritikYollar = DFS.kritikYollar(graf);
        for (int i = 0; i < kritikYollar.getBoyut(); i++) {
            sonuc.getKritikYollar().ekle(kritikYollar.getir(i));
        }
        sonuc.setKritikYolSayisi(kritikYollar.getBoyut());

        // yardim dagitim agi
        // tum depolar arti en az 1 mahallenin yerlestirildigi toplanma alanlari
        DinamikDizi<Dugum> mstNoktalari = new DinamikDizi<>();
        DinamikDizi<String> mstNoktaIdleri = new DinamikDizi<>();
        boolean[] dugumEklendi = new boolean[tumDugumler.getBoyut()];

        for (int i = 0; i < depolar.getBoyut(); i++) {
            Depo depo = depolar.getir(i);
            Dugum d = depo.getDugum();
            if (!dugumEklendi[d.getIndeks()]) {
                dugumEklendi[d.getIndeks()] = true;
                mstNoktalari.ekle(d);
                mstNoktaIdleri.ekle(depo.getId());
            }
        }

        for (int i = 0; i < alanlar.getBoyut(); i++) {
            if (alanKullanildi[i]) {
                ToplanmaAlani alan = alanlar.getir(i);
                Dugum d = alan.getDugum();
                if (!dugumEklendi[d.getIndeks()]) {
                    dugumEklendi[d.getIndeks()] = true;
                    mstNoktalari.ekle(d);
                    mstNoktaIdleri.ekle(alan.getId());
                }
            }
        }

        MST.Sonuc mstSonuc = MST.olustur(graf, mstNoktalari);
        sonuc.setDagitimToplamUzunluk(mstSonuc.toplamUzunluk);
        sonuc.setDagitimAgacSayisi(mstSonuc.agacSayisi);

        for (int e = 0; e < mstSonuc.kenarlar.length; e++) {
            int i1 = mstSonuc.kenarlar[e][0];
            int i2 = mstSonuc.kenarlar[e][1];
            int uzunluk = mstSonuc.kenarlar[e][2];
            String id1 = mstNoktaIdleri.getir(i1);
            String id2 = mstNoktaIdleri.getir(i2);

            DinamikDizi<Dugum> kenarRota = new DinamikDizi<>();
            int[] rIndeksler = mstSonuc.rotalar[e];
            for (int r = 0; r < rIndeksler.length; r++) {
                kenarRota.ekle(tumDugumler.getir(rIndeksler[r]));
            }

            sonuc.getDagitimAgiKenarlari().ekle(
                    new DepremSonucu.DagitimKenari(id1, id2, uzunluk, kenarRota));
        }

        return sonuc;
    }

    public DepremSonucu sonucGetir(int depremNo) {
        return sonuclar.getir(String.valueOf(depremNo));
    }

    public DinamikDizi<OlasiDeprem> getOlasiDepremler() {
        return olasiDepremler;
    }

    public Senaryo getSenaryo() {
        return senaryo;
    }

    // mesela TA004" gibi ID lerden sayisal kismi alir
    private long idSayiyaCevir(String id) {
        long deger = 0;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (c >= '0' && c <= '9') {
                deger = deger * 10 + (c - '0');
            }
        }
        return deger;
    }

    private static class MahalleTahliye {
        final Mahalle mahalle;
        final int tahliyeNufusu;

        MahalleTahliye(Mahalle mahalle, int tahliyeNufusu) {
            this.mahalle = mahalle;
            this.tahliyeNufusu = tahliyeNufusu;
        }
    }
}
