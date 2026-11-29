package agh.po.symulator;

public class Samochód {
    private Silnik silnik = new Silnik();
    private SkrzyniaBiegów skrzynia = new SkrzyniaBiegów();
    private Pozycja pozycja = new Pozycja();

    public void włącz() {
        silnik.uruchom();
    }
    public void wyłącz() {
        silnik.zatrzymaj();
    }

    public static void main(String[] args) {
        Silnik silnik = new Silnik("BMW", "B58", 7000);
        Sprzęgło sprzęgło = new Sprzęgło();
        SkrzyniaBiegów skrzynia = new SkrzyniaBiegów(6, sprzęgło);
        Pozycja pozycja = new Pozycja();

        Samochód auto = new Samochód(silnik, skrzynia, pozycja);

        auto.włącz();

        sprzęgło.wciśnij();
        skrzynia.zwiększBieg();
        skrzynia.zwiększBieg();
        sprzęgło.zwolnij();

        pozycja.aktualizujPozycję(5, 10);

        System.out.println("Producent: " + silnik.getProducent());
        System.out.println("Model: " + silnik.getModel());
        System.out.println("Obroty: " + silnik.getObroty());
        System.out.println("Bieg: " + skrzynia.getAktualnyBieg());
        System.out.println("Sprzęgło: " + sprzęgło.isStanSprzęgła());
        System.out.println("Pozycja: " + pozycja.getPozycja());

        auto.wyłącz();
    }

    public Samochód(Silnik silnik, SkrzyniaBiegów skrzynia, Pozycja pozycja) {
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.pozycja = pozycja;
    }
    public Samochód() {

    }
}
