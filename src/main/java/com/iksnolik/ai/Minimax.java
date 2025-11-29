package com.iksnolik.ai;

import com.iksnolik.game.*;

import java.util.List;

/**
 * Sadə Minimax alqoritmi.
 * 3×3 lövhə üçün optimal - bütün ağacı araşdırır.
 *
 * Minimax Prinsipi:
 * - Max oyunçu (X) maksimum qiyməti seçir
 * - Min oyunçu (O) minimum qiyməti seçir
 * - Rekursiv olaraq terminal state-ə qədər gedir
 */
public class Minimax {

    private final GameEngine engine;
    private int nodesExplored; // Statistika üçün

    public Minimax(GameEngine engine) {
        this.engine = engine;
    }

    /**
     * Verilmiş board vəziyyəti üçün ən yaxşı hərəkəti tapır
     *
     * @param board Cari lövhə vəziyyəti
     * @return Optimal hərəkət
     */
    public Move findBestMove(Board board) {
        nodesExplored = 0;
        Player currentPlayer = engine.player(board);

        List<Move> possibleMoves = engine.actions(board);

        if (possibleMoves.isEmpty()) {
            return null; // Oyun bitib
        }

        Move bestMove = null;
        int bestValue = currentPlayer == Player.X ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        // Hər mümkün hərəkəti yoxla
        for (Move move : possibleMoves) {
            Board newBoard = engine.result(board, move);
            int moveValue = minimax(newBoard, currentPlayer);

            // Max (X) maksimum axtarır, Min (O) minimum
            if (currentPlayer == Player. X) {
                if (moveValue > bestValue) {
                    bestValue = moveValue;
                    bestMove = move;
                } else if (moveValue == bestValue && betterTieBreaker(move, bestMove)) {
                    // Deterministic tie-breaking (leksikografik)
                    bestMove = move;
                }
            } else { // Player.O
                if (moveValue < bestValue) {
                    bestValue = moveValue;
                    bestMove = move;
                } else if (moveValue == bestValue && betterTieBreaker(move, bestMove)) {
                    bestMove = move;
                }
            }
        }

        return bestMove;
    }

    /**
     * Rekursiv Minimax alqoritmi
     *
     * @param board Cari vəziyyət
     * @param maximizingPlayer Kim üçün optimize edirik (X və ya O)
     * @return Board vəziyyətinin qiyməti
     */
    private int minimax(Board board, Player maximizingPlayer) {
        nodesExplored++;

        // Terminal state - utility qaytar
        if (engine.terminal(board)) {
            return engine.utility(board);
        }

        Player currentPlayer = engine.player(board);
        List<Move> possibleMoves = engine.actions(board);

        if (currentPlayer == maximizingPlayer) {
            // Maximizing player - ən böyük qiyməti seç
            return maxValue(board, possibleMoves, maximizingPlayer);
        } else {
            // Minimizing player - ən kiçik qiyməti seç
            return minValue(board, possibleMoves, maximizingPlayer);
        }
    }

    /**
     * Max qiymət hesablayır (X üçün)
     */
    private int maxValue(Board board, List<Move> moves, Player maximizingPlayer) {
        int maxEval = Integer.MIN_VALUE;

        for (Move move : moves) {
            Board newBoard = engine.result(board, move);
            int eval = minimax(newBoard, maximizingPlayer);
            maxEval = Math.max(maxEval, eval);
        }

        return maxEval;
    }

    /**
     * Min qiymət hesablayır (O üçün)
     */
    private int minValue(Board board, List<Move> moves, Player maximizingPlayer) {
        int minEval = Integer.MAX_VALUE;

        for (Move move : moves) {
            Board newBoard = engine.result(board, move);
            int eval = minimax(newBoard, maximizingPlayer);
            minEval = Math.min(minEval, eval);
        }

        return minEval;
    }

    /**
     * Deterministic tie-breaking - eyni qiymətli hərəkətlər üçün
     * Leksikografik sıralama (row, col)
     *
     * @param newMove Yeni hərəkət
     * @param currentBest Cari ən yaxşı
     * @return true əgər newMove daha yaxşıdırsa
     */
    private boolean betterTieBreaker(Move newMove, Move currentBest) {
        if (currentBest == null) return true;

        // Əvvəlcə row-a görə, sonra col-a görə
        if (newMove.row() != currentBest.row()) {
            return newMove.row() < currentBest.row();
        }
        return newMove.col() < currentBest.col();
    }

    /**
     * Neçə node araşdırıldığını qaytarır (statistika)
     */
    public int getNodesExplored() {
        return nodesExplored;
    }

    /**
     * Statistikanı sıfırla
     */
    public void resetStats() {
        nodesExplored = 0;
    }
}
