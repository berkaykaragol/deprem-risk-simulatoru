package algoritma;

import model.Graf;
import model.Dugum;
import yapilar.DinamikDizi;
import yapilar.BirlesmeBulma;

public class MST {

    public static class Sonuc {
        public int toplamUzunluk;
        public int agacSayisi;
        public int[][] kenarlar; // her kenar {noktaIndeks1, noktaIndeks2} (noktalar listesindeki index)

        public Sonuc(int t, int a, int[][] k) {
            toplamUzunluk = t;
            agacSayisi = a;
            kenarlar = k;
        }
    }

    // noktalar: depo dugumleri + mahalle yerlesen toplanma alani dugumleri
    public static Sonuc olustur(Graf graf, DinamikDizi<Dugum> noktalar) {
        int k = noktalar.getBoyut();
        if (k == 0)
            return new Sonuc(0, 0, new int[0][]);

        // 1) sanal kenarlar: her nokta ciftinin Dijkstra mesafesi
        DinamikDizi<int[]> gecici = new DinamikDizi<>(); // {i, j, agirlik}
        for (int i = 0; i < k; i++) {
            Dijkstra.DijkstraSonucu ds = Dijkstra.enKisaYollar(graf, noktalar.getir(i));
            for (int j = i + 1; j < k; j++) {
                int mes = ds.mesafe[noktalar.getir(j).getIndeks()];
                if (mes != Dijkstra.SONSUZ) {
                    gecici.ekle(new int[] { i, j, mes }); // yol varsa kenar
                }
            }
        }

        // 2) kenarlari agirliga gore sirala (merge sort)
        int m = gecici.getBoyut();
        long[] anahtar = new long[m];
        Object[] nesne = new Object[m];
        for (int e = 0; e < m; e++) {
            int[] kenar = gecici.getir(e);
            anahtar[e] = kenar[2];
            nesne[e] = kenar;
        }
        Siralama.sirala(anahtar, nesne);

        // 3) Kruskal (union-find noktalar indeksleri uzerinde)
        BirlesmeBulma kumeler = new BirlesmeBulma(k);
        int[][] secilen = new int[(k > 0) ? k : 0][];
        int eklenen = 0, toplam = 0;
        for (int e = 0; e < m; e++) {
            int[] kenar = (int[]) nesne[e];
            if (kumeler.birlestir(kenar[0], kenar[1])) {
                secilen[eklenen++] = new int[] { kenar[0], kenar[1] };
                toplam += kenar[2];
                if (eklenen == k - 1)
                    break;
            }
        }
        int[][] sonucKenarlar = new int[eklenen][];
        for (int e = 0; e < eklenen; e++)
            sonucKenarlar[e] = secilen[e];

        // 4) agac sayisi = bagli bilesen sayisi (tek noktalik bilesen de agac)
        return new Sonuc(toplam, kumeler.getKumeSayisi(), sonucKenarlar);
    }
}
