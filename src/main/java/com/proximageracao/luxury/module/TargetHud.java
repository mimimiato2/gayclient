package com.proximageracao.luxury.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;

/** Target HUD: avatar, nome, vida animada, distancia, fade+slide. Strings sao montadas no tick, nao por frame. */
public class TargetHud extends Module {
    LivingEntity shown; boolean present; float vis, hp; String name = "", info = ""; int n;

    public TargetHud() {
        super("Target HUD", "Health, avatar and distance", Category.COMBAT);
        opt("scale", "Scale", 0.6f, 2f, 1f); opt("opacity", "Opacity", 0.2f, 1f, 0.85f); opt("hue", "Accent hue", 0, 360, 265);
        tog("avatar", "Show avatar", true); tog("distance", "Show distance", true);
    }
    @Override public int width() { return (int) (140 * val("scale")); }
    @Override public int height() { return (int) (44 * val("scale")); }

    @Override public void tick() {
        LivingEntity t = TargetTracker.get(); present = t != null;
        if (t != null && t != shown) { shown = t; hp = t.getHealth(); name = mc.textRenderer.trimToWidth(t.getName().getString(), 92); n = 0; }
        if (shown != null && n++ % 4 == 0) info = String.format("%.1f HP", shown.getHealth()) + (bool("distance") && mc.player != null ? String.format("  %.1fm", mc.player.distanceTo(shown)) : "");
    }

    @Override public void render(DrawContext c, float d) {
        if (present) vis = Math.min(1f, vis + 0.1f); else vis = Math.max(0f, vis - 0.07f);
        if (shown == null || vis <= 0.02f) return;
        hp += (Math.min(shown.getHealth(), shown.getMaxHealth()) - hp) * 0.15f;
        float e = 1f - (1f - vis) * (1f - vis);
        int a = (int) (e * val("opacity") * 255); if (a < 5) return;
        int accent = java.awt.Color.HSBtoRGB(val("hue") / 360f, 0.75f, 1f) & 0xFFFFFF;
        float s = val("scale");
        var m = c.getMatrices(); m.push();
        m.translate(px - (1f - e) * 24f, py, 0); m.scale(s, s, 1f);
        c.fill(0, 0, 140, 44, (a << 24) | 0x101015);
        c.fill(0, 0, 2, 44, (a << 24) | accent);
        int tx = 6;
        if (bool("avatar")) {
            if (shown instanceof AbstractClientPlayerEntity p) PlayerSkinDrawer.draw(c, p.getSkinTextures(), 6, 6, 32);
            else c.fill(6, 6, 38, 38, (a << 24) | accent);
            tx = 44;
        }
        int ta = Math.max(5, (int) (e * 255)) << 24;
        c.drawTextWithShadow(mc.textRenderer, name, tx, 6, ta | 0xFFFFFF);
        float pct = Math.max(0f, Math.min(1f, hp / shown.getMaxHealth()));
        int bw = 140 - tx - 6;
        c.fill(tx, 19, tx + bw, 25, (a << 24) | 0x2A2A33);
        c.fill(tx, 19, tx + (int) (bw * pct), 25, (a << 24) | accent);
        c.drawTextWithShadow(mc.textRenderer, info, tx, 29, ta | 0xB0B0BB);
        m.pop();
    }
}
