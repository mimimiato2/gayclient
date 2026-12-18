package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.Module;
import com.proximageracao.luxury.module.Modules;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FPS Boost: nao renderiza entidades (exceto jogadores) alem da distancia configurada. */
@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void luxury$cull(Entity entity, Frustum frustum, double cx, double cy, double cz, CallbackInfoReturnable<Boolean> cir) {
        Module m = Modules.PERF;
        if (m == null || !m.isEnabled() || entity instanceof PlayerEntity) return;
        double max = m.cur(2);
        if (entity.squaredDistanceTo(cx, cy, cz) > max * max) cir.setReturnValue(false);
    }
}
