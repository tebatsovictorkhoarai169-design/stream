package com.example.groupassignment.service;

import java.util.Random;

/**
 * Generates every sound effect in code (16-bit mono PCM WAV), so the project needs no audio files
 * and every sound is original. Each method returns a complete WAV file as bytes.
 */
final class SoundSynth {
    private static final int RATE = 44100;
    private static final double TAU = Math.PI * 2;

    private SoundSynth() {
    }

    /** Tiny soft "tick" when a thumbnail or button is hovered. */
    static byte[] hover() {
        double[] b = new double[(int) (0.05 * RATE)];
        double phase = 0;
        for (int i = 0; i < b.length; i++) {
            double t = i / (double) RATE;
            phase += TAU * (2400 - 9000 * t) / RATE;
            b[i] = Math.sin(phase) * Math.exp(-t * 85) * 0.30;
        }
        return wav(b);
    }

    /** Two quick rising tones - used for clicks. */
    static byte[] click() {
        double[] b = new double[(int) (0.11 * RATE)];
        for (int i = 0; i < b.length; i++) {
            double t = i / (double) RATE;
            double a = Math.sin(TAU * 520 * t) * env(t, 0.0, 0.002, 28) * 0.45;
            double c = t > 0.03 ? Math.sin(TAU * 780 * (t - 0.03)) * env(t - 0.03, 0.0, 0.002, 30) * 0.45 : 0;
            b[i] = a + c;
        }
        return wav(b);
    }

    /** Filtered noise sweep - screen changes. */
    static byte[] whoosh() {
        return sweep(0.36, 0.55, 0.03, 0.42, 5);
    }

    /** Shorter, quieter sweep - category rows sliding. */
    static byte[] scroll() {
        return sweep(0.16, 0.26, 0.10, 0.30, 3);
    }

    /** Rising arpeggio - trailer starts. */
    static byte[] play() {
        return arpeggio(new double[]{523.25, 659.25, 783.99, 1046.5}, 0.055, 0.40);
    }

    /** Falling pair - trailer paused. */
    static byte[] pause() {
        return arpeggio(new double[]{659.25, 440.0}, 0.075, 0.40);
    }

    /** Low double beep - something went wrong. */
    static byte[] error() {
        double[] b = new double[(int) (0.34 * RATE)];
        for (int i = 0; i < b.length; i++) {
            double t = i / (double) RATE;
            double local = t < 0.15 ? t : (t >= 0.19 ? t - 0.19 : -1);
            if (local < 0) {
                continue;
            }
            double s = Math.sin(TAU * 196 * local) + 0.35 * Math.sin(TAU * 588 * local);
            b[i] = s * env(local, 0, 0.004, 9) * 0.32;
        }
        return wav(b);
    }

    /** Cinematic intro: sub swell + noise riser, an impact, a bright chord and sparkles. */
    static byte[] startup() {
        double length = 2.6;
        double hit = 0.95;
        double[] b = new double[(int) (length * RATE)];
        Random rnd = new Random(7);
        double lp = 0;
        double[] chord = {220.0, 329.63, 440.0, 554.37, 659.25, 880.0};
        double[] ping = {1760.0, 2217.46, 2637.02};
        double[] pingAt = {1.25, 1.40, 1.55};
        for (int i = 0; i < b.length; i++) {
            double t = i / (double) RATE;
            double v = 0;
            if (t < hit) {
                double r = t / hit;
                double swell = r * r;
                v += (Math.sin(TAU * 55 * t) + 0.5 * Math.sin(TAU * 110 * t)) * swell * 0.35;
                double cutoff = 0.02 + 0.40 * r;
                lp += cutoff * ((rnd.nextDouble() * 2 - 1) - lp);
                v += lp * swell * 1.4 * 0.35;
            } else {
                double d = t - hit;
                v += Math.sin(TAU * (55 - 12 * Math.min(d, 0.4)) * d + 1.2) * Math.exp(-d * 6.5) * 0.9;
                v += (rnd.nextDouble() * 2 - 1) * Math.exp(-d * 38) * 0.35;
                for (double f : chord) {
                    v += Math.sin(TAU * f * d) * env(d, 0, 0.012, 1.7) * 0.085;
                }
            }
            for (int p = 0; p < ping.length; p++) {
                double d = t - pingAt[p];
                if (d >= 0) {
                    v += Math.sin(TAU * ping[p] * d) * env(d, 0, 0.003, 7) * 0.07;
                }
            }
            b[i] = v;
        }
        fadeOut(b, 0.35);
        return wav(normalize(b, 0.88));
    }

    // ---------------------------------------------------------------- helpers

    private static byte[] sweep(double seconds, double gain, double lowCut, double highCut, double power) {
        double[] b = new double[(int) (seconds * RATE)];
        Random rnd = new Random(3);
        double lp = 0;
        for (int i = 0; i < b.length; i++) {
            double r = i / (double) b.length;
            double bell = Math.pow(Math.sin(Math.PI * r), power > 3 ? 2 : 1.4);
            double cutoff = lowCut + (highCut - lowCut) * bell;
            lp += cutoff * ((rnd.nextDouble() * 2 - 1) - lp);
            b[i] = lp * bell * gain * 2.2;
        }
        return wav(normalize(b, 0.55));
    }

    private static byte[] arpeggio(double[] notes, double step, double gain) {
        double[] b = new double[(int) ((notes.length * step + 0.12) * RATE)];
        for (int i = 0; i < b.length; i++) {
            double t = i / (double) RATE;
            double v = 0;
            for (int n = 0; n < notes.length; n++) {
                double d = t - n * step;
                if (d >= 0) {
                    v += (Math.sin(TAU * notes[n] * d) + 0.25 * Math.sin(TAU * notes[n] * 2 * d))
                            * env(d, 0, 0.003, 16);
                }
            }
            b[i] = v * gain * 0.7;
        }
        return wav(b);
    }

    /** Attack-then-exponential-decay envelope. */
    private static double env(double t, double start, double attack, double decay) {
        double d = t - start;
        if (d < 0) {
            return 0;
        }
        double a = attack <= 0 ? 1 : Math.min(1, d / attack);
        return a * Math.exp(-d * decay);
    }

    private static void fadeOut(double[] b, double seconds) {
        int n = (int) (seconds * RATE);
        for (int i = 0; i < n && i < b.length; i++) {
            b[b.length - 1 - i] *= i / (double) n;
        }
    }

    private static double[] normalize(double[] b, double peak) {
        double max = 1e-9;
        for (double v : b) {
            max = Math.max(max, Math.abs(v));
        }
        double k = peak / max;
        for (int i = 0; i < b.length; i++) {
            b[i] *= k;
        }
        return b;
    }

    /** Wraps samples (-1..1) in a 44-byte RIFF/WAVE header. */
    private static byte[] wav(double[] samples) {
        int dataLen = samples.length * 2;
        byte[] out = new byte[44 + dataLen];
        writeAscii(out, 0, "RIFF");
        writeInt(out, 4, 36 + dataLen);
        writeAscii(out, 8, "WAVE");
        writeAscii(out, 12, "fmt ");
        writeInt(out, 16, 16);
        writeShort(out, 20, 1);          // PCM
        writeShort(out, 22, 1);          // mono
        writeInt(out, 24, RATE);
        writeInt(out, 28, RATE * 2);     // byte rate
        writeShort(out, 32, 2);          // block align
        writeShort(out, 34, 16);         // bits
        writeAscii(out, 36, "data");
        writeInt(out, 40, dataLen);
        for (int i = 0; i < samples.length; i++) {
            int s = (int) Math.round(Math.max(-1, Math.min(1, samples[i])) * 32767);
            out[44 + i * 2] = (byte) (s & 0xFF);
            out[45 + i * 2] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    private static void writeAscii(byte[] o, int off, String s) {
        for (int i = 0; i < s.length(); i++) {
            o[off + i] = (byte) s.charAt(i);
        }
    }

    private static void writeInt(byte[] o, int off, int v) {
        o[off] = (byte) v;
        o[off + 1] = (byte) (v >> 8);
        o[off + 2] = (byte) (v >> 16);
        o[off + 3] = (byte) (v >> 24);
    }

    private static void writeShort(byte[] o, int off, int v) {
        o[off] = (byte) v;
        o[off + 1] = (byte) (v >> 8);
    }
}
