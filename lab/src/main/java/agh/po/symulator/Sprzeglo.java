package agh.po.symulator;

public class Sprzeglo extends Komponent{
    private boolean stanSprzegla = false;

    public Sprzeglo() {
        this("Tarczowe", 0, 0);
    }

    public Sprzeglo(String nazwa, double cena, double waga) {
        super("", nazwa, cena, waga);
    }


    public void wcisnij() {
        stanSprzegla = true;
    }
    public void zwolnij() {
        stanSprzegla= false;
    }
    public boolean isStanSprzegla() {
        return stanSprzegla;
    }


}










