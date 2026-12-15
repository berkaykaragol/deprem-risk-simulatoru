package algoritma;

import model.Graf;
import model.Dugum;
import model.Yol;
import yapilar.BagliListe;
import yapilar.DinamikDizi;

public class DFS {
    private static int zaman;
    private static int[] kesif; // dugumun kesfedilme zamani (-1 = ziyaretsiz)
    private static int[] dusuk; // low-link: geri kenarla ulasilabilecek en erken zaman

    // kritik yollari (kopru kenarlari) bulur (Ister 5 / Kural 9)
    public static DinamikDizi<Yol> kritikYollar(Graf graf) {
        int n = graf.getDugumListesi().getBoyut();
        kesif = new int[n];
        dusuk = new int[n];
        for (int i = 0; i < n; i++)
            kesif[i] = -1;
        zaman = 0;

        DinamikDizi<Yol> kopruler = new DinamikDizi<>();
        for (int i = 0; i < n; i++) {
            if (kesif[i] == -1) {
                dfs(graf.getDugumListesi().getir(i), null, kopruler);
            }
        }
        return kopruler;
    }

    private static void dfs(Dugum u, Yol gelinenYol, DinamikDizi<Yol> kopruler) {
        int ui = u.getIndeks();
        kesif[ui] = zaman;
        dusuk[ui] = zaman;
        zaman++;

        BagliListe.ListeDugumu<Yol> gezici = u.getKomsuYollar().getBasAdres();
        while (gezici != null) {
            Yol yol = gezici.veri;
            if (!yol.isKapali() && yol != gelinenYol) { // geldigimiz kenardan geri donme
                Dugum komsu = yol.digerUc(u);
                int vi = komsu.getIndeks();
                if (kesif[vi] == -1) { // cocuk dugum
                    dfs(komsu, yol, kopruler);
                    if (dusuk[vi] < dusuk[ui])
                        dusuk[ui] = dusuk[vi];
                    if (dusuk[vi] > kesif[ui])
                        kopruler.ekle(yol); // KOPRU kosulu
                } else { // geri kenar
                    if (kesif[vi] < dusuk[ui])
                        dusuk[ui] = kesif[vi];
                }
            }
            gezici = gezici.sonraki;
        }
    }
}
