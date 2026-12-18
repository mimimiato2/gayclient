package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.Module;
import com.proximageracao.luxury.module.Modules;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** View Model: velocidade do swing (so no jogador local). */
@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void luxury$swing(CallbackInfoReturnable<Integer> cir) {
        Module m = Modules.VIEW;
        if (m == null || !m.isEnabled() || !((Object) this instanceof ClientPlayerEntity)) return;
        cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValueI() / m.cur(4))));
    }
}
