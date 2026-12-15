package algoritma;

public class Siralama {

    // anahtarlar[i] ile nesneler[i] paraleldir; anahtara gore KUCUKTEN BUYUGE,
    // kararli (esitlerde var olan sira korunur) birlestirmeli siralama
    public static void sirala(long[] anahtarlar, Object[] nesneler) {
        int n = anahtarlar.length;
        if (n < 2)
            return;
        long[] ya = new long[n];
        Object[] yn = new Object[n];
        mergeSort(anahtarlar, nesneler, ya, yn, 0, n - 1);
    }

    private static void mergeSort(long[] a, Object[] nes, long[] ya, Object[] yn, int sol, int sag) {
        if (sol >= sag)
            return;
        int orta = (sol + sag) / 2;
        mergeSort(a, nes, ya, yn, sol, orta);
        mergeSort(a, nes, ya, yn, orta + 1, sag);
        birlestir(a, nes, ya, yn, sol, orta, sag);
    }

    private static void birlestir(long[] a, Object[] nes, long[] ya, Object[] yn,
            int sol, int orta, int sag) {
        for (int i = sol; i <= sag; i++) {
            ya[i] = a[i];
            yn[i] = nes[i];
        }
        int i = sol, j = orta + 1, k = sol;
        while (i <= orta && j <= sag) {
            if (ya[i] <= ya[j]) {
                a[k] = ya[i];
                nes[k] = yn[i];
                i++;
            } else {
                a[k] = ya[j];
                nes[k] = yn[j];
                j++;
            }
            k++;
        }
        while (i <= orta) {
            a[k] = ya[i];
            nes[k] = yn[i];
            i++;
            k++;
        }
    }
}
