package com.example.cincuentazo.model;

/** Excepción marcada: la carta jugada haría que la suma pase de 50. */
public class InvalidMoveException extends Exception {
    /** @param message descripción del error */
    public InvalidMoveException(String message) { super(message); }
}
