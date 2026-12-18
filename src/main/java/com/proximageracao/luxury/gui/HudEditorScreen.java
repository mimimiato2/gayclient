package com.proximageracao.luxury.gui;

import com.proximageracao.luxury.config.Config;
import com.proximageracao.luxury.module.*;
import com.proximageracao.luxury.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Edit HUD: arraste os modulos ativos. */
public class HudEditorScreen extends Screen {
    Module drag; double ox, oy;
    public HudEditorScreen() { super(Text.literal("Edit HUD")); }
    @Override public void render(DrawContext c, int mx, int my, float d) {
        for (Module m : Modules.ALL) if (m.isEnabled()) {
            c.drawBorder((int) m.x() - 2, (int) m.y() - 2, m.width() + 4, m.height() + 4, Theme.ACCENT);
            m.render(c, d);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Arraste os modulos. ESC para sair.", width / 2, 6, Theme.TEXT);
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (Module m : Modules.ALL) if (m.isEnabled() && mx > m.x() && mx < m.x() + m.width() && my > m.y() && my < m.y() + m.height()) { drag = m; ox = mx - m.x(); oy = my - m.y(); return true; }
        return false;
    }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { if (drag != null) { drag.setPos((float) (mx - ox), (float) (my - oy)); return true; } return false; }
    @Override public boolean mouseReleased(double mx, double my, int b) { drag = null; Config.save(); return true; }
}
