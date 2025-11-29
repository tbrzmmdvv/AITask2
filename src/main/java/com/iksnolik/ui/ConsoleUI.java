package com.iksnolik.ui;

import com.iksnolik.ai.AlphaBeta;
import com.iksnolik.ai.Minimax;
import com.iksnolik.game.*;

import java.util.List;
import java.util.Scanner;

/**
 * Konsol əsaslı istifadəçi interfeysi.
 * İnsan vs AI və ya AI vs AI oyunları üçün.
 */
public class ConsoleUI {

    private final Scanner scanner;
    private final GameEngine engine;
    private Minimax minimax;
    private AlphaBeta alphaBeta;

    public ConsoleUI() {
        this.scanner = new Scanner(System. in);
        this.engine = new GameEngine();
    }

    /**
     * Əsas menyu
     */
    public void start() {
        printWelcome();

        while (true) {
            printMainMenu();
            int choice = getIntInput("Seçiminiz: ", 1, 4);

            switch (choice) {
                case 1 -> playHumanVsAI();
                case 2 -> playAIVsAI();
                case 3 -> playHumanVsHuman();
                case 4 -> {
                    System.out.println("\n👋 Görüşənədək!");
                    return;
                }
            }
        }
    }

    /**
     * Qarşılama mesajı (ASCII)
     */
    private void printWelcome() {
        System. out.println("\n========================================");
        System.out.println("     IKSNOLIK AI - MINIMAX");
        System.out.println("   Generalized Tic-Tac-Toe (mxm, k)");
        System.out.println("========================================\n");
    }


    /**
     * Əsas menyu (ASCII)
     */
    private void printMainMenu() {
        System.out.println("\n+-------------------------+");
        System.out. println("|      ASAS MENYU         |");
        System.out. println("+-------------------------+");
        System.out.println("| 1.  Insan vs AI          |");
        System.out.println("| 2. AI vs AI             |");
        System.out.println("| 3. Insan vs Insan       |");
        System.out.println("| 4. Cixis                |");
        System.out.println("+-------------------------+");
    }

/**
 * Oyun nəticəsi (ASCII)
 */

    /**
     * İnsan vs AI oyunu
     */
    private void playHumanVsAI() {
        System.out.println("\n🎮 INSAN vs AI");

        // Konfiqurasiya
        int size = getIntInput("Lovhe olcusu (m): ", 3, 5);
        int k = getIntInput("Qazanmaq ucun sıra (k): ", 3, size);

        System.out.println("\nAI novu:");
        System.out. println("1. Minimax (yavas, 3×3 ucun)");
        System. out.println("2. Alpha-Beta (süretli)");
        int aiType = getIntInput("Secim: ", 1, 2);

        System.out.println("\nSiz hansı oyuncu olmaq isteyirsiniz?");
        System.out.println("1. X (birinci başlayır)");
        System. out.println("2. O (ikinci)");
        int humanPlayerChoice = getIntInput("Secim: ", 1, 2);
        Player humanPlayer = humanPlayerChoice == 1 ? Player.X : Player.O;
        Player aiPlayer = humanPlayer. opponent();

        // AI-ni təyin et
        if (aiType == 1) {
            minimax = new Minimax(engine);
        } else {
            alphaBeta = new AlphaBeta(engine);
        }

        // Oyun başlasın
        Board board = engine.initialState(size, k);

        System.out.println("\n🎯 Oyun basladi!  Siz: " + humanPlayer + ", AI: " + aiPlayer);
        printBoard(board);

        while (! engine.terminal(board)) {
            Player currentPlayer = engine.player(board);

            if (currentPlayer == humanPlayer) {
                // İnsan oyunçu
                board = humanMove(board);
            } else {
                // AI oyunçu
                board = aiMove(board, aiType == 1);
            }

            printBoard(board);
        }

        // Oyun sonu
        printGameResult(board);
    }

    /**
     * AI vs AI oyunu
     */
    private void playAIVsAI() {
        System.out.println("\n🤖 AI vs AI");

        int size = getIntInput("Lövhe olcusu (m): ", 3, 5);
        int k = getIntInput("Qazanmaq ucun sıra (k): ", 3, size);

        System.out.println("\nX (AI) novu:");
        System.out. println("1. Minimax");
        System.out.println("2. Alpha-Beta");
        int ai1Type = getIntInput("Secim: ", 1, 2);

        System.out.println("\nO (AI) novu:");
        System.out.println("1. Minimax");
        System.out.println("2. Alpha-Beta");
        int ai2Type = getIntInput("Secim: ", 1, 2);

        Minimax minimax1 = ai1Type == 1 ? new Minimax(engine) : null;
        AlphaBeta alphaBeta1 = ai1Type == 2 ? new AlphaBeta(engine) : null;

        Minimax minimax2 = ai2Type == 1 ? new Minimax(engine) : null;
        AlphaBeta alphaBeta2 = ai2Type == 2 ? new AlphaBeta(engine) : null;

        Board board = engine.initialState(size, k);

        System.out.println("\n🎯 Oyun basladı!");
        printBoard(board);

        while (!engine.terminal(board)) {
            Player currentPlayer = engine.player(board);

            System.out.println("\n" + currentPlayer + " dusunur.. .");

            Move move;
            long startTime = System.currentTimeMillis();

            if (currentPlayer == Player.X) {
                move = ai1Type == 1 ? minimax1.findBestMove(board) : alphaBeta1. findBestMove(board);
            } else {
                move = ai2Type == 1 ?  minimax2.findBestMove(board) : alphaBeta2.findBestMove(board);
            }

            long endTime = System.currentTimeMillis();

            board = engine.result(board, move);

            System.out.println(currentPlayer + " oynadi: " + move + " (" + (endTime - startTime) + " ms)");
            printBoard(board);

            // Görə bilmək üçün gözləmə
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread. currentThread().interrupt();
            }
        }

        printGameResult(board);

        // Statistika
        if (ai1Type == 2) {
            System.out. println("\nX (Alpha-Beta) statistika:");
            System.out.println("  Nodes: " + alphaBeta1.getNodesExplored());
            System.out.println("  Pruned: " + alphaBeta1.getNodesPruned());
        }
        if (ai2Type == 2) {
            System. out.println("\nO (Alpha-Beta) statistika:");
            System.out.println("  Nodes: " + alphaBeta2.getNodesExplored());
            System.out.println("  Pruned: " + alphaBeta2.getNodesPruned());
        }
    }

    /**
     * İnsan vs İnsan
     */
    private void playHumanVsHuman() {
        System.out.println("\n INSAN vs INSAN");

        int size = getIntInput("Lovhe olcusu (m): ", 3, 5);
        int k = getIntInput("Qazanmaq ucun sira (k): ", 3, size);

        Board board = engine.initialState(size, k);

        System.out.println("\n Oyun basladi!");
        printBoard(board);

        while (! engine.terminal(board)) {
            board = humanMove(board);
            printBoard(board);
        }

        printGameResult(board);
    }

    /**
     * İnsan oyunçunun hərəkəti
     */
    private Board humanMove(Board board) {
        Player currentPlayer = engine.player(board);
        System.out.println("\n" + currentPlayer + " növbesi");

        List<Move> validMoves = engine.actions(board);

        while (true) {
            int row = getIntInput("Setir (0-" + (board.getSize() - 1) + "): ", 0, board.getSize() - 1);
            int col = getIntInput("Sutun (0-" + (board.getSize() - 1) + "): ", 0, board.getSize() - 1);

            Move move = new Move(row, col);

            if (validMoves.contains(move)) {
                return engine.result(board, move);
            } else {
                System. out.println(" Sehv hereket!  Yeniden cehd edin.");
            }
        }
    }

    /**
     * AI oyunçunun hərəkəti
     */
    private Board aiMove(Board board, boolean useMinimax) {
        Player currentPlayer = engine.player(board);
        System.out.println("\n " + currentPlayer + " (AI) dusunur...");

        long startTime = System.currentTimeMillis();

        Move move;
        if (useMinimax) {
            if (minimax == null) minimax = new Minimax(engine);
            move = minimax. findBestMove(board);
        } else {
            if (alphaBeta == null) alphaBeta = new AlphaBeta(engine);
            move = alphaBeta.findBestMove(board);
        }

        long endTime = System.currentTimeMillis();

        System.out.println("AI oynadi: " + move + " (" + (endTime - startTime) + " ms)");

        if (! useMinimax && alphaBeta != null) {
            System.out.println("  Nodes: " + alphaBeta.getNodesExplored() +
                    ", Pruned: " + alphaBeta.getNodesPruned());
        }

        return engine.result(board, move);
    }

    /**
     * Lövhəni çap edir
     */
    private void printBoard(Board board) {
        System.out.println("\n" + formatBoard(board));
    }

    /**
     * Lövhəni gözəl formatda qaytarır
     */
    private String formatBoard(Board board) {
        StringBuilder sb = new StringBuilder();
        int size = board.getSize();

        // Üst sütun nömrələri
        sb.append("\n  ");
        for (int col = 0; col < size; col++) {
            sb.append("  ").append(col).append(" ");
        }
        sb. append("\n");

        // Üst border
        sb.append("  +");
        for (int col = 0; col < size; col++) {
            sb.append("---+");
        }
        sb.append("\n");

        // Sətrlər
        for (int row = 0; row < size; row++) {
            sb.append(row). append(" |");
            for (int col = 0; col < size; col++) {
                Player player = board.getCell(row, col);
                String symbol = player == null ? " " : String.valueOf(player.getSymbol());
                sb.append(" ").append(symbol).append(" |");
            }
            sb.append("\n");

            // Border
            sb.append("  +");
            for (int col = 0; col < size; col++) {
                sb.append("---+");
            }
            sb.append("\n");
        }

        return sb. toString();
    }

    /**
     * Oyun nəticəsini çap edir
     */
    private void printGameResult(Board board) {
        System.out.println("\n=============================");

        Player winner = engine.winner(board);
        if (winner != null) {
            System. out.println("   QALIB: " + winner + "   ");
        } else {
            System.out.println("     BERABERE");
        }

        System.out.println("=============================\n");
    }
    /**
     * Int input alır (validation ilə)
     */
    private int getIntInput(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine(). trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println( min + " ile " + max + " arasinda olmalidir!");
            } catch (NumberFormatException e) {
                System. out.println(" Duzgun eded daxil edin!");
            }
        }
   }
}