package com.iksnolik.game;

/**
 * Oyunçu növlərini təmsil edən enum.
 * X - maksimizasiya edən oyunçu (AI kontekstində Max)
 * O - minimizasiya edən oyunçu (AI kontekstində Min)
 */
public enum Player {
    X('X'),
    O('O');

    private final char symbol;

    /**
     * Player enum konstruktoru
     * @param symbol Oyunçunun simvolu
     */
    Player(char symbol) {
        this.symbol = symbol;
    }

    /**
     * Oyunçunun simvolunu qaytarır
     * @return 'X' və ya 'O'
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Rəqib oyunçunu qaytarır
     * @return X-in rəqibi O, O-nun rəqibi X
     */
    public Player opponent() {
        return this == X ? O : X;
    }

    /**
     * Simvoldan Player yaradır
     * @param symbol 'X' və ya 'O'
     * @return Müvafiq Player
     * @throws IllegalArgumentException əgər simvol düzgün deyilsə
     */
    public static Player fromSymbol(char symbol) {
        return switch (Character.toUpperCase(symbol)) {
            case 'X' -> X;
            case 'O' -> O;
            default -> throw new IllegalArgumentException(
                    "Yalnız 'X' və ya 'O' simvolları məqbuldur: " + symbol
            );
        };
    }

    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}