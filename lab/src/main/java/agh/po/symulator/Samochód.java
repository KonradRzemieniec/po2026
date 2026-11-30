package agh.po.symulator;

public class Samochód {
    private final Silnik silnik;
    private final SkrzyniaBiegów skrzynia;
    private final Pozycja pozycja;

    public Samochód(Silnik silnik, SkrzyniaBiegów skrzynia, Pozycja pozycja) {
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.pozycja = pozycja;
    }

    public Samochód() {
        this(new Silnik(), new SkrzyniaBiegów(), new Pozycja());
    }

    public void włącz() {
        silnik.uruchom();
    }

    public void wyłącz() {
        silnik.zatrzymaj();

        Sprzęgło sprzęgło = skrzynia.getSprzęgło();
        sprzęgło.wciśnij();
        while (skrzynia.getAktualnyBieg() > 0) {
            skrzynia.zmniejszBieg();
        }
        sprzęgło.zwolnij();
    }

    public double getAktPrędkość() {
        return 0.001 * silnik.getObroty() * skrzynia.getAktPrzełożenie();
    }

    public void jedźDo(Pozycja cel) {
        pozycja.przemiesc(0.1, getAktPrędkość(), cel);
    }

    private void wypiszStan() {
        System.out.printf(
                "Obroty: %d | Bieg: %d | Sprzęgło wciśnięte: %b | Pozycja: %s%n",
                silnik.getObroty(),
                skrzynia.getAktualnyBieg(),
                skrzynia.getSprzęgło().isStanSprzęgła(),
                pozycja.getPozycja()
        );
    }

    public static void main(String[] args) {
        Silnik silnik = new Silnik("BMW", "B58", 7000);
        Sprzęgło sprzęgło = new Sprzęgło();
        SkrzyniaBiegów skrzynia = new SkrzyniaBiegów(6, sprzęgło);
        Pozycja pozycja = new Pozycja(5, 10);
        Pozycja cel = new Pozycja(30, 40);
        Samochód auto = new Samochód(silnik, skrzynia, pozycja);

        System.out.println(silnik.getProducent() + " " + silnik.getModel());
        auto.włącz();
        auto.wypiszStan();

        // Próba zmiany biegu przy zwolnionym sprzęgle.
        try {
            skrzynia.zwiększBieg();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }

        sprzęgło.wciśnij();
        skrzynia.zwiększBieg();
        skrzynia.zwiększBieg();
        auto.wypiszStan();
        sprzęgło.zwolnij();

        silnik.zwiększObroty(2000);
        silnik.zmniejszObroty(500);
        auto.wypiszStan();

        while (pozycja.getX() != cel.getX() || pozycja.getY() != cel.getY()) {
            auto.jedźDo(cel);
        }
        auto.wypiszStan();

        auto.wyłącz();
        auto.wypiszStan();
    }
}