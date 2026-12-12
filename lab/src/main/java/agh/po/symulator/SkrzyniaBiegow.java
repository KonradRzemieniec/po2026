package agh.po.symulator;

public class SkrzyniaBiegow extends Komponent{
    private int aktualnyBieg = 0;
    private int iloscBiegow = 6;

    public int getAktualnyBieg() {
        return aktualnyBieg;
    }

    public int getIloscBiegow() {
        return iloscBiegow;
    }

    public void zwiekszBieg() throws Exception {
        if (!sprzeglo.isStanSprzegla()) {
            throw new Exception("Sprzęgło nie jest wciśnięte");
        }

        if (aktualnyBieg < iloscBiegow) {
            aktualnyBieg++;
        }
    }
    public void zmniejszBieg() throws Exception {
        if (!sprzeglo.isStanSprzegla()) {
            throw new Exception("Sprzęgło nie jest wciśnięte");
        }

        if (aktualnyBieg > 0) {
            aktualnyBieg--;
        }
    }

    private Sprzeglo sprzeglo = new Sprzeglo();

    public Sprzeglo getSprzeglo() {
        return sprzeglo;
    }

    public SkrzyniaBiegow() {

    }

    public SkrzyniaBiegow(int iloscBiegow, Sprzeglo sprzeglo) {
        if (iloscBiegow < 1 || iloscBiegow >= przelozenia.length) {
            throw new IllegalArgumentException("Brak przełożeń dla podanej liczby biegów");
        }
        this.iloscBiegow = iloscBiegow;
        this.sprzeglo = sprzeglo;

    }

    private double[] przelozenia = {0, 1, 2, 3, 4, 5, 6};

    public double getAktPrzelozenie(){
        return przelozenia[aktualnyBieg];
    }
}
