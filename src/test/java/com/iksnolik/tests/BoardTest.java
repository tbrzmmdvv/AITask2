package com.iksnolik.tests;

import com. iksnolik.game.Board;
import com.iksnolik.game.Player;
import org.junit.jupiter.api. Test;
import org.junit.jupiter.api.DisplayName;
import static org.assertj.core.api.Assertions.*;

@DisplayName("Board Testləri")
class BoardTest {

    @Test
    @DisplayName("3x3 boş lövhə yaradılır")
    void testCreateEmptyBoard() {
        Board board = new Board(3, 3);

        assertThat(board.getSize()). isEqualTo(3);
        assertThat(board.getWinLength()).isEqualTo(3);
        assertThat(board.isFull()).isFalse();

        // Bütün xanalar boşdur
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                assertThat(board.isEmpty(row, col)).isTrue();
                assertThat(board.getCell(row, col)).isNull();
            }
        }
    }

    @Test
    @DisplayName("Hərəkət düzgün işləyir")
    void testMakeMove() {
        Board board = new Board(3, 3);

        // X (0,0)-da oyun
        Board newBoard = board.makeMove(0, 0, Player.X);

        // Orijinal dəyişməməlidir (immutable)
        assertThat(board.isEmpty(0, 0)).isTrue();

        // Yeni board-da dəyişiklik var
        assertThat(newBoard.getCell(0, 0)).isEqualTo(Player.X);
        assertThat(newBoard.isEmpty(0, 0)).isFalse();
    }

    @Test
    @DisplayName("Dolu xanada oyun xəta verir")
    void testMoveOnOccupiedCell() {
        Board board = new Board(3, 3)
                .makeMove(1, 1, Player.X);

        assertThatThrownBy(() -> board. makeMove(1, 1, Player.O))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("doludur");
    }

    @Test
    @DisplayName("Lövhədən kənar hərəkət xəta verir")
    void testMoveOutOfBounds() {
        Board board = new Board(3, 3);

        assertThatThrownBy(() -> board.makeMove(5, 5, Player.X))
                .isInstanceOf(IllegalArgumentException.class)
                . hasMessageContaining("kənardır");
    }

    @Test
    @DisplayName("Lövhənin dolu olması düzgün aşkarlanır")
    void testBoardFull() {
        Board board = new Board(3, 3);

        // Bütün xanaları doldur
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Player player = (row + col) % 2 == 0 ? Player.X : Player.O;
                board = board.makeMove(row, col, player);
            }
        }

        assertThat(board.isFull()).isTrue();
    }

    @Test
    @DisplayName("toString() düzgün çap edir")
    void testToString() {
        Board board = new Board(3, 3)
                .makeMove(0, 0, Player.X)
                .makeMove(1, 1, Player.O);

        String output = board.toString();

        assertThat(output).contains("X");
        assertThat(output).contains("O");
        assertThat(output).contains("·"); // Boş xanalar
    }

    @Test
    @DisplayName("Parametr validation işləyir")
    void testParameterValidation() {
        // Size çox kiçik
        assertThatThrownBy(() -> new Board(2, 3))
                .isInstanceOf(IllegalArgumentException.class);

        // Win length çox böyük
        assertThatThrownBy(() -> new Board(3, 5))
                .isInstanceOf(IllegalArgumentException.class);

        // Win length çox kiçik
        assertThatThrownBy(() -> new Board(5, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
