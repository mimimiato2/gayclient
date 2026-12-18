package com.proximageracao.luxury;

import com.proximageracao.luxury.config.Config;
import com.proximageracao.luxury.gui.MainScreen;
import com.proximageracao.luxury.module.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class LuxuryClient implements ClientModInitializer {
    static KeyBinding openGui; static int ticks;

    @Override public void onInitializeClient() {
        Config.load(); Modules.init(); Modules.refresh(); TargetRenderer.init();
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.luxury.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.luxury"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openGui.wasPressed()) mc.setScreen(new MainScreen());
            if (++ticks % 100 == 0) Config.flush();            // salva no disco no maximo a cada 5 s
            if (mc.player == null) return;
            Module[] a = Modules.active;                        // so modulos ligados, sem alocar
            for (int i = 0; i < a.length; i++) a[i].tick();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Config.flush());
        WorldRenderEvents.END.register(ctx -> MotionBlur.render());
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.world == null || mc.currentScreen != null || mc.options.hudHidden) return;
            Module[] a = Modules.active; if (a.length == 0) return;
            float d = tick.getTickDelta(true);
            for (int i = 0; i < a.length; i++) a[i].render(ctx, d);
        });
    }
}
