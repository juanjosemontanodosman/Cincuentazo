package com.example.cincuentazo.model;

/**
 * Carta de la baraja francesa. Guarda el rango (1 = A ... 13 = K) y el palo.
 */
public class Card {

    /** Palos de la baraja. */
    public enum Suit { CORAZONES, DIAMANTES, TREBOLES, PICAS }

    private static final String[] SYMBOLS =
            {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};

    private final int rank;
    private final Suit suit;

    /**
     * @param rank rango de 1 (A) a 13 (K)
     * @param suit palo de la carta
     */
    public Card(int rank, Suit suit) {
        if (rank < 1 || rank > 13) {
            throw new IllegalArgumentException("Rango inválido: " + rank);
        }
        this.rank = rank;
        this.suit = suit;
    }

    /** @return rango de la carta (1 a 13) */
    public int getRank() { return rank; }

    /** @return palo de la carta */
    public Suit getSuit() { return suit; }

    /** @return símbolo para dibujar la carta: A, 2..10, J, Q, K */
    public String getSymbol() { return SYMBOLS[rank - 1]; }

    /**
     * Valor de la carta según la suma actual de la mesa.
     * 2-8 y 10 suman su valor, 9 vale 0, J/Q/K restan 10 y
     * el A vale 10 si no se pasa de 50; si no, vale 1.
     *
     * @param currentSum suma actual de la mesa
     * @return valor que aporta la carta
     */
    public int getValue(int currentSum) {
        if (rank == 1) {
            return (currentSum + 10 <= 50) ? 10 : 1;
        }
        if (rank == 9) {
            return 0;
        }
        if (rank >= 11) {
            return -10;
        }
        return rank; // 2-8 y 10
    }

    @Override
    public String toString() { return getSymbol() + " de " + suit; }
}
