package com.electra.mod.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/**
 * Objet à plusieurs modes, choisis par le menu radial (touche configurable, voir RadialMenuClient).
 * Le mode courant est écrit dans les données personnalisées de la pile : aucun composant à enregistrer.
 */
public interface RadialModeItem {

    String MODE_KEY = "electra_mode";

    /** Modes dans l'ordre d'affichage, le premier en haut du menu puis dans le sens des aiguilles d'une montre. */
    List<RadialMode> getModes();

    default int getMode(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int mode = tag.getInt(MODE_KEY);
        return mode >= 0 && mode < getModes().size() ? mode : 0;
    }

    default void setMode(ItemStack stack, int mode) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(MODE_KEY, mode));
    }

    default RadialMode currentMode(ItemStack stack) {
        return getModes().get(getMode(stack));
    }
}
