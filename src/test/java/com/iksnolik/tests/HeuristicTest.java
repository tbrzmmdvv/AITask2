package com.iksnolik.tests;

import com.iksnolik.ai. DepthLimitedSearch;
import com.iksnolik. ai. Evaluator;
import com.iksnolik.game.*;
import org.junit.jupiter.api. Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Heuristic & Depth-Limited Testləri")
class HeuristicTest {

    @Test
    @DisplayName("Evaluator simmetrikdir (X və O üçün)")
    void testEvaluatorSymmetry() {
        GameEngine engine = new GameEngine();
        Evaluator evaluator = new Evaluator(engine, 3, 3);

        // X X _
        // _ _ _
        // _ _ _
        Board boardX = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(0, 1, Player.X);

        // O O _
        // _ _ _
        // _ _ _
        Board boardO = engine.initialState(3, 3)
                .makeMove(0, 0, Player.O)
                . makeMove(0, 1, Player.O);

        int scoreX = evaluator.evaluate(boardX);
        int scoreO = evaluator.evaluate(boardO);

        // O-nun scoreı X-in əksi olmalı
        assertThat(scoreO).isEqualTo(-scoreX);
    }

    @Test
    @DisplayName("Dərhal qazanan hərəkəti tapır")
    void testFindsWinningMove() {
        GameEngine engine = new GameEngine();
        Evaluator evaluator = new Evaluator(engine, 3, 3);

        // X X _
        // O O _
        // _ _ _
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player. X)
                .makeMove(1, 0, Player.O)
                .makeMove(0, 1, Player.X)
                .makeMove(1, 1, Player.O);

        Move winningMove = new Move(0, 2);

        assertThat(evaluator.isWinningMove(board, winningMove, Player.X)).isTrue();
    }

    @Test
    @DisplayName("Bloklanma hərəkətini aşkarlayır")
    void testFindsBlockingMove() {
        GameEngine engine = new GameEngine();
        Evaluator evaluator = new Evaluator(engine, 3, 3);

        // X _ _
        // O O _
        // _ _ _
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                . makeMove(1, 0, Player.O)
                .makeMove(2, 2, Player.X)
                . makeMove(1, 1, Player.O);

        Move blockingMove = new Move(1, 2);

        assertThat(evaluator.isBlockingMove(board, blockingMove, Player.X)).isTrue();
    }

    @Test
    @DisplayName("4×4 lövhədə depth-limited işləyir")
    void testDepthLimited4x4() {
        GameEngine engine = new GameEngine();
        DepthLimitedSearch dls = new DepthLimitedSearch(engine, 4, 3);

        Board board = engine.initialState(4, 3);

        Move move = dls.findBestMove(board, 4); // depth=4

        assertThat(move).isNotNull();
        assertThat(board.isValidPosition(move.row(), move.col())).isTrue();
    }

    @Test
    @DisplayName("5×5 lövhədə məntiqli oyun")
    void testDepthLimited5x5() {
        GameEngine engine = new GameEngine();
        DepthLimitedSearch dls = new DepthLimitedSearch(engine, 5, 4);

        Board board = engine.initialState(5, 4);

        // Bir neçə hərəkət
        for (int i = 0; i < 6 && !engine.terminal(board); i++) {
            Move move = dls. findBestMove(board, 3); // depth=3
            assertThat(move).isNotNull();
            board = engine.result(board, move);
        }

        System.out.println("5×5 board:\n" + board);
        System.out.println("Nodes: " + dls.getNodesExplored());
    }

    @Test
    @DisplayName("Depth limit performansı artırır")
    void testDepthLimitPerformance() {
        GameEngine engine = new GameEngine();
        DepthLimitedSearch dls = new DepthLimitedSearch(engine, 4, 3);

        Board board = engine.initialState(4, 3)
                .makeMove(1, 1, Player.X);

        long start = System.currentTimeMillis();
        Move move = dls. findBestMove(board, 4);
        long time = System.currentTimeMillis() - start;

        assertThat(move).isNotNull();
        assertThat(time).isLessThan(5000); // 5 saniyədən az

        System.out.println("4×4 depth=4: " + time + " ms");
        System.out.println("Nodes: " + dls.getNodesExplored());
    }
}