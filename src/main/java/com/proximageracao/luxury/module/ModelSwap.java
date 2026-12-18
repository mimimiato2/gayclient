package com.proximageracao.luxury.module;

import com.proximageracao.luxury.config.Config;
import com.proximageracao.luxury.gui.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.*;
import java.util.IdentityHashMap;
import java.util.Map;

/** Chamado a cada getModel (muito quente): ids pre-calculados e stacks reutilizados do cache. */
public class ModelSwap {
    static int totemId, swordId;
    static final Map<Item, ItemStack[]> CACHE = new IdentityHashMap<>();

    public static void refresh() {
        totemId = Modules.TOTEMS != null && Modules.TOTEMS.on ? Math.max(0, TotemScreenPart.indexOf(Config.get().totem) + 1) : 0;
        swordId = Modules.SWORDS != null && Modules.SWORDS.on ? SwordScreenPart.indexOf(Config.get().swordModel) : 0;
    }

    public static ItemStack apply(ItemStack s) {
        if (totemId == 0 && swordId == 0) return s;
        Item it = s.getItem(); int id;
        if (it == Items.TOTEM_OF_UNDYING) id = totemId;
        else if (swordId != 0 && it instanceof SwordItem) id = swordId;
        else return s;
        if (id == 0 || s.isEmpty() || s.contains(DataComponentTypes.CUSTOM_MODEL_DATA)) return s;
        ItemStack[] arr = CACHE.computeIfAbsent(it, k -> new ItemStack[16]);
        ItemStack r = arr[id];
        if (r == null) { r = new ItemStack(it); r.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(id)); arr[id] = r; }
        return r;
    }
}
