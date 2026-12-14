package com.electra.mod.setup;

import com.electra.mod.Electra;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

/** Matériau de l'armure Electra : défense de niveau diamant (pas netherite). */
public final class ModArmorMaterials {

    private ModArmorMaterials() {}

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Electra.MODID);

    /** Multiplicateur de durabilité du diamant (33). */
    public static final int DURABILITY_MULTIPLIER = 33;

    public static final Holder<ArmorMaterial> ELECTRA = ARMOR_MATERIALS.register("electra", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, 3);
        defense.put(ArmorItem.Type.LEGGINGS, 6);
        defense.put(ArmorItem.Type.CHESTPLATE, 8);
        defense.put(ArmorItem.Type.HELMET, 3);
        defense.put(ArmorItem.Type.BODY, 11);
        return new ArmorMaterial(
                defense,
                10,
                SoundEvents.ARMOR_EQUIP_DIAMOND,
                () -> Ingredient.of(ModItems.ROSERITHE_INGOT.get()),
                // La texture réellement utilisée est choisie par ElectraArmorItem#getArmorTexture
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Electra.MODID, "electra"))),
                2.0F,
                0.0F);
    });
}
