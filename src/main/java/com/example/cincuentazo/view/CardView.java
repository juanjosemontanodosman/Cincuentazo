package com.example.cincuentazo.view;


import com.example.cincuentazo.model.Card;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Dibuja una carta de poker usando figuras 2D de JavaFX (Rectangle y Text).
 * <p>Boca arriba muestra el simbolo y el palo; boca abajo muestra el reverso azul.
 * Las cartas boca abajo son un poco mas pequenas para que quepan las manos de 3 maquinas.</p>
 */
public class CardView extends StackPane {

    /** Ancho de una carta boca arriba. */
    private static final double FRONT_WIDTH = 70;
    /** Alto de una carta boca arriba. */
    private static final double FRONT_HEIGHT = 100;
    /** Ancho de una carta boca abajo. */
    private static final double BACK_WIDTH = 55;
    /** Alto de una carta boca abajo. */
    private static final double BACK_HEIGHT = 80;

    /**
     * Crea el dibujo de una carta.
     *
     * @param card   carta a dibujar (puede ser null si va boca abajo)
     * @param faceUp true para mostrarla boca arriba, false para boca abajo
     */
    public CardView(Card card, boolean faceUp) {
        getStyleClass().add("card-view");
        if (faceUp && card != null) {
            drawFront(card);
        } else {
            drawBack();
        }
    }

    /**
     * Dibuja la cara de la carta: simbolo en dos esquinas y el palo grande en el centro.
     *
     * @param card carta a dibujar
     */
    private void drawFront(Card card) {
        Rectangle base = createBase(FRONT_WIDTH, FRONT_HEIGHT);
        base.setFill(Color.WHITE);

        Color color = isRed(card.getSuit()) ? Color.web("#c62828") : Color.web("#212121");
        String suit = suitSymbol(card.getSuit());

        Text topCorner = new Text(card.getSymbol() + suit);
        topCorner.setFont(Font.font("System", FontWeight.BOLD, 14));
        topCorner.setFill(color);
        StackPane.setAlignment(topCorner, Pos.TOP_LEFT);
        StackPane.setMargin(topCorner, new Insets(6, 0, 0, 7));

        Text center = new Text(suit);
        center.setFont(Font.font(36));
        center.setFill(color);

        Text bottomCorner = new Text(card.getSymbol() + suit);
        bottomCorner.setFont(Font.font("System", FontWeight.BOLD, 14));
        bottomCorner.setFill(color);
        bottomCorner.setRotate(180);
        StackPane.setAlignment(bottomCorner, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(bottomCorner, new Insets(0, 7, 6, 0));

        getChildren().addAll(base, topCorner, center, bottomCorner);
    }

    /** Dibuja el reverso: fondo azul con un marco dorado por dentro. */
    private void drawBack() {
        Rectangle base = createBase(BACK_WIDTH, BACK_HEIGHT);
        base.setFill(Color.web("#1a3d7c"));

        Rectangle frame = new Rectangle(BACK_WIDTH - 12, BACK_HEIGHT - 12);
        frame.setArcWidth(8);
        frame.setArcHeight(8);
        frame.setFill(Color.TRANSPARENT);
        frame.setStroke(Color.web("#f5d76e"));
        frame.setStrokeWidth(1.5);

        getChildren().addAll(base, frame);
    }

    /**
     * Crea el rectangulo con esquinas redondeadas que forma la carta.
     *
     * @param width  ancho
     * @param height alto
     * @return el rectangulo base
     */
    private Rectangle createBase(double width, double height) {
        Rectangle base = new Rectangle(width, height);
        base.setArcWidth(12);
        base.setArcHeight(12);
        base.setStroke(Color.web("#333333"));
        return base;
    }

    /**
     * @param suit palo de la carta
     * @return true si el palo es rojo (corazones o diamantes)
     */
    private static boolean isRed(Card.Suit suit) {
        return suit == Card.Suit.CORAZONES || suit == Card.Suit.DIAMANTES;
    }

    /**
     * @param suit palo de la carta
     * @return el simbolo del palo para dibujarlo
     */
    private static String suitSymbol(Card.Suit suit) {
        return switch (suit) {
            case CORAZONES -> "♥";
            case DIAMANTES -> "♦";
            case TREBOLES -> "♣";
            case PICAS -> "♠";
        };
    }
}
