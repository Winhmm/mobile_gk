package com.example.mobile_gk_final.caro;

import java.util.ArrayList;
import java.util.List;

/** Model Caro: bàn cờ 10 × 10, lượt chơi, kiểm tra nước đi, thắng và hòa. */
public class CaroGame {

    public static final int SIZE = 10;
    public static final int WIN_COUNT = 5;

    public static final char EMPTY = ' ';
    public static final char X = 'X';
    public static final char O = 'O';

    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

    private final char[][] board = new char[SIZE][SIZE];
    private char currentPlayer;
    private boolean gameOver;
    private char winner;
    private int moveCount;
    private final List<int[]> winningCells = new ArrayList<>();

    public CaroGame() {
        newGame();
    }

    /** Khởi tạo ván mới: bàn trống, X đi trước. */
    public void newGame() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                board[r][c] = EMPTY;
            }
        }
        currentPlayer = X;
        gameOver = false;
        winner = EMPTY;
        moveCount = 0;
        winningCells.clear();
    }

    public boolean isValidMove(int row, int col) {
        return !gameOver && isInside(row, col) && board[row][col] == EMPTY;
    }

    /** Đánh quân vào ô; kiểm tra thắng trước, sau đó xét hòa, rồi đổi lượt. */
    public boolean play(int row, int col) {
        if (!isValidMove(row, col)) {
            return false;
        }
        board[row][col] = currentPlayer;
        moveCount++;

        if (isWinningMove(row, col)) {
            gameOver = true;
            winner = currentPlayer;
        } else if (moveCount == SIZE * SIZE) {
            gameOver = true;
            winner = EMPTY;
        } else {
            currentPlayer = (currentPlayer == X) ? O : X;
        }
        return true;
    }

    /** Kiểm tra chuỗi ít nhất 5 quân liên tiếp qua nước vừa đánh theo 4 hướng. */
    private boolean isWinningMove(int row, int col) {
        for (int[] d : DIRECTIONS) {
            int count = 1
                    + countSameInDirection(row, col, d[0], d[1])
                    + countSameInDirection(row, col, -d[0], -d[1]);
            if (count >= WIN_COUNT) {
                winningCells.clear();
                winningCells.add(new int[]{row, col});
                collectRun(row, col, d[0], d[1]);
                collectRun(row, col, -d[0], -d[1]);
                return true;
            }
        }
        return false;
    }

    private void collectRun(int row, int col, int dRow, int dCol) {
        char player = board[row][col];
        int r = row + dRow;
        int c = col + dCol;
        while (isInside(r, c) && board[r][c] == player) {
            winningCells.add(new int[]{r, c});
            r += dRow;
            c += dCol;
        }
    }

    private int countSameInDirection(int row, int col, int dRow, int dCol) {
        char player = board[row][col];
        int count = 0;
        int r = row + dRow;
        int c = col + dCol;
        while (isInside(r, c) && board[r][c] == player) {
            count++;
            r += dRow;
            c += dCol;
        }
        return count;
    }

    private boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public char getCell(int row, int col) {
        return board[row][col];
    }

    public char getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public char getWinner() {
        return winner;
    }

    public boolean isDraw() {
        return gameOver && winner == EMPTY;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public List<int[]> getWinningCells() {
        return new ArrayList<>(winningCells);
    }
}
