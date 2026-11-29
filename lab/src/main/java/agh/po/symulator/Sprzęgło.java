package agh.po.symulator;

public class Sprzęgło extends Komponent{
    private boolean stanSprzęgła = false;

    public void wciśnij() {
        stanSprzęgła = true;
    }
    public void zwolnij() {
        stanSprzęgła= false;
    }
    public boolean isStanSprzęgła() {
        return stanSprzęgła;
    }


}










