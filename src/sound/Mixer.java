package sound;

import java.util.Arrays;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

class Mixer implements Runnable {
    static final int RATE = 44100;
    private static final int FRAMES = 512;
    private static final int MAX_VOICES = 24;
    private static final float FADE = 1f / (1.2f * RATE);
    private static final float MUSIC_LEVEL = 0.5f;
    private static final float SFX_LEVEL = 0.9f;

    private static class Voice {
        final float[] data;
        final boolean music;
        final boolean loop;
        final float gain;
        volatile float target;
        float current;
        int pos;
        boolean done;

        Voice(float[] data, boolean music, boolean loop, float gain) {
            this.data = data;
            this.music = music;
            this.loop = loop;
            this.gain = gain;
            this.target = 1f;
        }
    }

    private final CopyOnWriteArrayList<Voice> voices = new CopyOnWriteArrayList<>();
    private volatile float master = 0.6f;
    private SourceDataLine line;
    private volatile boolean ready;

    Mixer() {
        try {
            AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
            line = AudioSystem.getSourceDataLine(format);
            line.open(format, 5120);
            line.start();
            ready = true;
            Thread thread = new Thread(this, "audio-mixer");
            thread.setDaemon(true);
            thread.start();
        } catch (Exception e) {
            ready = false;
        }
    }

    boolean isReady() {
        return ready;
    }

    void setMaster(float value) {
        master = Math.max(0f, Math.min(1f, value));
    }

    void playSfx(float[] data, float gain) {
        if (!ready || voices.size() >= MAX_VOICES) {
            return;
        }
        voices.add(new Voice(data, false, false, gain));
    }

    void playMusic(float[] data) {
        if (!ready) {
            return;
        }
        for (Voice v : voices) {
            if (v.music) {
                v.target = 0f;
            }
        }
        Voice voice = new Voice(data, true, true, 1f);
        voice.current = 0f;
        voices.add(voice);
    }

    void stopMusic() {
        for (Voice v : voices) {
            if (v.music) {
                v.target = 0f;
            }
        }
    }

    @Override
    public void run() {
        float[] mix = new float[FRAMES];
        byte[] out = new byte[FRAMES * 2];
        while (ready) {
            Arrays.fill(mix, 0f);
            for (Voice v : voices) {
                if (v.done) {
                    continue;
                }
                float level = (v.music ? MUSIC_LEVEL : SFX_LEVEL) * v.gain;
                float[] d = v.data;
                for (int i = 0; i < FRAMES; i++) {
                    float amp = 1f;
                    if (v.music) {
                        if (v.current < v.target) {
                            v.current = Math.min(v.target, v.current + FADE);
                        } else if (v.current > v.target) {
                            v.current = Math.max(v.target, v.current - FADE);
                        }
                        amp = v.current;
                    }
                    if (v.pos >= d.length) {
                        if (v.loop) {
                            v.pos = 0;
                        } else {
                            v.done = true;
                            break;
                        }
                    }
                    mix[i] += d[v.pos++] * level * amp;
                }
                if (v.music && v.target == 0f && v.current <= 0f) {
                    v.done = true;
                }
            }
            voices.removeIf(v -> v.done);
            float m = master;
            for (int i = 0; i < FRAMES; i++) {
                double x = Math.tanh(mix[i] * m * 1.4);
                short s = (short) (x * 32000);
                out[i * 2] = (byte) (s & 0xff);
                out[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
            }
            line.write(out, 0, out.length);
        }
    }
}
