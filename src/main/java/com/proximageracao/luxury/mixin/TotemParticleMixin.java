package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.*;
import com.proximageracao.luxury.module.Module;
import net.minecraft.client.particle.TotemParticle;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Totem Pops: cor das particulas da ativacao do totem. */
@Mixin(TotemParticle.class)
public abstract class TotemParticleMixin {
    @Shadow protected Random random;
    @Shadow public abstract void setColor(float r, float g, float b);

    @Inject(method = "<init>", at = @At("TAIL"))
    private void luxury$color(CallbackInfo ci) {
        Module m = Modules.POPS;
        if (m == null || !m.isEnabled()) return;
        float hue = m.bool("rainbow") ? random.nextFloat() : m.val("hue") / 360f + (random.nextFloat() - 0.5f) * 0.03f;
        int rgb = java.awt.Color.HSBtoRGB(hue, 0.85f, 1f);
        setColor(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f);
    }
}
