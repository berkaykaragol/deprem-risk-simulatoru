# Deprem Risk Simülatörü — Plan ve Görev Dağılımı

Teslim: 11 Aralık

## Dosya/Paket Yapısı
- src/model/      -> Dugum(yapıldı-berkay), Yol(yapıldı-berkay), Mahalle(yapıldı-berkay), ToplanmaAlani(yapıldı-berkay), Depo(yapıldı-berkay), Graf(yapıldı-berkay), OlasiDeprem(yapildi-alimetinpelit), DepremSonucu(yapildi-alimetinpelit)
- src/yapilar/    -> HashTablosu(yapıldı-berkay), BagliListe(yapildi-alimetinpelit), DinamikDizi(yapildi-alimetinpelit), MinHeap(yapildi-alimetinpelit), Kuyruk(yapildi-alimetinpelit), Yigin(yapildi-alimetinpelit), BirlesmeBulma(yapildi-alimetinpelit)
- src/algoritma/  -> Dijkstra(yapıldı-berkay), GenislikAramasi(BFS)(yapıldı-berkay), DerinlikAramasi(DFS)(yapıldı-berkay), MinimumAgac(MST)(yapıldı-berkay), Siralama(yapıldı-berkay), MesafeHesabi(yapildi-alimetinpelit)
- src/dosya/      -> DosyaOkuyucu(yapildi-berkay), DosyaYazici(yapildi-alimetinpelit)
- src/simulasyon/ -> Simulasyon(yapildi-alimetinpelit)
- src/arayuz/     -> AnaPencere, HaritaPaneli
- src/Main.java(yapildi-alimetinpelit)

## Görev Dağılımı
-(temel): model/ + Graf + DosyaOkuyucu
- yapilar/ + algoritma/ + Simulasyon
- arayuz/ + DosyaYazici

## Derleme / Çalıştırma
javac -d bin $(find src -name "*.java")
java -cp bin Main


Faz 1 — Temel: veri + graf
Model sınıfları: Dugum, Yol, Mahalle, ToplanmaAlani, Depo
HashTablosu + BagliListe/DinamikDizi (id ile sakla + komşuluk)
Graf (düğüm/kenar ekle, komşu getir)
DosyaOkuyucu (CSV oku → model + graf kur)

🏁 Kontrol: Senaryoyu okuyup grafı kurabiliyor musun? 

Faz 2 — Deprem + hasar
MesafeHesabi (Haversine mesafe, etki şiddeti/log2, ızgara üretimi)
Olası deprem üretimi (Kural 3)
Hasar tespiti (kapanan yollar, Kural 4)

🏁 Kontrol: Bir deprem için doğru yolları kapatıyor musun?

Faz 3 — Analizler (her biri 1 algoritma + 1 veri yapısı)
MinHeap → Dijkstra → toplanma alanı ataması
Kuyruk → BFS → izole mahalle
Yigin → DFS → kritik yol
UnionFind + Siralama → MST → dağıtım ağı

🏁 Kontrol: Tek deprem için 6 hesabın hepsi çıkıyor mu?

Faz 4 — Toplama + güçlendirme
Tüm depremleri işle + risk sayaçları (Kural 11)
Güçlendirme seçimi (greedy, Kural 12)
Faz 5 — Çıktı + DOĞRULAMA 
DosyaYazici → çıktı dosyalarını yaz

🏁 Kontrol: Çıktıların örnek senaryonun beklenen çıktısıyla birebir tutuyor mu? Tutuyorsa motor bitti demektir.

Faz 6 — Arayüz
Swing GUI (harita, katmanlar, paneller, deprem seç, kaydet, thread)
