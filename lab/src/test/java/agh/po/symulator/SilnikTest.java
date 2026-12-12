package agh.po.symulator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SilnikTest {
    private final Silnik silnik = new Silnik();

    @Test
    public void uruchamiaSieIZatrzymuje() {
        assertEquals(0, silnik.getObroty());
        silnik.uruchom();
        assertEquals(800, silnik.getObroty());
        silnik.zatrzymaj();
        assertEquals(0, silnik.getObroty());
    }

    @Test
    public void zmieniaObrotyOPodanaWartosc() {
        silnik.uruchom();
        silnik.zwiekszObroty(1200);
        assertEquals(2000, silnik.getObroty());
        silnik.zmniejszObroty(500);
        assertEquals(1500, silnik.getObroty());
    }

    @Test
    public void utrzymujeObrotyWDozwolonymZakresie() {
        silnik.uruchom();
        silnik.zwiekszObroty(7000);
        assertEquals(6000, silnik.getObroty());
        silnik.zmniejszObroty(7000);
        assertEquals(0, silnik.getObroty());
    }
}
