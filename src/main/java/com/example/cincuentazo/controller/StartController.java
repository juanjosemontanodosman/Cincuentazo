package com.example.cincuentazo.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Controlador de la pantalla de inicio: lee cuántas máquinas se eligieron
 * y abre la pantalla del juego.
 *
 * <p>fx:id que debe tener el FXML: machinesCombo (ComboBox) y playButton (Button),
 * con onAction="#onPlay" en el botón.</p>
 */
public class StartController {

    /** Ruta del FXML del juego (ajustar al nombre real que use Anthony). */
    private static final String GAME_VIEW = "/com/example/cincuentazo/game-view.fxml";

    @FXML private ComboBox<Integer> machinesCombo;
    @FXML private Button playButton;

    /** Llena el selector con 1, 2 y 3 máquinas. */
    @FXML
    public void initialize() {
        machinesCombo.getItems().addAll(1, 2, 3);
        machinesCombo.setValue(1);
    }

    @FXML
    private void onPlay() {
        int machines = machinesCombo.getValue();
        try {
            URL location = getClass().getResource(GAME_VIEW);
            if (location == null) {
                throw new IOException("No se encontró " + GAME_VIEW);
            }
            FXMLLoader loader = new FXMLLoader(location);
            Parent root = loader.load();
            GameController game = loader.getController();
            game.startGame(machines);

            Stage stage = (Stage) playButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setOnCloseRequest(e -> game.shutdown());
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "No se pudo abrir el juego: " + e.getMessage()).showAndWait();
        }
    }
}
