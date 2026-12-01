package com.example.cincuentazo.model;

/** Excepción no marcada: no quedan cartas para tomar. */
public class EmptyDeckException extends RuntimeException {
    /** @param message descripción del error */
    public EmptyDeckException(String message) { super(message); }
}
