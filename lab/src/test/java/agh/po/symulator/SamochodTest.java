package agh.po.symulator;

import org.junit.Test;

import static org.junit.Assert.*;

public class SamochodTest {
    @Test
    public void przechowujeDaneAutaIKomponentow() {
        Sprzeglo sprzeglo = new Sprzeglo("Valeo", 650, 6);
        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow(5, sprzeglo, "Manualna", 2100, 45);
        Silnik silnik = new Silnik("Hyundai", "2.0", 7000, 4800, 155);
        Samochod auto = new Samochod("Hyundai Trajet", "KR 12345", 1740, silnik, skrzynia, new Pozycja());

        assertEquals("Hyundai Trajet KR 12345", auto.toString());
        assertEquals(1740, auto.getWaga(), 0.001);
        assertEquals("Hyundai 2.0", auto.getSilnik().getNazwa());
        assertEquals(2100, auto.getSkrzynia().getCena(), 0.001);
        assertEquals(6, auto.getSkrzynia().getSprzeglo().getWaga(), 0.001);
    }

    @Test
    public void jedzieNaBieguIPoWylaczeniuWracaNaLuz() throws Exception {
        Samochod auto = new Samochod();
        auto.wlacz();
        Sprzeglo sprzeglo = auto.getSkrzynia().getSprzeglo();
        sprzeglo.wcisnij();
        auto.getSkrzynia().zwiekszBieg();
        sprzeglo.zwolnij();
        auto.jedzDo(new Pozycja(10, 0));
        assertTrue(auto.getPozycja().getX() > 0);

        auto.wylacz();
        assertEquals(0, auto.getSkrzynia().getAktualnyBieg());
        assertEquals(0, auto.getAktPredkosc(), 0.001);
        assertFalse(sprzeglo.isStanSprzegla());
    }
}
