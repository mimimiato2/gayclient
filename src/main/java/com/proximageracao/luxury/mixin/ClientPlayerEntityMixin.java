package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.*;
import com.proximageracao.luxury.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Drop Prevention: bloqueia a tecla de drop (Q / Ctrl+Q). Segure ALT para dropar de proposito. */
@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Inject(method = "dropSelectedItem", at = @At("HEAD"), cancellable = true)
    private void luxury$noDrop(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
        Module m = Modules.DROP;
        if (m == null || !m.isEnabled()) return;
        if (m.bool("alt") && InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_ALT)) return;
        cir.setReturnValue(false);
    }
}
