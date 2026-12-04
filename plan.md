# Deprem Risk Simülatörü — Plan ve Görev Dağılımı

Teslim: 11 Aralık

## Dosya/Paket Yapısı
- src/model/      -> Dugum, Yol, Mahalle, ToplanmaAlani, Depo, Graf, OlasiDeprem, DepremSonucu
- src/yapilar/    -> HashTablosu, BagliListe, DinamikDizi, MinHeap, Kuyruk, Yigin, BirlesmeBulma
- src/algoritma/  -> Dijkstra, GenislikAramasi(BFS), DerinlikAramasi(DFS), MinimumAgac(MST), Siralama, MesafeHesabi
- src/dosya/      -> DosyaOkuyucu, DosyaYazici
- src/simulasyon/ -> Simulasyon
- src/arayuz/     -> AnaPencere, HaritaPaneli
- src/Main.java

## Görev Dağılımı
-(temel): model/ + Graf + DosyaOkuyucu
- yapilar/ + algoritma/ + Simulasyon
- arayuz/ + DosyaYazici

## Derleme / Çalıştırma
javac -d bin $(find src -name "*.java")
java -cp bin Main

