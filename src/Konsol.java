import dosya.DosyaOkuyucu;
import dosya.DosyaYazici;
import model.DepremSonucu;
import model.Senaryo;
import simulasyon.Simulasyon;

public class Konsol {
    public static void main(String[] args) {
        try {
            String senaryoKlasoru = "ornek_senaryo";
            String ciktiKlasoru = "cikti";

            System.out.println("Senaryo okunuyor: " + senaryoKlasoru);
            DosyaOkuyucu okuyucu = new DosyaOkuyucu();
            Senaryo senaryo = okuyucu.oku(senaryoKlasoru);

            System.out.println("Okundu: " + senaryo.getSenaryoAdi()
                    + " | Dugum: " + senaryo.getGraf().getDugumListesi().getBoyut()
                    + " | Yol: " + senaryo.getGraf().getYollar().getBoyut()
                    + " | Mahalle: " + senaryo.getMahalleler().getBoyut());

            long baslangic = System.currentTimeMillis();
            Simulasyon simulasyon = new Simulasyon(senaryo);
            simulasyon.tumDepremleriCalistir();
            long sure = System.currentTimeMillis() - baslangic;

            System.out.println("Toplam " + simulasyon.getOlasiDepremler().getBoyut()
                    + " deprem " + sure + " ms icinde simule edildi.");

            // ornek olarak 1 numarali depremin sonucunu ekrana yazdir ve dosyalara dok
            DepremSonucu ornekSonuc = simulasyon.sonucGetir(1);
            if (ornekSonuc != null) {
                System.out.println("\n--- Deprem #1 Ozeti ---");
                System.out.println("Kapanan Yol: " + ornekSonuc.getKapananYolSayisi());
                System.out.println("Toplam Tahliye: " + ornekSonuc.getToplamTahliyeNufusu());
                System.out.println("Yerlestirilen: " + ornekSonuc.getYerlestirilenNufus());
                System.out.println("Yerlestirilemeyen: " + ornekSonuc.getYerlestirilemeyenNufus());
                System.out.println("Toplam Mesafe: " + ornekSonuc.getToplamAtamaMesafesi());
                System.out.println("Izole Mahalle: " + ornekSonuc.getIzoleMahalleSayisi());
                System.out.println("Kritik Yol: " + ornekSonuc.getKritikYolSayisi());
                System.out.println("Dagitim Agi Uzunluk: " + ornekSonuc.getDagitimToplamUzunluk());
                System.out.println("Dagitim Agac Sayisi: " + ornekSonuc.getDagitimAgacSayisi());

                DosyaYazici.tumRaporlariYaz(ciktiKlasoru, ornekSonuc);
                System.out.println("\nRapor dosyalari '" + ciktiKlasoru + "/' klasorune yazildi.");
            }

        } catch (Exception e) {
            System.err.println("Hata olustu: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
