package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.ModelSwap;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Custom Totems + 3D Swords: troca o modelo via custom_model_data (afeta mao, inventario, chao e a animacao do totem). */
@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
    @ModifyVariable(method = "getModel", at = @At("HEAD"), argsOnly = true)
    private ItemStack luxury$swap(ItemStack stack) { return ModelSwap.apply(stack); }
}
