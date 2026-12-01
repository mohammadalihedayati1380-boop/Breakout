
import acm.graphics.GRect;
import acm.graphics.GOval;
import acm.graphics.GLabel;
import acm.program.GraphicsProgram;

import java.awt.Color;
import java.util.ArrayList;

public class Game extends GraphicsProgram {

    private GameEngine engine;
    private GameController controller;

    private GRect paddleShape;
    private GOval ballShape;

    private GLabel scoreLabel;
    private GLabel livesLabel;
    private GLabel highScoreLabel;
    private GLabel stateLabel;

    private ArrayList<Brick> displayedBricks;
    private ArrayList<GRect> brickShapes;

    public void run() {

        setSize(800, 600);
        setBackground(Color.BLACK);

        engine = new GameEngine();
        controller = new GameController(engine);

        displayedBricks = new ArrayList<>();
        brickShapes = new ArrayList<>();

        drawPaddle();
        drawBall();
        drawBricks();
        drawLabels();

        addKeyListeners();
        requestFocus();

        while (true) {

            engine.update();

            updateBricks();
            updateShapes();
            updateLabels();

            pause(20);
        }
    }

    // Draw paddle
    private void drawPaddle() {

        paddleShape = new GRect(
                engine.getPaddle().getX(),
                engine.getPaddle().getY(),
                engine.getPaddle().getWidth(),
                engine.getPaddle().getHeight()
        );

        paddleShape.setFilled(true);
        paddleShape.setFillColor(Color.CYAN);
        paddleShape.setColor(Color.CYAN);

        add(paddleShape);
    }

    // Draw ball
    private void drawBall() {

        ballShape = new GOval(
                engine.getBall().getX(),
                engine.getBall().getY(),
                engine.getBall().getDiameter(),
                engine.getBall().getDiameter()
        );

        ballShape.setFilled(true);
        ballShape.setFillColor(Color.WHITE);
        ballShape.setColor(Color.WHITE);

        add(ballShape);
    }

    // Draw bricks
    private void drawBricks() {

        for (Brick brick : engine.getBricks()) {

            GRect shape = new GRect(
                    brick.getX(),
                    brick.getY(),
                    brick.getWidth(),
                    brick.getHeight()
            );

            shape.setFilled(true);
            shape.setFillColor(Color.RED);
            shape.setColor(Color.WHITE);

            add(shape);

            displayedBricks.add(brick);
            brickShapes.add(shape);
        }
    }

    // Draw labels
    private void drawLabels() {

        scoreLabel = new GLabel("Score: 0", 20, 30);
        scoreLabel.setColor(Color.WHITE);
        add(scoreLabel);

        livesLabel = new GLabel("Lives: 3", 150, 30);
        livesLabel.setColor(Color.WHITE);
        add(livesLabel);

        highScoreLabel = new GLabel(
                "High Score: " + engine.getHighScore(),
                260,
                30
        );

        highScoreLabel.setColor(Color.YELLOW);
        add(highScoreLabel);

        stateLabel = new GLabel(
                "READY - Press SPACE",
                500,
                30
        );

        stateLabel.setColor(Color.YELLOW);
        stateLabel.setFont("Arial-Bold-18");

        add(stateLabel);
    }

    // Update paddle and ball positions
    private void updateShapes() {

        paddleShape.setLocation(
                engine.getPaddle().getX(),
                engine.getPaddle().getY()
        );

        ballShape.setLocation(
                engine.getBall().getX(),
                engine.getBall().getY()
        );
    }

    // Remove destroyed bricks
    private void updateBricks() {

        ArrayList<Brick> currentBricks = engine.getBricks();

        for (int i = displayedBricks.size() - 1; i >= 0; i--) {

            Brick brick = displayedBricks.get(i);

            if (!currentBricks.contains(brick)) {

                remove(brickShapes.get(i));

                displayedBricks.remove(i);
                brickShapes.remove(i);
            }
        }
    }

    // Update labels
    private void updateLabels() {

        scoreLabel.setLabel("Score: " + engine.getScore());

        livesLabel.setLabel("Lives: " + engine.getLives());

        highScoreLabel.setLabel(
                "High Score: " + engine.getHighScore()
        );

        if (engine.getGameState() == GameState.READY) {

            stateLabel.setLabel("READY - Press SPACE");

        } else if (engine.getGameState() == GameState.RUNNING) {

            stateLabel.setLabel("RUNNING");

        } else if (engine.getGameState() == GameState.PAUSED) {

            stateLabel.setLabel("PAUSED - Press P");

        } else if (engine.getGameState() == GameState.GAME_OVER) {

            stateLabel.setLabel("GAME OVER - Press R");

        } else if (engine.getGameState() == GameState.VICTORY) {

            stateLabel.setLabel("YOU WIN! - Press R");
        }
    }

    // Keyboard control through GameController
    public void keyPressed(java.awt.event.KeyEvent e) {

        boolean resetRequested = controller.handleKeyPressed(e);

        if (resetRequested) {
            resetGame();
        }
    }

    // Reset game
    private void resetGame() {

        remove(paddleShape);
        remove(ballShape);

        for (GRect shape : brickShapes) {
            remove(shape);
        }

        displayedBricks.clear();
        brickShapes.clear();

        engine.resetGame();

        drawPaddle();
        drawBall();
        drawBricks();

        updateLabels();
    }
}