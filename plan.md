# Deprem Risk Simülatörü — Plan ve Görev Dağılımı

Teslim: 18 Aralık 2026

## Dosya/Paket Yapısı
- src/model/      -> Dugum, Yol, Mahalle, ToplanmaAlani, Depo, Graf, Senaryo (berkay); OlasiDeprem, DepremSonucu (alimetinpelit)
- src/yapilar/    -> HashTablosu (berkay); BagliListe, DinamikDizi, MinHeap, Kuyruk, Yigin, BirlesmeBulma (alimetinpelit)
- src/algoritma/  -> Dijkstra, BFS, DFS, MST, Siralama (berkay); MesafeHesabi (alimetinpelit)
- src/dosya/      -> DosyaOkuyucu (berkay); DosyaYazici (alimetinpelit,berkay)
- src/simulasyon/ -> Simulasyon (alimetinpelit); SimulasyonSonucu, IlerlemeDinleyici (berkay)
- src/arayuz/     -> AnaPencere, HaritaPaneli, BilgiPaneli, LejantPaneli (berkay)
- src/Main.java   -> grafik arayuzu baslatir
- src/Konsol.java -> arayuzsuz hizli test (ornek_senaryo, 1 numarali deprem)

## Derleme / Çalıştırma
javac -d bin $(find src -name "*.java")
java -cp bin Main

