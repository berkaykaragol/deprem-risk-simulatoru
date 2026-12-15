package algoritma;

import model.Graf;
import model.Dugum;
import model.Yol;
import yapilar.MinHeap;
import yapilar.BagliListe;

public class Dijkstra {

    // mesafe ve onceki'yi birlikte tasiyan kucuk kutu
    public static class DijkstraSonucu {
        public int[] mesafe;
        public int[] onceki;

        public DijkstraSonucu(int[] mesafe, int[] onceki) {
            this.mesafe = mesafe;
            this.onceki = onceki;
        }
    }

    // hedeften geriye yuruyup guzergah indeksler halinde cıkarir
    public static int[] yolCikar(int[] onceki, int hedefIndeks) {
        // 1) yolun uzunlugunu bul
        int uzunluk = 0;
        int gezici = hedefIndeks;
        while (gezici != -1) {
            uzunluk++;
            gezici = onceki[gezici];
        }

        // 2) sondan basa doldur düz olması icin
        int[] yol = new int[uzunluk];
        gezici = hedefIndeks;
        for (int i = uzunluk - 1; i >= 0; i--) {
            yol[i] = gezici;
            gezici = onceki[gezici];
        }
        return yol;
    }

    public static final int SONSUZ = Integer.MAX_VALUE; // ulasamadik

    public static DijkstraSonucu enKisaYollar(Graf graf, Dugum baslangic) {
        int n = graf.getDugumListesi().getBoyut(); // toplam dugum sayisi

        int[] mesafe = new int[n];
        boolean[] ziyaretEdildi = new boolean[n];

        // 1- kurmaya başla
        for (int i = 0; i < n; i++) {
            mesafe[i] = SONSUZ;
        }
        int[] onceki = new int[n];
        for (int i = 0; i < n; i++) {
            onceki[i] = -1; // -1 = oncesi yok (baslangic ya da ulasilamadi)
        }
        int baslangicIndeks = baslangic.getIndeks();
        mesafe[baslangicIndeks] = 0;

        // 2- heap'e baslagici koy
        MinHeap heap = new MinHeap();
        heap.ekle(baslangicIndeks, 0);

        // 3- heap bosalana kadar yakindan isle
        while (!heap.bosMu()) {
            MinHeap.HeapDugumu enKucuk = heap.enKucuguCikar();
            int u = enKucuk.dugumIndeks;

            if (ziyaretEdildi[u]) {
                continue;
            }
            ziyaretEdildi[u] = true;

            // 4- u'nun komsu yollarını gez
            Dugum uDugum = graf.getDugumListesi().getir(u);
            BagliListe.ListeDugumu<Yol> gezici = uDugum.getKomsuYollar().getBasAdres();

            while (gezici != null) {
                Yol yol = gezici.veri;

                if (!yol.isKapali()) {
                    Dugum komsuDugum = yol.digerUc(uDugum);
                    int v = komsuDugum.getIndeks();
                    int yeni = mesafe[u] + yol.getUzunluk();

                    if (!ziyaretEdildi[v] && yeni < mesafe[v]) {
                        mesafe[v] = yeni;
                        onceki[v] = u;
                        heap.ekle(v, yeni);
                    }
                }
                gezici = gezici.sonraki;
            }
        }
        return new DijkstraSonucu(mesafe, onceki);

    }
}
