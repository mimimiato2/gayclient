package com.proximageracao.luxury.module;

import com.proximageracao.luxury.mixin.PostEffectProcessorAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.util.Identifier;

/** Motion Blur: post-effect que mistura o frame atual com o anterior (shader luxury:motion_blur). Roda no fim do render do mundo (antes da mao e da GUI). */
public class MotionBlur {
    static PostEffectProcessor proc; static int w, h; static boolean failed; static float lastS = -1;

    public static void render() {
        Module m = Modules.BLUR;
        if (m == null || !m.isEnabled() || failed) return;
        var mc = MinecraftClient.getInstance();
        try {
            int fw = mc.getWindow().getFramebufferWidth(), fh = mc.getWindow().getFramebufferHeight();
            if (proc == null) {
                lastS = -1; proc = new PostEffectProcessor(mc.getTextureManager(), mc.getResourceManager(), mc.getFramebuffer(), Identifier.of("luxury", "shaders/post/motion_blur.json"));
                w = 0;
            }
            if (fw != w || fh != h) { proc.setupDimensions(fw, fh); w = fw; h = fh; }
            float s = m.val("strength");
            if (s != lastS) {
                lastS = s;
                for (var pass : ((PostEffectProcessorAccessor) proc).luxury$passes()) {
                    var u = pass.getProgram().getUniformByName("Phosphor");
                    if (u != null) u.set(s, s, s);
                }
            }
            proc.render(mc.getRenderTickCounter().getTickDelta(false));
        } catch (Exception e) { e.printStackTrace(); failed = true; }
    }
}
