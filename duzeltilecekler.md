# Düzeltilecekler (18 Aralık – teslim öncesi)

Bütün proje PDF'e göre kontrol edildi. 5 test senaryosu arayüz üzerinden baştan sona çalıştırıldı (senaryo seç → Simülasyonu Başlat → deprem seç → tıklamalar → Kaydet): **55 çıktı dosyasının 55'i beklenen çıktılarla birebir aynı.** Hesaplama tarafında sorun yok; aşağıdakiler teslimden önce kapatılacak eksikler.

---

## 1. Kod hatası: `izgara_boyutu = 1` olunca NaN

**Dosya:** `src/algoritma/MesafeHesabi.java` → `olasiDepremleriUret`

**Sorun:** `n = 1` iken `i / (n - 1)` ifadesi `0 / 0` olur. Bütün depremlerin enlem ve boylamı `NaN` çıkıyor, program hata vermeden yanlış sonuç üretiyor (her depremde 0 kapanan yol). Sunumda böyle bir senaryo verilirse sorun çıkar.

**Düzeltme:** İki satır değişiyor.
```java
double enlem = enlemMin + (enlemMax - enlemMin) * ((n == 1) ? 0 : (double) i / (n - 1));
```
```java
double boylam = boylamMin + (boylamMax - boylamMin) * ((n == 1) ? 0 : (double) j / (n - 1));
```

**Test:** `senaryo.txt`'de `izgara_boyutu=1` yapıp simülasyonu çalıştır; koordinatlar sayı çıkmalı, `NaN` olmamalı.

---

## 2. Senaryo dosyası okunurken boşluklara dayanıklılık

**Dosya:** `src/dosya/DosyaOkuyucu.java` → `senaryoAyarlariniOku`

**Sorun:** `izgara_boyutu = 10` gibi `=` çevresinde boşluk olan bir satırda `Integer.parseInt(" 10")` hata verir. Şu anki dosyalarda boşluk yok, ama küçük bir önlem.

**Düzeltme:**
```java
String anahtar = parcalar[0].trim();
String deger = parcalar[1].trim();
```

---

## 3. Teslim klasörü için "ornek" senaryosu

PDF'e göre teslim klasöründe **programın ornek senaryosuyla ürettiği simülasyon çıktı dosyaları** olmalı, raporda da **ornek senaryosunun Simülasyon Özeti** yer almalı.

- Projedeki `ornek_senaryo` klasörü aslında `senaryo_0001`. PDF'teki ornek'te 170 numaralı deprem M = 6.5, yani farklı bir senaryo.
- Hocaların paylaştığı veri paketinde (mini ve ornek) ornek senaryosu varsa:
  1. Arayüzde ornek klasörünü seç, Simülasyonu Başlat.
  2. Deprem seç (örneğin 170), Kaydet → `ornek_cikti/` klasörü oluşur.
  3. `ornek_cikti/` klasörü teslime eklenecek, rapordaki tablolar ornek'e göre güncellenecek.
- Veri paketi yoksa `senaryo_0001` ile teslim edilecek; raporda zaten bu senaryo adıyla geçiyor.

---

---

## 5. Temizlik (commit ve teslim öncesi)

- [ ] `src/arayuz/KatmanDeneme.java` silinecek (artık gerçek simülasyon var) ve `.gitignore`'daki `src/KatmanDeneme.java` satırı kaldırılacak.
- [ ] `cikti/` klasörü silinecek (konsol testinin artığı).
- [ ] `not.txt` silinecek.
- [ ] `plan.md` güncellenecek ya da teslime konmayacak: hâlâ "Teslim 11 Aralık" ve eski sınıf isimleri var.
- [ ] `bin/` klasörü teslim zip'ine konmayacak (`.class` dosyaları); sadece kaynak kodlar, rapor ve ornek çıktıları.

---

## 6. Son kontrol (commit öncesi)

```bash
find src -name "*.class" -delete
javac -d bin $(find src -name "*.java")     # hatasiz derlenmeli
grep -rn -E "java\.util\.(ArrayList|HashMap|List|Map|Set|Queue|Deque|Stack|Vector|PriorityQueue)|Arrays\.|Collections\.|stream\(|hashCode\(" src   # bos cikmali
java -cp bin Main                            # arayuz acilmali
```
Arayüzde: senaryo seç → Simülasyonu Başlat → En Kötü Deprem → bir mahalleye ve bir yola tıkla → katmanları kapatıp aç → Kaydet → `senaryo_adi_cikti/` klasörü oluşmalı.
