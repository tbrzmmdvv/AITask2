package com.iksnolik.tests;

import com. iksnolik.ai.AlphaBeta;
import com. iksnolik.ai. Minimax;
import com.iksnolik.game.*;
import org.junit.jupiter.api. Test;
import org.junit.jupiter.api.DisplayName;
import org. junit.jupiter.api.BeforeEach;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Minimax & Alpha-Beta Testləri")
class MinimaxTest {

    private GameEngine engine;
    private Minimax minimax;
    private AlphaBeta alphaBeta;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
        minimax = new Minimax(engine);
        alphaBeta = new AlphaBeta(engine);
    }

    @Test
    @DisplayName("Minimax dərhal qazanan hərəkəti seçir")
    void testMinimaxFindsWinningMove() {
        // X X _
        // O O _
        // _ _ _
        // X (0,2) oynayaraq qazanmalıdır
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 0, Player.O)
                . makeMove(0, 1, Player.X)
                .makeMove(1, 1, Player.O);

        Move bestMove = minimax.findBestMove(board);

        assertThat(bestMove). isEqualTo(new Move(0, 2));
    }

    @Test
    @DisplayName("Minimax rəqibin qazanmasının qarşısını alır")
    void testMinimaxBlocksOpponent() {
        // X _ _
        // O O _
        // _ _ _
        // X (1,2) oynayaraq O-nu bloklayır
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 0, Player.O)
                .makeMove(2, 2, Player.X)
                . makeMove(1, 1, Player.O);

        Move bestMove = minimax. findBestMove(board);

        // X O-nu bloklamalıdır
        assertThat(bestMove).isEqualTo(new Move(1, 2));
    }

    @Test
    @DisplayName("Alpha-Beta Minimax ilə eyni nəticə verir")
    void testAlphaBetaEquivalence() {
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 1, Player.O);

        Move minimaxMove = minimax.findBestMove(board);
        Move alphaBetaMove = alphaBeta.findBestMove(board);

        assertThat(alphaBetaMove).isEqualTo(minimaxMove);
    }

    @Test
    @DisplayName("Alpha-Beta daha az node araşdırır")
    void testAlphaBetaPruning() {
        Board board = engine.initialState(3, 3)
                .makeMove(1, 1, Player.X);

        minimax.resetStats();
        alphaBeta.resetStats();

        minimax.findBestMove(board);
        int minimaxNodes = minimax.getNodesExplored();

        alphaBeta.findBestMove(board);
        int alphaBetaNodes = alphaBeta.getNodesExplored();

        // Alpha-Beta daha az node yoxlamalıdır
        assertThat(alphaBetaNodes).isLessThan(minimaxNodes);

        System.out.println("Minimax nodes: " + minimaxNodes);
        System.out.println("Alpha-Beta nodes: " + alphaBetaNodes);
        System.out.println("Pruned: " + alphaBeta.getNodesPruned());
        System.out.println("Efficiency: " + alphaBeta.getPruningEfficiency() + "%");
    }

    @Test
    @DisplayName("Boş lövhədə mərkəz və ya künc seçir")
    void testEmptyBoardStrategy() {
        Board board = engine.initialState(3, 3);

        Move bestMove = minimax.findBestMove(board);

        // Optimal strategiya: mərkəz (1,1) və ya künc
        assertThat(bestMove). isIn(
                new Move(0, 0), // sol-yuxarı künc
                new Move(1, 1)  // mərkəz
        );
    }

    @Test
    @DisplayName("X boş lövhədən optimal oynayaraq heç vaxt uduzmamalıdır")
    void testOptimalPlayNeverLoses() {
        Board board = engine.initialState(3, 3);
        Player currentPlayer = Player.X;

        // X AI, O random (ən pis halda)
        while (! engine.terminal(board)) {
            if (currentPlayer == Player.X) {
                // AI optimal hərəkət
                Move aiMove = alphaBeta.findBestMove(board);
                board = engine.result(board, aiMove);
            } else {
                // O ilk mümkün hərəkəti edir
                Move firstMove = engine.actions(board).get(0);
                board = engine.result(board, firstMove);
            }
            currentPlayer = currentPlayer. opponent();
        }

        Integer utility = engine.utility(board);

        // X uduzmamalıdır (qazanır və ya bərabərə)
        assertThat(utility).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Deterministic tie-breaking işləyir")
    void testDeterministicBehavior() {
        Board board = engine.initialState(3, 3);

        // Eyni vəziyyətdə 10 dəfə eyni hərəkət qaytarmalıdır
        Move firstMove = minimax.findBestMove(board);

        for (int i = 0; i < 10; i++) {
            Move move = minimax.findBestMove(board);
            assertThat(move).isEqualTo(firstMove);
        }
    }
}