package com. iksnolik.game;

import java.util.Arrays;
import java.util.Objects;

/**
 * Oyun lövhəsini təmsil edən immutable sinif.
 * m×m ölçülü lövhə, k-dənə-sıra qazanmaq şərti.
 *
 * Immutability - hər dəyişiklik yeni Board yaradır (Minimax üçün vacib!)
 */
public final class Board {
    private final int size;           // m (lövhə ölçüsü)
    private final int winLength;      // k (qazanmaq üçün neçə dənə lazım)
    private final Player[][] cells;   // Lövhə vəziyyəti

    /**
     * Boş lövhə yaradır
     * @param size Lövhə ölçüsü (m×m)
     * @param winLength Qazanmaq üçün lazım olan sıra (k)
     */
    public Board(int size, int winLength) {
        validateParameters(size, winLength);
        this.size = size;
        this.winLength = winLength;
        this.cells = new Player[size][size];
    }

    /**
     * Mövcud lövhədən yeni Board yaradır (immutability üçün)
     * @param size Lövhə ölçüsü
     * @param winLength Qazanmaq şərti
     * @param cells Mövcud lövhə vəziyyəti
     */
    private Board(int size, int winLength, Player[][] cells) {
        this.size = size;
        this.winLength = winLength;
        this.cells = deepCopy(cells);
    }

    /**
     * Parametrləri yoxlayır
     */
    private void validateParameters(int size, int winLength) {
        if (size < 3) {
            throw new IllegalArgumentException(
                    "Lövhə ölçüsü minimum 3 olmalıdır: " + size
            );
        }
        if (winLength < 3 || winLength > size) {
            throw new IllegalArgumentException(
                    String.format("Win length 3 ilə %d arasında olmalıdır: %d",
                            size, winLength)
            );
        }
    }

    /**
     * Lövhənin dərin kopyasını yaradır (immutability)
     */
    private Player[][] deepCopy(Player[][] original) {
        Player[][] copy = new Player[size][size];
        for (int i = 0; i < size; i++) {
            copy[i] = Arrays.copyOf(original[i], size);
        }
        return copy;
    }

    /**
     * Verilmiş koordinatda hərəkət edir və YENİ Board qaytarır
     * @param row Sətir (0-indexed)
     * @param col Sütun (0-indexed)
     * @param player Oyunçu
     * @return Yeni Board vəziyyəti
     */
    public Board makeMove(int row, int col, Player player) {
        validateMove(row, col);

        Player[][] newCells = deepCopy(this.cells);
        newCells[row][col] = player;

        return new Board(size, winLength, newCells);
    }

    /**
     * Hərəkətin düzgünlüyünü yoxlayır
     */
    private void validateMove(int row, int col) {
        if (! isValidPosition(row, col)) {
            throw new IllegalArgumentException(
                    String.format("Koordinat lövhədən kənardır: (%d, %d)", row, col)
            );
        }
        if (cells[row][col] != null) {
            throw new IllegalStateException(
                    String.format("Xana artıq doludur: (%d, %d)", row, col)
            );
        }
    }

    /**
     * Koordinatın lövhə daxilində olub-olmadığını yoxlayır
     */
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    /**
     * Xananın boş olub-olmadığını yoxlayır
     */
    public boolean isEmpty(int row, int col) {
        return isValidPosition(row, col) && cells[row][col] == null;
    }

    /**
     * Lövhənin tamamilə dolu olub-olmadığını yoxlayır
     */
    public boolean isFull() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (cells[row][col] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Verilmiş koordinatdakı oyunçunu qaytarır
     * @return Player və ya null (boş xana)
     */
    public Player getCell(int row, int col) {
        if (!isValidPosition(row, col)) {
            throw new IllegalArgumentException(
                    String.format("Koordinat səhvdir: (%d, %d)", row, col)
            );
        }
        return cells[row][col];
    }

    // Getters
    public int getSize() {
        return size;
    }

    public int getWinLength() {
        return winLength;
    }

    /**
     * Lövhəni string olaraq göstərir (debugging üçün)
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // Üst header (sütun nömrələri)
        sb.append("  ");
        for (int col = 0; col < size; col++) {
            sb.append(col).append(" ");
        }
        sb.append("\n");

        // Hər sətir
        for (int row = 0; row < size; row++) {
            sb.append(row).append(" ");
            for (int col = 0; col < size; col++) {
                Player player = cells[row][col];
                sb.append(player == null ? "·" : player.getSymbol());
                sb.append(" ");
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * İki Board-un bərabər olub-olmadığını yoxlayır
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Board other)) return false;

        return size == other.size
                && winLength == other. winLength
                && Arrays.deepEquals(cells, other.cells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(size, winLength, Arrays.deepHashCode(cells));
    }
}