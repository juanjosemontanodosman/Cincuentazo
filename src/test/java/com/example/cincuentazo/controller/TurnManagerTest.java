package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.InvalidMoveException;
import com.example.cincuentazo.model.Machine;
import com.example.cincuentazo.model.Model;
import com.example.cincuentazo.model.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TurnManagerTest {

    private static Card card(int rank) {
        return new Card(rank, Card.Suit.PICAS);
    }

    /** Partida con las manos vacías y la suma por encima de 40 (se juegan dieces). */
    private static Model modelWithHighSum() throws InvalidMoveException {
        Model m = new Model(2);
        for (Player p : m.getPlayers()) {
            p.clearHand();
        }
        Player human = m.getHuman();
        while (m.getSum() <= 40) {
            Card ten = card(10);
            human.addCard(ten);
            m.playCard(human, ten);
        }
        return m;
    }

    @Test
    void despuesDelHumanoSigueLaPrimeraMaquina() {
        Model m = new Model(2);
        TurnManager turns = new TurnManager(m);
        assertSame(m.getMachines().get(0), turns.nextActivePlayer());
    }

    @Test
    void despuesDeLaUltimaMaquinaVuelveElHumano() {
        Model m = new Model(2);
        TurnManager turns = new TurnManager(m);
        turns.nextActivePlayer();
        turns.nextActivePlayer();
        assertSame(m.getHuman(), turns.nextActivePlayer());
    }

    @Test
    void saltaALosJugadoresEliminados() {
        Model m = new Model(2);
        TurnManager turns = new TurnManager(m);
        m.eliminate(m.getMachines().get(0));
        assertSame(m.getMachines().get(1), turns.nextActivePlayer());
    }

    @Test
    void eliminaAlJugadorSinCartasJugables() throws InvalidMoveException {
        Model m = modelWithHighSum();
        TurnManager turns = new TurnManager(m);
        Machine stuck = m.getMachines().get(0);
        stuck.addCard(card(10)); // suma > 40, un 10 se pasa de 50

        assertTrue(turns.eliminateIfStuck(stuck));
        assertTrue(stuck.isEliminated());
        assertTrue(stuck.getHand().isEmpty());
    }

    @Test
    void noEliminaSiTieneUnaCartaJugable() throws InvalidMoveException {
        Model m = modelWithHighSum();
        TurnManager turns = new TurnManager(m);
        Machine ok = m.getMachines().get(0);
        ok.addCard(card(10));
        ok.addCard(card(9)); // el 9 vale 0, siempre se puede jugar

        assertFalse(turns.eliminateIfStuck(ok));
        assertFalse(ok.isEliminated());
    }

    @Test
    void ganaElUltimoJugadorQueQueda() {
        Model m = new Model(1);
        TurnManager turns = new TurnManager(m);
        assertNull(turns.getWinner());
        assertFalse(turns.isGameOver());

        m.eliminate(m.getMachines().get(0));

        assertSame(m.getHuman(), turns.getWinner());
        assertTrue(turns.isGameOver());
    }
}
