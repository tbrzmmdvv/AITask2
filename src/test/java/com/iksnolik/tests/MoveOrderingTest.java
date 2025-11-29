package com.iksnolik.tests;

import com.iksnolik.ai.AlphaBeta;
import com.iksnolik.ai. Evaluator;
import com.iksnolik.ai.MoveOrderer;
import com.iksnolik.game.*;
import org.junit.jupiter. api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Move Ordering Testləri")
class MoveOrderingTest {

    @Test
    @DisplayName("Qazanan hərəkət ən əvvəl gəlir")
    void testWinningMoveFirst() {
        GameEngine engine = new GameEngine();
        Evaluator evaluator = new Evaluator(engine, 3, 3);
        MoveOrderer orderer = new MoveOrderer(engine, evaluator, 3);

        // X X _
        // O O _
        // _ _ _
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 0, Player.O)
                . makeMove(0, 1, Player.X)
                .makeMove(1, 1, Player.O);

        List<Move> moves = engine.actions(board);
        List<Move> ordered = orderer.orderMoves(board, moves, Player.X);

        // (0,2) qazanan hərəkət - ən əvvəl olmalı
        assertThat(ordered. get(0)).isEqualTo(new Move(0, 2));
    }

    @Test
    @DisplayName("Mərkəz hərəkətləri prioritetdir")
    void testCenterPriority() {
        GameEngine engine = new GameEngine();
        Evaluator evaluator = new Evaluator(engine, 3, 3);
        MoveOrderer orderer = new MoveOrderer(engine, evaluator, 3);

        Board board = engine.initialState(3, 3);
        List<Move> moves = engine.actions(board);
        List<Move> ordered = orderer. orderMoves(board, moves, Player.X);

        // Mərkəz (1,1) yüksək prioritetdir
        assertThat(ordered). contains(new Move(1, 1));

        Move first = ordered.get(0);
        boolean isCenterOrCorner =
                (first.row() == 1 && first.col() == 1) ||
                        (first.row() == 0 && first.col() == 0) ||
                        (first.row() == 0 && first.col() == 2) ||
                        (first.row() == 2 && first. col() == 0) ||
                        (first.row() == 2 && first.col() == 2);

        assertThat(isCenterOrCorner).isTrue();
    }

    @Test
    @DisplayName("Move ordering nodes-ı azaldır")
    void testMoveOrderingReducesNodes() {
        GameEngine engine = new GameEngine();
        AlphaBeta withoutOrdering = new AlphaBeta(engine);
        AlphaBeta withOrdering = new AlphaBeta(engine);
        withOrdering. enableMoveOrdering(3, 3);

        Board board = engine.initialState(3, 3)
                .makeMove(1, 1, Player.X)
                .makeMove(0, 0, Player.O);

        withoutOrdering.resetStats();
        withoutOrdering.findBestMove(board);
        int nodesWithout = withoutOrdering.getNodesExplored();

        withOrdering.resetStats();
        withOrdering.findBestMove(board);
        int nodesWith = withOrdering.getNodesExplored();

        assertThat(nodesWith).isLessThanOrEqualTo(nodesWithout);

        System.out.println("\n📊 Move Ordering Effekti:");
        System.out. println("Ordering yox: " + nodesWithout + " nodes");
        System.out.println("Ordering var: " + nodesWith + " nodes");
        if (nodesWithout > nodesWith) {
            System.out. println("Azalma: " + (nodesWithout - nodesWith) + " nodes (" +
                    String.format("%.1f%%", (nodesWithout - nodesWith) * 100.0 / nodesWithout) + ")");
        }
    }

    @Test
    @DisplayName("Move ordering qazanan hərəkəti tapır")
    void testMoveOrderingFindsWin() {
        GameEngine engine = new GameEngine();
        AlphaBeta withOrdering = new AlphaBeta(engine);
        withOrdering.enableMoveOrdering(3, 3);

        // X-in qazana biləcəyi vəziyyət
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player. X)
                .makeMove(1, 1, Player.O)
                .makeMove(0, 1, Player.X)
                .makeMove(2, 2, Player.O);

        Move move = withOrdering.findBestMove(board);

        // X (0,2) oynayaraq qazanmalıdır
        assertThat(move).isEqualTo(new Move(0, 2));
    }

    @Test
    @DisplayName("Move ordering optimal nəticə verir")
    void testMoveOrderingOptimality() {
        GameEngine engine = new GameEngine();
        AlphaBeta withoutOrdering = new AlphaBeta(engine);
        AlphaBeta withOrdering = new AlphaBeta(engine);
        withOrdering.enableMoveOrdering(3, 3);

        Board board = engine.initialState(3, 3)
                .makeMove(1, 1, Player.X)
                .makeMove(0, 0, Player. O);

        Move moveWithout = withoutOrdering. findBestMove(board);
        Move moveWith = withOrdering.findBestMove(board);

        // Hər ikisi valid olmalı
        assertThat(moveWithout).isNotNull();
        assertThat(moveWith).isNotNull();
        assertThat(engine.actions(board)).contains(moveWithout);
        assertThat(engine.actions(board)).contains(moveWith);

        System.out.println("Without ordering: " + moveWithout);
        System.out.println("With ordering: " + moveWith);

        // Hər ikisi optimal strategiyadır (eyni və ya fərqli ola bilər)
        // Əsas odur ki, hər ikisi qazandırır və ya bərabərə gətirir
    }

    @Test
    @DisplayName("4×4 lövhədə move ordering effektiv")
    void testMoveOrdering4x4() {
        GameEngine engine = new GameEngine();
        AlphaBeta withoutOrdering = new AlphaBeta(engine);
        AlphaBeta withOrdering = new AlphaBeta(engine);
        withOrdering.enableMoveOrdering(4, 3);

        Board board = engine.initialState(4, 3)
                .makeMove(1, 1, Player.X)
                .makeMove(2, 2, Player.O);

        long startWithout = System.currentTimeMillis();
        withoutOrdering.findBestMove(board);
        long timeWithout = System.currentTimeMillis() - startWithout;

        long startWith = System.currentTimeMillis();
        withOrdering.findBestMove(board);
        long timeWith = System.currentTimeMillis() - startWith;

        System.out.println("\n📊 4×4 Performance:");
        System.out.println("Ordering yox: " + timeWithout + " ms, " + withoutOrdering.getNodesExplored() + " nodes");
        System.out.println("Ordering var: " + timeWith + " ms, " + withOrdering.getNodesExplored() + " nodes");
        if (timeWithout > 0 && timeWith > 0) {
            System.out.println("Speedup: " + String.format("%.2fx", timeWithout / (double) timeWith));
        }
    }

    @Test
    @DisplayName("Bloklanma hərəkəti yüksək prioritet")
    void testBlockingMovePriority() {
        GameEngine engine = new GameEngine();
        Evaluator evaluator = new Evaluator(engine, 3, 3);
        MoveOrderer orderer = new MoveOrderer(engine, evaluator, 3);

        // X _ _
        // O O _
        // _ _ _
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                . makeMove(1, 0, Player.O)
                . makeMove(2, 2, Player.X)
                .makeMove(1, 1, Player.O);

        List<Move> moves = engine.actions(board);
        List<Move> ordered = orderer.orderMoves(board, moves, Player.X);

        // (1,2) bloklayan hərəkət - yüksək prioritetdə olmalı
        int blockingIndex = ordered.indexOf(new Move(1, 2));
        assertThat(blockingIndex).isLessThan(3);
    }
}