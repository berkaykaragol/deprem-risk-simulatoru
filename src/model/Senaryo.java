package model;

import yapilar.DinamikDizi;

public class Senaryo {
  private Graf graf;
  private DinamikDizi<Mahalle> mahalleler;
  private DinamikDizi<ToplanmaAlani> toplanmaAlanlari;
  private DinamikDizi<Depo> depolar;

  private String senaryoAdi;
  private int izgaraBoyutu;
  private double[] riskBuyuklukleri;
  private int guclendirmeSayisi;

  public Senaryo() {
    graf = new Graf();
    mahalleler = new DinamikDizi<>();
    toplanmaAlanlari = new DinamikDizi<>();
    depolar = new DinamikDizi<>();
  }

  public Graf getGraf() {
    return graf;
  }

  public DinamikDizi<Mahalle> getMahalleler() {
    return mahalleler;
  }

  public DinamikDizi<ToplanmaAlani> getToplanmaAlanlari() {
    return toplanmaAlanlari;
  }

  public DinamikDizi<Depo> getDepolar() {
    return depolar;
  }

  public void mahalleEkle(Mahalle m) {
    mahalleler.ekle(m);
  }

  public void toplanmaAlaniEkle(ToplanmaAlani t) {
    toplanmaAlanlari.ekle(t);
  }

  public void depoEkle(Depo d) {
    depolar.ekle(d);
  }

  public String getSenaryoAdi() {
    return senaryoAdi;
  }

  public void setSenaryoAdi(String s) {
    senaryoAdi = s;
  }

  public int getIzgaraBoyutu() {
    return izgaraBoyutu;
  }

  public void setIzgaraBoyutu(int n) {
    izgaraBoyutu = n;
  }

  public double[] getRiskBuyuklukleri() {
    return riskBuyuklukleri;
  }

  public void setRiskBuyuklukleri(double[] r) {
    riskBuyuklukleri = r;
  }

  public int getGuclendirmeSayisi() {
    return guclendirmeSayisi;
  }

  public void setGuclendirmeSayisi(int n) {
    guclendirmeSayisi = n;
  }
}
