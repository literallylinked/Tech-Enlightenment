package dev.techenlightenment.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class SnakeGame {
    public static final int WIDTH = 18;
    public static final int HEIGHT = 10;

    private final ArrayDeque<Cell> body = new ArrayDeque<>();
    private final Random random = new Random();
    private Cell food;
    private int directionX;
    private int directionY;
    private int queuedDirectionX;
    private int queuedDirectionY;
    private int score;
    private boolean gameOver;

    public SnakeGame() {
        reset();
    }

    public void reset() {
        this.body.clear();
        this.body.add(new Cell(WIDTH / 2, HEIGHT / 2));
        this.body.add(new Cell(WIDTH / 2 - 1, HEIGHT / 2));
        this.body.add(new Cell(WIDTH / 2 - 2, HEIGHT / 2));
        this.directionX = 1;
        this.directionY = 0;
        this.queuedDirectionX = 1;
        this.queuedDirectionY = 0;
        this.score = 0;
        this.gameOver = false;
        this.placeFood();
    }

    public void turn(int x, int y) {
        if (x == -this.directionX && y == -this.directionY) {
            return;
        }
        this.queuedDirectionX = x;
        this.queuedDirectionY = y;
    }

    public void tick() {
        if (this.gameOver) {
            return;
        }
        this.directionX = this.queuedDirectionX;
        this.directionY = this.queuedDirectionY;
        Cell head = this.body.peekFirst();
        Cell next = new Cell(head.x + this.directionX, head.y + this.directionY);
        boolean eating = next.equals(this.food);
        Cell tail = this.body.peekLast();

        if (next.x < 0 || next.x >= WIDTH || next.y < 0 || next.y >= HEIGHT
                || this.body.stream().anyMatch(cell -> cell.equals(next) && (eating || !cell.equals(tail)))) {
            this.gameOver = true;
            return;
        }

        this.body.addFirst(next);
        if (eating) {
            this.score++;
            this.placeFood();
        } else {
            this.body.removeLast();
        }
    }

    private void placeFood() {
        List<Cell> openCells = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                Cell cell = new Cell(x, y);
                if (!this.body.contains(cell)) {
                    openCells.add(cell);
                }
            }
        }
        this.food = openCells.isEmpty() ? null : openCells.get(this.random.nextInt(openCells.size()));
    }

    public List<Cell> getBody() {
        return List.copyOf(this.body);
    }

    public Cell getFood() {
        return this.food;
    }

    public int getScore() {
        return this.score;
    }

    public boolean isGameOver() {
        return this.gameOver;
    }

    public record Cell(int x, int y) {
    }
}
