package algoritma;

import model.Graf;
import model.Dugum;
import model.Yol;
import yapilar.Kuyruk;
import yapilar.BagliListe;

public class BFS {

    // baslangictan BFS ile dolasir
    // donen dizi: ziyaretEdildi[indeks] = o dugume ulasilabildi mi
    public static boolean[] genislikAramasi(Graf graf, Dugum baslangic) {
        int n = graf.getDugumListesi().getBoyut();
        boolean[] ziyaretEdildi = new boolean[n];

        Kuyruk<Dugum> kuyruk = new Kuyruk<>();

        ziyaretEdildi[baslangic.getIndeks()] = true; // baslangici isaretle
        kuyruk.ekle(baslangic); // ve kuyruga koy

        while (!kuyruk.bosMu()) {
            Dugum u = kuyruk.cikar(); // FIFO: ilk giren ilk cikar

            // u'nun komsu yollarini gez (Dijkstra'daki ile ayni gezme)
            BagliListe.ListeDugumu<Yol> gezici = u.getKomsuYollar().getBasAdres();
            while (gezici != null) {
                Yol yol = gezici.veri;

                if (!yol.isKapali()) {
                    Dugum komsu = yol.digerUc(u);
                    int v = komsu.getIndeks();

                    if (!ziyaretEdildi[v]) {
                        ziyaretEdildi[v] = true; // kuyruga KOYARKEN isaretle
                        kuyruk.ekle(komsu);
                    }
                }

                gezici = gezici.sonraki;
            }
        }

        return ziyaretEdildi;
    }
}
