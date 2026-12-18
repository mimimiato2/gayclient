package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.Module;
import com.proximageracao.luxury.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.concurrent.ThreadLocalRandom;

/** FPS Boost: descarta particulas distantes e uma fracao das restantes (totem pops sempre passam). */
@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void luxury$limit(ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        Module m = Modules.PERF;
        if (m == null || !m.isEnabled() || effect.getType() == ParticleTypes.TOTEM_OF_UNDYING) return;
        Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        double dx = x - cam.x, dy = y - cam.y, dz = z - cam.z, max = m.cur(1);
        if (dx * dx + dy * dy + dz * dz > max * max) { cir.setReturnValue(null); return; }
        float keep = m.cur(0) / 100f;
        if (keep < 1f && ThreadLocalRandom.current().nextFloat() >= keep) cir.setReturnValue(null);
    }
}
