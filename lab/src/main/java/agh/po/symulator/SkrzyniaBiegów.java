package agh.po.symulator;

public class SkrzyniaBiegów extends Komponent{
    private int aktualnyBieg = 0;
    private int ilośćBiegów = 6;

    public int getAktualnyBieg() {
        return aktualnyBieg;
    }

    public int getIlośćBiegów() {
        return ilośćBiegów;
    }
    public void zwiększBieg() {
        if (aktualnyBieg < ilośćBiegów) {
            aktualnyBieg++;
        }
    }
    public void zmniejszBieg() {
        if (aktualnyBieg > 0) {
            aktualnyBieg--;
        }
    }

    private Sprzęgło sprzęgło = new Sprzęgło();

    public Sprzęgło getSprzęgło() {
        return sprzęgło;
    }

    public SkrzyniaBiegów() {

    }

    public SkrzyniaBiegów(int ilośćBiegów, Sprzęgło sprzęgło) {
        this.ilośćBiegów = ilośćBiegów;
        this.sprzęgło = sprzęgło;

    }
}
