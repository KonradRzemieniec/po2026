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
            throw new Exception("Sprzeglo nie jest wcisniete");
        }

        if (aktualnyBieg < iloscBiegow) {
            aktualnyBieg++;
        }
    }
    public void zmniejszBieg() throws Exception {
        if (!sprzeglo.isStanSprzegla()) {
            throw new Exception("Sprzeglo nie jest wcisniete");
        }

        if (aktualnyBieg > 0) {
            aktualnyBieg--;
        }
    }

    private final Sprzeglo sprzeglo;

    public Sprzeglo getSprzeglo() {
        return sprzeglo;
    }

    public SkrzyniaBiegow() {
        this(6, new Sprzeglo());
    }

    public SkrzyniaBiegow(int iloscBiegow, Sprzeglo sprzeglo) {
        this(iloscBiegow, sprzeglo, "Manualna", 0, 0);
    }

    public SkrzyniaBiegow(int iloscBiegow, Sprzeglo sprzeglo, String nazwa, double cena, double waga) {
        super("", nazwa, cena, waga);
        if (iloscBiegow < 1 || iloscBiegow >= przelozenia.length) {
            throw new IllegalArgumentException("Brak przelozen dla podanej liczby biegow");
        }
        this.iloscBiegow = iloscBiegow;
        this.sprzeglo = sprzeglo;

    }

    private double[] przelozenia = {0, 1, 2, 3, 4, 5, 6};

    public double getAktPrzelozenie(){
        return przelozenia[aktualnyBieg];
    }
}
