package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.Modules;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Clicks: conta cliques esquerdo (ataque) e direito (usar item). */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void luxury$attack(CallbackInfoReturnable<Boolean> cir) { Modules.click(true); }

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void luxury$use(CallbackInfo ci) { Modules.click(false); }
}
