package algoritma;

import model.Yol;

public class Siralama {

    // Yol dizisini uzunluga gore kucukten buyuge siralar (insertion sort)
    public static void yollariSirala(Yol[] yollar) {
        for (int i = 1; i < yollar.length; i++) {
            Yol anahtar = yollar[i]; // yerlestirecegimiz eleman (yeni kart)
            int j = i - 1; // solundaki sirali kismin son indeksi

            // anahtardan BUYUK olanlari birer saga kaydir
            while (j >= 0 && yollar[j].getUzunluk() > anahtar.getUzunluk()) {
                yollar[j + 1] = yollar[j];
                j--;
            }
            yollar[j + 1] = anahtar; // acilan bosluga anahtari koy
        }
    }
}
