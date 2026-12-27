package sb;

import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.*;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.sound.sampled.*;

public class Voice implements VoicechatPlugin {
    // Voice chat wants 48 kHz, 16-bit mono, in frames of 960 samples
    private static final AudioFormat FORMAT = new AudioFormat(48000, 16, 1, true, false);
    private static final ConcurrentLinkedQueue<short[]> QUEUE = new ConcurrentLinkedQueue<>();
    private static Clip clip;

    @Override public String getPluginId() { return "soundboard"; }

    @Override public void registerEvents(EventRegistration reg) {
        reg.registerEvent(MergeClientSoundEvent.class, e -> {
            short[] frame = QUEUE.poll();
            if (frame != null) e.mergeAudio(frame);
        });
    }

    static void stop() {
        QUEUE.clear();
        if (clip != null) clip.close();
    }

    static void play(Path file) {
        stop();
        try (AudioInputStream in = AudioSystem.getAudioInputStream(FORMAT,
                AudioSystem.getAudioInputStream(file.toFile()))) {
            byte[] data = in.readNBytes(48000 * 2 * 30); // max 30 seconds
            for (int i = 0; i + 1 < data.length; i += 2) {
                short s = (short) ((data[i] & 0xff) | (data[i + 1] << 8));
                s = (short) (s * 0.7); // protects ears
                data[i] = (byte) s;
                data[i + 1] = (byte) (s >> 8);
            }
            for (int start = 0; start < data.length; start += 1920) {
                short[] frame = new short[960];
                for (int j = 0; j < 960 && start + j * 2 + 1 < data.length; j++) {
                    int i = start + j * 2;
                    frame[j] = (short) ((data[i] & 0xff) | (data[i + 1] << 8));
                }
                QUEUE.add(frame);
            }
            clip = AudioSystem.getClip(); // so you hear it too
            clip.open(FORMAT, data, 0, data.length & ~1);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
