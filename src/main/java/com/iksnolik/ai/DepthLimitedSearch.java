package com. iksnolik.ai;

import com.iksnolik. game.*;

import java.util. List;

/**
 * Depth-limited Minimax with Alpha-Beta pruning.
 *
 * Böyük lövhələrdə (4×4, 5×5) bütün ağacı araşdırmaq qeyri-mümkündür.
 * Depth limit təyin edib, heuristic evaluation istifadə edirik.
 */
public class DepthLimitedSearch {

    private final GameEngine engine;
    private final Evaluator evaluator;
    private int nodesExplored;
    private int nodesPruned;

    public DepthLimitedSearch(GameEngine engine, int boardSize, int winLength) {
        this.engine = engine;
        this.evaluator = new Evaluator(engine, boardSize, winLength);
    }

    /**
     * Depth-limited search ilə ən yaxşı hərəkəti tapır
     *
     * @param board Cari vəziyyət
     * @param maxDepth Maksimum dərinlik
     * @return Optimal hərəkət
     */
    public Move findBestMove(Board board, int maxDepth) {
        nodesExplored = 0;
        nodesPruned = 0;

        Player currentPlayer = engine.player(board);
        List<Move> possibleMoves = engine.actions(board);

        if (possibleMoves.isEmpty()) {
            return null;
        }

        // Əvvəlcə dərhal qazanan hərəkət yoxla
        for (Move move : possibleMoves) {
            if (evaluator.isWinningMove(board, move, currentPlayer)) {
                return move; // Dərhal qazanırıq!
            }
        }

        // Rəqibin qazanmasını blokla
        for (Move move : possibleMoves) {
            if (evaluator. isBlockingMove(board, move, currentPlayer)) {
                // Hələ axtarışa davam et, amma bu prioritetdir
            }
        }

        Move bestMove = null;
        int bestValue = currentPlayer == Player.X ? Integer. MIN_VALUE : Integer.MAX_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (Move move : possibleMoves) {
            Board newBoard = engine.result(board, move);
            int moveValue = alphaBetaDepthLimited(newBoard, maxDepth - 1, alpha, beta, currentPlayer);

            if (currentPlayer == Player.X) {
                if (moveValue > bestValue) {
                    bestValue = moveValue;
                    bestMove = move;
                } else if (moveValue == bestValue && betterTieBreaker(move, bestMove)) {
                    bestMove = move;
                }
                alpha = Math.max(alpha, bestValue);
            } else {
                if (moveValue < bestValue) {
                    bestValue = moveValue;
                    bestMove = move;
                } else if (moveValue == bestValue && betterTieBreaker(move, bestMove)) {
                    bestMove = move;
                }
                beta = Math.min(beta, bestValue);
            }
        }

        return bestMove;
    }

    /**
     * Depth-limited Alpha-Beta search
     */
    private int alphaBetaDepthLimited(Board board, int depth, int alpha, int beta, Player maximizingPlayer) {
        nodesExplored++;

        // Terminal state və ya depth limit
        if (engine.terminal(board)) {
            return evaluator.evaluate(board);
        }

        if (depth <= 0) {
            // Depth limit - heuristic istifadə et
            return evaluator.evaluate(board);
        }

        Player currentPlayer = engine.player(board);
        List<Move> possibleMoves = engine.actions(board);

        if (currentPlayer == maximizingPlayer) {
            return maxValue(board, possibleMoves, depth, alpha, beta, maximizingPlayer);
        } else {
            return minValue(board, possibleMoves, depth, alpha, beta, maximizingPlayer);
        }
    }

    /**
     * Max value with depth limit
     */
    private int maxValue(Board board, List<Move> moves, int depth, int alpha, int beta, Player maximizingPlayer) {
        int maxEval = Integer.MIN_VALUE;

        for (Move move : moves) {
            Board newBoard = engine.result(board, move);
            int eval = alphaBetaDepthLimited(newBoard, depth - 1, alpha, beta, maximizingPlayer);
            maxEval = Math.max(maxEval, eval);
            alpha = Math.max(alpha, eval);

            if (beta <= alpha) {
                nodesPruned++;
                break;
            }
        }

        return maxEval;
    }

    /**
     * Min value with depth limit
     */
    private int minValue(Board board, List<Move> moves, int depth, int alpha, int beta, Player maximizingPlayer) {
        int minEval = Integer.MAX_VALUE;

        for (Move move : moves) {
            Board newBoard = engine.result(board, move);
            int eval = alphaBetaDepthLimited(newBoard, depth - 1, alpha, beta, maximizingPlayer);
            minEval = Math.min(minEval, eval);
            beta = Math.min(beta, eval);

            if (beta <= alpha) {
                nodesPruned++;
                break;
            }
        }

        return minEval;
    }

    private boolean betterTieBreaker(Move newMove, Move currentBest) {
        if (currentBest == null) return true;
        if (newMove.row() != currentBest.row()) {
            return newMove.row() < currentBest.row();
        }
        return newMove.col() < currentBest.col();
    }

    public int getNodesExplored() {
        return nodesExplored;
    }

    public int getNodesPruned() {
        return nodesPruned;
    }
}