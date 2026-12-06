package yapilar;

public class MinHeap {
  //heap icinde tutulacak indeks ve mesafe cifti
  public static class HeapDugumu {
    public int dugumIndeks;//graf indeks numarasi
    public int mesafe;//baslangic noktasina en kisa mesafe

    public HeapDugumu(int dugumIndeks, int mesafe){
      this.dugumIndeks = dugumIndeks;
      this.mesafe = mesafe;
    }
  }

  private DinamikDizi<HeapDugumu> agac; //agac elemanlarini tutan dinamik dizi

  public MinHeap(){
    this.agac = new DinamikDizi<>();
  }

  //heape yeni dugum ekleme fonksiyonu
  public void ekle(int dugumIndeks, int mesafe){
    HeapDugumu yeni = new HeapDugumu(dugumIndeks, mesafe);
    agac.ekle(yeni);//once dumduz sona ekler
    yukariSuzul(agac.getBoyut() - 1);//bu fonksiyon ile yerine yerlestirilir
  }
  
  //en kucuk mesafeli elemani cikaran fonksiyon
  public HeapDugumu enKucuguCikar(){
    if(bosMu()){
      return null; 
    }

    HeapDugumu enKucuk = agac.getir(0); //en tepedeki her turlu en kucuk
    int sonIndeks = agac.getBoyut()-1;
    if(sonIndeks == 0){
      agac.sil(0);//agacta tek eleman varsa direk onu sil
    }
    else {
      HeapDugumu sonEleman = agac.sil(sonIndeks);//burada son eleman silinmeden hemen once kaydedilip silinmis oluyo
      agac.guncelle( 0, sonEleman);//en kok yani en kucuk elemanin uzerine az once kaydettigimiz son elemanimizi overwrite ediyoruz
      asagiSuzul(0);//sonra son elemanda asagiya suzulup yerini buluyo
    }
    
    return enKucuk;
  }
  
  //sondan eklenen elemani kucuklugune gore karsilastirarak yerine yerlestirir 
  private void yukariSuzul(int indeks){
    while(indeks>0){//en tepede olmadigi surece
      
      int ebeveynIndeks = (indeks - 1 )/2;
      
      HeapDugumu mevcut = agac.getir(indeks);
      HeapDugumu ebeveyn = agac.getir(ebeveynIndeks);

      if(mevcut.mesafe < ebeveyn.mesafe){//eger elimizdeki indeksteki olan ebeveyninden kucukse yukari gecsin 
        yerDegistir(indeks, ebeveynIndeks);
        indeks = ebeveynIndeks;
      }
      else{//ebeveyn daha kucukse dogru yerdeyizdir donguden cikabilir
        break;
      }     
    }
  }
  
  //en yukardan koyulan elemani buyuklugune gore kiyaslayarak yerine yerlestirir
  private void asagiSuzul(int indeks) {
    int boyut = agac.getBoyut();

    while (true) {
      int solCocukIndeks = (indeks * 2) + 1;
      int sagCocukIndeks = (indeks * 2) + 2;
      int enKucukIndeks = indeks;

      if (solCocukIndeks < boyut && agac.getir(solCocukIndeks).mesafe < agac.getir(enKucukIndeks).mesafe) {
        enKucukIndeks = solCocukIndeks;
      }

      if (sagCocukIndeks < boyut && agac.getir(sagCocukIndeks).mesafe < agac.getir(enKucukIndeks).mesafe) {
        enKucukIndeks = sagCocukIndeks;
      }

      if (enKucukIndeks != indeks) {
        yerDegistir(indeks, enKucukIndeks);
        indeks = enKucukIndeks;
      } else {
        break;
      }
    }
  } 

  private void yerDegistir(int i, int j){
    HeapDugumu gecici = agac.getir(i);
    
    agac.guncelle(i, agac.getir(j));
    agac.guncelle(j, gecici);

  }

  public boolean bosMu(){
    return agac.bosMu();
  }

  public int getBoyut(){
    return agac.getBoyut();
  }

}
