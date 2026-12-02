package com.example.cincuentazo.model;

import java.util.ArrayList;
import java.util.List;

/** Jugador con una mano de cartas. */
public class Player {

    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private boolean eliminated;

    /** @param name nombre del jugador */
    public Player(String name) { this.name = name; }

    /** @return nombre del jugador */
    public String getName() { return name; }

    /** @return copia de la mano actual */
    public List<Card> getHand() { return new ArrayList<>(hand); }

    /** @param card carta que se agrega a la mano */
    public void addCard(Card card) { hand.add(card); }

    /** @param card carta que se quita de la mano
     *  @return true si estaba en la mano */
    public boolean removeCard(Card card) { return hand.remove(card); }

    /** Vacía la mano y devuelve las cartas que tenía. */
    public List<Card> clearHand() {
        List<Card> old = new ArrayList<>(hand);
        hand.clear();
        return old;
    }

    /** @return true si el jugador fue eliminado */
    public boolean isEliminated() { return eliminated; }

    /** @param eliminated nuevo estado de eliminación */
    public void setEliminated(boolean eliminated) { this.eliminated = eliminated; }

    /**
     * @param sum suma actual de la mesa
     * @return true si alguna carta de la mano se puede jugar sin pasar de 50
     */
    public boolean hasPlayableCard(int sum) {
        for (Card c : hand) {
            if (sum + c.getValue(sum) <= 50) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return la carta de menor rango de la mano, o null si está vacía
     */
    public Card getLowestCard() {
        Card lowest = null;
        for (Card c : hand) {
            if (lowest == null || c.getRank() < lowest.getRank()) {
                lowest = c;
            }
        }
        return lowest;
    }
}
