package com.proximageracao.luxury.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

/** Alvo atual: entidade na mira ou ultimo alvo atacado (4 s). Compartilhado por Target HUD e Target Render. */
public class TargetTracker {
    static LivingEntity last; static long lastTime;
    public static void hit(LivingEntity e) { last = e; lastTime = System.currentTimeMillis(); }
    public static LivingEntity get() {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null) return null;
        if (mc.targetedEntity instanceof LivingEntity l && l != mc.player && l.isAlive()) return l;
        if (last != null && last.isAlive() && !last.isRemoved() && System.currentTimeMillis() - lastTime < 4000 && mc.player.distanceTo(last) < 40) return last;
        return null;
    }
}
