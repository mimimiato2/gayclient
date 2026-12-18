package com.proximageracao.luxury.gui;

import com.proximageracao.luxury.config.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Custom Totems: o totem vira o item com custom_model_data = indice+1 (ver assets/minecraft/models/item/totem_of_undying.json). */
public class TotemScreenPart {
    public static final String[] CUTOUTS = {"PHANTOM", "EMBER", "FROST", "TOXIC", "SOLAR", "ROYAL", "SHADOW", "SAKURA", "ORACLE"};
    public static int indexOf(String n) { for (int i = 0; i < CUTOUTS.length; i++) if (CUTOUTS[i].equals(n)) return i; return -1; }

    public static ItemStack stack(int i) {
        ItemStack s = new ItemStack(Items.TOTEM_OF_UNDYING);
        s.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(i + 1));
        return s;
    }

    public static void render(MainScreen s, DrawContext c, int mx, int my, int x0, int y0) {
        var cfg = Config.get();
        c.drawTextWithShadow(s.getTextRenderer(), "Custom Totems", x0, y0 - 10, Theme.TEXT);
        c.fill(x0 + 160, y0 - 12, x0 + 230, y0 + 4, !cfg.totem3D ? 0x887C4DFF : Theme.CARD);
        c.drawCenteredTextWithShadow(s.getTextRenderer(), "2D / " + CUTOUTS.length, x0 + 195, y0 - 8, Theme.TEXT);
        c.fill(x0 + 236, y0 - 12, x0 + 306, y0 + 4, cfg.totem3D ? 0x887C4DFF : Theme.CARD);
        c.drawCenteredTextWithShadow(s.getTextRenderer(), "3D / 48", x0 + 271, y0 - 8, Theme.SUB);
        for (int i = 0; i < CUTOUTS.length; i++) {
            int x = x0 + (i % 3) * 80, y = y0 + 12 + (i / 3) * 70;
            boolean sel = CUTOUTS[i].equals(cfg.totem);
            c.fill(x, y, x + 76, y + 66, sel ? 0x887C4DFF : Theme.CARD);
            var m = c.getMatrices(); m.push(); m.translate(x + 38, y + 26, 0); m.scale(2.4f, 2.4f, 2.4f); m.translate(-8, -8, 0);
            c.drawItem(stack(i), 0, 0); m.pop();
            c.drawCenteredTextWithShadow(s.getTextRenderer(), CUTOUTS[i], x + 38, y + 54, Theme.TEXT);
        }
    }
    public static boolean click(double mx, double my, int x0, int y0) {
        if (my > y0 - 12 && my < y0 + 4) { if (mx > x0 + 160 && mx < x0 + 230) { Config.get().totem3D = false; Config.save(); } return true; } // 3D ainda nao implementado
        for (int i = 0; i < CUTOUTS.length; i++) {
            int x = x0 + (i % 3) * 80, y = y0 + 12 + (i / 3) * 70;
            if (mx > x && mx < x + 76 && my > y && my < y + 66) { Config.get().totem = CUTOUTS[i]; Config.save(); return true; }
        }
        return false;
    }
}
