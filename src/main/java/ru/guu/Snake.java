package ru.guu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Snake {
    enum State { WAITING, RUNNING, PAUSED, FINISHED }
    State state = State.WAITING;
    final List<int[]> body = new ArrayList<>();
    private final Random random = new Random();
    int dx = 1, dy, nextX = 1, nextY;
    int foodX, foodY, score;
    boolean queued;
    String reason = "";

    public void start() {
        body.clear();
        body.add(new int[]{10,10}); body.add(new int[]{9,10}); body.add(new int[]{8,10});
        dx = nextX = 1; dy = nextY = 0;
        queued = false; score = 0; reason = "";
        state = State.RUNNING;
        food();
    }

    public void pause() {
        if (state == State.RUNNING) state = State.PAUSED;
        else if (state == State.PAUSED) state = State.RUNNING;
    }

    public void turn(int x, int y) {
        if (state != State.RUNNING || queued || Math.abs(x) + Math.abs(y) != 1) return;
        if (x == -dx && y == -dy || x == dx && y == dy) return;
        nextX = x; nextY = y; queued = true;
    }

    boolean occupied(int x, int y, int length) {
        for (int i = 0; i < length; i++) {
            int[] cell = body.get(i);
            if (cell[0] == x && cell[1] == y) return true;
        }
        return false;
    }

    void food() {
        List<int[]> free = new ArrayList<>();
        for (int y = 0; y < 20; y++) {
            for (int x = 0; x < 20; x++) {
                if (!occupied(x, y, body.size())) free.add(new int[]{x,y});
            }
        }
        if (free.isEmpty()) {
            reason = "Поле заполнено";
            state = State.FINISHED;
            return;
        }
        int[] cell = free.get(random.nextInt(free.size()));
        foodX = cell[0]; foodY = cell[1];
    }

    public void step() {
        if (state != State.RUNNING) return;
        dx = nextX; dy = nextY; queued = false;
        int x = body.get(0)[0] + dx, y = body.get(0)[1] + dy;
        boolean eating = x == foodX && y == foodY;
        if (x < 0 || x >= 20 || y < 0 || y >= 20) {
            reason = "Столкновение со стеной"; state = State.FINISHED; return;
        }
        if (occupied(x, y, body.size() - (eating ? 0 : 1))) {
            reason = "Столкновение с собой"; state = State.FINISHED; return;
        }
        body.add(0, new int[]{x,y});
        if (eating) { score += 10; food(); }
        else body.remove(body.size() - 1);
    }

    public int score() { return score; }
    public String result() { return reason.equals("Поле заполнено") ? "Win" : "GameOver"; }
    public String fields() { return "Game: Snake Result: " + result(); }
}
