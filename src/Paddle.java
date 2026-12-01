public class Paddle {

    private int x;
    private final int y;
    private final int width;
    private final int height;
    private final int speed;

    public Paddle() {
        x = 350;
        y = 545;
        width = 100;
        height = 15;
        speed = 8;
    }

    public void moveLeft() {
        x -= speed;

        if (x < 0) {
            x = 0;
        }
    }

    public void moveRight() {
        x += speed;

        if (x > 700) {
            x = 700;
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}