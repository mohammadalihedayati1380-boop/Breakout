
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

    // Start game
    public void startGame() {
        if (gameState == GameState.READY) {
            gameState = GameState.RUNNING;
        }
    }

    // Pause game
    public void pauseGame() {
        if (gameState == GameState.RUNNING) {
            gameState = GameState.PAUSED;
        }
    }

    // Resume game
    public void resumeGame() {
        if (gameState == GameState.PAUSED) {
            gameState = GameState.RUNNING;
        }
    }

    // Move paddle left
    public void movePaddleLeft() {
        paddle.moveLeft();
    }

    // Move paddle right
    public void movePaddleRight() {
        paddle.moveRight();
    }

    // Update game
    public void update() {

        if (gameState != GameState.RUNNING) {
            return;
        }

        ball.move();

        // Wall collision
        if (ball.getX() <= 0
                || ball.getX() + ball.getDiameter() >= 800) {
            ball.bounceX();
        }

        // Ceiling collision
        if (ball.getY() <= 0) {
            ball.bounceY();
        }

        // Paddle collision
        checkPaddleCollision();

        // Brick collision
        checkBrickCollision();

        // Victory check
        if (bricks.isEmpty()) {
            gameState = GameState.VICTORY;
        }

        // Ball lost
        if (ball.getY() + ball.getDiameter() >= 600) {
            loseLife();
        }
    }

    // Paddle collision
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

            // Prevent repeated collision
            ball.setPosition(
                    ball.getX(),
                    paddle.getY() - ball.getDiameter()
            );

            ball.bounceFromPaddle(offset);
        }
    }

    // Brick collision using AABB
    private void checkBrickCollision() {

        for (int i = 0; i < bricks.size(); i++) {

            Brick brick = bricks.get(i);

            // Check overlap
            boolean collision =
                    ball.getX() + ball.getDiameter() >= brick.getX()
                            && ball.getX() <= brick.getX() + brick.getWidth()
                            && ball.getY() + ball.getDiameter() >= brick.getY()
                            && ball.getY() <= brick.getY() + brick.getHeight();

            if (collision) {

                // Calculate overlap on X axis
                int overlapX =
                        Math.min(
                                ball.getX() + ball.getDiameter(),
                                brick.getX() + brick.getWidth()
                        )
                                - Math.max(ball.getX(), brick.getX());

                // Calculate overlap on Y axis
                int overlapY =
                        Math.min(
                                ball.getY() + ball.getDiameter(),
                                brick.getY() + brick.getHeight()
                        )
                                - Math.max(ball.getY(), brick.getY());

                brick.destroy();
                bricks.remove(i);

                // Reverse the axis with smaller overlap
                if (overlapX < overlapY) {
                    ball.bounceX();
                } else {
                    ball.bounceY();
                }

                addScore(100);

                break;
            }
        }
    }

    // Add score and update high score
    private void addScore(int points) {

        score += points;

        if (score > highScore) {
            highScore = score;
            highScoreStorage.saveHighScore(highScore);
        }
    }

    // Lose a life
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

    // Reset ball position
    private void resetBallPosition() {

        ball.setPosition(
                paddle.getX() + paddle.getWidth() / 2 - 8,
                paddle.getY() - ball.getDiameter()
        );
    }

    // Create bricks
    private void createBricks() {

        bricks.clear();

        int rows = 5;
        int cols = 8;

        int brickWidth = 85;
        int brickHeight = 25;
        int gap = 6;

        int startX = 47;
        int startY = 60;

        for (int row = 0; row < rows; row++) {

            for (int col = 0; col < cols; col++) {

                int x = startX + col * (brickWidth + gap);
                int y = startY + row * (brickHeight + gap);

                bricks.add(new Brick(x, y));
            }
        }
    }

    // Reset game
    public void resetGame() {

        score = 0;
        lives = 3;

        gameState = GameState.READY;

        ball = new Ball();
        paddle = new Paddle();

        bricks = new ArrayList<>();

        createBricks();

        resetBallPosition();

        // High score is not reset
        highScore = highScoreStorage.loadHighScore();
    }

    // Get score
    public int getScore() {
        return score;
    }

    // Get high score
    public int getHighScore() {
        return highScore;
    }

    // Get lives
    public int getLives() {
        return lives;
    }

    // Get game state
    public GameState getGameState() {
        return gameState;
    }

    // Get ball
    public Ball getBall() {
        return ball;
    }

    // Get paddle
    public Paddle getPaddle() {
        return paddle;
    }

    // Get bricks
    public ArrayList<Brick> getBricks() {
        return bricks;
    }
}