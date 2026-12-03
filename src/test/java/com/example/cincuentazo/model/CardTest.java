package com.example.cincuentazo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de la clase Card: valores de las cartas segun las reglas
 * del Cincuentazo, simbolos para dibujarlas y rango invalido.
 */
class CardTest {

    /** Crea una carta de corazones con el rango dado. */
    private static Card card(int rank) {
        return new Card(rank, Card.Suit.CORAZONES);
    }

    @Test
    void numerosDelDosAlOchoYElDiezSumanSuValor() {
        int[] ranks = {2, 3, 4, 5, 6, 7, 8, 10};
        for (int rank : ranks) {
            assertEquals(rank, card(rank).getValue(0));
        }
    }

    @Test
    void elNueveNoSumaNiResta() {
        assertEquals(0, card(9).getValue(0));
        assertEquals(0, card(9).getValue(45));
    }

    @Test
    void jQyKRestanDiez() {
        assertEquals(-10, card(11).getValue(20));
        assertEquals(-10, card(12).getValue(20));
        assertEquals(-10, card(13).getValue(20));
    }

    @Test
    void elAsValeDiezSiNoSePasaDeCincuenta() {
        assertEquals(10, card(1).getValue(0));
        assertEquals(10, card(1).getValue(40));
    }

    @Test
    void elAsValeUnoSiConDiezSePasaDeCincuenta() {
        assertEquals(1, card(1).getValue(41));
        assertEquals(1, card(1).getValue(49));
    }

    @Test
    void getSymbolDevuelveElSimboloCorrecto() {
        assertEquals("A", card(1).getSymbol());
        assertEquals("10", card(10).getSymbol());
        assertEquals("J", card(11).getSymbol());
        assertEquals("Q", card(12).getSymbol());
        assertEquals("K", card(13).getSymbol());
    }

    @Test
    void rangoInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> card(0));
        assertThrows(IllegalArgumentException.class, () -> card(14));
    }
}