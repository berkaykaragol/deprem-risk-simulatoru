package yapilar;

public class HashTablosu<T> {
    // Anahtar değer çiftini tutan sınıf
    public static class Girdi<T> {
        public String anahtar;
        public T deger;

        public Girdi(String anahtar, T deger) {
            this.anahtar = anahtar;
            this.deger = deger;
        }
    }

    private static final int BASLANGIC_KAPASITESI = 53;
    private static final double DOLULUK_ESIGI = 0.7;

    private BagliListe<Girdi<T>>[] kovalar; // her kova 1 baglı liste
    private int boyut; // kac gercek girdi var
    private int kapasite; // kova sayisi

    @SuppressWarnings("unchecked")
    public HashTablosu() {
        kapasite = BASLANGIC_KAPASITESI;
        kovalar = new BagliListe[kapasite];
        for (int i = 0; i < kapasite; i++) { // her rafin icine bos BagliListe olusturan dongu
            kovalar[i] = new BagliListe<Girdi<T>>();
        }
        boyut = 0;
    }

    private int hashHesapla(String anahtar) {
        int h = 0;
        for (int i = 0; i < anahtar.length(); i++) {
            h = h * 31 + anahtar.charAt(i); // polinam hash
        }
        int indeks = h % kapasite;
        if (indeks < 0)
            indeks += kapasite;
        return indeks;
    }

    public void ekle(String anahtar, T deger) {
        int indeks = hashHesapla(anahtar);
        BagliListe<Girdi<T>> kova = kovalar[indeks];

        // aynı anahtar var mı varsa guncelle
        BagliListe.ListeDugumu<Girdi<T>> p = kova.getBasAdres();
        while (p != null) {
            if (p.veri.anahtar.equals(anahtar)) {
                p.veri.deger = deger; // uzerıne yaz yenı ekleme
                return;
            }
            p = p.sonraki;
        }
        // yoksa yeni girdi olarak zincire koyuver
        kova.sonaEkle(new Girdi<T>(anahtar, deger));
        boyut++;
        // boyut kontrolu
        if ((double) boyut / kapasite > DOLULUK_ESIGI) {
            genislet();
        }
    }

    // anahtara karsılık gelen degerı dondur
    public T getir(String anahtar) {
        int indeks = hashHesapla(anahtar);
        BagliListe<Girdi<T>> kova = kovalar[indeks];

        BagliListe.ListeDugumu<Girdi<T>> p = kova.getBasAdres();
        while (p != null) {
            if (p.veri.anahtar.equals(anahtar)) {
                return p.veri.deger; // bulundu
            }
            p = p.sonraki;

        }
        return null; // bulunamadi
    }

    // 2 katindan buyuk ilk asal boyuta genislet, her seyi yeniden yerlestir
    @SuppressWarnings("unchecked")
    private void genislet() {
        int yeniKapasite = sonrakiAsal(2 * kapasite + 1);
        BagliListe<Girdi<T>>[] eskiKovalar = kovalar;

        // yeni, bos kovalar
        kovalar = new BagliListe[yeniKapasite];
        for (int i = 0; i < yeniKapasite; i++) {
            kovalar[i] = new BagliListe<Girdi<T>>();
        }
        kapasite = yeniKapasite; // ONEMLI: hashHesapla artik yeni kapasiteyi kullansin

        // eski girdileri yeni kovalara YENIDEN hash'le
        for (int i = 0; i < eskiKovalar.length; i++) {
            BagliListe.ListeDugumu<Girdi<T>> p = eskiKovalar[i].getBasAdres();
            while (p != null) {
                int yeniIndeks = hashHesapla(p.veri.anahtar);
                kovalar[yeniIndeks].sonaEkle(p.veri);
                p = p.sonraki;
            }
        }
        // boyut ayni kalir (ayni girdileri tasidik, yeni ekleme yok)
    }

    // bir sayi asal mi?
    private boolean asalMi(int sayi) {
        if (sayi < 2)
            return false;
        for (int b = 2; b * b <= sayi; b++) { // karekoke kadar dene
            if (sayi % b == 0)
                return false; // bolen bulduysa asal degil
        }
        return true;
    }

    // baslangic'tan itibaren ilk asal sayi
    private int sonrakiAsal(int baslangic) {
        int aday = baslangic;
        while (!asalMi(aday)) {
            aday++;
        }
        return aday;
    }

    // girilen anahtar tabloda var mi yok mu kontrolunu sagliyo
    public boolean iceriyorMu(String anahtar) {
        return getir(anahtar) != null;// getir fonksiyonu null cevirmiyosa boolean 1 olur
    }

    // tablodaki tum elemanlari tek DinamikDizi icine toplar donguyle gezmek icin
    // falan kullaniriz
    public DinamikDizi<T> tumDegerleriGetir() {
        DinamikDizi<T> liste = new DinamikDizi<>(boyut > 0 ? boyut : 16);
        for (int i = 0; i < kapasite; i++) { // butun kovalari tek tek dolasir
            BagliListe.ListeDugumu<Girdi<T>> p = kovalar[i].getBasAdres(); // en bastan baslamis olur
            while (p != null) { // tum elemanlari gezer
                liste.ekle(p.veri.deger); // sadece nesnenin kendisini (deger) dinamik diziye ekler
                p = p.sonraki;
            }
        }
        return liste;
    }

    public int getBoyut() {
        return boyut;
    }
}
