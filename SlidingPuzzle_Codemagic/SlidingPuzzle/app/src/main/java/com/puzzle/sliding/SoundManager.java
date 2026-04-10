package com.puzzle.sliding;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

public class SoundManager {
    private static final int SAMPLE_RATE = 44100;
    private boolean enabled = true;

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isEnabled() { return enabled; }

    /** Play a short beep at given frequency for durationMs milliseconds */
    private void playTone(final double freqHz, final int durationMs, final float volume) {
        if (!enabled) return;
        new Thread(() -> {
            int numSamples = (SAMPLE_RATE * durationMs) / 1000;
            short[] samples = new short[numSamples];
            for (int i = 0; i < numSamples; i++) {
                double t = (double) i / SAMPLE_RATE;
                double envelope = Math.min(1.0, Math.min((double) i / (SAMPLE_RATE * 0.01),
                        (double)(numSamples - i) / (SAMPLE_RATE * 0.03)));
                samples[i] = (short)(Math.sin(2 * Math.PI * freqHz * t) * 32767 * volume * envelope);
            }
            AudioTrack track = new AudioTrack(
                    AudioManager.STREAM_MUSIC, SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    numSamples * 2, AudioTrack.MODE_STATIC);
            track.write(samples, 0, numSamples);
            track.play();
            try { Thread.sleep(durationMs + 50); } catch (InterruptedException ignored) {}
            track.stop();
            track.release();
        }).start();
    }

    /** Tile slide sound */
    public void playSlide() { playTone(440, 60, 0.3f); }

    /** Invalid move sound */
    public void playInvalid() { playTone(220, 80, 0.25f); }

    /** Win fanfare — plays ascending chord */
    public void playWin() {
        new Thread(() -> {
            int[] freqs = {523, 659, 784, 1047};
            int[] durs  = {150, 150, 150, 400};
            for (int i = 0; i < freqs.length; i++) {
                playTone(freqs[i], durs[i], 0.5f);
                try { Thread.sleep(durs[i]); } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    /** Button tap sound */
    public void playTap() { playTone(600, 50, 0.2f); }
}
