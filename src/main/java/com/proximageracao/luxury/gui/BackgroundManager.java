package com.proximageracao.luxury.gui;

import com.proximageracao.luxury.config.Config;
import net.minecraft.client.gui.DrawContext;
import java.awt.Color;
import java.util.Random;

/** Backgrounds do TRPD7 gerados em codigo (sem imagens de terceiros): Gradient, Particles, Aurora (animado) e Dark. */
public class BackgroundManager {
    public static final String[] NAMES = {"Gradient", "Particles", "Aurora", "Dark"};
    static final int N = 46; static final float[][] P = new float[N][3];
    static { Random r = new Random(7); for (float[] p : P) { p[0] = r.nextFloat(); p[1] = r.nextFloat(); p[2] = 0.2f + r.nextFloat() * 0.8f; } }
    static int hue() { return 265; }

    public static void draw(DrawContext c, int x, int y, int w, int h) { drawIndex(c, Math.floorMod(Config.get().backgroundIndex, NAMES.length), x, y, w, h, true); }

    static void drawIndex(DrawContext c, int i, int x, int y, int w, int h, boolean shade) {
        double t = System.currentTimeMillis() / 1000.0;
        switch (i) {
            case 0 -> { c.fillGradient(x, y, x + w, y + h, 0xFF1B1038, 0xFF0A1A33); c.fillGradient(x, y, x + w, y + h, 0x00000000, 0x66000000); }
            case 1 -> {
                c.fillGradient(x, y, x + w, y + h, 0xFF0E0A1A, 0xFF08080F);
                for (float[] p : P) {
                    float px = (p[0] + (float) Math.sin(t * 0.15 * p[2] + p[1] * 6) * 0.03f) % 1f, py = ((p[1] - (float) t * 0.02f * p[2]) % 1f + 1f) % 1f;
                    int s = p[2] > 0.7f ? 2 : 1, a = (int) (60 + 150 * p[2]);
                    c.fill(x + (int) (px * w), y + (int) (py * h), x + (int) (px * w) + s, y + (int) (py * h) + s, (a << 24) | 0xB39DFF);
                }
            }
            case 2 -> {
                c.fill(x, y, x + w, y + h, 0xFF07070D);
                int step = Math.max(6, w / 40);
                for (int px = 0; px < w; px += step) {
                    double wave = Math.sin(px * 0.02 + t * 0.6) * 0.5 + Math.sin(px * 0.007 - t * 0.3) * 0.5;
                    int top = y + (int) (h * (0.25 + 0.15 * wave)), bot = top + (int) (h * 0.45);
                    int col = Color.HSBtoRGB((float) (0.62 + 0.12 * Math.sin(px * 0.01 + t * 0.2)), 0.7f, 1f) & 0xFFFFFF;
                    c.fillGradient(x + px, top, x + px + step, (top + bot) / 2, 0x00000000 | col, (0x66 << 24) | col);
                    c.fillGradient(x + px, (top + bot) / 2, x + px + step, bot, (0x66 << 24) | col, 0x00000000 | col);
                }
            }
            default -> c.fill(x, y, x + w, y + h, 0xFF0B0B10);
        }
        if (shade) c.fill(x, y, x + w, y + h, (Math.min(255, (int) (Config.get().backgroundShade / 100f * 255) + 60) << 24));
    }

    public static void renderPicker(MainScreen s, DrawContext c, int mx, int my, int x0, int y0) {
        c.drawTextWithShadow(s.getTextRenderer(), "Backgrounds", x0, y0 - 10, Theme.TEXT);
        for (int i = 0; i < NAMES.length; i++) {
            int x = x0 + (i % 4) * 100, y = y0 + 8 + (i / 4) * 80;
            boolean sel = i == Math.floorMod(Config.get().backgroundIndex, NAMES.length);
            drawIndex(c, i, x, y, 94, 56, false);
            if (sel) c.drawBorder(x, y, 94, 56, Theme.ACCENT);
            c.drawCenteredTextWithShadow(s.getTextRenderer(), NAMES[i], x + 47, y + 62, sel ? Theme.ACCENT : Theme.TEXT);
        }
        int sy = y0 + 140; c.fill(x0, sy, x0 + 400, sy + 4, 0xFF444450);
        int kx = x0 + Config.get().backgroundShade * 4; c.fill(x0, sy, kx, sy + 4, Theme.ACCENT); c.fill(kx - 3, sy - 3, kx + 3, sy + 7, Theme.TEXT);
        c.drawTextWithShadow(s.getTextRenderer(), "Background shade  " + Config.get().backgroundShade, x0, sy - 14, Theme.TEXT);
    }

    public static boolean click(double mx, double my, int x0, int y0) {
        for (int i = 0; i < NAMES.length; i++) {
            int x = x0 + (i % 4) * 100, y = y0 + 8 + (i / 4) * 80;
            if (mx > x && mx < x + 94 && my > y && my < y + 56) { Config.get().backgroundIndex = i; Config.save(); return true; }
        }
        int sy = y0 + 140;
        if (my > sy - 6 && my < sy + 10 && mx >= x0 && mx <= x0 + 400) { Config.get().backgroundShade = (int) Math.max(0, Math.min(100, (mx - x0) / 4)); Config.save(); return true; }
        return false;
    }
}
