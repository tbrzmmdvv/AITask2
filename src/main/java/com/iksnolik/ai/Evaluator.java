package com.iksnolik.ai;

import com.iksnolik.game.*;

/**
 * Board vəziyyətini qiymətləndirən heuristic evaluator.
 *
 * Böyük lövhələrdə (4×4, 5×5) terminal state-ə qədər getmək çox vaxt aparır.
 * Ona görə intermediate state-ləri qiymətləndirən heuristic lazımdır.
 *
 * Heuristic Strategiyası:
 * - Açıq sıralar (open lines) - hər iki tərəfi bloklanmamış
 * - Potensial qazanma imkanları
 * - Mərkəz kontrolu
 * - Simmetrik qiymətləndirmə (X üçün pozitiv, O üçün neqativ)
 */
public class Evaluator {

    private final GameEngine engine;
    private final int size;
    private final int winLength;

    // Weights (çəkilər)
    private static final int WIN_SCORE = 10000;
    private static final int LOSS_SCORE = -10000;
    private static final int[] LINE_SCORES = {
            0,      // 0-in-a-row
            10,     // 1-in-a-row
            100,    // 2-in-a-row
            1000,   // 3-in-a-row
            10000   // 4-in-a-row (və ya k-1)
    };

    public Evaluator(GameEngine engine, int size, int winLength) {
        this.engine = engine;
        this.size = size;
        this.winLength = winLength;
    }

    /**
     * Board vəziyyətini qiymətləndirir
     *
     * @param board Qiymətləndirilməli board
     * @return Pozitiv (X üçün yaxşı), Neqativ (O üçün yaxşı), 0 (bərabər)
     */
    public int evaluate(Board board) {
        // Terminal state-də utility istifadə et
        if (engine.terminal(board)) {
            Integer utility = engine.utility(board);
            if (utility != null) {
                return utility == 1 ? WIN_SCORE : (utility == -1 ? LOSS_SCORE : 0);
            }
        }

        int score = 0;

        // Üfüqi sıralar
        score += evaluateLines(board, 0, 1);

        // Şaquli sıralar
        score += evaluateLines(board, 1, 0);

        // Diaqonal (sol-yuxarı → sağ-aşağı)
        score += evaluateLines(board, 1, 1);

        // Diaqonal (sağ-yuxarı → sol-aşağı)
        score += evaluateLines(board, 1, -1);

        // Mərkəz kontrolu
        score += evaluateCenterControl(board);

        return score;
    }

    /**
     * Verilmiş istiqamətdə bütün sıraları qiymətləndirir
     */
    private int evaluateLines(Board board, int rowDir, int colDir) {
        int totalScore = 0;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                // Bu nöqtədən başlayaraq winLength uzunluğunda segment yoxla
                if (canFormLine(row, col, rowDir, colDir)) {
                    totalScore += evaluateLine(board, row, col, rowDir, colDir);
                }
            }
        }

        return totalScore;
    }

    /**
     * Verilmiş nöqtədən sıra yarana bilərmi?
     */
    private boolean canFormLine(int startRow, int startCol, int rowDir, int colDir) {
        int endRow = startRow + (winLength - 1) * rowDir;
        int endCol = startCol + (winLength - 1) * colDir;

        return endRow >= 0 && endRow < size && endCol >= 0 && endCol < size;
    }

    /**
     * Bir sıranı qiymətləndirir
     */
    private int evaluateLine(Board board, int startRow, int startCol, int rowDir, int colDir) {
        int xCount = 0;
        int oCount = 0;
        int emptyCount = 0;

        for (int i = 0; i < winLength; i++) {
            int row = startRow + i * rowDir;
            int col = startCol + i * colDir;

            Player player = board.getCell(row, col);

            if (player == Player.X) {
                xCount++;
            } else if (player == Player.O) {
                oCount++;
            } else {
                emptyCount++;
            }
        }

        // Əgər hər iki oyunçu varsa, bu sıra faydasızdır
        if (xCount > 0 && oCount > 0) {
            return 0;
        }

        // Yalnız X varsa - pozitiv score
        if (xCount > 0 && oCount == 0) {
            return getLineScore(xCount, emptyCount);
        }

        // Yalnız O varsa - neqativ score
        if (oCount > 0 && xCount == 0) {
            return -getLineScore(oCount, emptyCount);
        }

        return 0; // Boş sıra
    }

    /**
     * Sıranın scorunu hesablayır
     */
    private int getLineScore(int count, int emptyCount) {
        // Açıq sıra (hər iki tərəfi açıq) daha dəyərlidir
        int baseScore = count < LINE_SCORES.length ? LINE_SCORES[count] : LINE_SCORES[LINE_SCORES.length - 1];

        // Boş yer çoxdursa, daha çox potensial
        if (emptyCount > 0) {
            baseScore += emptyCount * 5;
        }

        return baseScore;
    }

    /**
     * Mərkəz kontrolunu qiymətləndirir
     * Mərkəz strategik cəhətdən daha vacibdir
     */
    private int evaluateCenterControl(Board board) {
        int score = 0;
        int center = size / 2;

        // Mərkəz nöqtə
        Player centerPlayer = board.getCell(center, center);
        if (centerPlayer == Player.X) {
            score += 30;
        } else if (centerPlayer == Player.O) {
            score -= 30;
        }

        // Mərkəzə yaxın nöqtələr
        int[][] nearCenter = {
                {center - 1, center - 1}, {center - 1, center}, {center - 1, center + 1},
                {center, center - 1},                           {center, center + 1},
                {center + 1, center - 1}, {center + 1, center}, {center + 1, center + 1}
        };

        for (int[] pos : nearCenter) {
            if (board.isValidPosition(pos[0], pos[1])) {
                Player player = board.getCell(pos[0], pos[1]);
                if (player == Player.X) {
                    score += 10;
                } else if (player == Player.O) {
                    score -= 10;
                }
            }
        }

        return score;
    }

    /**
     * Dərhal qazanma və ya bloklanma hərəkətini yoxlayır
     *
     * @param board Cari vəziyyət
     * @param move Yoxlanmalı hərəkət
     * @param player Oyunçu
     * @return true əgər bu hərəkət dərhal qazandırır və ya blok edirsə
     */
    public boolean isWinningMove(Board board, Move move, Player player) {
        Board newBoard = board.makeMove(move. row(), move.col(), player);
        return engine.winner(newBoard) == player;
    }

    /**
     * Rəqibin qazanma hərəkətini bloklamaq lazımdırmı?
     */
    public boolean isBlockingMove(Board board, Move move, Player player) {
        Player opponent = player. opponent();
        Board newBoard = board.makeMove(move.row(), move.col(), opponent);
        return engine.winner(newBoard) == opponent;
    }
}