Aşağıda tespit ettiğim kritik hataları ve ne yapmamız gerektiğini tek tek çıkardım:

### 1. `Siralama.java` — Kural İhlali! (Insertion Sort Yasak)

- **Sorun:** Berkay Insertion Sort yazmış, ancak dokümandaki genel kurallar bölümünde açıkça şu şart var:
    
    > _"Sıralama: birleştirmeli sıralama, hızlı sıralama veya yığın sıralaması"_ Insertion Sort seçilebilir yöntemler arasında **yok**. Ayrıca bize sadece `Yol[]` değil, mahalleleri tahliye nüfusuna göre sıralama ve dosya çıktılarını ID'ye göre sıralama da lazım.
    
- **Çözüm:** `Siralama.java`'yı daha önce konuştuğumuz genel amaçlı **Birleştirmeli Sıralama (Merge Sort)** olarak değiştirmeliyiz.
    

### 2. `DFS.java` — Yanlış Algoritma! (Köprü Bulma / Tarjan Yok)

- **Sorun:** Berkay normal bir DFS gezinmesi yazmış (sadece `ziyaretEdildi` döndürüyor). Oysa İster 5 ve Kural 9 bizden **Kritik Yolları (Köprü Kenarları — Bridge Finding)** bulmamızı istiyor (kapanması durumunda grafın bağlı bileşen sayısını artıran yollar).
    
- **Çözüm:** `DFS.java` içine kendi `Yigin` yapımızı kullanan **iteratif Tarjan Köprü Bulma algoritmasını** yazmalıyız.
    

### 3. `BFS.java` — Tek Kaynaklı Yazılmış (Multi-Source Olmalı)

- **Sorun:** İster 4'te _"İzole mahalleler, **tüm depolardan aynı anda başlatılan** ve kuyruk yapısı kullanan BFS algoritması ile bulunmalıdır"_ diyor. Berkay sadece tek bir `Dugum baslangic` alacak şekilde yazmış.
    
- **Çözüm:** `BFS` metoduna `DinamikDizi<Depo> depolar` verip, döngü başlamadan önce **bütün depoların düğümlerini** kuyruğa atarak Multi-Source BFS yapmalıyız.
    

### 4. `MST.java` — Yanlış Graf Üzerinde Çalışıyor!

- **Sorun:** Berkay MST'yi doğrudan ilçenin bütün yolları (`graf.getYollar()`) üzerinde çalıştırmış. Oysa Kural 10'a göre Yardım Dağıtım Ağı **ilçe yolları üzerinde değil**, sadece **tüm depolar ile o depremde en az 1 mahallenin yerleştirildiği toplanma alanları** arasında kurulan sanal bir tam graf üzerinde (her iki nokta arasındaki en kısa yol mesafesi ağırlık olacak şekilde) oluşturulmalıdır! Ayrıca ağaç sayısını (`DAGITIM_AGAC_SAYISI`) da döndürmelidir.
    

### 5. `ToplanmaAlani.java` — Küçük Tip Hatası

- `kapasite` `int` olduğu halde `getKapasite()` dönüş tipi `double` kalmış; `int` yapıp bir de `dolduMu()` (`(kapasite - kalanKapasite) * 10 >= kapasite * 9`) metodunu eklersek Kural 7 ve 11 tertemiz olur.
#
#
#
#
#
#
#
#
#
#
#
#
#


PDF'teki tam sayfa numaralarını, bölüm başlıklarını ve ilgili cümlelerin birebir alıntılarını aşağıda listeledim; doğrudan dokümandan açıp kontrol edebilirsin:

- **1. Sıralama Algoritması Kuralı (`Siralama.java` — Insertion Sort yasağı):**
    
    - **Sayfa 14 — Proje İsterleri > Genel Kurallar (son madde):**
        
        > _"Aşağıdaki konularda verilen seçeneklerden biri kullanılmalı ve kullanılan yöntem proje raporunda belirtilmelidir. Bu seçimler program çıktılarını değiştirmez._
        > 
        > _Hash tablosunda çakışma çözümü: ayrık zincirleme veya doğrusal yoklama_
        > 
        > _Minimum yayılan ağaç: Kruskal veya Prim algoritması_
        > 
        > **_Sıralama: birleştirmeli sıralama, hızlı sıralama veya yığın sıralaması_**"
        
    - _Ayrıca Sayfa 13'teki "Bir isterde istenen veri yapısı proje kapsamında geliştirilmemişse, program doğru sonuç üretse bile o isterin puanı verilmez." kuralı da buraya bağlanıyor._
        
- **2. Kritik Yollar / Köprü Bulma Kuralı (`DFS.java`):**
    
    - **Sayfa 8 — Hesaplama Kuralları > Kural 9 - Kritik yol:**
        
        > _"Depremin kapattığı yollar çıkarıldıktan sonraki yol ağında, kapanması durumunda ağın bağlı bileşen sayısını artıracak yol (köprü kenar) kritik yoldur."_
        
    - **Sayfa 14 — Proje İsterleri > İster 5 - Kritik Yolların Tespiti:**
        
        > _"Kritik yollar, DFS tabanlı köprü bulma algoritması ile tespit edilmelidir. Düğüm sayısı yüksek olduğu için özyinelemeli DFS, özellikle Python'da ve ayrı bir iş parçacığında, özyineleme sınırını aşabilir. Bu durumda DFS, proje kapsamında yazılan bir yığıt ile yinelemeli olarak gerçekleştirilebilir."_
        
- **3. Multi-Source BFS Kuralı (`BFS.java`):**
    
    - **Sayfa 8 — Hesaplama Kuralları > Kural 8 - İzole mahalle:**
        
        > _"Depremin kapattığı yollar çıkarıldıktan sonra hiçbir depoya erişimi olmayan mahalle izole mahalledir."_
        
    - **Sayfa 14 — Proje İsterleri > İster 4 – İzole Mahallelerin Tespiti:**
        
        > _"İzole mahalleler, **tüm depolardan aynı anda başlatılan** ve kuyruk yapısı kullanan BFS algoritması ile bulunmalıdır."_
        
- **4. Yardım Dağıtım Ağı / MST Kuralı (`MST.java`):**
    
    - **Sayfa 8 — Hesaplama Kuralları > Kural 10 - Yardım dağıtım ağı:**
        
        > _"Dağıtım ağının noktaları, tüm depolar ile o depremde en az bir mahallenin yerleştirildiği toplanma alanlarıdır. Bu noktaların her ikisi arasında, yol mesafesi ağırlık olacak şekilde bir kenar kurulur ve aralarında yol bulunmayan noktalar arasında kenar kurulmaz. Dağıtım ağının her kenarı, iki nokta arasındaki en kısa yolu temsil eder. Oluşan graf üzerinde minimum yayılan ağaç bulunur. Graf bağlı değilse her bağlı bileşen için ayrı bir ağaç bulunur ve tek noktadan oluşan bileşen de bir ağaç olarak sayılır."_
        
    - **Sayfa 14 — Proje İsterleri > İster 6 - Yardım Dağıtım Ağı:**
        
        > _"Dağıtım ağı Kural 10'a göre, seçilen minimum yayılan ağaç algoritması ile oluşturulmalıdır. Kruskal algoritmasında kenarlar seçilen sıralama algoritması ile s
        > ıralanmalı ve döngü kontrolü Union-Find yapısı ile yapılmalıdır."_
        
- **5. Tam Sayı Kapasite / Dolma Kuralı (`ToplanmaAlani.java`):**
    
    - **Sayfa 8 — Hesaplama Kuralları > Kural 7 - Toplanma alanı ataması:**
        
        > _"Bir depremde bir alana yerleştirilen toplam nüfus kapasitesinin en az yüzde 90'ı ise $(yerlesen \times 10 \ge kapasite \times 9)$ alan o depremde dolmuş sayılır."_
        
    - **Sayfa 9 — Hesaplama Kuralları > Kural 13 - Eşitlik ve biçim:**
        
        > _"Yol mesafeleri ve nüfuslar tam sayı olarak hesaplanır ve yazılır."_
