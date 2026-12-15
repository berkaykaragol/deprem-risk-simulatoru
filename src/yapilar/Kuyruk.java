package yapilar;

public class Kuyruk<T> {

    private BagliListe<T> liste;

    public Kuyruk() {
        this.liste = new BagliListe<>();
    }

    public void ekle(T veri) {
        liste.sonaEkle(veri);
    }

    public T cikar() {
        return liste.bastanSil();
    }

    public boolean bosMu() {
        return liste.bosMu();
    }

    public int getBoyut() {
        return liste.getBoyut();
    }

}
