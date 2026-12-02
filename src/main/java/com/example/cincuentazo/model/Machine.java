package com.example.cincuentazo.model;

/** Jugador controlado por la máquina. */
public class Machine extends Player {

    /** @param name nombre de la máquina */
    public Machine(String name) { super(name); }

    /**
     * Elige una carta válida (que no pase de 50), la de mayor valor posible.
     *
     * @param sum suma actual de la mesa
     * @return carta elegida o null si ninguna es jugable
     */
    public Card chooseCard(int sum) {
        Card best = null;
        for (Card c : getHand()) {
            int v = c.getValue(sum);
            if (sum + v <= 50 && (best == null || v > best.getValue(sum))) {
                best = c;
            }
        }
        return best;
    }
}
