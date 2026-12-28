package prog.ui;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Synthesizes small ATM sounds (clicks, error beep, success chime, cash dispenser,
 * deposit counting and receipt printer) without external audio files.
 * Sounds can be disabled with -DATM_SOUND=false.
 */
public final class SoundPlayer {

    private static final float SAMPLE_RATE = 22050f;
    private static final boolean ENABLED =
            !"false".equalsIgnoreCase(System.getProperty("ATM_SOUND", "true"));
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "atm-sound");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile boolean audioUnavailable;

    private SoundPlayer() {
        // utility class - never created
    }

    public static void playClick() {
        if (ENABLED) {
            play(tone(1500, 22, 0.10));
        }
    }

    public static void playBeep() {
        if (ENABLED) {
            play(tone(900, 70, 0.12));
        }
    }

    public static void playError() {
        if (ENABLED) {
            play(concat(tone(240, 140, 0.14), silence(30), tone(190, 180, 0.14)));
        }
    }

    public static void playSuccess() {
        if (ENABLED) {
            play(concat(tone(660, 90, 0.12), tone(880, 90, 0.12), tone(1320, 160, 0.13)));
        }
    }

    public static void playCashDispense(int durationMs) {
        if (ENABLED) {
            play(machineSound(durationMs, true));
        }
    }

    public static void playDepositCount(int durationMs) {
        if (ENABLED) {
            play(machineSound(durationMs, false));
        }
    }

    public static void playReceiptPrint(int durationMs) {
        if (ENABLED) {
            play(printerSound(durationMs));
        }
    }

    private static void play(byte[] pcm) {
        if (!ENABLED || audioUnavailable) {
            return;
        }
        EXECUTOR.submit(() -> {
            SourceDataLine line = null;
            try {
                AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                line = AudioSystem.getSourceDataLine(format);
                line.open(format);
                line.start();
                line.write(pcm, 0, pcm.length);
                line.drain();
            } catch (Exception ex) {
                audioUnavailable = true; // e.g. no audio device in this environment
            } finally {
                if (line != null) {
                    try {
                        line.stop();
                        line.close();
                    } catch (Exception ignored) {
                        // nothing to do
                    }
                }
            }
        });
    }

    private static byte[] tone(double frequencyHz, int durationMs, double volume) {
        int count = sampleCount(durationMs);
        byte[] pcm = new byte[count * 2];
        for (int i = 0; i < count; i++) {
            double t = i / SAMPLE_RATE;
            double envelope = Math.min(1.0, Math.min(i, count - 1 - i) / (SAMPLE_RATE * 0.004));
            double sample = Math.sin(2 * Math.PI * frequencyHz * t) * volume * envelope;
            writeSample(pcm, i, sample);
        }
        return pcm;
    }

    private static byte[] silence(int durationMs) {
        return new byte[sampleCount(durationMs) * 2];
    }

    private static byte[] concat(byte[]... parts) {
        int length = 0;
        for (byte[] part : parts) {
            length += part.length;
        }
        byte[] result = new byte[length];
        int position = 0;
        for (byte[] part : parts) {
            System.arraycopy(part, 0, result, position, part.length);
            position += part.length;
        }
        return result;
    }

    private static byte[] machineSound(int durationMs, boolean dispense) {
        int count = sampleCount(durationMs);
        byte[] pcm = new byte[count * 2];
        double clickPeriod = dispense ? 0.085 : 0.14;
        double baseFrequency = dispense ? 85 : 70;
        for (int i = 0; i < count; i++) {
            double t = i / SAMPLE_RATE;
            double motor = Math.sin(2 * Math.PI * baseFrequency * t)
                    + 0.55 * Math.sin(2 * Math.PI * (baseFrequency * 1.55) * t);
            double modulation = 0.55 + 0.45 * Math.sin(2 * Math.PI * (dispense ? 18 : 9) * t);
            double sample = motor * modulation * 0.075;

            int period = (int) (SAMPLE_RATE * clickPeriod);
            int position = i % period;
            if (position < 70) {
                double click = (position % 2 == 0 ? 1 : -1) * 0.035 * (1.0 - position / 70.0);
                sample += click;
            }
            double envelope = Math.min(1.0, Math.min(i, count - 1 - i) / (SAMPLE_RATE * 0.03));
            writeSample(pcm, i, sample * envelope);
        }
        return pcm;
    }

    private static byte[] printerSound(int durationMs) {
        int count = sampleCount(durationMs);
        byte[] pcm = new byte[count * 2];
        int chatterPeriod = (int) (SAMPLE_RATE * 0.045);
        for (int i = 0; i < count; i++) {
            double t = i / SAMPLE_RATE;
            double motor = Math.sin(2 * Math.PI * 190 * t) * 0.022;
            int position = i % chatterPeriod;
            double chatter = 0.0;
            if (position < 260) {
                double decay = 1.0 - position / 260.0;
                chatter = Math.sin(2 * Math.PI * 1150 * t) * 0.075 * decay;
                chatter += Math.sin(2 * Math.PI * 2400 * t) * 0.025 * decay;
            }
            double envelope = Math.min(1.0, Math.min(i, count - 1 - i) / (SAMPLE_RATE * 0.02));
            writeSample(pcm, i, (motor + chatter) * envelope);
        }
        return pcm;
    }

    private static int sampleCount(int durationMs) {
        return (int) (SAMPLE_RATE * Math.max(1, durationMs) / 1000f);
    }

    private static void writeSample(byte[] pcm, int index, double value) {
        double clamped = Math.max(-1.0, Math.min(1.0, value));
        short sample = (short) Math.round(clamped * 32767);
        pcm[index * 2] = (byte) (sample & 0xFF);
        pcm[index * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
    }
}
