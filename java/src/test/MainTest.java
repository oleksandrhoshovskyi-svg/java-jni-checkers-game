package main;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import java.util.Arrays;

public class MainTest {
    static {
        System.loadLibrary("libuntitled");
    }

    private Main mainApp;

    @Test
    public void testInitialBoardState() {
        int[][] expectedBoard = {
                {2, 0, 2, 0, 2, 0, 2, 0},
                {0, 2, 0, 2, 0, 2, 0, 2},
                {2, 0, 2, 0, 2, 0, 2, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 0, 0, 0, 0, 0, 0, 0},
                {0, 1, 0, 1, 0, 1, 0, 1},
                {1, 0, 1, 0, 1, 0, 1, 0},
                {0, 1, 0, 1, 0, 1, 0, 1}
        };

        int[][] actualBoard = mainApp.getBoardState();

        assertArrayEquals(expectedBoard, actualBoard, "The initial board state should match the expected setup.");
    }

    @Test
    public void testValidMoveForPlayer1() {
        boolean moved = mainApp.movePiece(5, 0, 4, 1);
        assertTrue(moved, "Player 1 should be able to move from (5, 0) to (4, 1).");

        int[][] board = mainApp.getBoardState();
        assertEquals(1, board[4][1], "The piece should have moved to (4, 1).");
        assertEquals(0, board[5][0], "The original position should be empty after the move.");
    }

    @Test
    public void testInvalidMoveForPlayer1() {
        boolean moved = mainApp.movePiece(5, 0, 6, 1);
        assertFalse(moved, "Player 1 should not be able to move backward from (5, 0) to (6, 1).");
    }

    @Test
    public void testValidCaptureForPlayer1() {
        mainApp.movePiece(2, 3, 3, 4); // Player 2's turn
        mainApp.movePiece(5, 2, 4, 3); // Player 1's turn (moving into position)
        mainApp.movePiece(2, 5, 3, 4); // Player 2's turn (positioning for capture)

        boolean moved = mainApp.movePiece(4, 3, 2, 5);
        assertTrue(moved, "Player 1 should be able to capture from (4, 3) to (2, 5).");

        int[][] board = mainApp.getBoardState();
        assertEquals(1, board[2][5], "The piece should have moved to (2, 5).");
        assertEquals(0, board[4][3], "The original position should be empty after the move.");
        assertEquals(0, board[3][4], "The captured piece at (3, 4) should be removed.");

        boolean isPlayer1Turn = mainApp.isPlayer1Turn();
        assertTrue(isPlayer1Turn, "Player 1 should continue their turn after a capture if more captures are available.");
    }

    @Test
    public void testInvalidMoveForPlayer2() {
        boolean moved = mainApp.movePiece(2, 1, 3, 0);
        assertFalse(moved, "Player 2 should not be able to move when it's Player 1's turn.");
    }

    @Test
    public void testKingPromotion() {
        mainApp.movePiece(5, 0, 4, 1); // Player 1's turn
        mainApp.movePiece(2, 1, 3, 0); // Player 2's turn
        mainApp.movePiece(4, 1, 3, 2); // Player 1's turn
        mainApp.movePiece(2, 3, 3, 2); // Player 2 captures
        mainApp.movePiece(5, 2, 4, 3); // Player 1's turn
        mainApp.movePiece(2, 5, 3, 4); // Player 2's turn
        mainApp.movePiece(5, 4, 4, 5); // Player 1's turn
        mainApp.movePiece(2, 7, 3, 6); // Player 2's turn
        mainApp.movePiece(5, 6, 4, 7); // Player 1's turn
        mainApp.movePiece(3, 0, 4, 1); // Player 2's turn
        mainApp.movePiece(4, 7, 2, 5); // Player 1 captures

        int[][] board = mainApp.getBoardState();
        assertEquals(3, board[2][5], "The piece at (2, 5) should be promoted to a king (value 3).");
    }

    @Test
    public void testMultipleCaptures() {
        int[][] emptyBoard = new int[8][8];
        emptyBoard[5][0] = 1;
        emptyBoard[4][1] = 2;
        emptyBoard[2][3] = 2;
        setBoardState(emptyBoard);

        boolean moved = mainApp.movePiece(5, 0, 3, 2);
        assertTrue(moved, "Player 1 should be able to capture from (5, 0) to (3, 2).");

        int[][] board = mainApp.getBoardState();
        assertEquals(1, board[3][2], "Player 1's piece should be at (3, 2).");
        assertEquals(0, board[4][1], "Opponent's piece at (4, 1) should be captured.");

        moved = mainApp.movePiece(3, 2, 1, 4);
        assertTrue(moved, "Player 1 should be able to capture from (3, 2) to (1, 4).");

        board = mainApp.getBoardState();
        assertEquals(1, board[1][4], "Player 1's piece should be at (1, 4).");
        assertEquals(0, board[2][3], "Opponent's piece at (2, 3) should be captured.");

        boolean isPlayer1Turn = mainApp.isPlayer1Turn();
        assertFalse(isPlayer1Turn, "Turn should switch to Player 2 after no more captures are available.");
    }

    @Test
    public void testMandatoryCaptures() {
        int[][] emptyBoard = new int[8][8];
        emptyBoard[5][0] = 1;
        emptyBoard[4][1] = 2;
        setBoardState(emptyBoard);

        boolean moved = mainApp.movePiece(5, 0, 4, 1);
        assertFalse(moved, "Player 1 must capture and cannot make a non-capturing move when a capture is available.");

        moved = mainApp.movePiece(5, 0, 3, 2);
        assertTrue(moved, "Player 1 should be able to capture from (5, 0) to (3, 2).");
    }

    private void setBoardState(int[][] newBoardState) {
        mainApp.setBoardState(newBoardState);
    }
}
