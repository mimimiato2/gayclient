package com.proximageracao.luxury.mixin;

import com.proximageracao.luxury.module.*;
import com.proximageracao.luxury.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Scoreboard: esconder, escalar e mover a sidebar do Minecraft. */
@Mixin(InGameHud.class)
public class InGameHudMixin {
    private static boolean luxury$pushed;

    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void luxury$sbHead(DrawContext ctx, ScoreboardObjective obj, CallbackInfo ci) {
        Module m = Modules.SCOREBOARD;
        if (m == null || !m.isEnabled()) return;
        if (m.bool("hide")) { ci.cancel(); return; }
        var w = MinecraftClient.getInstance().getWindow();
        float s = m.val("scale");
        ctx.getMatrices().push(); luxury$pushed = true;
        ctx.getMatrices().translate(w.getScaledWidth() + m.val("ox"), w.getScaledHeight() / 2f + m.val("oy"), 0);
        ctx.getMatrices().scale(s, s, 1f);
        ctx.getMatrices().translate(-w.getScaledWidth(), -w.getScaledHeight() / 2f, 0);
    }

    @Inject(method = "renderScoreboardSidebar", at = @At("RETURN"))
    private void luxury$sbTail(DrawContext ctx, ScoreboardObjective obj, CallbackInfo ci) {
        if (luxury$pushed) { ctx.getMatrices().pop(); luxury$pushed = false; }
    }
}
