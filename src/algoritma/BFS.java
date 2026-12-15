package algoritma;

import model.Graf;
import model.Dugum;
import model.Yol;
import model.Depo;
import yapilar.Kuyruk;
import yapilar.BagliListe;
import yapilar.DinamikDizi;

public class BFS {

    // tum depolardan ayni anda baslatilan BFS
    // donen: ziyaretEdildi[indeks]
    // mu
    public static boolean[] genislikAramasi(Graf graf, DinamikDizi<Depo> depolar) {
        int n = graf.getDugumListesi().getBoyut();
        boolean[] ziyaretEdildi = new boolean[n];
        Kuyruk<Dugum> kuyruk = new Kuyruk<>();

        // butun depo dugumlerini basta kuyruga koy (multi-source)
        for (int i = 0; i < depolar.getBoyut(); i++) {
            Dugum depoDugum = depolar.getir(i).getDugum();
            int idx = depoDugum.getIndeks();
            if (!ziyaretEdildi[idx]) {
                ziyaretEdildi[idx] = true;
                kuyruk.ekle(depoDugum);
            }
        }

        while (!kuyruk.bosMu()) {
            Dugum u = kuyruk.cikar();
            BagliListe.ListeDugumu<Yol> gezici = u.getKomsuYollar().getBasAdres();
            while (gezici != null) {
                Yol yol = gezici.veri;
                if (!yol.isKapali()) {
                    Dugum komsu = yol.digerUc(u);
                    int v = komsu.getIndeks();
                    if (!ziyaretEdildi[v]) {
                        ziyaretEdildi[v] = true;
                        kuyruk.ekle(komsu);
                    }
                }
                gezici = gezici.sonraki;
            }
        }
        return ziyaretEdildi;
    }
}
