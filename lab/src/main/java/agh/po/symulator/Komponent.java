package agh.po.symulator;

public class Komponent {
    private final String producent;
    private final String model;
    private final String nazwa;
    private final double cena;
    private final double waga;

    public Komponent() {
        this("", "");
    }

    public Komponent(String producent, String model) {
        this(producent, model, 0, 0);
    }

    public Komponent(String producent, String model, double cena, double waga) {
        this.producent = producent;
        this.model = model;
        this.nazwa = (producent + " " + model).trim();
        this.cena = cena;
        this.waga = waga;
    }

    public String getNazwa() {
        return nazwa;
    }

    public double getCena() {
        return cena;
    }

    public double getWaga() {
        return waga;
    }

    public String getProducent() {

        return producent;
    }
    public String getModel() {

        return model;
    }
}
