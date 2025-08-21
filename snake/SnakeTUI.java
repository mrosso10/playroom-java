import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Simple Snake game for terminal (TUI).
 * Controls: Arrow keys or WASD. 'q' to quit.
 *
 * Save as SnakeTUI.java, compile: javac SnakeTUI.java
 * Run: java SnakeTUI
 *
 * Note: Terminal must support ANSI escape sequences.
 */
public class SnakeTUI {
    // Game config
    private static final int WIDTH = 40;
    private static final int HEIGHT = 20;
    private static final char SNAKE_CHAR = 'O';
    private static final char FOOD_CHAR = '*';
    private static final char EMPTY_CHAR = ' ';
    private static final char WALL_H = '-';
    private static final char WALL_V = '|';
    private static final int TICK_MS = 120; // speed

    enum Dir { UP, DOWN, LEFT, RIGHT }

    static class Point {
        int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }

        boolean equals(Point o) {
          return this.x == o.x && this.y == o.y;
        }
    }

    private final Deque<Point> snake = new ArrayDeque<>();
    private Point food;
    private Dir dir = Dir.RIGHT;
    private boolean grow = false;
    private final Random rand = new Random();
    private int score = 0;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final AtomicBoolean needRedraw = new AtomicBoolean(true);

    public static void main(String[] args) throws Exception {
        SnakeTUI game = new SnakeTUI();
        game.start();
    }

    private void start() throws Exception {
        initGame();
        // Start input thread
        Thread inputThread = new Thread(this::readInput);
        inputThread.setDaemon(true);
        inputThread.start();

        // Game loop
        long lastTick = System.currentTimeMillis();
        clearScreen();
        hideCursor();
        try {
            while (running.get()) {
                long now = System.currentTimeMillis();
                if (now - lastTick >= TICK_MS) {
                    update();
                    lastTick = now;
                    needRedraw.set(true);
                }
                if (needRedraw.getAndSet(false)) {
                    render();
                }
                Thread.sleep(5);
            }
        } finally {
            showCursor();
            moveCursor(HEIGHT + 5, 0);
            System.out.println("Game over. Score: " + score);
        }
    }

    private void initGame() {
        snake.clear();
        int startX = WIDTH / 2;
        int startY = HEIGHT / 2;
        snake.add(new Point(startX, startY));
        snake.add(new Point(startX - 1, startY));
        snake.add(new Point(startX - 2, startY));
        placeFood();
    }

    private void placeFood() {
        while (true) {
            int x = 1 + rand.nextInt(WIDTH - 2);
            int y = 1 + rand.nextInt(HEIGHT - 2);
            boolean onSnake = false;
            for (Point p : snake) if (p.x == x && p.y == y) { onSnake = true; break; }
            if (!onSnake) { food = new Point(x, y); return; }
        }
    }

    private void update() {
        // compute new head
        Point head = snake.peekFirst();
        int nx = head.x;
        int ny = head.y;
        switch (dir) {
            case UP: ny--; break;
            case DOWN: ny++; break;
            case LEFT: nx--; break;
            case RIGHT: nx++; break;
        }

        // wall collision
        if (nx <= 0 || nx >= WIDTH - 1 || ny <= 0 || ny >= HEIGHT - 1) {
            running.set(false);
            return;
        }

        // self collision
        for (Point p : snake) {
            if (p.x == nx && p.y == ny) {
                running.set(false);
                return;
            }
        }

        Point newHead = new Point(nx, ny);
        snake.addFirst(newHead);

        // eat food?
        if (newHead.x == food.x && newHead.y == food.y) {
            score += 1;
            grow = true;
            placeFood();
        }

        if (!grow) {
            snake.removeLast();
        } else {
            grow = false;
        }
    }

    private void render() {
        moveCursor(0, 0);
        StringBuilder sb = new StringBuilder();

        // top wall
        sb.append('+');
        for (int x = 0; x < WIDTH - 2; x++) sb.append(WALL_H);
        sb.append("+\n");

        for (int y = 0; y < HEIGHT - 2; y++) {
            sb.append(WALL_V);
            for (int x = 0; x < WIDTH - 2; x++) {
                int px = x + 1;
                int py = y + 1;
                char ch = EMPTY_CHAR;
                if (px == food.x && py == food.y) ch = FOOD_CHAR;
                else {
                    for (Point p : snake) {
                        if (p.x == px && p.y == py) {
                            ch = SNAKE_CHAR;
                            break;
                        }
                    }
                }
                sb.append(ch);
            }
            sb.append(WALL_V).append('\n');
        }

        // bottom wall
        sb.append('+');
        for (int x = 0; x < WIDTH - 2; x++) sb.append(WALL_H);
        sb.append("+\n");

        sb.append("Score: ").append(score).append("    Controls: Arrow keys / WASD  |  q to quit\n");
        System.out.print(sb.toString());
        System.out.flush();
    }

    // Input reading: basic handling of arrow key sequences and WASD
    private void readInput() {
        InputStream in = System.in;
        try {
            // Set terminal to raw mode if possible (Unix-like). If not available, it still works with Enter.
            setTerminalRaw();

            while (running.get()) {
                if (in.available() == 0) {
                    Thread.sleep(5);
                    continue;
                }
                int ch = in.read();
                if (ch == -1) break;
                if (ch == 0x1B) { // ESC sequence (arrow keys)
                    if (in.available() > 0 && in.read() == '[') {
                        if (in.available() > 0) {
                            int code = in.read();
                            switch (code) {
                                case 'A': setDir(Dir.UP); break;    // up
                                case 'B': setDir(Dir.DOWN); break;  // down
                                case 'C': setDir(Dir.RIGHT); break; // right
                                case 'D': setDir(Dir.LEFT); break;  // left
                                default: break;
                            }
                        }
                    }
                } else {
                    char c = (char) ch;
                    switch (c) {
                        case 'w': case 'W': setDir(Dir.UP); break;
                        case 's': case 'S': setDir(Dir.DOWN); break;
                        case 'a': case 'A': setDir(Dir.LEFT); break;
                        case 'd': case 'D': setDir(Dir.RIGHT); break;
                        case 'q': case 'Q': running.set(false); break;
                        default: break;
                    }
                }
            }
        } catch (Exception e) {
            // ignore, will exit
        } finally {
            try { restoreTerminal(); } catch (Exception ignored) {}
        }
    }

    private synchronized void setDir(Dir newDir) {
        // Prevent reversing directly
        if ((dir == Dir.UP && newDir == Dir.DOWN) ||
            (dir == Dir.DOWN && newDir == Dir.UP) ||
            (dir == Dir.LEFT && newDir == Dir.RIGHT) ||
            (dir == Dir.RIGHT && newDir == Dir.LEFT)) {
            return;
        }
        dir = newDir;
    }

    // ANSI helpers
    private void clearScreen() {
        System.out.print("\u001b[2J");
        System.out.flush();
    }

    private void moveCursor(int row, int col) {
        System.out.print(String.format("\u001b[%d;%dH", row + 1, col + 1));
    }

    private void hideCursor() {
        System.out.print("\u001b[?25l");
        System.out.flush();
    }

    private void showCursor() {
        System.out.print("\u001b[?25h");
        System.out.flush();
    }

    // Try to set terminal to raw mode (Unix-like). If fails, ignore — input will be buffered until Enter.
    private void setTerminalRaw() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) return; // skipping raw on Windows
        try {
            // stty -echo -icanon min 1
            Runtime.getRuntime().exec(new String[]{"/bin/sh","-c","stty -echo -icanon min 1 time 0"}).waitFor();
        } catch (Exception ignored) {}
    }

    private void restoreTerminal() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) return;
        try {
            Runtime.getRuntime().exec(new String[]{"/bin/sh","-c","stty echo icanon"}).waitFor();
        } catch (Exception ignored) {}
    }
}
