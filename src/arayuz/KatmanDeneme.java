import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import algoritma.BFS;
import algoritma.DFS;
import algoritma.MST;
import algoritma.MesafeHesabi;
import arayuz.AnaPencere;
import model.*;
import yapilar.DinamikDizi;

// GECICI DENEME ARACI (teslim edilmeyecek, simulasyon gelince silinecek).
// Ornek senaryoyu acar ve verilen numaradaki depremi katmanlariyla gosterir.
// Kullanim:  java -cp bin KatmanDeneme 33
// Not: atama (Kural 7) Ali'nin simulasyonunda; burada yok, o yuzden "Yerlestirilen" 0 gorunur.
public class KatmanDeneme {

    public static void main(String[] args) throws Exception {
        int depremNo = (args.length > 0) ? Integer.parseInt(args[0]) : 33;
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        SwingUtilities.invokeLater(() -> {
            try {
                AnaPencere pencere = new AnaPencere();
                pencere.setVisible(true);
                pencere.senaryoYukle("ornek_senaryo");
                Senaryo senaryo = pencere.getSenaryo();
                DinamikDizi<OlasiDeprem> depremler = MesafeHesabi.olasiDepremleriUret(
                        senaryo.getGraf().getDugumListesi(), senaryo.getIzgaraBoyutu(), senaryo.getRiskBuyuklukleri());
                pencere.depremGoster(tekDepremIcinSonuc(senaryo, depremler.getir(depremNo - 1)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // Simulasyon yokken tek bir deprem icin DepremSonucu'nu elimizdeki parcalarla doldurur
    static DepremSonucu tekDepremIcinSonuc(Senaryo senaryo, OlasiDeprem deprem) {
        Graf graf = senaryo.getGraf();
        DepremSonucu sonuc = new DepremSonucu(deprem);

        // Hasar (Kural 4)
        DinamikDizi<Yol> kapananlar = deprem.hasarTespitiYap(graf.getYollar());
        for (int i = 0; i < kapananlar.getBoyut(); i++) {
            Yol yol = kapananlar.getir(i);
            sonuc.getHasarKayitlari().ekle(new DepremSonucu.HasarKaydi(yol, deprem.yolEtkiSiddetiHesapla(yol)));
        }
        sonuc.setKapananYolSayisi(kapananlar.getBoyut());

        // Tahliye (Kural 5)
        int tahliye = 0;
        for (int i = 0; i < senaryo.getMahalleler().getBoyut(); i++) {
            Mahalle m = senaryo.getMahalleler().getir(i);
            int yuzde = MesafeHesabi.tahliyeYuzdesiGetir(deprem.dugumEtkiSiddetiHesapla(m.getDugum()));
            tahliye += m.getNufus() * yuzde / 100;
        }
        sonuc.setToplamTahliyeNufusu(tahliye);

        // Izole (Kural 8)
        boolean[] ulasilan = BFS.genislikAramasi(graf, senaryo.getDepolar());
        for (int i = 0; i < senaryo.getMahalleler().getBoyut(); i++) {
            Mahalle m = senaryo.getMahalleler().getir(i);
            if (!ulasilan[m.getDugum().getIndeks()]) {
                sonuc.getIzoleMahalleler().ekle(m);
            }
        }
        sonuc.setIzoleMahalleSayisi(sonuc.getIzoleMahalleler().getBoyut());

        // Kritik (Kural 9)
        DinamikDizi<Yol> kritikler = DFS.kritikYollar(graf);
        for (int i = 0; i < kritikler.getBoyut(); i++) {
            sonuc.getKritikYollar().ekle(kritikler.getir(i));
        }
        sonuc.setKritikYolSayisi(kritikler.getBoyut());

        // Dagitim (Kural 10) - YAKLASIK: atama olmadigi icin tum alanlari kullaniyoruz
        DinamikDizi<Dugum> noktalar = new DinamikDizi<>();
        DinamikDizi<String> noktaIdleri = new DinamikDizi<>();
        for (int i = 0; i < senaryo.getDepolar().getBoyut(); i++) {
            noktalar.ekle(senaryo.getDepolar().getir(i).getDugum());
            noktaIdleri.ekle(senaryo.getDepolar().getir(i).getId());
        }
        for (int i = 0; i < senaryo.getToplanmaAlanlari().getBoyut(); i++) {
            noktalar.ekle(senaryo.getToplanmaAlanlari().getir(i).getDugum());
            noktaIdleri.ekle(senaryo.getToplanmaAlanlari().getir(i).getId());
        }
        MST.Sonuc mst = MST.olustur(graf, noktalar);
        for (int e = 0; e < mst.kenarlar.length; e++) {
            DinamikDizi<Dugum> rota = new DinamikDizi<>();
            for (int k = 0; k < mst.rotalar[e].length; k++) {
                rota.ekle(graf.getDugumListesi().getir(mst.rotalar[e][k]));
            }
            sonuc.getDagitimAgiKenarlari().ekle(new DepremSonucu.DagitimKenari(
                    noktaIdleri.getir(mst.kenarlar[e][0]), noktaIdleri.getir(mst.kenarlar[e][1]),
                    mst.kenarlar[e][2], rota));
        }
        sonuc.setDagitimToplamUzunluk(mst.toplamUzunluk);
        sonuc.setDagitimAgacSayisi(mst.agacSayisi);
        return sonuc;
    }
}
