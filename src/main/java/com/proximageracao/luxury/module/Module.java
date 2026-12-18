package com.proximageracao.luxury.module;

import com.proximageracao.luxury.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.*;

/** Estado (ligado, posicao, valores dos settings) fica em campos; so e relido do Config em reload() (apos mudancas do usuario). */
public abstract class Module {
    public final String name, description; public final Category category;
    public enum Category { HUD, COMBAT, VISUAL, UTILITY }
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    boolean on; float px = 6, py = 6;
    public static class Setting {
        public final String key, label; public final float min, max, def; public final boolean toggle; float cur;
        Setting(String k, String l, float mn, float mx, float d, boolean t) { key = k; label = l; min = mn; max = mx; def = d; toggle = t; cur = d; }
    }
    public final List<Setting> settings = new ArrayList<>();

    protected Module(String name, String description, Category c) { this.name = name; this.description = description; this.category = c; }

    protected void opt(String key, String label, float min, float max, float def) { settings.add(new Setting(key, label, min, max, def, false)); }
    protected void tog(String key, String label, boolean def) { settings.add(new Setting(key, label, 0, 1, def ? 1 : 0, true)); }

    void reload() {
        var c = Config.get();
        on = c.enabled.getOrDefault(name, false);
        px = c.hudX.getOrDefault(name, 6f); py = c.hudY.getOrDefault(name, 6f);
        for (Setting s : settings) { Float v = c.values.get(name + "." + s.key); s.cur = v != null ? v : s.def; }
    }

    public final boolean isEnabled() { return on; }
    public void setEnabled(boolean b) { Config.get().enabled.put(name, b); Config.save(); }
    public void toggle() { setEnabled(!on); }

    public float x() { return px; }
    public float y() { return py; }
    /** Durante o arrasto so atualiza memoria; o HudEditor chama Config.save() ao soltar. */
    public void setPos(float x, float y) { px = x; py = y; Config.get().hudX.put(name, x); Config.get().hudY.put(name, y); }

    public float val(String key) { for (int i = 0; i < settings.size(); i++) { Setting s = settings.get(i); if (s.key.equals(key)) return s.cur; } return 0; }
    public float cur(int i) { return settings.get(i).cur; }
    public boolean bool(String key) { return val(key) >= 0.5f; }
    public void setVal(String key, float v) { Config.get().values.put(name + "." + key, v); Config.save(); }

    public int width() { return 80; }
    public int height() { return 12; }
    public void tick() {}
    public void render(DrawContext ctx, float delta) {}
}
