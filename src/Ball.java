public class Ball {

    private int x, y, diameter;
    private double xSpeed, ySpeed, speed;

    public Ball() {
        x = 392;
        y = 529;
        diameter = 16;
        speed = 6.0;

        xSpeed = 4.242640687;
        ySpeed = -4.242640687;
    }

    public void move() {
        x += xSpeed;
        y += ySpeed;
    }

    public void bounceX() {
        xSpeed = -xSpeed;
    }

    public void bounceY() {
        ySpeed = -ySpeed;
    }

    public void bounceFromPaddle(double offset) {
        double angle = Math.toRadians(offset * 60);

        xSpeed = speed * Math.sin(angle);
        ySpeed = -speed * Math.cos(angle);
    }

    public boolean isMovingDown() {
        return ySpeed > 0;
    }

    public void setPosition(int newX, int newY) {
        x = newX;
        y = newY;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getDiameter() {
        return diameter;
    }
}