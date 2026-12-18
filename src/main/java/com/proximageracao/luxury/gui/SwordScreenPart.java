package com.proximageracao.luxury.gui;

import com.proximageracao.luxury.config.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.RotationAxis;

/** 3D Swords: espada vira o item com custom_model_data = indice (0 = original). Preview gira sozinho e pode ser arrastado. */
public class SwordScreenPart {
    public static final String[] MODELS = {"ORIGINAL", "BAYONET", "BUTTERFLY", "KARAMBIT", "KATANA", "STILETTO", "HUNTSMAN", "BOWIE", "DAGGER", "CRESCENT"};
    public static float angle = 0; public static boolean dragging;
    public static int indexOf(String n) { for (int i = 0; i < MODELS.length; i++) if (MODELS[i].equals(n)) return i; return 0; }

    public static ItemStack stack(int i) {
        ItemStack s = new ItemStack(Items.DIAMOND_SWORD);
        if (i > 0) s.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(i));
        return s;
    }

    public static void render(MainScreen s, DrawContext c, int mx, int my, int x0, int y0) {
        c.drawTextWithShadow(s.getTextRenderer(), "3D Swords   Global model: " + Config.get().swordModel, x0, y0 - 10, Theme.TEXT);
        for (int i = 0; i < MODELS.length; i++) {
            int y = y0 + 8 + i * 17; boolean sel = MODELS[i].equals(Config.get().swordModel);
            c.fill(x0, y, x0 + 200, y + 15, sel ? 0x887C4DFF : Theme.CARD);
            c.drawCenteredTextWithShadow(s.getTextRenderer(), MODELS[i], x0 + 100, y + 4, Theme.TEXT);
        }
        int px = x0 + 215, py = y0 + 8;
        c.fill(px, py, px + 150, py + 178, Theme.CARD);
        c.drawTextWithShadow(s.getTextRenderer(), "MODEL PREVIEW", px + 8, py + 6, Theme.ACCENT);
        c.drawTextWithShadow(s.getTextRenderer(), (indexOf(Config.get().swordModel) + 1) + " / " + MODELS.length, px + 112, py + 6, Theme.SUB);
        c.drawCenteredTextWithShadow(s.getTextRenderer(), Config.get().swordModel, px + 75, py + 160, Theme.TEXT);
        c.drawCenteredTextWithShadow(s.getTextRenderer(), "Drag to rotate", px + 75, py + 148, Theme.SUB);

        if (!dragging) angle += 1.2f;
        var m = c.getMatrices(); m.push();
        m.translate(px + 75, py + 78, 0);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));
        m.scale(5f, 5f, 5f); m.translate(-8, -8, 0);
        c.drawItem(stack(indexOf(Config.get().swordModel)), 0, 0);
        m.pop();
    }

    public static boolean click(double mx, double my, int x0, int y0) {
        for (int i = 0; i < MODELS.length; i++) { int y = y0 + 8 + i * 17; if (mx > x0 && mx < x0 + 200 && my > y && my < y + 15) { Config.get().swordModel = MODELS[i]; Config.save(); return true; } }
        if (mx > x0 + 215 && mx < x0 + 365) { dragging = true; return true; }
        return false;
    }
}
