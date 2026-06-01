package com.farmgame.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import java.util.HashMap;
import java.util.Map;

public final class AudioManager {
    private volatile boolean rainAmbienceRunning;
    private volatile int musicVolume = 7;
    private volatile int effectsVolume = 7;

    public void playCue(String cueName) {
        Thread thread = new Thread(() -> playToneSequence(resolveCue(cueName), 0.10, effectsVolume / 10.0), "audio-cue-" + cueName);
        thread.setDaemon(true);
        thread.start();
    }

    public void startBackgroundMusic() {
        Thread thread = new Thread(this::playBackgroundLoop, "audio-music-loop");
        thread.setDaemon(true);
        thread.start();
    }

    public void startRainAmbience() {
        if (rainAmbienceRunning) {
            return;
        }

        rainAmbienceRunning = true;
        Thread thread = new Thread(this::playRainLoop, "audio-rain-loop");
        thread.setDaemon(true);
        thread.start();
    }

    public void stopRainAmbience() {
        rainAmbienceRunning = false;
    }

    public void setMusicVolume(int volume) {
        musicVolume = clampVolume(volume);
    }

    public void setEffectsVolume(int volume) {
        effectsVolume = clampVolume(volume);
    }

    public int musicVolume() {
        return musicVolume;
    }

    public int effectsVolume() {
        return effectsVolume;
    }

    private void playBackgroundLoop() {
        double[] melody = {261.63, 329.63, 392.00, 329.63, 293.66, 369.99, 440.00, 369.99};
        while (!Thread.currentThread().isInterrupted()) {
            for (double frequency : melody) {
                playToneSequence(new double[] {frequency, frequency * 1.5, frequency}, 0.12, musicVolume / 10.0);
            }
        }
    }

    private void playRainLoop() {
        while (rainAmbienceRunning && !Thread.currentThread().isInterrupted()) {
            playNoise(0.8, musicVolume / 10.0);
        }
    }

    private double[] resolveCue(String cueName) {
        Map<String, double[]> cues = new HashMap<>();
        cues.put("step", new double[] {196.00, 220.00});
        cues.put("water", new double[] {523.25, 659.25});
        cues.put("harvest", new double[] {392.00, 523.25, 784.00});
        cues.put("plant", new double[] {329.63, 392.00});
        cues.put("sell", new double[] {659.25, 523.25, 783.99});
        cues.put("buy", new double[] {440.00, 554.37});
        cues.put("fail", new double[] {147.00, 131.00});
        cues.put("dialogue", new double[] {523.25});
        cues.put("confirm", new double[] {659.25});
        return cues.getOrDefault(cueName, new double[] {440.00});
    }

    private void playToneSequence(double[] frequencies, double secondsPerTone, double volume) {
        if (volume <= 0.0) {
            return;
        }

        AudioFormat format = new AudioFormat(44_100, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
        try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
            line.open(format);
            line.start();
            for (double frequency : frequencies) {
                writeTone(line, frequency, secondsPerTone, 0.18 * volume);
            }
            line.drain();
        } catch (Exception ignored) {
        }
    }

    private void playNoise(double seconds, double volume) {
        if (volume <= 0.0) {
            return;
        }

        AudioFormat format = new AudioFormat(44_100, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
        try (SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info)) {
            line.open(format);
            line.start();
            int sampleRate = (int) format.getSampleRate();
            byte[] buffer = new byte[2048];
            int totalSamples = (int) (seconds * sampleRate);
            for (int sampleIndex = 0; sampleIndex < totalSamples; sampleIndex += buffer.length / 2) {
                for (int bufferIndex = 0; bufferIndex < buffer.length; bufferIndex += 2) {
                    short value = (short) ((Math.random() * 2.0 - 1.0) * 1600 * volume);
                    buffer[bufferIndex] = (byte) (value & 0xff);
                    buffer[bufferIndex + 1] = (byte) ((value >> 8) & 0xff);
                }
                line.write(buffer, 0, buffer.length);
            }
            line.drain();
        } catch (Exception ignored) {
        }
    }

    private void writeTone(SourceDataLine line, double frequency, double seconds, double volume) {
        int sampleRate = 44_100;
        int sampleCount = (int) (seconds * sampleRate);
        byte[] buffer = new byte[sampleCount * 2];
        for (int sampleIndex = 0; sampleIndex < sampleCount; sampleIndex++) {
            double time = sampleIndex / (double) sampleRate;
            double envelope = Math.sin(Math.min(Math.PI, time * Math.PI / seconds));
            short value = (short) (Math.sin(2.0 * Math.PI * frequency * time) * 12_000 * volume * envelope);
            buffer[sampleIndex * 2] = (byte) (value & 0xff);
            buffer[sampleIndex * 2 + 1] = (byte) ((value >> 8) & 0xff);
        }
        line.write(buffer, 0, buffer.length);
    }

    private int clampVolume(int volume) {
        return Math.max(0, Math.min(10, volume));
    }
}
