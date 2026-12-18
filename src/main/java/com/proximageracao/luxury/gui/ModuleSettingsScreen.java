package com.proximageracao.luxury.gui;

import com.proximageracao.luxury.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Sliders/toggles dos settings de um modulo. Abrir: clique direito no card ou no icone de engrenagem. */
public class ModuleSettingsScreen extends Screen {
    final Module m; final Screen parent; int px, py, pw = 300, ph; Module.Setting drag;
    public ModuleSettingsScreen(Module m, Screen parent) { super(Text.literal(m.name)); this.m = m; this.parent = parent; }
    @Override protected void init() { ph = 56 + m.settings.size() * 30; px = (width - pw) / 2; py = (height - ph) / 2; }
    @Override public void close() { client.setScreen(parent); }

    @Override public void render(DrawContext c, int mx, int my, float d) {
        c.fill(px, py, px + pw, py + ph, Theme.PANEL); c.drawBorder(px, py, pw, ph, 0xFF2A2A33);
        c.drawTextWithShadow(textRenderer, m.name + " settings", px + 16, py + 12, Theme.TEXT);
        for (int i = 0; i < m.settings.size(); i++) {
            var s = m.settings.get(i); int y = py + 40 + i * 30; float v = m.val(s.key);
            if (s.toggle) {
                c.drawTextWithShadow(textRenderer, s.label, px + 16, y + 2, Theme.TEXT);
                c.fill(px + pw - 46, y, px + pw - 16, y + 12, v >= 0.5f ? Theme.ACCENT : 0xFF444450);
                c.fill(v >= 0.5f ? px + pw - 30 : px + pw - 46, y, v >= 0.5f ? px + pw - 16 : px + pw - 32, y + 12, Theme.TEXT);
            } else {
                String val = (s.max - s.min) <= 10 ? String.format("%.2f", v) : String.format("%.0f", v);
                c.drawTextWithShadow(textRenderer, s.label, px + 16, y - 4, Theme.TEXT);
                c.drawTextWithShadow(textRenderer, val, px + pw - 16 - textRenderer.getWidth(val), y - 4, Theme.SUB);
                c.fill(px + 16, y + 10, px + pw - 16, y + 14, 0xFF444450);
                int kx = px + 16 + (int) ((v - s.min) / (s.max - s.min) * (pw - 32));
                c.fill(px + 16, y + 10, kx, y + 14, Theme.ACCENT); c.fill(kx - 3, y + 7, kx + 3, y + 17, Theme.TEXT);
            }
        }
    }
    void slide(Module.Setting s, double mx) { float t = (float) Math.max(0, Math.min(1, (mx - px - 16) / (pw - 32))); m.setVal(s.key, s.min + t * (s.max - s.min)); }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int i = 0; i < m.settings.size(); i++) {
            var s = m.settings.get(i); int y = py + 40 + i * 30;
            if (my < y - 6 || my > y + 18) continue;
            if (b == 1) { m.setVal(s.key, s.def); return true; } // clique direito = reset
            if (s.toggle) { m.setVal(s.key, m.bool(s.key) ? 0 : 1); return true; }
            drag = s; slide(s, mx); return true;
        }
        return super.mouseClicked(mx, my, b);
    }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { if (drag != null) { slide(drag, mx); return true; } return false; }
    @Override public boolean mouseReleased(double mx, double my, int b) { drag = null; return true; }
}
