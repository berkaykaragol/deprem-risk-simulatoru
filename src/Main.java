import yapilar.HashTablosu;

public class Main {
  public static void main(String[] args) {

    HashTablosu<String> h = new HashTablosu<>();
    h.ekle("D00042", "birinci");
    h.ekle("D00042", "ikinci"); // uzerine yazmali
    h.ekle("Y00107", "yol");
    System.out.println(h.getir("D00042")); // ikinci
    System.out.println(h.getir("Y00107")); // yol
    System.out.println(h.getir("yok")); // null
    System.out.println("çalışıyo");
  }
}
