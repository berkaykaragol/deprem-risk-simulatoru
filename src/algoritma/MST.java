package algoritma;

import model.Graf;
import model.Yol;
import yapilar.DinamikDizi;
import yapilar.BirlesmeBulma;

public class MST {

    // Kruskal ile minimum kapsayan agaci olusturur
    // donen: MST'yi olusturan yollar
    public static Yol[] mstOlustur(Graf graf) {
        int n = graf.getDugumListesi().getBoyut();

        // 1) tum yollari bir diziye al
        DinamikDizi<Yol> yolDizi = graf.getYollar();
        int m = yolDizi.getBoyut();
        Yol[] yollar = new Yol[m];
        for (int i = 0; i < m; i++) {
            yollar[i] = yolDizi.getir(i);
        }

        // 2) uzunluga gore kucukten buyuge sirala
        Siralama.yollariSirala(yollar);

        // 3) Kruskal: en kisadan git, dongu yapmayani ekle
        BirlesmeBulma kumeler = new BirlesmeBulma(n);
        Yol[] gecici = new Yol[n - 1]; // MST en fazla n-1 yol
        int eklenen = 0;

        for (int i = 0; i < m; i++) {
            Yol yol = yollar[i];
            int u = yol.getDugum1().getIndeks();
            int v = yol.getDugum2().getIndeks();

            // birlestir true -> iki ayri grubu birlestirdi, dongu yok -> ekle
            if (kumeler.birlestir(u, v)) {
                gecici[eklenen] = yol;
                eklenen++;
                if (eklenen == n - 1) {
                    break; // n-1 yola ulastik, bitti
                }
            }
        }

        // 4) tam dolmayabilir (graf bagli degilse), gercek boyutta dizi dondur
        Yol[] sonuc = new Yol[eklenen];
        for (int i = 0; i < eklenen; i++) {
            sonuc[i] = gecici[i];
        }
        return sonuc;
    }
}
