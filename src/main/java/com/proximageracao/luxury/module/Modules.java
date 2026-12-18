package com.proximageracao.luxury.module;

import com.proximageracao.luxury.module.Module.Category;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.util.*;

/** Registro dos modulos + caches. Modulos HUD de texto sao atualizados no tick e so desenhados por frame. */
public class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    static final Map<String, Module> BY_NAME = new HashMap<>();
    /** Apenas modulos ligados (array, sem alocacao ao iterar). */
    public static Module[] active = new Module[0];
    // referencias diretas para hot paths dos mixins
    public static Module TIME, VIEW, DROP, SCOREBOARD, POPS, TOTEMS, SWORDS, BLUR, TARGET_RENDER, PERF;

    public static void register(Module m) { ALL.add(m); BY_NAME.put(m.name, m); }
    public static Module get(String n) { return BY_NAME.get(n); }

    public static void refresh() {
        int n = 0;
        for (Module m : ALL) { m.reload(); if (m.on) n++; }
        Module[] a = new Module[n]; int i = 0;
        for (Module m : ALL) if (m.on) a[i++] = m;
        active = a;
        ModelSwap.refresh();
    }

    // ---- CPS em ring buffer (sem boxing) ----
    public static class Cps {
        final long[] t = new long[64]; int head, count;
        void add(long now) { if (count == 64) { head = (head + 1) & 63; count--; } t[(head + count) & 63] = now; count++; }
        int get(long now) { while (count > 0 && now - t[head] > 1000) { head = (head + 1) & 63; count--; } return count; }
    }
    public static final Cps LEFT = new Cps(), RIGHT = new Cps();
    public static void click(boolean left) { (left ? LEFT : RIGHT).add(System.currentTimeMillis()); }

    public static int combo = 0; public static long lastHit = 0;
    static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** Modulo HUD de uma linha de texto, recalculado a cada `period` ticks. */
    static abstract class Txt extends Module {
        String txt = ""; final int period; int n;
        Txt(String name, String desc, Category c, int period) { super(name, desc, c); this.period = period; }
        abstract String build();
        public void tick() { if (mc.player == null) return; if (n++ % period == 0) txt = build(); }
        public int width() { return mc.textRenderer == null ? 80 : Math.max(40, mc.textRenderer.getWidth(txt)); }
        public void render(DrawContext c, float d) { c.drawTextWithShadow(mc.textRenderer, txt, (int) px, (int) py, 0xFFFFFFFF); }
    }

    public static void init() {
        register(new Module("Keystrokes", "Movement, clicks and space", Category.HUD) {
            public int width() { return 60; } public int height() { return 40; }
            public void render(DrawContext c, float d) {
                var o = mc.options; int x = (int) px, y = (int) py;
                key(c, x + 20, y, "W", o.forwardKey.isPressed()); key(c, x, y + 20, "A", o.leftKey.isPressed());
                key(c, x + 20, y + 20, "S", o.backKey.isPressed()); key(c, x + 40, y + 20, "D", o.rightKey.isPressed());
            }
            void key(DrawContext c, int x, int y, String s, boolean on) {
                c.fill(x, y, x + 18, y + 18, on ? 0xCC7C4DFF : 0x88000000);
                c.drawCenteredTextWithShadow(mc.textRenderer, s, x + 9, y + 5, 0xFFFFFF);
            }
        });
        register(new Txt("Clicks", "Left and right CPS", Category.HUD, 2) {
            String build() { long n = System.currentTimeMillis(); return LEFT.get(n) + " | " + RIGHT.get(n) + " CPS"; }
        });
        register(new Txt("FPS", "Frame rate", Category.HUD, 10) { String build() { return mc.getCurrentFps() + " FPS"; } });
        register(new Txt("Ping", "Server latency", Category.HUD, 20) {
            String build() {
                if (mc.getNetworkHandler() == null) return "0 ms";
                PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                return (e == null ? 0 : e.getLatency()) + " ms";
            }
        });
        register(new Module("Armor", "Durability by slot", Category.HUD) {
            final String[] dur = new String[4]; int n;
            public int height() { return 64; }
            public void tick() {
                if (mc.player == null || n++ % 10 != 0) return;
                for (int i = 0; i < 4; i++) { ItemStack st = mc.player.getEquippedStack(ARMOR[i]); dur[i] = st.isDamageable() ? Integer.toString(st.getMaxDamage() - st.getDamage()) : null; }
            }
            public void render(DrawContext c, float d) {
                for (int i = 0; i < 4; i++) {
                    ItemStack st = mc.player.getEquippedStack(ARMOR[i]); if (st.isEmpty()) continue;
                    int y = (int) py + i * 16;
                    c.drawItem(st, (int) px, y);
                    if (dur[i] != null) c.drawTextWithShadow(mc.textRenderer, dur[i], (int) px + 20, y + 4, 0xFFFFFF);
                }
            }
        });
        register(new Module("Effects", "Active effects and timers", Category.HUD) {
            final String[] lines = new String[10]; int cnt, n;
            public int height() { return 40; }
            public void tick() {
                if (mc.player == null || n++ % 5 != 0) return;
                cnt = 0;
                for (StatusEffectInstance e : mc.player.getStatusEffects()) { if (cnt >= lines.length) break; lines[cnt++] = e.getEffectType().value().getName().getString() + " " + (e.getDuration() / 20) + "s"; }
            }
            public void render(DrawContext c, float d) { for (int i = 0; i < cnt; i++) c.drawTextWithShadow(mc.textRenderer, lines[i], (int) px, (int) py + 10 * i, 0xFFFFFF); }
        });
        register(new Txt("Coordinates", "Position, heading and biome", Category.HUD, 2) {
            String build() { var p = mc.player; return String.format("XYZ %.1f %.1f %.1f  %s", p.getX(), p.getY(), p.getZ(), p.getHorizontalFacing().asString().toUpperCase()); }
        });
        register(new TargetHud());
        register(new Module("Target Render", "Sphere inside the target", Category.COMBAT) { { opt("radius", "Radius", 0.1f, 1.0f, 0.35f); opt("alpha", "Opacity", 0.05f, 0.9f, 0.35f); opt("hue", "Color hue", 0, 360, 265); opt("range", "Max distance", 8, 64, 32); tog("pulse", "Pulse animation", true); tog("walls", "Visible through walls", false); } });
        register(new Module("Now Playing", "Cover art and media controls", Category.UTILITY) {});
        register(new Txt("Movement", "Sprint and sneak status", Category.HUD, 2) {
            String build() { return mc.player.isSneaking() ? "[Sneaking]" : mc.player.isSprinting() ? "[Sprinting]" : "[Walking]"; }
        });
        register(new Txt("Combo", "Estimated hits and distance", Category.COMBAT, 1) {
            int prev;
            String build() {
                int h = mc.player.hurtTime; if (h > 0 && prev == 0) combo = 0; prev = h;
                if (combo > 0 && System.currentTimeMillis() - lastHit > 3000) combo = 0;
                return "Combo: " + combo;
            }
        });
        register(new Module("Scoreboard", "Minecraft sidebar", Category.HUD) { { opt("scale", "Scale", 0.5f, 1.5f, 1f); opt("ox", "Offset X", -150, 150, 0); opt("oy", "Offset Y", -150, 150, 0); tog("hide", "Hide scoreboard", false); } });
        register(new Txt("Totem Counter", "Inventory total and pops", Category.COMBAT, 10) {
            String build() {
                int n = 0; var main = mc.player.getInventory().main;
                for (int i = 0; i < main.size(); i++) { ItemStack s = main.get(i); if (s.isOf(Items.TOTEM_OF_UNDYING)) n += s.getCount(); }
                if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) n++;
                return "Totems: " + n;
            }
        });
        register(new Module("Inventory HUD", "Backpack contents", Category.HUD) {
            public int width() { return 164; } public int height() { return 56; }
            public void render(DrawContext c, float d) {
                int x = (int) px, y = (int) py; c.fill(x, y, x + 164, y + 56, 0x88000000);
                var inv = mc.player.getInventory();
                for (int i = 9; i < 36; i++) { ItemStack s = inv.getStack(i); if (!s.isEmpty()) c.drawItem(s, x + 2 + ((i - 9) % 9) * 18, y + 2 + ((i - 9) / 9) * 18); }
            }
        });
        register(new Txt("Saturation", "On the vanilla hunger bar", Category.HUD, 5) { String build() { return String.format("Sat %.1f", mc.player.getHungerManager().getSaturationLevel()); } });
        register(new Txt("Time Dial", "Local world clock", Category.HUD, 10) {
            String build() { long t = (mc.world.getTimeOfDay() + 6000) % 24000; return String.format("%02d:%02d", t / 1000, (t % 1000) * 60 / 1000); }
        });
        register(new Module("Latency Graph", "Last 30 seconds", Category.HUD) {
            final int[] h = new int[30]; int t;
            public int width() { return 90; } public int height() { return 30; }
            public void tick() {
                if (++t % 20 != 0 || mc.player == null || mc.getNetworkHandler() == null) return;
                var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                System.arraycopy(h, 1, h, 0, 29); h[29] = e == null ? 0 : e.getLatency();
            }
            public void render(DrawContext c, float d) {
                int x = (int) px, y = (int) py; c.fill(x, y, x + 90, y + 30, 0x88000000);
                for (int i = 0; i < 30; i++) { int v = Math.min(28, h[i] / 5); c.fill(x + i * 3, y + 30 - v, x + i * 3 + 2, y + 30, 0xFF7C4DFF); }
            }
        });
        register(new Module("Waypoint", "A local marker in your world", Category.UTILITY) {});
        register(new Module("Custom Totems", "Select a local totem skin", Category.VISUAL) {});
        register(new Module("Totem Pops", "Activation and particle colors", Category.VISUAL) { { opt("hue", "Particle hue", 0, 360, 350); tog("rainbow", "Rainbow", false); } });
        register(new Module("3D Swords", "Custom sword models", Category.VISUAL) {});
        register(new Module("View Model", "Hand position, scale and swing", Category.VISUAL) { { opt("x", "Position X", -1, 1, 0); opt("y", "Position Y", -1, 1, 0); opt("z", "Position Z", -1.5f, 1, 0); opt("scale", "Scale", 0.3f, 1.5f, 1f); opt("swing", "Swing speed", 0.3f, 2.5f, 1f); } });
        register(new Module("Motion Blur", "Smooth motion", Category.VISUAL) { { opt("strength", "Strength", 0.1f, 0.95f, 0.6f); } });
        register(new Module("Time Changer", "Client-side world time", Category.VISUAL) { { opt("time", "Time of day (ticks)", 0, 24000, 6000); } });
        register(new Module("Drop Prevention", "Blocks accidental item drops", Category.UTILITY) { { tog("inv", "Also block drops from inventory", true); tog("alt", "Hold ALT to allow drops", true); } });
        register(new Module("FPS Boost", "Fewer particles and far entities", Category.UTILITY) { { opt("particles", "Particles kept (%)", 0, 100, 60); opt("pdist", "Particle max distance", 8, 64, 32); opt("edist", "Entity max distance", 16, 128, 48); } });

        TIME = get("Time Changer"); VIEW = get("View Model"); DROP = get("Drop Prevention"); SCOREBOARD = get("Scoreboard"); POPS = get("Totem Pops");
        TOTEMS = get("Custom Totems"); SWORDS = get("3D Swords"); BLUR = get("Motion Blur"); TARGET_RENDER = get("Target Render"); PERF = get("FPS Boost");
    }
}
