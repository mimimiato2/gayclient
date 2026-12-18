package com.proximageracao.luxury.module;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Target Render: esfera translucida (visual apenas). LOD: metade dos quads acima de 20 blocos; nenhuma alocacao por quad. */
public class TargetRenderer {
    static final int LAT = 12, LON = 20, W = LON + 1;
    static final float[][] UNIT = new float[(LAT + 1) * W][3];
    static {
        for (int i = 0; i <= LAT; i++) for (int j = 0; j <= LON; j++) {
            double th = Math.PI * i / LAT, ph = 2 * Math.PI * j / LON; float[] v = UNIT[i * W + j];
            v[0] = (float) (Math.sin(th) * Math.cos(ph)); v[1] = (float) Math.cos(th); v[2] = (float) (Math.sin(th) * Math.sin(ph));
        }
    }
    public static void init() { net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.LAST.register(TargetRenderer::render); }

    static void v(BufferBuilder b, Matrix4f m, int idx, float r, int cr, int cg, int cb, int ca) {
        float[] u = UNIT[idx]; b.vertex(m, u[0] * r, u[1] * r, u[2] * r).color(cr, cg, cb, ca);
    }

    static void render(WorldRenderContext ctx) {
        Module m = Modules.TARGET_RENDER;
        if (m == null || !m.on) return;
        var mc = MinecraftClient.getInstance();
        LivingEntity t = TargetTracker.get();
        if (t == null || t == mc.player) return;
        float dist = mc.player.distanceTo(t);
        if (dist > m.val("range")) return;

        float pt = ctx.tickCounter().getTickDelta(false);
        Vec3d cam = ctx.camera().getPos();
        Vec3d p = t.getLerpedPos(pt).add(0, t.getHeight() / 2.0, 0);
        float r = m.val("radius");
        if (m.bool("pulse")) r *= 1f + 0.07f * (float) Math.sin((mc.world.getTime() + pt) * 0.25);
        int rgb = java.awt.Color.HSBtoRGB(m.val("hue") / 360f, 0.8f, 1f);
        int cr = (rgb >> 16) & 255, cg = (rgb >> 8) & 255, cb = rgb & 255, ca = (int) (m.val("alpha") * 255);
        int step = dist > 20 ? 2 : 1;

        MatrixStack ms = ctx.matrixStack();
        ms.push(); ms.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
        Matrix4f mat = ms.peek().getPositionMatrix();
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableCull(); RenderSystem.depthMask(false);
        if (m.bool("walls")) RenderSystem.disableDepthTest(); else RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        for (int i = 0; i < LAT; i += step) for (int j = 0; j < LON; j += step) {
            v(b, mat, i * W + j, r, cr, cg, cb, ca); v(b, mat, (i + step) * W + j, r, cr, cg, cb, ca);
            v(b, mat, (i + step) * W + j + step, r, cr, cg, cb, ca); v(b, mat, i * W + j + step, r, cr, cg, cb, ca);
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
        RenderSystem.enableDepthTest(); RenderSystem.depthMask(true); RenderSystem.enableCull(); RenderSystem.disableBlend();
        ms.pop();
    }
}
