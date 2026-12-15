package yapilar;

public class BirlesmeBulma {

    private int[] ata; // her elemanin kokunu tutar
    private int[] derinlik; // rank tutar
    private int kumeSayisi; // kac ayri kume var onu veriyo

    public BirlesmeBulma(int elemanSayisi) {
        this.ata = new int[elemanSayisi];
        this.derinlik = new int[elemanSayisi];
        this.kumeSayisi = elemanSayisi;

        for (int i = 0; i < elemanSayisi; i++) {
            ata[i] = i;// baslangicta her nokta kendi kokudur
            derinlik[i] = 0;// baslangicta hepsinin derinligi sifir atanir
        }
    }

    // girilen elemanin en tepedeki kokunu bulma metodu
    public int bul(int x) {
        if (ata[x] != x) {
            ata[x] = bul(ata[x]);// iki turlude direk en koke bagliyo
        }
        return ata[x];
    }

    // zaten ayni gruptaysa false birlestirildiyse true doner
    public boolean birlestir(int x, int y) {
        int kokX = bul(x);
        int kokY = bul(y);

        if (kokY == kokX) {
            return false; // zaten ayni koktenler birlestirilmez
        }

        // daha az derin olan kok hangisiyse daha derin olana baglar
        if (derinlik[kokY] > derinlik[kokX]) {
            ata[kokX] = kokY;
        } else if (derinlik[kokX] > derinlik[kokY]) {
            ata[kokY] = kokX;
        } else // derinlikler esitse x in derinligini arttir y yi x in dali yap
        {
            ata[kokY] = kokX;
            derinlik[kokX]++;
        }

        kumeSayisi--; // iki ayri kume birlestigi icin kume sayisi bir azalir
        return true;

    }

    public int getKumeSayisi() {
        return kumeSayisi;
    }

}
