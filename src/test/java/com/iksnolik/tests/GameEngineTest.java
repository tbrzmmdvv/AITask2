package com.iksnolik.tests;

import com.iksnolik.game.*;
import org.junit.jupiter. api.Test;
import org. junit.jupiter.api.DisplayName;
import org.junit. jupiter.api.BeforeEach;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("GameEngine Testləri")
class GameEngineTest {

    private GameEngine engine;

    @BeforeEach
    void setUp() {
        engine = new GameEngine();
    }

    @Test
    @DisplayName("Initial state boş lövhə yaradır")
    void testInitialState() {
        Board board = engine.initialState(3, 3);

        assertThat(board.getSize()).isEqualTo(3);
        assertThat(board.getWinLength()).isEqualTo(3);
        assertThat(board.isFull()).isFalse();
    }

    @Test
    @DisplayName("Player növbəsi düzgün müəyyənləşir")
    void testPlayer() {
        Board board = engine.initialState();

        // İlk hərəkət X-dir
        assertThat(engine.player(board)).isEqualTo(Player.X);

        // X oynadıqdan sonra O-nun növbəsi
        board = board.makeMove(0, 0, Player.X);
        assertThat(engine.player(board)).isEqualTo(Player.O);

        // O oynadıqdan sonra yenə X
        board = board.makeMove(1, 1, Player.O);
        assertThat(engine. player(board)).isEqualTo(Player.X);
    }

    @Test
    @DisplayName("Actions boş xanaları qaytarır")
    void testActions() {
        Board board = engine.initialState(3, 3);

        // Boş lövhədə 9 hərəkət mümkün
        List<Move> actions = engine.actions(board);
        assertThat(actions).hasSize(9);

        // 1 hərəkətdən sonra 8 qalır
        board = board.makeMove(0, 0, Player. X);
        actions = engine. actions(board);
        assertThat(actions).hasSize(8);
        assertThat(actions). doesNotContain(new Move(0, 0));
    }

    @Test
    @DisplayName("Result düzgün yeni board qaytarır")
    void testResult() {
        Board board = engine.initialState();
        Move move = new Move(1, 1);

        Board newBoard = engine.result(board, move);

        // Orijinal dəyişmədi
        assertThat(board.isEmpty(1, 1)).isTrue();

        // Yeni board-da dəyişiklik var
        assertThat(newBoard.getCell(1, 1)).isEqualTo(Player. X);
    }

    @Test
    @DisplayName("Winner üfüqi sırada aşkarlanır")
    void testWinnerHorizontal() {
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 0, Player.O)
                . makeMove(0, 1, Player.X)
                .makeMove(1, 1, Player.O)
                .makeMove(0, 2, Player.X);

        assertThat(engine.winner(board)).isEqualTo(Player. X);
    }

    @Test
    @DisplayName("Winner şaquli sırada aşkarlanır")
    void testWinnerVertical() {
        Board board = engine.initialState(3, 3)
                . makeMove(0, 0, Player.O)
                .makeMove(0, 1, Player.X)
                .makeMove(1, 0, Player.O)
                .makeMove(1, 1, Player.X)
                .makeMove(2, 0, Player.O);

        assertThat(engine.winner(board)).isEqualTo(Player.O);
    }

    @Test
    @DisplayName("Winner diaqonal sırada aşkarlanır")
    void testWinnerDiagonal() {
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(0, 1, Player.O)
                .makeMove(1, 1, Player.X)
                .makeMove(0, 2, Player.O)
                .makeMove(2, 2, Player.X);

        assertThat(engine.winner(board)).isEqualTo(Player.X);
    }

    @Test
    @DisplayName("Terminal state düzgün aşkarlanır")
    void testTerminal() {
        Board board = engine.initialState();

        // Başlanğıcda terminal deyil
        assertThat(engine.terminal(board)).isFalse();

        // Qalib olanda terminal
        board = board
                .makeMove(0, 0, Player.X)
                .makeMove(1, 0, Player.O)
                . makeMove(0, 1, Player.X)
                .makeMove(1, 1, Player.O)
                .makeMove(0, 2, Player.X);

        assertThat(engine.terminal(board)).isTrue();
    }

    @Test
    @DisplayName("Utility düzgün qiymətlər qaytarır")
    void testUtility() {
        // X qazananda +1
        Board xWins = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 0, Player. O)
                .makeMove(0, 1, Player.X)
                .makeMove(1, 1, Player.O)
                .makeMove(0, 2, Player.X);

        assertThat(engine.utility(xWins)).isEqualTo(1);

        // O qazananda -1
        Board oWins = engine.initialState(3, 3)
                .makeMove(0, 0, Player. O)
                .makeMove(0, 1, Player.X)
                .makeMove(1, 0, Player.O)
                . makeMove(1, 1, Player.X)
                .makeMove(2, 0, Player.O);

        assertThat(engine.utility(oWins)).isEqualTo(-1);

        // Oyun davam edəndə null
        Board ongoing = engine.initialState();
        assertThat(engine. utility(ongoing)).isNull();
    }

    @Test
    @DisplayName("Bərabərə vəziyyəti düzgün işləyir")
    void testDraw() {
        Board board = engine.initialState(3, 3)
                .makeMove(0, 0, Player.X)  // X
                .makeMove(0, 1, Player.O)  // O
                .makeMove(0, 2, Player.X)  // X
                .makeMove(1, 1, Player.O)  // O
                .makeMove(1, 0, Player.X)  // X
                .makeMove(2, 0, Player.O)  // O
                .makeMove(1, 2, Player.X)  // X
                .makeMove(2, 2, Player.O)  // O
                .makeMove(2, 1, Player. X); // X

        assertThat(engine.terminal(board)). isTrue();
        assertThat(engine.winner(board)).isNull();
        assertThat(engine.utility(board)).isEqualTo(0);
    }

    @Test
    @DisplayName("4x4 lövhədə k=3 işləyir")
    void testLargerBoard() {
        Board board = engine.initialState(4, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 0, Player.O)
                .makeMove(0, 1, Player.X)
                .makeMove(1, 1, Player.O)
                .makeMove(0, 2, Player.X);

        assertThat(engine.winner(board)).isEqualTo(Player.X);
    }
}
