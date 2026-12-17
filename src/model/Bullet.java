package model;

public class Bullet extends Entity {
    private final Entity target;

    public Bullet(double x, double y, Entity target) {
        super(x, y, 10, 1);
        this.target = target;
    }

    public Entity getTarget() {
        return target;
    }
}
