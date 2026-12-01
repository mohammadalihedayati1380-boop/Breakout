import java.util.ArrayList;

public class GameEngine {

    private int score;
    private int lives;
    private int highScore;
    private GameState gameState;

    private Ball ball;
    private Paddle paddle;
    private ArrayList<Brick> bricks;
    private HighScoreStorage highScoreStorage;

    public GameEngine() {
        highScoreStorage = new InMemoryScoreStorage();
        highScore = highScoreStorage.loadHighScore();
        resetGame();
    }

    public void startGame() {
        if (gameState == GameState.READY) {
            gameState = GameState.RUNNING;
        }
    }

    public void pauseGame() {
        if (gameState == GameState.RUNNING) {
            gameState = GameState.PAUSED;
        }
    }

    public void resumeGame() {
        if (gameState == GameState.PAUSED) {
            gameState = GameState.RUNNING;
        }
    }

    public void movePaddleLeft() {
        paddle.moveLeft();

        if (gameState == GameState.READY) {
            resetBallPosition();
        }
    }

    public void movePaddleRight() {
        paddle.moveRight();

        if (gameState == GameState.READY) {
            resetBallPosition();
        }
    }

    public void update() {

        if (gameState != GameState.RUNNING) {
            return;
        }

        ball.move();

        // برخورد با دیواره چپ
        if (ball.getX() <= 0) {
            ball.setPosition(0, ball.getY());
            ball.bounceX();
        }

        // برخورد با دیواره راست
        else if (ball.getX() + ball.getDiameter() >= 800) {
            ball.setPosition(
                    800 - ball.getDiameter(),
                    ball.getY()
            );
            ball.bounceX();
        }

        // برخورد با سقف
        if (ball.getY() <= 0) {
            ball.setPosition(ball.getX(), 0);
            ball.bounceY();
        }

        checkPaddleCollision();
        checkBrickCollision();

        if (bricks.isEmpty()) {
            gameState = GameState.VICTORY;
            return;
        }

        // خروج توپ از پایین صفحه
        if (ball.getY() + ball.getDiameter() >= 600) {
            loseLife();
        }
    }

    private void checkPaddleCollision() {

        if (ball.isMovingDown()
                && ball.getY() + ball.getDiameter() >= paddle.getY()
                && ball.getY() < paddle.getY()
                && ball.getX() + ball.getDiameter() >= paddle.getX()
                && ball.getX() <= paddle.getX() + paddle.getWidth()) {

            double ballCenter =
                    ball.getX() + ball.getDiameter() / 2.0;

            double paddleCenter =
                    paddle.getX() + paddle.getWidth() / 2.0;

            double offset =
                    (ballCenter - paddleCenter)
                            / (paddle.getWidth() / 2.0);

            offset = Math.max(-1.0, Math.min(1.0, offset));

            ball.setPosition(
                    ball.getX(),
                    paddle.getY() - ball.getDiameter()
            );

            ball.bounceFromPaddle(offset);
        }
    }

    private void checkBrickCollision() {

        for (int i = 0; i < bricks.size(); i++) {

            Brick brick = bricks.get(i);

            int bx = ball.getX();
            int by = ball.getY();
            int d = ball.getDiameter();

            boolean collision =
                    bx + d > brick.getX()
                            && bx < brick.getX() + brick.getWidth()
                            && by + d > brick.getY()
                            && by < brick.getY() + brick.getHeight();

            if (!collision) {
                continue;
            }

            int overlapX =
                    Math.min(bx + d, brick.getX() + brick.getWidth())
                            - Math.max(bx, brick.getX());

            int overlapY =
                    Math.min(by + d, brick.getY() + brick.getHeight())
                            - Math.max(by, brick.getY());

            // حذف آجر
            brick.destroy();
            bricks.remove(i);

            // اصلاح موقعیت توپ و تغییر جهت
            if (overlapX < overlapY) {

                if (bx + d / 2 < brick.getX() + brick.getWidth() / 2) {
                    ball.setPosition(brick.getX() - d, by);
                } else {
                    ball.setPosition(brick.getX() + brick.getWidth(), by);
                }

                ball.bounceX();

            } else {

                if (by + d / 2 < brick.getY() + brick.getHeight() / 2) {
                    ball.setPosition(bx, brick.getY() - d);
                } else {
                    ball.setPosition(bx, brick.getY() + brick.getHeight());
                }

                ball.bounceY();
            }

            addScore(100);

            // در هر فریم فقط یک آجر شکسته می‌شود
            break;
        }
    }

    private void addScore(int points) {

        score += points;

        if (score > highScore) {
            highScore = score;
            highScoreStorage.saveHighScore(highScore);
        }
    }

    private void loseLife() {

        lives--;

        if (lives <= 0) {
            lives = 0;
            gameState = GameState.GAME_OVER;
        } else {
            gameState = GameState.READY;
            resetBallPosition();
        }
    }

    private void resetBallPosition() {

        ball.setPosition(
                paddle.getX() + paddle.getWidth() / 2 - ball.getDiameter() / 2,
                paddle.getY() - ball.getDiameter()
        );
    }

    private void createBricks() {

        bricks.clear();

        int rows = 5;
        int cols = 8;

        int brickWidth = 85;
        int brickHeight = 25;
        int gap = 6;

        int startX =
                (800 - (cols * brickWidth + (cols - 1) * gap)) / 2;

        int startY = 60;

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                int x = startX + col * (brickWidth + gap);
                int y = startY + row * (brickHeight + gap);

                bricks.add(new Brick(x, y));
            }
        }
    }

    public void resetGame() {

        score = 0;
        lives = 3;
        gameState = GameState.READY;

        ball = new Ball();
        paddle = new Paddle();
        bricks = new ArrayList<>();

        createBricks();
        resetBallPosition();

        highScore = highScoreStorage.loadHighScore();
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public int getLives() {
        return lives;
    }

    public GameState getGameState() {
        return gameState;
    }

    public Ball getBall() {
        return ball;
    }

    public Paddle getPaddle() {
        return paddle;
    }

    public ArrayList<Brick> getBricks() {
        return bricks;
    }
}