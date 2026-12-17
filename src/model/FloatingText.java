package model;

public class FloatingText {
    public static final int GOLD = 0;
    public static final int BLUE = 1;
    public static final int RED = 2;

    private final double x;
    private double y;
    private final String text;
    private final int color;
    private int life;
    private final int maxLife;

    public FloatingText(double x, double y, String text, int color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
        this.life = 50;
        this.maxLife = 50;
    }

    public void update() {
        y -= 0.8;
        life--;
    }

    public boolean isAlive() {
        return life > 0;
    }

    public double getProgress() {
        return 1.0 - (double) life / maxLife;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getText() {
        return text;
    }

    public int getColor() {
        return color;
    }
}
