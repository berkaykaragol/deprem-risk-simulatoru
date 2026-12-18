package simulasyon;

// Simulasyon her depremi bitirdiginde arayuze haber vermek icin (ilerleme cubugu)
public interface IlerlemeDinleyici {
  void ilerledi(int islenenDeprem, int toplamDeprem);
}
