package agh.po.symulator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;

public class SkrzyniaBiegowTest {
    private final SkrzyniaBiegow skrzynia = new SkrzyniaBiegow();

    @Test
    public void zmieniaBiegiPrzyWcisnietymSprzegle() throws Exception {
        skrzynia.getSprzeglo().wcisnij();
        skrzynia.zwiekszBieg();
        assertEquals(1, skrzynia.getAktualnyBieg());
        skrzynia.zmniejszBieg();
        assertEquals(0, skrzynia.getAktualnyBieg());
    }

    @Test
    public void blokujeObieZmianyPoZwolnieniuSprzegla() throws Exception {
        skrzynia.getSprzeglo().wcisnij();
        skrzynia.zwiekszBieg();
        skrzynia.getSprzeglo().zwolnij();

        Exception przyZwiekszaniu = assertThrows(Exception.class, skrzynia::zwiekszBieg);
        assertFalse(przyZwiekszaniu instanceof RuntimeException);
        assertEquals(1, skrzynia.getAktualnyBieg());

        Exception przyZmniejszaniu = assertThrows(Exception.class, skrzynia::zmniejszBieg);
        assertFalse(przyZmniejszaniu instanceof RuntimeException);
        assertEquals(1, skrzynia.getAktualnyBieg());
    }

    @Test
    public void pozostajeWZakresieOdZeraDoSzostegoBiegu() throws Exception {
        skrzynia.getSprzeglo().wcisnij();
        skrzynia.zmniejszBieg();
        assertEquals(0, skrzynia.getAktualnyBieg());
        for (int i = 0; i < 7; i++) {
            skrzynia.zwiekszBieg();
        }
        assertEquals(6, skrzynia.getAktualnyBieg());
    }
}
