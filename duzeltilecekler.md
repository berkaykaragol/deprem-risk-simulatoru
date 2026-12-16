


### 2.1 `MesafeHesabi.olasiDepremleriUret` — `izgara_boyutu = 1` olursa NaN
`(n - 1)` sıfır olunca enlem/boylam `NaN` çıkıyor. Tek satırlık koruma yeter:
```java
double oranI = (n == 1) ? 0 : (double) i / (n - 1);
double enlem = enlemMin + (enlemMax - enlemMin) * oranI;
```
(aynısı `j` için de)

### 2.2 `OlasiDeprem.hasarTespitiYap` — üç nokta
1. **Etki şiddetini kaybediyor.** `hasar_raporu.txt` her kapanan yol için `yol_id;etki_siddeti;dayaniklilik` istiyor, `HasarKaydi` da etkiyi tutuyor. Ya metot `DinamikDizi<DepremSonucu.HasarKaydi>` döndürsün, ya da simülasyonda kapananlar için `yolEtkiSiddetiHesapla(yol)` tekrar çağrılsın.
2. **Yollar son depremin durumunda kalıyor.** Metot `Yol.kapali` bayrağını değiştiriyor (simülasyon için doğru: Dijkstra/BFS/DFS bu bayrağa bakıyor). Ama simülasyon bitince yollar son depremdeki gibi kalıyor. Güçlendirmeden (Kural 12) önce ve yeni bir çalıştırmadan önce **tüm yolları açık hale getir.**
3. Arayüz haritayı çizerken `yol.isKapali()`'ye **bakmayacak**, kapanan yolları seçili depremin `DepremSonucu.getHasarKayitlari()`'ndan okuyacak. Yani hasar bilgisinin `DepremSonucu`'na mutlaka yazılması lazım.

### 2.3 İster 7 — sonuçlar hash tablosunda
"Her olası depremin sonuçları, **deprem numarası anahtar olacak şekilde bir hash tablosunda** saklanmalı." → `HashTablosu<DepremSonucu>`, anahtar `String.valueOf(depremNo)`. Arayüz deprem seçince buradan okuyacak.

### 2.4 MST'nin yeni hali 
`MST.olustur(graf, noktalar)` → `MST.Sonuc`:
- `kenarlar[e] = {i, j, uzunluk}` — `i`, `j` senin verdiğin `noktalar` listesindeki sıra numaraları
- `rotalar[e]` = o kenarın gerçek yollar üzerindeki **düğüm indeksleri** (i. noktadan j. noktaya)
- `toplamUzunluk`, `agacSayisi`

`DagitimKenari`'na çevirirken: nokta id'lerini kendi listenden al (depo mu alan mı sen biliyorsun), `rotalar[e]`'yi `graf.getDugumListesi().getir(indeks)` ile `DinamikDizi<Dugum>`'a çevir. (`DagitimKenari` id'leri zaten `nokta1 < nokta2` sıralıyor, güzel.)

**Noktalar (Kural 10):** tüm depolar + **o depremde en az bir mahalle yerleşen** toplanma alanları.

### 2.5 Kural 7 — atama (yazarken kaçmasın)
- Sadece **tahliye nüfusu > 0** olan mahalleler işlenir.
- Sıra: tahliye nüfusu **büyükten küçüğe**, eşitse **id küçük olan önce.** Bunu `Siralama` ile yap (İster 3 "seçilen sıralama algoritması ile" diyor). Merge sort kararlı olduğu için: önce id'ye göre sırala, sonra anahtar `-tahliyeNufusu` ile sırala → eşitlerde id sırası korunur.
- Her mahalle, **kalan kapasitesi tahliye nüfusuna yeten** alanlar arasında **yol mesafesi en kısa** olana; mesafe eşitse **id küçük** alana. Nüfus bölünmez. Uygun alan yoksa → yerleştirilemedi.
- **İzole mahalle de**, erişebildiği bir alan varsa yerleştirilir.
- Her depremden önce `kapasiteSifirla()`.
- Mesafeler için her **alandan** bir Dijkstra yeter (20 alan < 60 mahalle; graf yönsüz).
- **Rota yönü dikkat:** alandan çalışan Dijkstra'da `Dijkstra.yolCikar(onceki, mahalleIndeks)` rotayı **alan → mahalle** sırasıyla verir. `atamalar.txt` ise **ilk düğüm mahalle, son düğüm alan** istiyor → diziyi **ters çevir.**
- `atamalar.txt` sırası = bu işlem sırası. Yerleştirilemeyen: `mahalle_id;tahliye;YERLESTIRILEMEDI;-;-`
- Alan "doldu" sayılır: `dolduMu()` (yerleşen × 10 ≥ kapasite × 9).

### 2.6 Kural 11 — risk sayaçları (henüz hiçbir yerde yok)
Tüm depremler bitince:
- her **yol** için: kapandığı deprem sayısı, kritik olduğu deprem sayısı
- her **mahalle** için: izole kaldığı deprem sayısı, yerleştirilemediği deprem sayısı
- her **alan** için: dolduğu deprem sayısı

Bunlar `simulasyon_ozeti.txt`, `risk_yollar.txt`, `risk_mahalleler.txt`, `risk_alanlar.txt` ve arayüzde "yola tıklayınca kapanma/kritik sayısı" için lazım. İnce noktalar:
- **Toplam izole nüfus**: tahliye nüfusu değil, **mahalle nüfusu** toplanır.
- En riskli yol / mahalle / en çok dolan alan / en kötü deprem: eşitlikte **id veya deprem no küçük** olan. İlgili sayaçların hepsi 0 ise sonuç `–`.
- En kötü deprem = **yerleştirilemeyen nüfusu** en büyük deprem.

### 2.7 Kural 12 — güçlendirme (hız ipucu)
Hedef sadece **toplam izole nüfus** → bir yolu denerken her deprem için **sadece hasar + BFS** yeterli, Dijkstra/MST/atama gerekmez. Ayrıca PDF'in dediği gibi:
- Hiçbir depremde kapanmayan yollar **aday değil.**
- Bir aday denenirken sadece **o yolun kapandığı depremler** yeniden hesaplanır.
- Her turda izole nüfusu en çok azaltan yol seçilir; eşitlikte **id küçük**; hiçbiri azaltmıyorsa dur. En fazla `guclendirme_sayisi` tur.
- Güçlendirme **sadece listeyi** belirler; özet değerler, risk sayaçları ve kayıtlı deprem sonuçları **güçlendirme öncesine göre** kalır.

### 2.8 Küçük notlar
- `DFS` statik alanlar kullanıyor → iki iş parçacığından **aynı anda** çağrılmasın (simülasyon tek thread'de çalışacağı için sorun yok).
- Sayı biçimlendirirken (`String.format`) **`Locale.US`** şart; Türkçe sistemde `4,62` yazar, PDF `4.62` istiyor.

---

## 3. Arayüz ↔ Simülasyon 

Arayüz simülasyonun içine bakmayacak, sadece şunları çağıracak. İsimleri şimdi kararlaştıralım ki birleştirirken uğraşmayalım:

```java
// her deprem islenince arayuze haber vermek icin (ilerleme cubugu)
public interface IlerlemeDinleyici {
    void ilerledi(int islenenDeprem, int toplamDeprem);
}

public class Simulasyon {
    public Simulasyon(Senaryo senaryo)
    public void calistir(IlerlemeDinleyici dinleyici)   // tum depremler + Kural 11 + Kural 12
    public DinamikDizi<OlasiDeprem> getOlasiDepremler()
    public DepremSonucu sonucGetir(int depremNo)        // Ister 7 hash tablosundan
    public SimulasyonSonucu getSimulasyonSonucu()       // 10 ozet deger + risk sayaclari + guclendirilecek yollar
}
```

`calistir` arka plan thread'inde çalışacak (PDF: arayüz donmamalı) — thread kısmını arayüz tarafında ben hallederim, sen sadece her depremden sonra `dinleyici.ilerledi(...)` çağır.

`SimulasyonSonucu` için öneri: 10 özet değer için getter'lar + risk sayaçları için id ile sorgu (`yolKapanmaSayisi(String yolId)`, `yolKritikSayisi(...)`, `mahalleIzoleSayisi(...)`, `mahalleYerlestirilemediSayisi(...)`, `alanDolmaSayisi(...)`).

---


