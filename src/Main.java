import yapilar.*;
import dosya.DosyaOkuyucu;
import model.Senaryo;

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
  }
}
