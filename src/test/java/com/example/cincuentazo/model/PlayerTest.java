package com.example.cincuentazo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private static Card card(int rank) {
        return new Card(rank, Card.Suit.PICAS);
    }

    @Test
    void addCardAgregaALaMano() {
        Player p = new Player("Test");
        p.addCard(card(5));
        assertEquals(1, p.getHand().size());
    }

    @Test
    void removeCardQuitaLaCarta() {
        Player p = new Player("Test");
        Card c = card(5);
        p.addCard(c);
        assertTrue(p.removeCard(c));
        assertTrue(p.getHand().isEmpty());
        assertFalse(p.removeCard(c));
    }

    @Test
    void getLowestCardDevuelveLaMasBaja() {
        Player p = new Player("Test");
        p.addCard(card(10));
        p.addCard(card(3));
        p.addCard(card(12));
        assertEquals(3, p.getLowestCard().getRank());
    }

    @Test
    void getLowestCardEnManoVaciaEsNull() {
        assertNull(new Player("Test").getLowestCard());
    }

    @Test
    void machineEligeCartaQueNoPasaDe50() {
        Machine m = new Machine("M1");
        m.addCard(card(8));   // 45 + 8 = 53, no vale
        m.addCard(card(5));   // 45 + 5 = 50, vale
        m.addCard(card(9));   // vale 0
        Card chosen = m.chooseCard(45);
        assertNotNull(chosen);
        assertTrue(45 + chosen.getValue(45) <= 50);
    }

    @Test
    void machineDevuelveNullSiNingunaSirve() {
        Machine m = new Machine("M1");
        m.addCard(card(8));
        m.addCard(card(7));
        assertNull(m.chooseCard(48));
        assertFalse(m.hasPlayableCard(48));
    }

    @Test
    void asVale10OSegunLaSuma() {
        assertEquals(10, card(1).getValue(20));
        assertEquals(1, card(1).getValue(45));
    }
}
