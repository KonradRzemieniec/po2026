package agh.po.symulator;

public class Samochod {
    private final String model;
    private final String numerRejestracyjny;
    private final double waga;
    private final Silnik silnik;
    private final SkrzyniaBiegow skrzynia;
    private final Pozycja pozycja;

    public Samochod(Silnik silnik, SkrzyniaBiegow skrzynia, Pozycja pozycja) {
        this(silnik.getNazwa(), "", 0, silnik, skrzynia, pozycja);
    }

    public Samochod(String model, String numerRejestracyjny, double waga,
                    Silnik silnik, SkrzyniaBiegow skrzynia, Pozycja pozycja) {
        this.model = model;
        this.numerRejestracyjny = numerRejestracyjny;
        this.waga = waga;
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.pozycja = pozycja;
    }

    public Samochod() {
        this(new Silnik(), new SkrzyniaBiegow(), new Pozycja());
    }

    public String getModel() {
        return model;
    }

    public String getNumerRejestracyjny() {
        return numerRejestracyjny;
    }

    public double getWaga() {
        return waga;
    }

    public void wlacz() {
        silnik.uruchom();
    }

    public void wylacz() throws Exception {
        silnik.zatrzymaj();

        Sprzeglo sprzeglo = skrzynia.getSprzeglo();
        sprzeglo.wcisnij();
        while (skrzynia.getAktualnyBieg() > 0) {
            skrzynia.zmniejszBieg();
        }
        sprzeglo.zwolnij();
    }

    public double getAktPredkosc() {
        return 0.001 * silnik.getObroty() * skrzynia.getAktPrzelozenie();
    }

    public void jedzDo(Pozycja cel) {
        pozycja.przemiesc(0.1, getAktPredkosc(), cel);
    }

    private void wypiszStan() {
        System.out.printf(
                "Obroty: %d | Bieg: %d | Sprzeglo wcisniete: %b | Pozycja: %s%n",
                silnik.getObroty(),
                skrzynia.getAktualnyBieg(),
                skrzynia.getSprzeglo().isStanSprzegla(),
                pozycja.getPozycja()
        );
    }

    public static void main(String[] args) throws Exception {
        Silnik silnik = new Silnik("BMW", "B58", 7000);
        Sprzeglo sprzeglo = new Sprzeglo();
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow(6, sprzeglo);
        Pozycja pozycja = new Pozycja(5, 10);
        Pozycja cel = new Pozycja(30, 40);
        Samochod auto = new Samochod(silnik, skrzynia, pozycja);

        System.out.println(silnik.getProducent() + " " + silnik.getModel());
        auto.wlacz();
        auto.wypiszStan();

        // Proba zmiany biegu przy zwolnionym sprzegle.
        try {
            skrzynia.zwiekszBieg();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        sprzeglo.wcisnij();
        skrzynia.zwiekszBieg();
        skrzynia.zwiekszBieg();
        auto.wypiszStan();
        sprzeglo.zwolnij();

        silnik.zwiekszObroty(2000);
        silnik.zmniejszObroty(500);
        auto.wypiszStan();

        while (pozycja.getX() != cel.getX() || pozycja.getY() != cel.getY()) {
            auto.jedzDo(cel);
        }
        auto.wypiszStan();

        auto.wylacz();
        auto.wypiszStan();
    }
    public Silnik getSilnik() {
        return silnik;
    }
    public SkrzyniaBiegow getSkrzynia() {
        return skrzynia;
    }

    public Pozycja getPozycja() {
        return pozycja;
    }

    @Override
    public String toString() {
        return (model + " " + numerRejestracyjny).trim();
    }
}
