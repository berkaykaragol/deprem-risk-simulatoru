package yapilar;

public class BagliListe<T> {

    //ic sinifimiz bu sinifi sadece burda kullancaz 
    public static class ListeDugumu<T> {
        public T veri;//ana veri
        public ListeDugumu<T> sonraki;//sonraki verinin ramdeki adresi

        public ListeDugumu(T veri) {//ic sinifimizin constu 
            this.veri = veri;
            this.sonraki = null;
        }
    }

    private ListeDugumu<T> bas; //zincirdeki ilk veri
    private ListeDugumu<T> son;//son veri
    private int boyut;//kac tane gercek veri oldugu

    public BagliListe() {//sinifimizin constu
        this.bas = null;
        this.son = null;
        this.boyut = 0;
    }

    //sona eleman ekleme fonksiyonu
    public void sonaEkle(T veri) {
        ListeDugumu<T> yeniDugum = new ListeDugumu<>(veri); //ic sinifimizdan yeni nesne olustururuz
        if (bas == null) {//eger liste bossa yani bu veri eklicegimiz ilk veriyse
            bas = yeniDugum;//ilk veri bu veri olmus olur
            son = yeniDugum;//ve daha listemizde bir veri oldugu icin son veri de bu olmus olur 
        } else {//listede 1 ya da 1 den fazla veri zaten varsa
            son.sonraki = yeniDugum;//suanki son verisinin sonraki kolunu bu yeni veri yap
            son = yeniDugum;//ve artik son etiketini bu yeni veriye yapistir
        }
        boyut++;//toplam veri sayisini 1 arttir
    }

    //basa eleman ekleme fonksiyonu
    public void basaEkle(T veri) {
        ListeDugumu<T> yeniDugum = new ListeDugumu<>(veri);//ic sinifimizdan nesne olusturma
        if (bas == null) {//yukardakinin aynisi sadece bu sefer sona degil basa ekliyoz
            bas = yeniDugum;
            son = yeniDugum;
        } else {
            yeniDugum.sonraki = bas;
            bas = yeniDugum;
        }
        boyut++;
    }

    //ilk verinin adresini getirir zinciri bastan sona gezmek icin ilk verinin adresini almak ise yarayabilir sonrasinda diye
    public ListeDugumu<T> get_basAdres() {
        return bas;
    }

    public int get_boyut() {
        return boyut;
    }

    public boolean bosMu() {
        return boyut == 0;
    }
}
