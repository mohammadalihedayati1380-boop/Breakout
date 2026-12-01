import java.awt.event.KeyEvent;

public class GameController {

    private GameEngine engine;

    public GameController(GameEngine engine) {
        this.engine = engine;
    }

    public boolean handleKeyPressed(KeyEvent e) {

        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT) {
            engine.movePaddleLeft();
        }

        if (key == KeyEvent.VK_RIGHT) {
            engine.movePaddleRight();
        }

        if (key == KeyEvent.VK_SPACE) {
            engine.startGame();
        }

        if (key == KeyEvent.VK_P) {

            if (engine.getGameState() == GameState.RUNNING) {
                engine.pauseGame();
            }
            else if (engine.getGameState() == GameState.PAUSED) {
                engine.resumeGame();
            }
        }

        if (key == KeyEvent.VK_R) {
            return true;
        }

        return false;
    }
}