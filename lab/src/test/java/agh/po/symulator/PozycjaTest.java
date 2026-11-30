package agh.po.symulator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PozycjaTest {

    @Test
    public void przesuwaSieWTerunkuCelu() {
        Pozycja pozycja = new Pozycja(0, 0);
        Pozycja cel = new Pozycja(3, 4);

        pozycja.przemiesc(0.1, 10, cel);

        assertEquals(0.6, pozycja.getX(), 0.000001);
        assertEquals(0.8, pozycja.getY(), 0.000001);
    }

    @Test
    public void zatrzymujeSieDokladnieWCelu() {
        Pozycja pozycja = new Pozycja(0, 0);
        Pozycja cel = new Pozycja(3, 4);

        pozycja.przemiesc(1, 10, cel);

        assertEquals(3.0, pozycja.getX(), 0.000001);
        assertEquals(4.0, pozycja.getY(), 0.000001);
    }

    @Test
    public void pozostajeWMiejscuPrzyZerowejPredkosci() {
        Pozycja pozycja = new Pozycja(5, 10);
        Pozycja cel = new Pozycja(30, 40);

        pozycja.przemiesc(0.1, 0, cel);

        assertEquals(5.0, pozycja.getX(), 0.000001);
        assertEquals(10.0, pozycja.getY(), 0.000001);
    }
}