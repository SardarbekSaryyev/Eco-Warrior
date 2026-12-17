package model;

public class EcoWarrior extends Entity {
    private volatile Entity target;
    private final double homeX;
    private final double homeY;
    private int cooldown;
    private int shootAnim;

    public EcoWarrior(double x, double y, double homeX, double homeY) {
        super(x, y, 28, 1);
        this.homeX = homeX;
        this.homeY = homeY;
    }

    public Entity getTarget() {
        return target;
    }

    public void setTarget(Entity target) {
        this.target = target;
    }

    public boolean isIdle() {
        Entity t = target;
        return t == null || !t.isAlive();
    }

    public double getHomeX() {
        return homeX;
    }

    public double getHomeY() {
        return homeY;
    }

    public int getCooldown() {
        return cooldown;
    }

    public void setCooldown(int cooldown) {
        this.cooldown = cooldown;
    }

    public void tickCooldown() {
        if (cooldown > 0) {
            cooldown--;
        }
    }

    public int getShootAnim() {
        return shootAnim;
    }

    public void triggerShoot() {
        shootAnim = 10;
    }

    @Override
    public void tick() {
        super.tick();
        if (shootAnim > 0) {
            shootAnim--;
        }
    }
}
