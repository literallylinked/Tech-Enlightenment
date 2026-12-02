package dev.techenlightenment.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MinesweeperGame {
    public static final int WIDTH = 9;
    public static final int HEIGHT = 8;
    private static final int MINE_COUNT = 10;

    private final boolean[][] mines = new boolean[HEIGHT][WIDTH];
    private final boolean[][] revealed = new boolean[HEIGHT][WIDTH];
    private final boolean[][] flagged = new boolean[HEIGHT][WIDTH];
    private boolean started;
    private boolean gameOver;
    private boolean won;

    public void reset() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                this.mines[y][x] = false;
                this.revealed[y][x] = false;
                this.flagged[y][x] = false;
            }
        }
        this.started = false;
        this.gameOver = false;
        this.won = false;
    }

    public void reveal(int x, int y) {
        if (!this.inBounds(x, y) || this.gameOver || this.flagged[y][x] || this.revealed[y][x]) {
            return;
        }
        if (!this.started) {
            this.placeMines(x, y);
            this.started = true;
        }
        if (this.mines[y][x]) {
            this.gameOver = true;
            return;
        }
        this.revealArea(x, y);
        this.checkWin();
    }

    public void toggleFlag(int x, int y) {
        if (this.inBounds(x, y) && !this.gameOver && !this.revealed[y][x]) {
            this.flagged[y][x] = !this.flagged[y][x];
        }
    }

    private void placeMines(int safeX, int safeY) {
        List<Cell> cells = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (Math.abs(x - safeX) > 1 || Math.abs(y - safeY) > 1) {
                    cells.add(new Cell(x, y));
                }
            }
        }
        Collections.shuffle(cells);
        for (int i = 0; i < MINE_COUNT; i++) {
            Cell cell = cells.get(i);
            this.mines[cell.y][cell.x] = true;
        }
    }

    private void revealArea(int x, int y) {
        if (!this.inBounds(x, y) || this.revealed[y][x] || this.flagged[y][x] || this.mines[y][x]) {
            return;
        }
        this.revealed[y][x] = true;
        if (this.neighboringMines(x, y) == 0) {
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                for (int offsetX = -1; offsetX <= 1; offsetX++) {
                    if (offsetX != 0 || offsetY != 0) {
                        this.revealArea(x + offsetX, y + offsetY);
                    }
                }
            }
        }
    }

    private void checkWin() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (!this.mines[y][x] && !this.revealed[y][x]) {
                    return;
                }
            }
        }
        this.won = true;
        this.gameOver = true;
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    public int neighboringMines(int x, int y) {
        int count = 0;
        for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                int testX = x + offsetX;
                int testY = y + offsetY;
                if ((offsetX != 0 || offsetY != 0) && this.inBounds(testX, testY) && this.mines[testY][testX]) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean isMine(int x, int y) {
        return this.inBounds(x, y) && this.mines[y][x];
    }

    public boolean isRevealed(int x, int y) {
        return this.inBounds(x, y) && this.revealed[y][x];
    }

    public boolean isFlagged(int x, int y) {
        return this.inBounds(x, y) && this.flagged[y][x];
    }

    public boolean isGameOver() {
        return this.gameOver;
    }

    public boolean isWon() {
        return this.won;
    }

    private record Cell(int x, int y) {
    }
}
