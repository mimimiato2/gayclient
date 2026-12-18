package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.*;
import com.proximageracao.luxury.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {
    /** Combo: cada ataque em entidade viva soma 1 (zera ao tomar dano, ver modulo Combo). */
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void luxury$hit(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (target instanceof LivingEntity le) { Modules.combo++; Modules.lastHit = System.currentTimeMillis(); TargetTracker.hit(le); }
    }

    /** Drop Prevention: bloqueia Q dentro do inventario e clique fora da janela (jogar item). */
    @Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
    private void luxury$noThrow(int syncId, int slotId, int button, SlotActionType type, PlayerEntity player, CallbackInfo ci) {
        Module m = Modules.DROP;
        if (m == null || !m.isEnabled() || !m.bool("inv")) return;
        if (m.bool("alt") && InputUtil_alt()) return;
        if (type == SlotActionType.THROW || (type == SlotActionType.PICKUP && slotId == -999)) ci.cancel();
    }

    private static boolean InputUtil_alt() {
        return net.minecraft.client.util.InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_ALT);
    }
}
