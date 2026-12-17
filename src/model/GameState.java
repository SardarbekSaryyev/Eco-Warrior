package model;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameState {
    public static final int WIDTH = 900;
    public static final int HEIGHT = 600;
    public static final int BUNKER_RADIUS = 95;
    public static final int MAX_FIRE = 14;
    public static final int WAVE_TICKS = 1800;

    private final List<EcoWarrior> warriors = new CopyOnWriteArrayList<>();
    private final List<Destroyer> destroyers = new CopyOnWriteArrayList<>();
    private final List<Fire> fires = new CopyOnWriteArrayList<>();
    private final List<Bullet> bullets = new CopyOnWriteArrayList<>();
    private final List<Particle> particles = new CopyOnWriteArrayList<>();
    private final List<FloatingText> floatingTexts = new CopyOnWriteArrayList<>();
    private final List<Scorch> scorches = new CopyOnWriteArrayList<>();
    private final Bunker ecoBunker = new Bunker(WIDTH, HEIGHT, BUNKER_RADIUS, 5);
    private final Bunker destroyerBunker = new Bunker(0, HEIGHT, BUNKER_RADIUS, 1);
    private int destroyerDown;
    private int fireOut;
    private int score;
    private int wave = 1;
    private int waveBanner;
    private int ticks;
    private volatile double shake;

    public List<EcoWarrior> getWarriors() {
        return warriors;
    }

    public List<Destroyer> getDestroyers() {
        return destroyers;
    }

    public List<Fire> getFires() {
        return fires;
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public List<Particle> getParticles() {
        return particles;
    }

    public List<FloatingText> getFloatingTexts() {
        return floatingTexts;
    }

    public List<Scorch> getScorches() {
        return scorches;
    }

    public Bunker getEcoBunker() {
        return ecoBunker;
    }

    public Bunker getDestroyerBunker() {
        return destroyerBunker;
    }

    public int getDestroyerDown() {
        return destroyerDown;
    }

    public int getFireOut() {
        return fireOut;
    }

    public void addDestroyerDown(int points) {
        destroyerDown++;
        score += points;
    }

    public void addFireOut() {
        fireOut++;
        score += 5;
    }

    public int getScore() {
        return score;
    }

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public int getWaveBanner() {
        return waveBanner;
    }

    public void setWaveBanner(int waveBanner) {
        this.waveBanner = waveBanner;
    }

    public int getTicks() {
        return ticks;
    }

    public void setTicks(int ticks) {
        this.ticks = ticks;
    }

    public double getShake() {
        return shake;
    }

    public void setShake(double shake) {
        this.shake = shake;
    }

    public int countAliveFires() {
        int n = 0;
        for (Fire f : fires) {
            if (f.isAlive()) {
                n++;
            }
        }
        return n;
    }

    public int countAliveDestroyers() {
        int n = 0;
        for (Destroyer d : destroyers) {
            if (d.isAlive()) {
                n++;
            }
        }
        return n;
    }
}
