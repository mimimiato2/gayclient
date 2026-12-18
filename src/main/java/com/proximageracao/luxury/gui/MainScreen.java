package com.proximageracao.luxury.gui;

import com.proximageracao.luxury.config.Config;
import com.proximageracao.luxury.module.*;
import com.proximageracao.luxury.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.*;

/** Tela principal: grade de modulos com toggle, busca, filtro de estado, sidebar de abas, profile no rodape. */
public class MainScreen extends Screen {
    public enum Tab { MODULES, HUD, COMBAT, VISUAL, PERF, BACKGROUNDS, TOTEMS, SWORDS }
    Tab tab = Tab.MODULES; int stateFilter = 0; // 0 all, 1 on, 2 off
    String search = ""; boolean searching;
    int px, py, pw, ph, scroll;

    public net.minecraft.client.font.TextRenderer getTextRenderer() { return textRenderer; }
    public MainScreen() { super(Text.literal("Luxury")); }

    @Override protected void init() { pw = Math.min(width - 40, 560); ph = Math.min(height - 40, 330); px = (width - pw) / 2; py = (height - ph) / 2; }

    List<Module> cache; boolean dirty = true;
    List<Module> filtered() { if (dirty || cache == null) { cache = build(); dirty = false; } return cache; }
    List<Module> build() {
        List<Module> l = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if (stateFilter == 1 && !m.isEnabled()) continue; if (stateFilter == 2 && m.isEnabled()) continue;
            if (!search.isEmpty() && !m.name.toLowerCase().contains(search.toLowerCase())) continue;
            if (tab == Tab.HUD && m.category != Module.Category.HUD) continue;
            if (tab == Tab.COMBAT && m.category != Module.Category.COMBAT) continue;
            if (tab == Tab.VISUAL && m.category != Module.Category.VISUAL) continue;
            l.add(m);
        }
        return l;
    }

    @Override public void render(DrawContext c, int mx, int my, float d) {
        BackgroundManager.draw(c, px, py, pw, ph);
        c.fill(px, py, px + 34, py + ph, 0xCC0A0A0E); // sidebar
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            int y = py + 14 + i * 26;
            if (tab == tabs[i]) c.fill(px + 4, y - 4, px + 30, y + 18, 0x887C4DFF);
            c.drawCenteredTextWithShadow(textRenderer, tabLabel(tabs[i]), px + 17, y + 3, Theme.TEXT);
        }
        c.drawTextWithShadow(textRenderer, "T R P D 7", px + 46, py + 14, Theme.TEXT);
        // Edit HUD
        c.fill(px + pw - 190, py + 8, px + pw - 110, py + 28, Theme.ACCENT);
        c.drawCenteredTextWithShadow(textRenderer, "Edit HUD", px + pw - 150, py + 14, Theme.TEXT);
        // Perfil / FPS
        c.drawTextWithShadow(textRenderer, "Profile " + Config.current, px + 46, py + ph - 14, Theme.SUB);
        long on = Modules.active.length;
        c.drawTextWithShadow(textRenderer, on + " active modules", px + 200, py + ph - 14, Theme.SUB);
        c.drawTextWithShadow(textRenderer, "TRPD7 / 1.21.1 / FABRIC", px + pw - 100, py + ph - 14, Theme.SUB);

        switch (tab) {
            case BACKGROUNDS -> BackgroundManager.renderPicker(this, c, mx, my, px + 46, py + 50);
            case TOTEMS -> TotemScreenPart.render(this, c, mx, my, px + 46, py + 50);
            case SWORDS -> SwordScreenPart.render(this, c, mx, my, px + 46, py + 50);
            default -> renderGrid(c, mx, my);
        }
    }

    void renderGrid(DrawContext c, int mx, int my) {
        c.drawTextWithShadow(textRenderer, "All modules  " + filtered().size(), px + 46, py + 40, Theme.TEXT);
        c.fill(px + 200, py + 36, px + 260, py + 52, Theme.CARD);
        c.drawCenteredTextWithShadow(textRenderer, new String[]{"All states", "Enabled", "Disabled"}[stateFilter], px + 230, py + 40, Theme.SUB);
        c.fill(px + 270, py + 36, px + 400, py + 52, Theme.CARD);
        c.drawTextWithShadow(textRenderer, search.isEmpty() ? "Search modules" : search + (searching ? "_" : ""), px + 276, py + 40, Theme.SUB);

        int cw = (pw - 60) / 4, ch = 38, i = 0;
        for (Module m : filtered()) {
            int x = px + 46 + (i % 4) * (cw + 4), y = py + 64 + (i / 4) * (ch + 4) - scroll; i++;
            if (y < py + 56 || y + ch > py + ph - 24) continue;
            c.fill(x, y, x + cw, y + ch, m.isEnabled() ? Theme.CARD_ON : Theme.CARD);
            if (m.isEnabled()) c.drawBorder(x, y, cw, ch, Theme.BORDER_ON);
            c.drawTextWithShadow(textRenderer, m.name, x + 6, y + 6, Theme.TEXT);
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.description, cw - 8), x + 6, y + 22, Theme.SUB);
            int tx = x + cw - 26; // toggle
            c.fill(tx, y + 5, tx + 20, y + 13, m.isEnabled() ? Theme.ACCENT : 0xFF444450);
            if (!m.settings.isEmpty()) c.drawTextWithShadow(textRenderer, "⚙", x + cw - 14, y + 22, Theme.SUB);
        }
    }

    String tabLabel(Tab t) { return switch (t) { case MODULES -> "▦"; case HUD -> "▭"; case COMBAT -> "⚔"; case VISUAL -> "◉"; case PERF -> "⚙"; case BACKGROUNDS -> "▨"; case TOTEMS -> "♜"; case SWORDS -> "†"; }; }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) { int y = py + 14 + i * 26; if (mx > px && mx < px + 34 && my > y - 4 && my < y + 18) { tab = tabs[i]; scroll = 0; dirty = true; return true; } }
        if (mx > px + pw - 190 && mx < px + pw - 110 && my > py + 8 && my < py + 28) { client.setScreen(new HudEditorScreen()); return true; }
        if (mx > px + 46 && mx < px + 140 && my > py + ph - 20) { Config.nextProfile(); return true; }
        if (mx > px + 200 && mx < px + 260 && my > py + 36 && my < py + 52) { stateFilter = (stateFilter + 1) % 3; dirty = true; return true; }
        searching = mx > px + 270 && mx < px + 400 && my > py + 36 && my < py + 52;
        if (tab == Tab.BACKGROUNDS) return BackgroundManager.click(mx, my, px + 46, py + 50);
        if (tab == Tab.TOTEMS) return TotemScreenPart.click(mx, my, px + 46, py + 50);
        if (tab == Tab.SWORDS) return SwordScreenPart.click(mx, my, px + 46, py + 50);
        int cw = (pw - 60) / 4, ch = 38, i = 0;
        for (Module m : filtered()) {
            int x = px + 46 + (i % 4) * (cw + 4), y = py + 64 + (i / 4) * (ch + 4) - scroll; i++;
            if (mx > x && mx < x + cw && my > y && my < y + ch) {
                boolean icon = mx > x + cw - 18 && my > y + ch - 16;
                if ((b == 1 || icon) && !m.settings.isEmpty()) client.setScreen(new ModuleSettingsScreen(m, this)); else if (b == 0) { m.toggle(); dirty = true; }
                return true;
            }
        }
        return super.mouseClicked(mx, my, b);
    }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { if (tab == Tab.SWORDS && SwordScreenPart.dragging) { SwordScreenPart.angle += (float) dx * 1.5f; return true; } return super.mouseDragged(mx, my, b, dx, dy); }
    @Override public boolean mouseReleased(double mx, double my, int b) { SwordScreenPart.dragging = false; return super.mouseReleased(mx, my, b); }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) { scroll = Math.max(0, scroll - (int) (v * 12)); return true; }
    @Override public boolean charTyped(char ch, int m) { if (searching) { search += ch; dirty = true; return true; } return false; }
    @Override public boolean keyPressed(int k, int s, int m) {
        if (searching && k == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); dirty = true; return true; }
        return super.keyPressed(k, s, m);
    }
    @Override public boolean shouldPause() { return false; }
}
