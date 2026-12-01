package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.Model;
import com.example.cincuentazo.model.Player;

import java.util.List;

/**
 * Lógica de turnos de la partida, sin nada de JavaFX para poder probarla con
 * pruebas unitarias. Lleva la cuenta de a quién le toca, salta a los jugadores
 * eliminados y decide quién queda eliminado o gana.
 */
public class TurnManager {

    private final Model model;
    private int currentIndex;

    /**
     * El primer turno es del jugador humano (índice 0), así que la primera
     * llamada a {@link #nextActivePlayer()} devuelve a la primera máquina.
     *
     * @param model modelo de la partida
     */
    public TurnManager(Model model) {
        this.model = model;
        this.currentIndex = 0;
    }

    /**
     * Avanza al siguiente jugador que no esté eliminado.
     *
     * @return el siguiente jugador activo, o null si todos están eliminados
     */
    public Player nextActivePlayer() {
        List<Player> players = model.getPlayers();
        for (int i = 1; i <= players.size(); i++) {
            int idx = (currentIndex + i) % players.size();
            if (!players.get(idx).isEliminated()) {
                currentIndex = idx;
                return players.get(idx);
            }
        }
        return null;
    }

    /**
     * Elimina al jugador si no tiene ninguna carta que pueda jugar sin pasar de 50.
     * Sus cartas se mandan al final del mazo.
     *
     * @param player jugador al que le toca
     * @return true si quedó eliminado
     */
    public boolean eliminateIfStuck(Player player) {
        if (!player.isEliminated() && !player.hasPlayableCard(model.getSum())) {
            model.eliminate(player);
            return true;
        }
        return false;
    }

    /** @return el ganador, o null si todavía hay más de un jugador activo */
    public Player getWinner() {
        return model.getWinner();
    }

    /** @return true si la partida terminó */
    public boolean isGameOver() {
        return model.isGameOver();
    }
}
