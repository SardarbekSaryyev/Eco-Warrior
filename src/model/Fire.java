package model;

public class Fire extends Entity {
    private final double seed;

    public Fire(double x, double y, double seed) {
        super(x, y, 28, 2);
        this.seed = seed;
        this.fadeFrames = 18;
    }

    public double getSeed() {
        return seed;
    }
}
