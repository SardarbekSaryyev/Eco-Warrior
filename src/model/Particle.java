package model;

public class Particle {
    public static final int WATER = 0;
    public static final int SMOKE = 1;
    public static final int SPARK = 2;
    public static final int TRAIL = 3;

    private double x;
    private double y;
    private double vx;
    private double vy;
    private int life;
    private final int maxLife;
    private final int type;
    private final double size;

    public Particle(double x, double y, double vx, double vy, int life, int type, double size) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.type = type;
        this.size = size;
    }

    public void update() {
        x += vx;
        y += vy;
        if (type == WATER) {
            vy += 0.15;
        } else if (type == SMOKE) {
            vx *= 0.99;
        } else {
            vx *= 0.92;
            vy *= 0.92;
        }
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

    public int getType() {
        return type;
    }

    public double getSize() {
        return size;
    }
}
