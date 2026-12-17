package sound;

public class SoundManager {
    public static final int MENU = 0;
    public static final int GAME = 1;

    private final Mixer mixer = new Mixer();
    private final float[][] tracks = new float[2][];
    private volatile float[] shoot;
    private volatile float[] hit;
    private volatile float[] fireOut;
    private volatile float[] destroyerDown;
    private volatile float[] bunkerHit;
    private volatile float[] ignite;
    private volatile float[] wave;
    private volatile float[] gameOver;
    private volatile float[] click;
    private int wanted = -1;
    private int playing = -1;
    private float volume = 0.6f;
    private volatile boolean muted;

    public SoundManager() {
        if (!mixer.isReady()) {
            return;
        }
        Thread loader = new Thread(this::load, "audio-loader");
        loader.setDaemon(true);
        loader.start();
    }

    private static final String DIR = "assets/sounds/";

    private static float[] load(String name) {
        float[] data = WavLoader.load(DIR + name + ".wav");
        if (data == null) {
            System.err.println("File suara tidak ditemukan: " + DIR + name + ".wav");
        }
        return data;
    }

    private void load() {
        shoot = load("sfx_shoot");
        hit = load("sfx_hit");
        fireOut = load("sfx_fire_out");
        destroyerDown = load("sfx_destroyer_down");
        bunkerHit = load("sfx_bunker_hit");
        ignite = load("sfx_ignite");
        wave = load("sfx_wave");
        gameOver = load("sfx_game_over");
        click = load("sfx_click");
        storeTrack(MENU, load("bgm_menu"));
        storeTrack(GAME, load("bgm_game"));
    }

    private synchronized void storeTrack(int track, float[] data) {
        tracks[track] = data;
        apply();
    }

    public synchronized void playMusic(int track) {
        wanted = track;
        apply();
    }

    private void apply() {
        if (wanted < 0 || wanted == playing || tracks[wanted] == null) {
            return;
        }
        mixer.playMusic(tracks[wanted]);
        playing = wanted;
    }

    public synchronized void stopMusic() {
        wanted = -1;
        playing = -1;
        mixer.stopMusic();
    }

    public synchronized void setVolume(float value) {
        volume = Math.max(0f, Math.min(1f, value));
        pushVolume();
    }

    public synchronized boolean toggleMute() {
        muted = !muted;
        pushVolume();
        return muted;
    }

    public boolean isMuted() {
        return muted;
    }

    private void pushVolume() {
        mixer.setMaster(muted ? 0f : volume);
    }

    private void play(float[] data, float gain) {
        if (data != null) {
            mixer.playSfx(data, gain);
        }
    }

    public void playShoot() {
        play(shoot, 0.8f);
    }

    public void playHit() {
        play(hit, 0.8f);
    }

    public void playFireOut() {
        play(fireOut, 0.9f);
    }

    public void playDestroyerDown() {
        play(destroyerDown, 1f);
    }

    public void playBunkerHit() {
        play(bunkerHit, 1f);
    }

    public void playIgnite() {
        play(ignite, 0.7f);
    }

    public void playWave() {
        play(wave, 0.9f);
    }

    public void playGameOver() {
        play(gameOver, 1f);
    }

    public void playClick() {
        play(click, 0.8f);
    }
}
