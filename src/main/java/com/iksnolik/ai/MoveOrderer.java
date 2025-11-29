package com.iksnolik.ai;

import com.iksnolik.game.*;

import java.util. ArrayList;
import java.util. Comparator;
import java.util.List;

/**
 * Move ordering strategiyası - Alpha-Beta pruning-i daha effektiv edir.
 *
 * Əsas Prinsip:
 * Daha perspektivli hərəkətləri əvvəl yoxlamaq Alpha-Beta-nın
 * daha çox branch kəsməsinə səbəb olur.
 *
 * Strategiyalar:
 * 1. Dərhal qazanan hərəkətlər ən əvvəl
 * 2. Rəqibi bloklayan hərəkətlər
 * 3. Mərkəz və künc nöqtələri
 * 4. Shallow evaluation (1 depth əvvəlcədən qiymətləndirmə)
 */
public class MoveOrderer {

    private final GameEngine engine;
    private final Evaluator evaluator;
    private final int boardSize;

    public MoveOrderer(GameEngine engine, Evaluator evaluator, int boardSize) {
        this. engine = engine;
        this. evaluator = evaluator;
        this.boardSize = boardSize;
    }

    /**
     * Hərəkətləri prioritetə görə sıralayır
     *
     * @param board Cari vəziyyət
     * @param moves Sıralanmalı hərəkətlər
     * @param player Cari oyunçu
     * @return Sıralanmış hərəkətlər (ən yaxşıdan pis-ə)
     */
    public List<Move> orderMoves(Board board, List<Move> moves, Player player) {
        if (moves.size() <= 1) {
            return moves;
        }

        List<ScoredMove> scoredMoves = new ArrayList<>();

        for (Move move : moves) {
            int priority = calculateMovePriority(board, move, player);
            scoredMoves.add(new ScoredMove(move, priority));
        }

        // Yüksək prioritetdən aşağıya sırala
        scoredMoves.sort(Comparator.comparingInt(ScoredMove::score). reversed());

        return scoredMoves.stream()
                .map(ScoredMove::move)
                .toList();
    }

    /**
     * Hərəkətin prioritetini hesablayır
     */
    private int calculateMovePriority(Board board, Move move, Player player) {
        int priority = 0;

        // 1. Dərhal qazanan hərəkət (ən yüksək prioritet!)
        if (evaluator.isWinningMove(board, move, player)) {
            return 1000000;
        }

        // 2. Rəqibi bloklayan hərəkət
        if (evaluator.isBlockingMove(board, move, player)) {
            priority += 100000;
        }

        // 3. Mərkəz kontrolu
        priority += centerControlScore(move);

        // 4.  Künc prioriteti
        priority += cornerScore(move);

        // 5. Shallow evaluation (hərəkətdən sonra vəziyyət)
        priority += shallowEvaluation(board, move, player);

        return priority;
    }

    /**
     * Mərkəz nöqtələrinə daha yüksək prioritet
     */
    private int centerControlScore(Move move) {
        int center = boardSize / 2;
        int rowDist = Math.abs(move.row() - center);
        int colDist = Math.abs(move.col() - center);
        int totalDist = rowDist + colDist;

        // Mərkəzə yaxın = yüksək score
        return (boardSize - totalDist) * 100;
    }

    /**
     * Künc nöqtələrinə prioritet (strategik)
     */
    private int cornerScore(Move move) {
        boolean isCorner = (move.row() == 0 || move.row() == boardSize - 1) &&
                (move.col() == 0 || move.col() == boardSize - 1);

        return isCorner ? 500 : 0;
    }

    /**
     * Shallow evaluation - 1 dərinlikdə heuristic yoxlama
     * Bu hərəkətdən sonra vəziyyət nə qədər yaxşıdır?
     */
    private int shallowEvaluation(Board board, Move move, Player player) {
        try {
            Board newBoard = board.makeMove(move.row(), move.col(), player);
            int eval = evaluator.evaluate(newBoard);

            // X üçün pozitiv, O üçün neqativ normalize et
            return player == Player.X ? eval : -eval;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Sadə strategiya - yalnız pozisiya əsaslı (heuristic yox)
     * Daha sürətli, amma daha az effektiv
     */
    public List<Move> orderMovesSimple(List<Move> moves) {
        List<ScoredMove> scoredMoves = new ArrayList<>();

        for (Move move : moves) {
            int priority = centerControlScore(move) + cornerScore(move);
            scoredMoves.add(new ScoredMove(move, priority));
        }

        scoredMoves.sort(Comparator.comparingInt(ScoredMove::score).reversed());

        return scoredMoves.stream()
                .map(ScoredMove::move)
                .toList();
    }

    /**
     * Helper record - hərəkət + score
     */
    private record ScoredMove(Move move, int score) {}
}
