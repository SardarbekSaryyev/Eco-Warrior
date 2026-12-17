package presenter;

import contract.GameContract;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import model.AchievementModel;
import model.Bullet;
import model.Destroyer;
import model.EcoWarrior;
import model.Entity;
import model.Fire;
import model.FloatingText;
import model.GameState;
import model.Particle;
import model.Scorch;
import sound.SoundManager;

public class GamePresenter implements GameContract.Presenter {
    private static final int MAX_WARRIOR = 6;
    private static final double SHOOT_RANGE = 150;

    private final GameContract.View view;
    private final AchievementModel model;
    private final SoundManager sound;
    private final Random random = new Random();

    private volatile GameState state = new GameState();
    private volatile boolean running;
    private String username = "";
    private int level;
    private int cooldownMax = 45;

    public GamePresenter(GameContract.View view, AchievementModel model, SoundManager sound) {
        this.view = view;
        this.model = model;
        this.sound = sound;
    }

    @Override
    public void start(String username) {
        this.username = username;
        this.state = new GameState();
        try {
            this.level = Math.min(5, model.getAchievement(username) / 500);
        } catch (SQLException e) {
            this.level = 0;
        }
        this.cooldownMax = Math.max(15, 45 - level * 6);
        spawnWarrior();
        spawnWarrior();
        spawnWarrior();
        state.setWaveBanner(150);
        running = true;
        Thread thread = new Thread(new GameLoop(this));
        thread.setDaemon(true);
        thread.start();
    }

    public boolean isRunning() {
        return running;
    }

    public void update() {
        if (!running) {
            return;
        }
        GameState s = state;
        int t = s.getTicks() + 1;
        s.setTicks(t);

        int newWave = 1 + t / GameState.WAVE_TICKS;
        if (newWave != s.getWave()) {
            s.setWave(newWave);
            s.setWaveBanner(150);
            sound.playWave();
            if (s.getWarriors().size() < MAX_WARRIOR) {
                spawnWarrior();
            }
        }
        if (s.getWaveBanner() > 0) {
            s.setWaveBanner(s.getWaveBanner() - 1);
        }
        s.setShake(s.getShake() < 0.3 ? 0 : s.getShake() * 0.88);

        tickAll(s.getWarriors());
        tickAll(s.getDestroyers());
        tickAll(s.getFires());
        tickAll(s.getBullets());

        spawnLogic(s, t);
        moveDestroyers(s);
        moveWarriors(s);
        moveBullets(s);
        updateEffects(s, t);

        s.getDestroyers().removeIf(Entity::isGone);
        s.getFires().removeIf(Entity::isGone);
        s.getBullets().removeIf(Entity::isGone);

        if (!s.getEcoBunker().isAlive()) {
            finish("Bunker Eco Warrior hancur!", false);
            return;
        }
        if (s.countAliveFires() >= GameState.MAX_FIRE) {
            finish("Hutan terbakar habis!", false);
            return;
        }
        view.refresh();
    }

    private void tickAll(List<? extends Entity> list) {
        for (Entity e : list) {
            e.tick();
        }
    }

    private void spawnLogic(GameState s, int t) {
        int wave = s.getWave();
        int interval = Math.max(50, 260 - wave * 26);
        int maxDestroyers = 3 + wave;
        boolean first = t == 60;
        if ((first || t % interval == 0) && s.countAliveDestroyers() < maxDestroyers) {
            spawnDestroyer(s, wave);
        }
        if (t % 360 == 0 && s.getWarriors().size() < MAX_WARRIOR) {
            spawnWarrior();
        }
    }

    private void spawnWarrior() {
        double homeX = GameState.WIDTH - 90 - random.nextInt(140);
        double homeY = GameState.HEIGHT - 90 - random.nextInt(140);
        state.getWarriors().add(new EcoWarrior(GameState.WIDTH - 60, GameState.HEIGHT - 60, homeX, homeY));
    }

    private void spawnDestroyer(GameState s, int wave) {
        int kind = Destroyer.NORMAL;
        int roll = random.nextInt(100);
        if (wave >= 3 && roll < 15 + wave * 2) {
            kind = Destroyer.BRUTE;
        } else if (wave >= 2 && roll < 40) {
            kind = Destroyer.RUNNER;
        }
        double bonus = Math.min(0.5, (wave - 1) * 0.06);
        int timer = Math.max(120, 150 + random.nextInt(150) - wave * 8);
        Destroyer d = new Destroyer(50 + random.nextInt(30), GameState.HEIGHT - 50 - random.nextInt(30), timer, kind, bonus);
        pickGoal(d);
        s.getDestroyers().add(d);
        burst(s, d.getX(), d.getY(), Particle.SMOKE, 3);
    }

    private void pickGoal(Destroyer d) {
        int toBunker = d.getKind() == Destroyer.BRUTE ? 65 : 22;
        if (random.nextInt(100) < toBunker) {
            d.setGoal(GameState.WIDTH - 60, GameState.HEIGHT - 60);
        } else {
            d.setGoal(120 + random.nextInt(GameState.WIDTH - 200), 60 + random.nextInt(GameState.HEIGHT - 170));
        }
    }

    private void moveDestroyers(GameState s) {
        for (Destroyer d : s.getDestroyers()) {
            if (!d.isAlive()) {
                continue;
            }
            d.moveToward(d.getGoalX(), d.getGoalY(), d.getSpeed());
            if (d.distanceTo(d.getGoalX(), d.getGoalY()) < 2) {
                pickGoal(d);
            }
            d.tickFire();
            if (d.getFireTimer() <= 0) {
                ignite(s, d);
                d.resetFireTimer(Math.max(160, 320 + random.nextInt(200) - s.getWave() * 14));
            }
            if (d.distanceTo(s.getEcoBunker()) < s.getEcoBunker().getSize()) {
                crash(s, d);
            }
        }
    }

    private void ignite(GameState s, Destroyer d) {
        if (s.countAliveFires() >= GameState.MAX_FIRE) {
            return;
        }
        double limit = GameState.BUNKER_RADIUS + 12;
        if (d.distanceTo(s.getEcoBunker()) < limit || d.distanceTo(s.getDestroyerBunker()) < limit) {
            return;
        }
        s.getFires().add(new Fire(d.getX(), d.getY(), random.nextDouble() * 100));
        burst(s, d.getX(), d.getY(), Particle.SPARK, 8);
        burst(s, d.getX(), d.getY(), Particle.SMOKE, 2);
        sound.playIgnite();
    }

    private void crash(GameState s, Destroyer d) {
        int damage = d.getKind() == Destroyer.BRUTE ? 2 : 1;
        for (int i = 0; i < damage; i++) {
            s.getEcoBunker().hit();
        }
        burst(s, d.getX(), d.getY(), Particle.SPARK, 18);
        burst(s, d.getX(), d.getY(), Particle.SMOKE, 5);
        s.getFloatingTexts().add(new FloatingText(d.getX(), d.getY() - 20, "-" + damage, FloatingText.RED));
        s.setShake(damage == 2 ? 14 : 9);
        sound.playBunkerHit();
        d.kill();
    }

    private void moveWarriors(GameState s) {
        for (EcoWarrior w : s.getWarriors()) {
            w.tickCooldown();
            Entity target = w.getTarget();
            if (target == null || !target.isAlive()) {
                w.setTarget(null);
                w.moveToward(w.getHomeX(), w.getHomeY(), 1.6);
                continue;
            }
            if (w.distanceTo(target) > SHOOT_RANGE) {
                w.moveToward(target.getX(), target.getY(), 2.3);
            } else {
                w.faceToward(target.getX());
                if (w.getCooldown() <= 0) {
                    s.getBullets().add(new Bullet(w.getX() + w.getFacing() * 12, w.getY() - 6, target));
                    w.setCooldown(cooldownMax);
                    w.triggerShoot();
                    burst(s, w.getX() + w.getFacing() * 14, w.getY() - 6, Particle.TRAIL, 3);
                    sound.playShoot();
                }
            }
        }
    }

    private void moveBullets(GameState s) {
        for (Bullet b : s.getBullets()) {
            if (!b.isAlive()) {
                continue;
            }
            Entity target = b.getTarget();
            if (!target.isAlive()) {
                b.kill();
                continue;
            }
            b.moveToward(target.getX(), target.getY(), 7.5);
            if (b.getAge() % 2 == 0 && s.getParticles().size() < 400) {
                s.getParticles().add(new Particle(b.getX(), b.getY(), 0, 0, 12, Particle.TRAIL, 3));
            }
            if (b.distanceTo(target) < 9) {
                b.kill();
                impact(s, target);
            }
        }
    }

    private void impact(GameState s, Entity target) {
        burst(s, target.getX(), target.getY(), Particle.WATER, 6);
        boolean dead = target.hit();
        sound.playHit();
        if (!dead) {
            return;
        }
        if (target instanceof Destroyer d) {
            s.addDestroyerDown(d.getPoints());
            burst(s, d.getX(), d.getY(), Particle.SPARK, 16);
            burst(s, d.getX(), d.getY(), Particle.SMOKE, 3);
            s.getFloatingTexts().add(new FloatingText(d.getX(), d.getY() - 24, "+" + d.getPoints(), FloatingText.GOLD));
            s.setShake(Math.max(s.getShake(), d.getKind() == Destroyer.BRUTE ? 7 : 3));
            sound.playDestroyerDown();
        } else if (target instanceof Fire f) {
            s.addFireOut();
            burst(s, f.getX(), f.getY(), Particle.WATER, 14);
            burst(s, f.getX(), f.getY(), Particle.SMOKE, 5);
            s.getFloatingTexts().add(new FloatingText(f.getX(), f.getY() - 24, "+5", FloatingText.BLUE));
            if (s.getScorches().size() >= 40) {
                s.getScorches().remove(0);
            }
            s.getScorches().add(new Scorch(f.getX(), f.getY() + 8, 16 + random.nextDouble() * 10));
            sound.playFireOut();
        }
    }

    private void updateEffects(GameState s, int t) {
        if (t % 8 == 0) {
            for (Fire f : s.getFires()) {
                if (f.isAlive() && s.getParticles().size() < 400) {
                    s.getParticles().add(new Particle(f.getX() + (random.nextDouble() - 0.5) * 8, f.getY() - 14,
                            (random.nextDouble() - 0.5) * 0.4, -0.6 - random.nextDouble() * 0.4, 55,
                            Particle.SMOKE, 5 + random.nextDouble() * 3));
                }
            }
        }
        for (Particle p : s.getParticles()) {
            p.update();
        }
        s.getParticles().removeIf(p -> !p.isAlive());
        for (FloatingText f : s.getFloatingTexts()) {
            f.update();
        }
        s.getFloatingTexts().removeIf(f -> !f.isAlive());
    }

    private void burst(GameState s, double x, double y, int type, int count) {
        for (int i = 0; i < count && s.getParticles().size() < 400; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.6 + random.nextDouble() * 2.6;
            double vx = Math.cos(angle) * speed;
            double vy = Math.sin(angle) * speed;
            int life = 22 + random.nextInt(18);
            double size = 2.5 + random.nextDouble() * 2.5;
            if (type == Particle.WATER) {
                vy -= 1.2;
            } else if (type == Particle.SMOKE) {
                vx *= 0.3;
                vy = -0.5 - random.nextDouble() * 0.7;
                life = 45 + random.nextInt(20);
                size = 5 + random.nextDouble() * 5;
            } else if (type == Particle.SPARK) {
                vx *= 1.4;
                vy *= 1.4;
                life = 16 + random.nextInt(12);
            } else if (type == Particle.TRAIL) {
                vx *= 0.4;
                vy *= 0.4;
                life = 14;
                size = 2;
            }
            s.getParticles().add(new Particle(x, y, vx, vy, life, type, size));
        }
    }

    @Override
    public void onMouseClick(int x, int y) {
        if (!running) {
            return;
        }
        GameState s = state;
        Entity target = null;
        double best = Double.MAX_VALUE;
        for (Destroyer d : s.getDestroyers()) {
            double dist = d.distanceTo(x, y);
            if (d.isAlive() && dist <= d.getSize() / 2.0 + 14 && dist < best) {
                best = dist;
                target = d;
            }
        }
        if (target == null) {
            for (Fire f : s.getFires()) {
                double dist = f.distanceTo(x, y);
                if (f.isAlive() && dist <= f.getSize() / 2.0 + 14 && dist < best) {
                    best = dist;
                    target = f;
                }
            }
        }
        if (target == null) {
            burst(s, x, y, Particle.TRAIL, 4);
            return;
        }
        EcoWarrior chosen = nearestWarrior(s, target, true);
        if (chosen == null) {
            chosen = nearestWarrior(s, target, false);
        }
        if (chosen != null) {
            chosen.setTarget(target);
            burst(s, target.getX(), target.getY(), Particle.TRAIL, 8);
            sound.playClick();
        }
    }

    private EcoWarrior nearestWarrior(GameState s, Entity target, boolean onlyIdle) {
        EcoWarrior best = null;
        double bestDistance = Double.MAX_VALUE;
        for (EcoWarrior w : s.getWarriors()) {
            if (onlyIdle && !w.isIdle()) {
                continue;
            }
            double d = w.distanceTo(target);
            if (d < bestDistance) {
                bestDistance = d;
                best = w;
            }
        }
        return best;
    }

    @Override
    public void onSpace() {
        finish("Permainan dihentikan.", true);
    }

    private synchronized void finish(String message, boolean byUser) {
        if (!running) {
            return;
        }
        running = false;
        GameState s = state;
        if (!byUser) {
            sound.playGameOver();
        }
        String text = message + "\nWave: " + s.getWave()
                + "\nDestroyer: " + s.getDestroyerDown()
                + "\nFire: " + s.getFireOut()
                + "\nAchievement: +" + s.getScore();
        try {
            model.addResult(username, s.getDestroyerDown(), s.getFireOut(), s.getScore());
        } catch (SQLException e) {
            text += "\n(Gagal menyimpan: " + e.getMessage() + ")";
        }
        view.gameEnded(text, byUser);
    }

    @Override
    public GameState getState() {
        return state;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public int getLevel() {
        return level;
    }
}
