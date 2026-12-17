package model;

public abstract class Entity {
    protected double x;
    protected double y;
    protected int size;
    protected int hp;
    protected int maxHp;
    protected int facing = 1;
    protected double animPhase;
    protected int age;
    protected int hitFlash;
    protected int fadeFrames;
    protected int deathTimer;
    protected boolean moving;

    public Entity(double x, double y, int size, int hp) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.hp = hp;
        this.maxHp = hp;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getSize() {
        return size;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getFacing() {
        return facing;
    }

    public double getAnimPhase() {
        return animPhase;
    }

    public int getAge() {
        return age;
    }

    public int getHitFlash() {
        return hitFlash;
    }

    public int getFadeFrames() {
        return fadeFrames;
    }

    public int getDeathTimer() {
        return deathTimer;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public boolean isGone() {
        return hp <= 0 && deathTimer <= 0;
    }

    public double getDeathProgress() {
        if (fadeFrames == 0) {
            return 1.0;
        }
        return 1.0 - (double) deathTimer / fadeFrames;
    }

    public void kill() {
        if (hp > 0) {
            hp = 0;
            deathTimer = fadeFrames;
        }
    }

    public boolean hit() {
        if (hp <= 0) {
            return true;
        }
        hp--;
        hitFlash = 6;
        if (hp <= 0) {
            deathTimer = fadeFrames;
        }
        return hp <= 0;
    }

    public boolean isMoving() {
        return moving;
    }

    public void tick() {
        age++;
        moving = false;
        if (hitFlash > 0) {
            hitFlash--;
        }
        if (hp <= 0 && deathTimer > 0) {
            deathTimer--;
        }
    }

    public double distanceTo(double tx, double ty) {
        return Math.hypot(tx - x, ty - y);
    }

    public double distanceTo(Entity other) {
        return distanceTo(other.x, other.y);
    }

    public void faceToward(double tx) {
        facing = tx >= x ? 1 : -1;
    }

    public void moveToward(double tx, double ty, double speed) {
        double d = distanceTo(tx, ty);
        if (d < 0.0001) {
            return;
        }
        double step = Math.min(d, speed);
        double dx = (tx - x) / d * step;
        double dy = (ty - y) / d * step;
        x += dx;
        y += dy;
        if (Math.abs(dx) > 0.05) {
            facing = dx > 0 ? 1 : -1;
        }
        if (step > 0.01) {
            moving = true;
        }
        animPhase += step;
    }
}
