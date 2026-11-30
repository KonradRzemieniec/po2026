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

        silnik.uruchom();
        silnik.zwiększObroty(1000);
        silnik.zmniejszObroty(500);

        sprzęgło.wciśnij();
        skrzynia.zwiększBieg();
        sprzęgło.zwolnij();

        silnik.zwiększObroty(2000);

        Pozycja cel = new Pozycja(30, 40);

        for (int i = 0; i < 200; i++) {
            auto.jedźDo(cel);
            System.out.println(pozycja.getPozycja());
        }
    }

    public Samochód(Silnik silnik, SkrzyniaBiegów skrzynia, Pozycja pozycja) {
        this.silnik = silnik;
        this.skrzynia = skrzynia;
        this.pozycja = pozycja;
    }
    public Samochód() {

    }

    public double getAktPrędkość() {
        return 0.001 * silnik.getObroty() * skrzynia.getAktPrzełożenie();
    }

    public void jedźDo(Pozycja cel) {
        pozycja.przemiesc(0.1, getAktPrędkość(), cel);
    }


}
