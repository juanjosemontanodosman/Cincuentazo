package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.EmptyDeckException;
import com.example.cincuentazo.model.InvalidMoveException;
import com.example.cincuentazo.model.Machine;
import com.example.cincuentazo.model.Model;
import com.example.cincuentazo.model.Player;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.List;

/**
 * Controlador de la pantalla del juego. Conecta el modelo con la vista y
 * coordina los hilos de las máquinas y del reloj.
 *
 * <p>Regla de hilos: el modelo solo se toca dentro de {@code synchronized (lock)},
 * y los cambios de pantalla desde otros hilos van dentro de Platform.runLater.</p>
 *
 * <p>fx:id que debe tener el FXML: sumLabel, messageLabel, timerLabel (Label),
 * handBox, machinesBox (HBox) y tableBox (StackPane).</p>
 */
public class GameController {

    @FXML private Label sumLabel;
    @FXML private Label messageLabel;
    @FXML private Label timerLabel;
    @FXML private HBox handBox;
    @FXML private HBox machinesBox;
    @FXML private StackPane tableBox;

    private final Object lock = new Object();
    private Model model;
    private Player human;
    private int currentIndex;
    private volatile boolean humanTurn;
    private volatile boolean gameOver;
    private ClockThread clock;
    private MachineTurnThread machineThread;

    /**
     * Inicia la partida con el número de máquinas elegido.
     *
     * @param numMachines de 1 a 3
     */
    public void startGame(int numMachines) {
        model = new Model(numMachines);
        human = model.getHuman();
        currentIndex = 0;
        gameOver = false;
        clock = new ClockThread(timerLabel);
        clock.start();
        refresh();
        beginHumanTurn();
    }

    /** Detiene los hilos (se llama al cerrar la ventana). */
    public void shutdown() {
        gameOver = true;
        if (clock != null) {
            clock.stopClock();
        }
        if (machineThread != null) {
            machineThread.interrupt();
        }
    }

    // ---------- Turno del jugador humano ----------

    /** Empieza el turno del humano; si no puede jugar, queda eliminado. */
    void beginHumanTurn() {
        synchronized (lock) {
            if (!human.hasPlayableCard(model.getSum())) {
                model.eliminate(human);
                showMessage("No tienes cartas jugables: quedaste eliminado");
                refresh();
                if (!checkWinner()) {
                    startMachineThread();
                }
                return;
            }
            humanTurn = true;
        }
        showMessage("Tu turno: haz clic en una carta");
        refresh();
    }

    private void onCardClicked(Card card) {
        if (!humanTurn || gameOver) {
            return;
        }
        synchronized (lock) {
            try {
                model.playCard(human, card);
            } catch (InvalidMoveException e) {
                showMessage(e.getMessage());
                return;
            }
            try {
                model.drawCard(human);
            } catch (EmptyDeckException e) {
                showMessage(e.getMessage());
            }
            humanTurn = false;
        }
        refresh();
        startMachineThread();
    }

    // ---------- Acciones de las máquinas (las llama MachineTurnThread) ----------

    boolean isGameOver() {
        return gameOver;
    }

    /** Avanza al siguiente jugador que no esté eliminado. */
    Player nextActivePlayer() {
        synchronized (lock) {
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
    }

    /** La máquina juega una carta, o queda eliminada si no puede. */
    Card machinePlay(Machine machine) {
        synchronized (lock) {
            if (!machine.hasPlayableCard(model.getSum())) {
                model.eliminate(machine);
                showMessage(machine.getName() + " no puede jugar y queda eliminada");
                refresh();
                checkWinner();
                return null;
            }
            Card card = machine.chooseCard(model.getSum());
            try {
                model.playCard(machine, card);
            } catch (InvalidMoveException e) {
                showMessage(e.getMessage());
                return null;
            }
            showMessage(machine.getName() + " jugó " + card);
            refresh();
            return card;
        }
    }

    /** La máquina toma una carta del mazo. */
    void machineDraw(Machine machine) {
        synchronized (lock) {
            try {
                model.drawCard(machine);
            } catch (EmptyDeckException e) {
                showMessage(e.getMessage());
            }
            refresh();
        }
    }

    // ---------- Utilidades ----------

    private void startMachineThread() {
        machineThread = new MachineTurnThread(this);
        machineThread.start();
    }

    private boolean checkWinner() {
        Player winner = model.getWinner();
        if (winner == null) {
            return false;
        }
        gameOver = true;
        humanTurn = false;
        if (clock != null) {
            clock.stopClock();
        }
        showMessage(winner == human ? "¡Ganaste!" : "Ganó " + winner.getName());
        return true;
    }

    private void showMessage(String text) {
        Platform.runLater(() -> messageLabel.setText(text));
    }

    private void refresh() {
        Platform.runLater(this::updateUI);
    }

    /** Redibuja suma, mesa y manos. Solo se llama en el hilo de JavaFX. */
    private void updateUI() {
        synchronized (lock) {
            sumLabel.setText("Suma: " + model.getSum());

            tableBox.getChildren().setAll(createCardNode(model.getTopCard(), true));

            handBox.getChildren().clear();
            for (Card card : human.getHand()) {
                StackPane node = createCardNode(card, true);
                node.setOnMouseClicked(e -> onCardClicked(card));
                handBox.getChildren().add(node);
            }

            machinesBox.getChildren().clear();
            for (Machine m : model.getMachines()) {
                VBox box = new VBox(5);
                box.setAlignment(Pos.CENTER);
                box.getChildren().add(new Label(m.getName()
                        + (m.isEliminated() ? " (eliminada)" : "")));
                HBox cards = new HBox(3);
                for (int i = 0; i < m.getHand().size(); i++) {
                    cards.getChildren().add(createCardNode(null, false));
                }
                box.getChildren().add(cards);
                machinesBox.getChildren().add(box);
            }
        }
    }

    /**
     * Dibuja una carta sencilla. Si Anthony ya tiene su clase de la vista para
     * dibujar cartas, se cambia solo este método para usarla.
     */
    private StackPane createCardNode(Card card, boolean faceUp) {
        Rectangle shape = new Rectangle(60, 85);
        shape.setArcWidth(10);
        shape.setArcHeight(10);
        shape.setStroke(Color.BLACK);
        StackPane pane = new StackPane(shape);
        if (faceUp && card != null) {
            shape.setFill(Color.WHITE);
            Label text = new Label(card.getSymbol() + suitSymbol(card.getSuit()));
            boolean red = card.getSuit() == Card.Suit.CORAZONES
                    || card.getSuit() == Card.Suit.DIAMANTES;
            text.setTextFill(red ? Color.RED : Color.BLACK);
            pane.getChildren().add(text);
        } else {
            shape.setFill(Color.DARKBLUE);
        }
        return pane;
    }

    private static String suitSymbol(Card.Suit suit) {
        return switch (suit) {
            case CORAZONES -> "♥";
            case DIAMANTES -> "♦";
            case TREBOLES -> "♣";
            case PICAS -> "♠";
        };
    }
}
