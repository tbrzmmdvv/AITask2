package com.iksnolik.game;

/**
 * Lövhədə hərəkət koordinatını təmsil edən immutable record.
 * Java 21-in record feature-indən istifadə edirik.
 */
public record Move(int row, int col) {

    /**
     * Compact constructor - validation
     */
    public Move {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException(
                    String.format("Koordinatlar mənfi ola bilməz: (%d, %d)", row, col)
            );
        }
    }

    @Override
    public String toString() {
        return String.format("(%d, %d)", row, col);
    }
}