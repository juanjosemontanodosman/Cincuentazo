package com.example.cincuentazo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/** Lógica del Cincuentazo: mazo, mesa, jugadores, turnos y ganador. */
public class Model {

    private final LinkedList<Card> deck = new LinkedList<>();
    private final List<Card> table = new ArrayList<>();
    private final Player human = new Player("Jugador");
    private final List<Machine> machines = new ArrayList<>();
    private final List<Player> players = new ArrayList<>();
    private int sum;

    /**
     * Crea la partida: baraja, reparte 4 cartas a cada uno y pone la carta inicial.
     *
     * @param numMachines número de máquinas (1 a 3)
     */
    public Model(int numMachines) {
        if (numMachines < 1 || numMachines > 3) {
            throw new IllegalArgumentException("Deben ser 1, 2 o 3 máquinas");
        }
        for (int i = 1; i <= numMachines; i++) {
            machines.add(new Machine("Máquina " + i));
        }
        players.add(human);
        players.addAll(machines);

        for (Card.Suit s : Card.Suit.values()) {
            for (int r = 1; r <= 13; r++) {
                deck.add(new Card(r, s));
            }
        }
        Collections.shuffle(deck);
        for (int i = 0; i < 4; i++) {
            for (Player p : players) {
                p.addCard(deck.removeFirst());
            }
        }
        Card first = deck.removeFirst();
        table.add(first);
        sum = (first.getRank() == 1) ? 1 : first.getValue(0);
    }

    /** @return suma actual de la mesa */
    public int getSum() { return sum; }

    /** @return jugador humano */
    public Player getHuman() { return human; }

    /** @return máquinas de la partida */
    public List<Machine> getMachines() { return machines; }

    /** @return todos los jugadores (humano primero) */
    public List<Player> getPlayers() { return players; }

    /** @return última carta de la mesa */
    public Card getTopCard() { return table.get(table.size() - 1); }

    /** @return cantidad de cartas en el mazo */
    public int getDeckSize() { return deck.size(); }

    /**
     * Juega una carta: la quita de la mano y la pone en la mesa.
     *
     * @param player jugador que juega
     * @param card carta jugada
     * @throws InvalidMoveException si la suma pasaría de 50
     */
    public void playCard(Player player, Card card) throws InvalidMoveException {
        int value = card.getValue(sum);
        if (sum + value > 50) {
            throw new InvalidMoveException("La carta " + card + " pasa de 50");
        }
        if (!player.removeCard(card)) {
            throw new InvalidMoveException("La carta no está en la mano");
        }
        sum += value;
        table.add(card);
    }

    /**
     * Toma una carta del mazo; si está vacío rebaraja la mesa (menos la última carta).
     *
     * @param player jugador que toma la carta
     * @return la carta tomada
     * @throws EmptyDeckException si no hay cartas para tomar
     */
    public Card drawCard(Player player) {
        if (deck.isEmpty()) {
            reshuffleTable();
        }
        if (deck.isEmpty()) {
            throw new EmptyDeckException("No quedan cartas");
        }
        Card c = deck.removeFirst();
        player.addCard(c);
        return c;
    }

    private void reshuffleTable() {
        if (table.size() <= 1) {
            return;
        }
        Card top = table.remove(table.size() - 1);
        List<Card> rest = new ArrayList<>(table);
        Collections.shuffle(rest);
        deck.addAll(rest);
        table.clear();
        table.add(top);
    }

    /**
     * Elimina al jugador y manda sus cartas al final del mazo.
     *
     * @param player jugador eliminado
     */
    public void eliminate(Player player) {
        player.setEliminated(true);
        deck.addAll(player.clearHand());
    }

    /**
     * Elimina a los jugadores que no tienen carta jugable.
     *
     * @return jugadores eliminados en esta revisión
     */
    public List<Player> eliminateStuckPlayers() {
        List<Player> out = new ArrayList<>();
        for (Player p : players) {
            if (!p.isEliminated() && !p.hasPlayableCard(sum)) {
                eliminate(p);
                out.add(p);
            }
        }
        return out;
    }

    /** @return true si queda un solo jugador sin eliminar */
    public boolean isGameOver() { return getWinner() != null; }

    /** @return el ganador, o null si aún hay más de un jugador activo */
    public Player getWinner() {
        Player w = null;
        for (Player p : players) {
            if (!p.isEliminated()) {
                if (w != null) {
                    return null;
                }
                w = p;
            }
        }
        return w;
    }
}
