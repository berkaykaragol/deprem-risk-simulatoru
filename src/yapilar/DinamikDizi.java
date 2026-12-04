package yapilar;

public class DinamikDizi<T> {
    private Object[] elemanlar;
    private int boyut;
    private int kapasite;

    public DinamikDizi() {//kapasite girilmediyse
        this.kapasite = 16; //ornek baslangic kapasitesi istegimize gore degistirebiliriz
        this.elemanlar = new Object[this.kapasite];
        this.boyut = 0;
    }
    
    public DinamikDizi(int baslangicKapasitesi) {//kapasite girildiyse
        this.kapasite = baslangicKapasitesi > 0 ? baslangicKapasitesi : 16;
        this.elemanlar = new Object[this.kapasite];
        this.boyut = 0;
    }

    //eleman ekleme fonksiyonu
    public void ekle(T eleman) {
        if (boyut == kapasite) {//kapasite kontrolu
            kapasiteArtir();
        }
        elemanlar[boyut++] = eleman;//bir sonraki indekse elemani ekler
    }

    //indeksteki elemanı getirme fonksiyonu
    @SuppressWarnings("unchecked") // bu muhabbet cok gerekli degil derleyici uyari veriyodu onu kapatmak icin
    public T getir(int indeks) {
        if (indeks < 0 || indeks >= boyut) {
            throw new IndexOutOfBoundsException("Gecersiz indeks: " + indeks);//olmayan indexten eleman isterse exception atiyo
        }
        return (T) elemanlar[indeks];//varsa verip devam
    }

    //indeksteki elemanı degistirme fonksiyonu
    public void guncelle(int indeks, T yeniEleman) {
        if (indeks < 0 || indeks >= boyut) {
            throw new IndexOutOfBoundsException("Gecersiz indeks: " + indeks);//yukardakinin aynisi
        }
        elemanlar[indeks] = yeniEleman; //yeni elemani indekse koyuyo
    }

    //diziden eleman silip diziyi kaydırma
    @SuppressWarnings("unchecked")//yukardakinin aynisi
    public T sil(int indeks) {
        if (indeks < 0 || indeks >= boyut) {
            throw new IndexOutOfBoundsException("Gecersiz indeks: " + indeks);
        }
        T silinen = (T) elemanlar[indeks];
        for (int i = indeks; i < boyut - 1; i++) { //indeksten sonrakileri bir onceki indekse kaydiriyo
            elemanlar[i] = elemanlar[i + 1];
        }
        elemanlar[--boyut] = null; //hepsini itince de sondaki gobeli siliyo
        return silinen;
    }

    private void kapasiteArtir() {//yukarda kullandigimiz kapasite arttirma fonksu
        kapasite *= 2;
        Object[] yeniDizi = new Object[kapasite];
        for (int i = 0; i < boyut; i++) { //elemanlari diziyo yeni dizi diye daha yuksek kapasiteli temporary bi diziye
            yeniDizi[i] = elemanlar[i];
        }
        elemanlar = yeniDizi;//burda da elemanlar dizisini bu buyuk temporary diziye esitliyo elemanlarin eski kucuk hali falan bellekten gidiyo kapasite artmis oluyo
    }

    public int get_boyut() {
        return boyut;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public void temizle() {
        for (int i = 0; i < boyut; i++) {
            elemanlar[i] = null;
        }
        boyut = 0;
    }
}
