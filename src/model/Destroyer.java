package model;

public class Destroyer extends Entity {
    public static final int NORMAL = 0;
    public static final int RUNNER = 1;
    public static final int BRUTE = 2;

    private final int kind;
    private final double speed;
    private double goalX;
    private double goalY;
    private int fireTimer;

    public Destroyer(double x, double y, int fireTimer, int kind, double speedBonus) {
        super(x, y, sizeOf(kind), hpOf(kind));
        this.kind = kind;
        this.speed = baseSpeed(kind) + speedBonus;
        this.goalX = x;
        this.goalY = y;
        this.fireTimer = fireTimer;
        this.fadeFrames = 24;
    }

    private static int sizeOf(int kind) {
        if (kind == RUNNER) {
            return 22;
        }
        return kind == BRUTE ? 34 : 26;
    }

    private static int hpOf(int kind) {
        if (kind == RUNNER) {
            return 2;
        }
        return kind == BRUTE ? 6 : 3;
    }

    private static double baseSpeed(int kind) {
        if (kind == RUNNER) {
            return 1.9;
        }
        return kind == BRUTE ? 0.8 : 1.2;
    }

    public int getKind() {
        return kind;
    }

    public int getPoints() {
        if (kind == RUNNER) {
            return 15;
        }
        return kind == BRUTE ? 30 : 10;
    }

    public double getSpeed() {
        return speed;
    }

    public double getGoalX() {
        return goalX;
    }

    public double getGoalY() {
        return goalY;
    }

    public void setGoal(double goalX, double goalY) {
        this.goalX = goalX;
        this.goalY = goalY;
    }

    public int getFireTimer() {
        return fireTimer;
    }

    public void tickFire() {
        fireTimer--;
    }

    public void resetFireTimer(int value) {
        fireTimer = value;
    }
}
