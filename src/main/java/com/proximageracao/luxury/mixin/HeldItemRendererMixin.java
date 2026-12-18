package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.*;
import com.proximageracao.luxury.module.Module;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** View Model: posicao (X/Y/Z) e escala da mao/item em primeira pessoa. */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void luxury$viewModel(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                                  ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        Module m = Modules.VIEW;
        if (m == null || !m.isEnabled()) return;
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1f : -1f;
        matrices.translate(m.val("x") * side, m.val("y"), m.val("z"));
        float s = m.val("scale"); matrices.scale(s, s, s);
    }
}
