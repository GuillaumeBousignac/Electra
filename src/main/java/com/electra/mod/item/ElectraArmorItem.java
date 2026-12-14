package com.electra.mod.item;

import com.electra.mod.Electra;
import com.electra.mod.setup.ModArmorMaterials;
import com.electra.mod.setup.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Pièce de l'armure Electra : défense de niveau diamant, résistance au feu et à la lave
 * (voir {@code ArmorEvents}), et 250 000 FE de stockage par pièce, soit 1 M de FE pour l'armure entière.
 * La défense ne dépend pas de l'énergie : seuls les modules en consommeront.
 * L'armure est incassable (aucune durabilité) ; la barre sous l'icône indique l'énergie.
 */
public class ElectraArmorItem extends ArmorItem {

    /** Capacité d'une pièce : 4 pièces = 1 000 000 FE. */
    public static final int ENERGY_CAPACITY = 250_000;

    public ElectraArmorItem(Type type) {
        super(ModArmorMaterials.ELECTRA, type, new Item.Properties()
                .stacksTo(1) // pas de durabilité : armure incassable, seule l'énergie est affichée
                .rarity(Rarity.RARE)
                .fireResistant());
    }

    /** Pièces d'Electra portées par l'entité (0 à 4). */
    public static int countWorn(LivingEntity entity) {
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (entity.getItemBySlot(slot).getItem() instanceof ElectraArmorItem) count++;
        }
        return count;
    }

    /** Texture portée : une par pièce, dans assets/electra/textures/models/armor/. */
    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                            ArmorMaterial.Layer layer, boolean innerModel) {
        String piece = switch (getType()) {
            case HELMET -> "helmet";
            case CHESTPLATE -> "chestplate";
            case LEGGINGS -> "leggings";
            default -> "boots";
        };
        return ResourceLocation.fromNamespaceAndPath(Electra.MODID, "textures/models/armor/electra_" + piece + ".png");
    }

    /** Bleu ciel très clair de la barre d'énergie sur l'icône. */
    private static final int BAR_COLOR = 0x80D0FF;

    private static int energyOf(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
    }

    /**
     * Barre bleu ciel sous l'icône, comme la barre de durabilité : elle reflète la charge en FE
     * et reste affichée même vide (fond sombre sans remplissage).
     */
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int energy = energyOf(stack);
        if (energy <= 0) return 0;
        return Math.min(13, Math.max(1, Math.round(13.0F * energy / ENERGY_CAPACITY)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        NumberFormat format = NumberFormat.getIntegerInstance(Locale.getDefault());
        int energy = stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
        tooltip.add(Component.translatable("gui.electra.energy",
                format.format(energy), format.format(ENERGY_CAPACITY)));
    }
}
