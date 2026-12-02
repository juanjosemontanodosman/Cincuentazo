package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.Machine;
import com.example.cincuentazo.model.Player;

import java.util.Random;

/**
 * Hilo de los turnos de las máquinas. Cada máquina espera entre 2 y 4 segundos
 * para jugar y otra vez entre 2 y 4 segundos para tomar carta. Termina cuando le
 * toca al jugador humano o cuando acaba la partida.
 */
public class MachineTurnThread extends Thread {

    private static final int MIN_MS = 2000;
    private static final int MAX_MS = 4000;

    private final GameController controller;
    private final Random random = new Random();

    /** @param controller controlador del juego que ejecuta las acciones */
    public MachineTurnThread(GameController controller) {
        this.controller = controller;
        setDaemon(true);
    }

    private int delay() {
        return MIN_MS + random.nextInt(MAX_MS - MIN_MS + 1);
    }

    @Override
    public void run() {
        try {
            while (!controller.isGameOver()) {
                Player next = controller.nextActivePlayer();
                if (next == null) {
                    return;
                }
                if (!(next instanceof Machine)) {
                    controller.beginHumanTurn();
                    return;
                }
                Machine machine = (Machine) next;

                Thread.sleep(delay());
                if (controller.isGameOver()) {
                    return;
                }
                Card played = controller.machinePlay(machine);
                if (played != null && !controller.isGameOver()) {
                    Thread.sleep(delay());
                    controller.machineDraw(machine);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
