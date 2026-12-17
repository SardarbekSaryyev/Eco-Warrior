package sound;

import java.io.File;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/** Membaca file .wav buatan sendiri menjadi sampel mono 44100 Hz untuk Mixer. */
final class WavLoader {
    private WavLoader() {
    }

    /** Mengembalikan null jika file tidak ada atau formatnya tidak bisa dibaca. */
    static float[] load(String path) {
        File file = new File(path);
        if (!file.isFile()) {
            return null;
        }
        try (AudioInputStream raw = AudioSystem.getAudioInputStream(file)) {
            AudioFormat src = raw.getFormat();
            AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                    src.getSampleRate(), 16, src.getChannels(), src.getChannels() * 2,
                    src.getSampleRate(), false);
            try (AudioInputStream in = AudioSystem.getAudioInputStream(pcm, raw)) {
                byte[] bytes = in.readAllBytes();
                int channels = pcm.getChannels();
                int frames = bytes.length / (2 * channels);
                float[] mono = new float[frames];
                for (int i = 0; i < frames; i++) {
                    float sum = 0f;
                    for (int c = 0; c < channels; c++) {
                        int p = (i * channels + c) * 2;
                        sum += (short) ((bytes[p] & 0xff) | (bytes[p + 1] << 8)) / 32768f;
                    }
                    mono[i] = sum / channels;
                }
                return resample(mono, pcm.getSampleRate());
            }
        } catch (Exception e) {
            System.err.println("Gagal membaca " + path + ": " + e.getMessage());
            return null;
        }
    }

    private static float[] resample(float[] in, float rate) {
        if (Math.abs(rate - Mixer.RATE) < 1f) {
            return in;
        }
        double step = rate / Mixer.RATE;
        int n = (int) (in.length / step);
        float[] out = new float[n];
        for (int i = 0; i < n; i++) {
            double pos = i * step;
            int a = (int) pos;
            int b = Math.min(a + 1, in.length - 1);
            double f = pos - a;
            out[i] = (float) (in[a] * (1 - f) + in[b] * f);
        }
        return out;
    }
}
