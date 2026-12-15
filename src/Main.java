import yapilar.*;
import dosya.DosyaOkuyucu;
import model.*;
import algoritma.*;

public class Main {
    public static void main(String[] args) throws java.io.IOException {

        HashTablosu<String> h = new HashTablosu<>();
        h.ekle("D00042", "birinci");
        h.ekle("D00042", "ikinci"); // uzerine yazmali
        h.ekle("Y00107", "yol");
        System.out.println(h.getir("D00042")); // ikinci
        System.out.println(h.getir("Y00107")); // yol
        System.out.println(h.getir("yok")); // null
        System.out.println("çalışıyo");
        DosyaOkuyucu okuyucu = new DosyaOkuyucu();
        Senaryo senaryo = okuyucu.oku("ornek_senaryo"); // 6 dosyanin oldugu klasor

        System.out.println(senaryo.getGraf().getDugumListesi().getBoyut() + " dugum");
        System.out.println(senaryo.getGraf().getYollar().getBoyut() + " yol");
        Dugum baslangic = senaryo.getGraf().dugumGetir("D00042");
        Dugum baslangic2 = senaryo.getGraf().getDugumListesi().getir(0);
        algoritma.Dijkstra.DijkstraSonucu sonuc = algoritma.Dijkstra.enKisaYollar(senaryo.getGraf(), baslangic);

        int hedefIndeks = 500; // rastgele bir hedef dugum indeksi
        if (sonuc.mesafe[hedefIndeks] != algoritma.Dijkstra.SONSUZ) {
            int[] yol = algoritma.Dijkstra.yolCikar(sonuc.onceki, hedefIndeks);
            System.out.print("Guzergah (" + yol.length + " dugum): ");
            for (int i = 0; i < yol.length; i++) {
                System.out.print(senaryo.getGraf().getDugumListesi().getir(yol[i]).getId() + " ");
            }
            System.out.println();
            System.out.println("Toplam mesafe: " + sonuc.mesafe[hedefIndeks]);
        } else {
            System.out.println("Hedefe ulasilamiyor.");

        }
        // BFS multi-source (tum depolardan)
        boolean[] ulasilan = algoritma.BFS.genislikAramasi(
                senaryo.getGraf(), senaryo.getDepolar());
        int sayac = 0;
        for (int i = 0; i < ulasilan.length; i++) {
            if (ulasilan[i])
                sayac++;
        }
        System.out.println("BFS depolardan ulasilan: " + sayac + " / " + ulasilan.length);

        // DFS kritik yollar (kopru)
        yapilar.DinamikDizi<model.Yol> kopruler = algoritma.DFS.kritikYollar(senaryo.getGraf());
        System.out.println("Kritik yol (kopru) sayisi: " + kopruler.getBoyut());

    }
}
