package com.iksnolik.ai;

import com.iksnolik.game.*;

import java.util.List;

/**
 * Minimax with Alpha-Beta Pruning + Move Ordering
 */
public class AlphaBeta {

    private final GameEngine engine;
    private int nodesExplored;
    private int nodesPruned;
    private MoveOrderer moveOrderer; // YENİ!
    private boolean useMoveOrdering; // YENİ!

    public AlphaBeta(GameEngine engine) {
        this.engine = engine;
        this.useMoveOrdering = false;
    }

    /**
     * Move ordering aktivləşdir
     */
    public void enableMoveOrdering(int boardSize, int winLength) {
        Evaluator evaluator = new Evaluator(engine, boardSize, winLength);
        this.moveOrderer = new MoveOrderer(engine, evaluator, boardSize);
        this.useMoveOrdering = true;
    }

    /**
     * Move ordering söndür
     */
    public void disableMoveOrdering() {
        this.useMoveOrdering = false;
    }

    /**
     * Alpha-Beta ilə ən yaxşı hərəkəti tapır
     */
    public Move findBestMove(Board board) {
        nodesExplored = 0;
        nodesPruned = 0;

        Player currentPlayer = engine.player(board);
        List<Move> possibleMoves = engine.actions(board);

        if (possibleMoves.isEmpty()) {
            return null;
        }

        // YENİ: Move ordering tətbiq et
        if (useMoveOrdering && moveOrderer != null) {
            possibleMoves = moveOrderer. orderMoves(board, possibleMoves, currentPlayer);
        }

        Move bestMove = null;
        int bestValue = currentPlayer == Player.X ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (Move move : possibleMoves) {
            Board newBoard = engine.result(board, move);
            int moveValue = alphaBeta(newBoard, alpha, beta, currentPlayer);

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
     * Rekursiv Alpha-Beta
     */
    private int alphaBeta(Board board, int alpha, int beta, Player maximizingPlayer) {
        nodesExplored++;

        if (engine.terminal(board)) {
            return engine.utility(board);
        }

        Player currentPlayer = engine.player(board);
        List<Move> possibleMoves = engine.actions(board);

        // YENİ: Rekursiyada da move ordering
        if (useMoveOrdering && moveOrderer != null) {
            possibleMoves = moveOrderer.orderMoves(board, possibleMoves, currentPlayer);
        }

        if (currentPlayer == maximizingPlayer) {
            return maxValue(board, possibleMoves, alpha, beta, maximizingPlayer);
        } else {
            return minValue(board, possibleMoves, alpha, beta, maximizingPlayer);
        }
    }

    private int maxValue(Board board, List<Move> moves, int alpha, int beta, Player maximizingPlayer) {
        int maxEval = Integer.MIN_VALUE;

        for (Move move : moves) {
            Board newBoard = engine.result(board, move);
            int eval = alphaBeta(newBoard, alpha, beta, maximizingPlayer);
            maxEval = Math.max(maxEval, eval);
            alpha = Math.max(alpha, eval);

            if (beta <= alpha) {
                nodesPruned++;
                break;
            }
        }

        return maxEval;
    }

    private int minValue(Board board, List<Move> moves, int alpha, int beta, Player maximizingPlayer) {
        int minEval = Integer. MAX_VALUE;

        for (Move move : moves) {
            Board newBoard = engine. result(board, move);
            int eval = alphaBeta(newBoard, alpha, beta, maximizingPlayer);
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

    public void resetStats() {
        nodesExplored = 0;
        nodesPruned = 0;
    }

    public double getPruningEfficiency() {
        if (nodesExplored == 0) return 0.0;
        return (nodesPruned * 100.0) / nodesExplored;
    }
}