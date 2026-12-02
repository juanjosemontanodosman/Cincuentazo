package com.example.cincuentazo.controller;

import javafx.application.Platform;
import javafx.scene.control.Label;

/**
 * Hilo del reloj de la partida: cada segundo actualiza el tiempo transcurrido.
 * Como es un hilo distinto al de JavaFX, cambia la pantalla con Platform.runLater.
 */
public class ClockThread extends Thread {

    private final Label label;
    private volatile boolean running = true;

    /** @param label etiqueta donde se muestra el tiempo */
    public ClockThread(Label label) {
        this.label = label;
        setDaemon(true);
    }

    @Override
    public void run() {
        int seconds = 0;
        try {
            while (running) {
                Thread.sleep(1000);
                seconds++;
                final int s = seconds;
                Platform.runLater(() ->
                        label.setText(String.format("Tiempo: %02d:%02d", s / 60, s % 60)));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Detiene el reloj. */
    public void stopClock() {
        running = false;
        interrupt();
    }
}
