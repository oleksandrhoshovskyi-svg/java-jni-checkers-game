package main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class Main extends JFrame {
    static {
        System.loadLibrary("libuntitled");
    }

    public native int[][] getBoardState();
    public native boolean movePiece(int fromRow, int fromCol, int toRow, int toCol);
    public native int[][] getPossibleMoves(int row, int col);
    public native boolean isPlayer1Turn();
    public native void setBoardState(int[][] newBoardState);


    private boolean isCapturingMove(int fromRow, int fromCol, int toRow, int toCol) {
        return Math.abs(toRow - fromRow) > 1 && Math.abs(toCol - fromCol) > 1;
    }

    Color boardColor1 = new Color(169, 83, 43);
    Color boardColor2 = new Color(235, 198, 145);

    JLabel turnLabel;

    public Main() {
        setTitle("Checkers Game");
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        BoardPanel boardPanel = new BoardPanel();
        add(boardPanel);

        turnLabel = new JLabel("Player 1's Turn", SwingConstants.CENTER);
        turnLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(turnLabel, BorderLayout.NORTH);

        setVisible(true);
    }

    class BoardPanel extends JPanel {
        int[][] boardState;
        int selectedRow = -1;
        int selectedCol = -1;
        boolean gameOver = false;
        boolean player1Turn = true;

        List<int[]> possibleMoves = new ArrayList<>();

        public BoardPanel() {
            boardState = getBoardState();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (gameOver) {
                        return;
                    }

                    int squareSize = getWidth() / 8;
                    int col = e.getX() / squareSize;
                    int row = e.getY() / squareSize;

                    int piece = boardState[row][col];
                    boolean currentPlayer1Turn = isPlayer1Turn();

                    if (selectedRow == -1 && selectedCol == -1) {
                        if ((currentPlayer1Turn && (piece == 1 || piece == 3)) || (!currentPlayer1Turn && (piece == 2 || piece == 4))) {
                            selectedRow = row;
                            selectedCol = col;
                            possibleMoves.clear();
                            int[][] moves = getPossibleMoves(row, col);
                            for (int[] move : moves) {
                                possibleMoves.add(move);
                            }
                            repaint();
                        }
                    } else {
                        boolean moved = movePiece(selectedRow, selectedCol, row, col);
                        if (moved) {
                            boardState = getBoardState();
                            int movedPiece = boardState[row][col];
                            if (movedPiece == 3 || movedPiece == 4) {
                            }

                            int[][] moves = getPossibleMoves(row, col);
                            possibleMoves.clear();
                            boolean hasMoreCaptures = false;
                            for (int[] move : moves) {
                                if (isCapturingMove(row, col, move[0], move[1])) {
                                    possibleMoves.add(move);
                                    hasMoreCaptures = true;
                                }
                            }

                            if (hasMoreCaptures) {
                                selectedRow = row;
                                selectedCol = col;
                                repaint();
                            } else {
                                selectedRow = -1;
                                selectedCol = -1;
                                possibleMoves.clear();

                                int winner = checkForWin();
                                if (winner != 0) {
                                    gameOver = true;
                                    turnLabel.setText("Player " + winner + " Wins!");
                                    JOptionPane.showMessageDialog(null, "Player " + winner + " Wins!");
                                } else {
                                    if (isPlayer1Turn()) {
                                        turnLabel.setText("Player 1's Turn");
                                    } else {
                                        turnLabel.setText("Player 2's Turn");
                                    }
                                }
                                repaint();
                            }
                        } else {
                            selectedRow = -1;
                            selectedCol = -1;
                            possibleMoves.clear();
                            repaint();
                        }
                    }
                }
            });

            setFocusable(true);
            requestFocusInWindow();
        }

        public int checkForWin() {
            int player1Pieces = 0;
            int player2Pieces = 0;

            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    int piece = boardState[row][col];
                    if (piece == 1 || piece == 3) {
                        player1Pieces++;
                    } else if (piece == 2 || piece == 4) {
                        player2Pieces++;
                    }
                }
            }

            if (player1Pieces == 0) {
                return 2;
            } else if (player2Pieces == 0) {
                return 1;
            } else {
                return 0;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int squareSize = getWidth() / 8;

            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    if ((row + col) % 2 == 0) {
                        g.setColor(boardColor1);
                    } else {
                        g.setColor(boardColor2);
                    }
                    g.fillRect(col * squareSize, row * squareSize, squareSize, squareSize);
                }
            }

            for (int[] move : possibleMoves) {
                int moveRow = move[0];
                int moveCol = move[1];
                if (isCapturingMove(selectedRow, selectedCol, moveRow, moveCol)) {
                    g.setColor(Color.ORANGE);
                } else {
                    g.setColor(Color.GREEN);
                }
                g.fillRect(moveCol * squareSize, moveRow * squareSize, squareSize, squareSize);
            }

            if (selectedRow != -1 && selectedCol != -1) {
                g.setColor(Color.YELLOW);
                g.fillRect(selectedCol * squareSize, selectedRow * squareSize, squareSize, squareSize);
            }

            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    int piece = boardState[row][col];
                    if (piece == 1 || piece == 3) {
                        g.setColor(Color.WHITE);
                        g.fillOval(col * squareSize + 10, row * squareSize + 10, squareSize - 20, squareSize - 20);

                        if (piece == 3) {
                            g.setColor(Color.YELLOW);
                            g.setFont(new Font("Arial", Font.BOLD, 24));
                            g.drawString("K", col * squareSize + squareSize / 2 - 8, row * squareSize + squareSize / 2 + 8);
                        }
                    } else if (piece == 2 || piece == 4) {
                        g.setColor(Color.BLACK);
                        g.fillOval(col * squareSize + 10, row * squareSize + 10, squareSize - 20, squareSize - 20);

                        if (piece == 4) {
                            g.setColor(Color.WHITE);
                            g.setFont(new Font("Arial", Font.BOLD, 24));
                            g.drawString("K", col * squareSize + squareSize / 2 - 8, row * squareSize + squareSize / 2 + 8);
                        }
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
