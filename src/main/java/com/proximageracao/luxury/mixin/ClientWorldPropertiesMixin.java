package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.Module;
import com.proximageracao.luxury.module.Modules;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Time Changer (chamado muitas vezes por frame): so le um campo e um float em cache. */
@Mixin(ClientWorld.Properties.class)
public class ClientWorldPropertiesMixin {
    @Inject(method = "getTimeOfDay", at = @At("RETURN"), cancellable = true)
    private void luxury$time(CallbackInfoReturnable<Long> cir) {
        Module m = Modules.TIME;
        if (m != null && m.isEnabled()) cir.setReturnValue((long) m.cur(0));
    }
}
