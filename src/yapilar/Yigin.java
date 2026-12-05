package yapilar;

public class Yigin<T>{
  
  private BagliListe<T> liste;

  public Yigin(){
    this.liste = new BagliListe<>();
  }

  public void ekle(T veri){
    liste.basaEkle(veri);
  }

  public T cikar(){
    return liste.bastanSil();
  }

  public T usttekiniGetir(){
    if(liste.bosMu()) return null; //bossa null cevirir
    return liste.getBasAdres().veri;// en usttekinin adresinde saklanan veriyi cevirir
  }

  public boolean bosMu(){
    return liste.bosMu();
  }

  public int getBoyut(){
    return liste.getBoyut();
  }

}
