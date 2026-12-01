import acm.graphics.*;
import acm.program.*;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class Game extends GraphicsProgram {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private GameEngine engine;
    private GameController controller;

    private GRect paddleShape;
    private GOval ballShape;
    private GRect[] brickShapes;

    private GLabel scoreLabel;
    private GLabel livesLabel;
    private GLabel highScoreLabel;
    private GLabel stateLabel;

    @Override
    public void init() {
        setSize(WIDTH, HEIGHT);

        engine = new GameEngine();
        controller = new GameController(engine);

        createGameObjects();
        addKeyListeners();
    }

    private void createGameObjects() {

        removeAll();

        scoreLabel = new GLabel("Score: 0", 15, 25);
        scoreLabel.setFont("SansSerif-18");
        add(scoreLabel);

        highScoreLabel = new GLabel("High Score: " + engine.getHighScore(), 250, 25);
        highScoreLabel.setFont("SansSerif-18");
        add(highScoreLabel);

        livesLabel = new GLabel("Lives: " + engine.getLives(), 500, 25);
        livesLabel.setFont("SansSerif-18");
        add(livesLabel);

        stateLabel = new GLabel("", 300, 320);
        stateLabel.setFont("SansSerif-24");
        add(stateLabel);

        createPaddle();
        createBall();
        createBrickShapes();

        updateShapes();
        updateLabels();
    }

    private void createPaddle() {

        Paddle paddle = engine.getPaddle();

        paddleShape = new GRect(
                paddle.getX(),
                paddle.getY(),
                paddle.getWidth(),
                paddle.getHeight()
        );

        paddleShape.setFilled(true);
        paddleShape.setColor(Color.BLUE);

        add(paddleShape);
    }

    private void createBall() {

        Ball ball = engine.getBall();

        ballShape = new GOval(
                ball.getX(),
                ball.getY(),
                ball.getDiameter(),
                ball.getDiameter()
        );

        ballShape.setFilled(true);
        ballShape.setColor(Color.RED);

        add(ballShape);
    }

    private void createBrickShapes() {

        ArrayList<Brick> bricks = engine.getBricks();

        brickShapes = new GRect[bricks.size()];

        Color[] colors = {
                Color.RED,
                Color.ORANGE,
                Color.YELLOW,
                Color.GREEN,
                Color.CYAN
        };

        for (int i = 0; i < bricks.size(); i++) {

            Brick brick = bricks.get(i);

            GRect shape = new GRect(
                    brick.getX(),
                    brick.getY(),
                    brick.getWidth(),
                    brick.getHeight()
            );

            shape.setFilled(true);
            shape.setColor(colors[i / 8]);

            add(shape);

            brickShapes[i] = shape;
        }
    }

    @Override
    public void run() {

        while (true) {

            engine.update();

            updateBricks();
            updateShapes();
            updateLabels();

            pause(16);
        }
    }

    /**
     * Synchronizes the brick graphics with the engine.
     * Safely removes destroyed bricks without changing array indices.
     */
    private void updateBricks() {

        ArrayList<Brick> currentBricks = engine.getBricks();

        for (int i = 0; i < brickShapes.length; i++) {

            GRect shape = brickShapes[i];

            if (shape == null) {
                continue;
            }

            boolean brickExists = false;

            for (Brick brick : currentBricks) {

                if (brick.getX() == (int) shape.getX()
                        && brick.getY() == (int) shape.getY()) {

                    brickExists = true;
                    break;
                }
            }

            if (!brickExists) {
                remove(shape);
                brickShapes[i] = null;
            }
        }
    }

    private void updateShapes() {

        Paddle paddle = engine.getPaddle();
        Ball ball = engine.getBall();

        paddleShape.setLocation(
                paddle.getX(),
                paddle.getY()
        );

        ballShape.setLocation(
                ball.getX(),
                ball.getY()
        );
    }

    private void updateLabels() {

        scoreLabel.setLabel("Score: " + engine.getScore());

        highScoreLabel.setLabel(
                "High Score: " + engine.getHighScore()
        );

        livesLabel.setLabel(
                "Lives: " + engine.getLives()
        );

        GameState state = engine.getGameState();

        switch (state) {

            case READY:
                stateLabel.setLabel("READY - Press SPACE");
                break;

            case RUNNING:
                stateLabel.setLabel("");
                break;

            case PAUSED:
                stateLabel.setLabel("PAUSED - Press P");
                break;

            case GAME_OVER:
                stateLabel.setLabel("GAME OVER - Press R");
                break;

            case VICTORY:
                stateLabel.setLabel("YOU WIN! - Press R");
                break;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {

        boolean resetRequested = controller.handleKeyPressed(e);

        if (resetRequested) {
            resetGameDisplay();
            return;
        }

        updateShapes();
        updateLabels();
    }

    private void resetGameDisplay() {

        engine.resetGame();

        removeAll();

        createGameObjects();
    }

    public static void main(String[] args) {
        new Game().start();
    }
}