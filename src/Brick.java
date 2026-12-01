public class Brick {

    private int x;
    private int y;
    private int width;
    private int height;
    private boolean destroyed;

    public Brick(int x, int y) {
        this.x = x;
        this.y = y;
        width = 85;
        height = 25;
        destroyed = false;
    }

    public void destroy() {
        destroyed = true;
    }

    public boolean isDestroyed() {
        return destroyed;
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