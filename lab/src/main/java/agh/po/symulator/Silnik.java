package agh.po.symulator;

public class Silnik extends Komponent{
    private int maxObroty = 6000;
    private int obroty = 0;

    public int getObroty() {
        return obroty;
    }

    public int getMaxObroty() {
        return maxObroty;
    }

    public void uruchom() {
        obroty = 800;
    }

    public void zatrzymaj() {
        obroty = 0;
    }

    public Silnik(String producent, String model, int maxObroty) {
        super(producent, model);
        this.maxObroty = maxObroty;
    }

    public Silnik() {

    }
    public void zwiekszObroty(int ile) {
        obroty += ile;

        if (obroty > maxObroty) {
            obroty = maxObroty;
        }
    }

    public void zmniejszObroty(int ile) {
        obroty -= ile;

        if (obroty < 0) {
            obroty = 0;
        }

    }
}

