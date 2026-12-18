package model;

import yapilar.DinamikDizi;
import yapilar.HashTablosu;

public class Senaryo {
    private Graf graf;
    private DinamikDizi<Mahalle> mahalleler;
    private DinamikDizi<ToplanmaAlani> toplanmaAlanlari;
    private DinamikDizi<Depo> depolar;
    private HashTablosu<Mahalle> mahalleTablosu = new HashTablosu<>();
    private HashTablosu<ToplanmaAlani> alanTablosu = new HashTablosu<>();
    private HashTablosu<Depo> depoTablosu = new HashTablosu<>();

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
        mahalleTablosu.ekle(m.getId(), m); // kimlikle hizli erisim (Ister 1)
    }

    public void toplanmaAlaniEkle(ToplanmaAlani t) {
        toplanmaAlanlari.ekle(t);
        alanTablosu.ekle(t.getId(), t); // kimlikle hizli erisim (Ister 1)
    }

    public void depoEkle(Depo d) {
        depolar.ekle(d);
        depoTablosu.ekle(d.getId(), d); // kimlikle hizli erisim (Ister 1)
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

    public Mahalle mahalleGetir(String id) {
        return mahalleTablosu.getir(id);
    }

    public ToplanmaAlani alanGetir(String id) {
        return alanTablosu.getir(id);
    }

    public Depo depoGetir(String id) {
        return depoTablosu.getir(id);
    }
}
