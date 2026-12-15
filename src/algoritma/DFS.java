package algoritma;

import model.Graf;
import model.Dugum;
import model.Yol;
import yapilar.Yigin;
import yapilar.BagliListe;

public class DFS {

    public static boolean[] derinlikAramasi(Graf graf, Dugum baslangic) {
        int n = graf.getDugumListesi().getBoyut();
        boolean[] ziyaretEdildi = new boolean[n];

        Yigin<Dugum> yigin = new Yigin<>();
        yigin.ekle(baslangic); // baslangici yigina koy

        while (!yigin.bosMu()) {
            Dugum u = yigin.cikar();
            int uIndeks = u.getIndeks();

            if (ziyaretEdildi[uIndeks]) {
                continue; // zaten islendi, atla
            }
            ziyaretEdildi[uIndeks] = true; // POP'ta isaretle (BFS'ten farki)

            // u'nun komsu yollarini gez
            BagliListe.ListeDugumu<Yol> gezici = u.getKomsuYollar().getBasAdres();
            while (gezici != null) {
                Yol yol = gezici.veri;

                if (!yol.isKapali()) {
                    Dugum komsu = yol.digerUc(u);
                    if (!ziyaretEdildi[komsu.getIndeks()]) {
                        yigin.ekle(komsu); // yigina koy (push)
                    }
                }

                gezici = gezici.sonraki; // sonraki komsuya gec
            }
        }

        return ziyaretEdildi;
    }
}
