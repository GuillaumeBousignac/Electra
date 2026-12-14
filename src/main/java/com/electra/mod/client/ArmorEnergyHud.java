package com.electra.mod.client;

import com.electra.mod.Electra;
import com.electra.mod.item.ElectraArmorItem;
import com.electra.mod.setup.ModDataComponents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * HUD : énergie (FE) stockée dans l'armure Electra portée, au milieu du bord gauche de l'écran.
 * La jauge est la même que celle des machines (cadre gris, fond sombre, dégradé blanc-bleu de bas en haut).
 * Affichée seulement si au moins une pièce est portée ; le total compte les pièces portées.
 */
public final class ArmorEnergyHud {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Electra.MODID, "armor_energy");

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET};
    /** Mêmes dimensions que la jauge des machines. */
    private static final int BAR_W = 10, BAR_H = 52, MARGIN = 6;

    private ArmorEnergyHud() {}

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        long energy = 0;
        int pieces = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (stack.getItem() instanceof ElectraArmorItem) {
                pieces++;
                energy += stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
            }
        }
        if (pieces == 0) return;
        long capacity = (long) pieces * ElectraArmorItem.ENERGY_CAPACITY;

        int x = MARGIN;
        int y = (graphics.guiHeight() - BAR_H) / 2;
        graphics.fill(x - 1, y - 1, x + BAR_W + 1, y + BAR_H + 1, 0xFF373737);
        graphics.fill(x, y, x + BAR_W, y + BAR_H, 0xFF1A1A1A);
        int height = (int) (energy * BAR_H / capacity);
        if (height > 0) {
            graphics.fillGradient(x, y + BAR_H - height, x + BAR_W, y + BAR_H, 0xFFE8F6FF, 0xFF3A8DDE);
        }

        int textX = x + BAR_W + 5;
        int textY = y + BAR_H / 2 - mc.font.lineHeight - 1;
        graphics.drawString(mc.font, compact(energy) + " FE", textX, textY, 0xFFE8F6FF, true);
        graphics.drawString(mc.font, "/ " + compact(capacity), textX, textY + mc.font.lineHeight + 2, 0xFFA0A0A0, true);
    }

    /** Écriture courte : 750 → « 750 », 75 000 → « 75 k », 1 000 000 → « 1 M ». */
    private static String compact(long value) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.getDefault());
        format.setMinimumFractionDigits(0);
        if (value >= 1_000_000L || Math.round(value / 100.0) >= 10_000L) {
            format.setMaximumFractionDigits(2);
            return format.format(value / 1_000_000.0) + " M";
        }
        if (value >= 1_000L) {
            format.setMaximumFractionDigits(1);
            return format.format(value / 1_000.0) + " k";
        }
        return format.format(value);
    }
}
