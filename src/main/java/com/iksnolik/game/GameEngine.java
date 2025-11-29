package com.iksnolik.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Tic-Tac-Toe oyun qaydalarını idarə edən engine.
 * Müəllimin tələb etdiyi 7 əsas funksiyanı ehtiva edir.
 */
public class GameEngine {

    /**
     * 1. initial_state - Yeni oyun lövhəsi yaradır
     *
     * @param m Lövhə ölçüsü (m×m)
     * @param k Qazanmaq üçün lazım olan sıra
     * @return Boş lövhə
     */
    public Board initialState(int m, int k) {
        return new Board(m, k);
    }

    /**
     * Overload - default 3×3, k=3
     */
    public Board initialState() {
        return initialState(3, 3);
    }

    /**
     * 2. player - Verilmiş board vəziyyətində hansı oyunçunun növbəsi olduğunu qaytarır
     *
     * X həmişə birinci başlayır.
     * Hərəkətlərin sayına görə növbə dəyişir.
     *
     * @param board Cari lövhə vəziyyəti
     * @return X və ya O (növbəti oyunçu)
     */
    public Player player(Board board) {
        int xCount = 0;
        int oCount = 0;

        // Lövhədəki X və O sayını hesabla
        for (int row = 0; row < board. getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Player cell = board.getCell(row, col);
                if (cell == Player.X) {
                    xCount++;
                } else if (cell == Player. O) {
                    oCount++;
                }
            }
        }

        // X birinci başlayır, sonra növbə ilə
        return xCount <= oCount ? Player.X : Player.O;
    }

    /**
     * 3. actions - Mümkün hərəkətlərin siyahısını qaytarır
     *
     * @param board Cari lövhə vəziyyəti
     * @return Boş xanaların koordinatları
     */
    public List<Move> actions(Board board) {
        List<Move> moves = new ArrayList<>();

        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                if (board.isEmpty(row, col)) {
                    moves.add(new Move(row, col));
                }
            }
        }

        return moves;
    }

    /**
     * 4. result - Verilmiş hərəkətdən sonra yeni board vəziyyətini qaytarır
     *
     * @param board Cari lövhə
     * @param move Hərəkət
     * @return Yeni lövhə vəziyyəti (immutable)
     */
    public Board result(Board board, Move move) {
        Player currentPlayer = player(board);
        return board.makeMove(move.row(), move.col(), currentPlayer);
    }

    /**
     * 5. winner - Oyunun qalibini qaytarır
     *
     * k-in-a-row yoxlanışı: üfüqi, şaquli, diaqonal
     *
     * @param board Lövhə vəziyyəti
     * @return X, O, və ya null (qalib yoxdur)
     */
    public Player winner(Board board) {
        int size = board.getSize();
        int k = board.getWinLength();

        // Üfüqi yoxlama (horizontal)
        for (int row = 0; row < size; row++) {
            for (int col = 0; col <= size - k; col++) {
                Player player = checkLine(board, row, col, 0, 1, k);
                if (player != null) return player;
            }
        }

        // Şaquli yoxlama (vertical)
        for (int row = 0; row <= size - k; row++) {
            for (int col = 0; col < size; col++) {
                Player player = checkLine(board, row, col, 1, 0, k);
                if (player != null) return player;
            }
        }

        // Diaqonal yoxlama (sol-yuxarıdan sağ-aşağı)
        for (int row = 0; row <= size - k; row++) {
            for (int col = 0; col <= size - k; col++) {
                Player player = checkLine(board, row, col, 1, 1, k);
                if (player != null) return player;
            }
        }

        // Diaqonal yoxlama (sağ-yuxarıdan sol-aşağı)
        for (int row = 0; row <= size - k; row++) {
            for (int col = k - 1; col < size; col++) {
                Player player = checkLine(board, row, col, 1, -1, k);
                if (player != null) return player;
            }
        }

        return null; // Qalib yoxdur
    }

    /**
     * Helper metod - Verilmiş istiqamətdə k-in-a-row yoxlayır
     *
     * @param board Lövhə
     * @param startRow Başlanğıc sətir
     * @param startCol Başlanğıc sütun
     * @param rowDir Sətir istiqaməti (0, 1, və ya -1)
     * @param colDir Sütun istiqaməti (0, 1, və ya -1)
     * @param k Neçə dənə lazım
     * @return Qalib oyunçu və ya null
     */
    private Player checkLine(Board board, int startRow, int startCol,
                             int rowDir, int colDir, int k) {
        Player first = board.getCell(startRow, startCol);
        if (first == null) return null;

        for (int i = 1; i < k; i++) {
            int row = startRow + i * rowDir;
            int col = startCol + i * colDir;

            if (board.getCell(row, col) != first) {
                return null;
            }
        }

        return first; // k-in-a-row tapıldı!
    }

    /**
     * 6. terminal - Oyun bitibmi yoxlayır
     *
     * Oyun bitir əgər:
     * - Qalib varsa
     * - Lövhə doludursa (bərabərə)
     *
     * @param board Lövhə vəziyyəti
     * @return true əgər oyun bitibsə
     */
    public boolean terminal(Board board) {
        return winner(board) != null || board.isFull();
    }

    /**
     * 7. utility - Terminal state üçün qiymət qaytarır
     *
     * Minimax üçün istifadə olunur:
     * +1 : X qazanır (Max)
     * -1 : O qazanır (Min)
     *  0 : Bərabərə
     * null : Oyun davam edir
     *
     * @param board Lövhə vəziyyəti
     * @return Utility qiyməti
     */
    public Integer utility(Board board) {
        Player winner = winner(board);

        if (winner == Player.X) {
            return 1;  // X qazandı (Max)
        } else if (winner == Player.O) {
            return -1; // O qazandı (Min)
        } else if (board.isFull()) {
            return 0;  // Bərabərə
        }

        return null; // Oyun davam edir
    }

    /**
     * Lövhəni konsola çap edir (debugging üçün)
     */
    public void printBoard(Board board) {
        System.out.println(board);
    }
}